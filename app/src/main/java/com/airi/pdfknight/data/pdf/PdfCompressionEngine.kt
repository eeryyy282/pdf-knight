package com.airi.pdfknight.data.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import com.airi.pdfknight.domain.compression.BestEffortCandidateSource
import com.airi.pdfknight.domain.compression.BinarySearchOutcome
import com.airi.pdfknight.domain.compression.CandidateEvaluation
import com.airi.pdfknight.domain.compression.CompressionBinarySearch
import com.airi.pdfknight.domain.compression.CompressionOutcomePolicy
import com.airi.pdfknight.domain.compression.CompressionProfiles
import com.airi.pdfknight.domain.compression.Stage1Profile
import com.airi.pdfknight.domain.compression.Stage2Profile
import com.airi.pdfknight.domain.compression.TargetSizePolicy
import com.airi.pdfknight.domain.model.CompressionProgress
import com.airi.pdfknight.domain.model.CompressionRequest
import com.airi.pdfknight.domain.model.CompressionResult
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.domain.model.CompressionStatus
import com.airi.pdfknight.domain.model.InvalidPdfException
import com.airi.pdfknight.domain.model.InvalidTargetSizeException
import com.airi.pdfknight.domain.model.PdfProcessingException
import com.tom_roush.pdfbox.cos.COSDictionary
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.cos.COSStream
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDDocumentInformation
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.PDResources
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.math.roundToInt

/**
 * Compresses a validated PDF file toward a conservative target byte ceiling.
 */
interface PdfCompressionEngine {
    suspend fun compress(
        request: CompressionRequest,
        onProgress: (CompressionProgress) -> Unit = {},
    ): CompressionResult
}

internal fun interface Stage2TrialEncoder {
    suspend fun encode(
        outputFile: File,
        profile: Stage2Profile,
        grayscale: Boolean,
        onProgress: (CompressionProgress) -> Unit,
    )
}

internal interface CompressionTrialRunner {
    suspend fun encodeStage1Trial(
        sourceFile: File,
        outputFile: File,
        profile: Stage1Profile,
        grayscale: Boolean,
        pageCount: Int,
        onProgress: (CompressionProgress) -> Unit,
    )

    suspend fun <T> withStage2Context(
        sourceFile: File,
        block: suspend (Stage2TrialEncoder) -> T,
    ): T
}

/**
 * Two-stage offline compression engine with strict readability floors:
 * - Stage 1 preserves selectable text while stripping metadata and re-encoding embedded images
 *   within safe quality and resolution floors.
 * - Stage 2 rasterizes pages via [PdfRenderer] within legible document DPI/quality floors when
 *   Stage 1 cannot satisfy the byte limit without sacrificing embedded image readability.
 */
class HybridPdfCompressionEngine internal constructor(
    private val cacheManager: PdfCacheManager,
    private val inspector: PdfInspector,
    private val trialRunner: CompressionTrialRunner,
) : PdfCompressionEngine {

    constructor(
        cacheManager: PdfCacheManager,
        inspector: PdfInspector = PdfBoxPdfInspector(),
    ) : this(
        cacheManager = cacheManager,
        inspector = inspector,
        trialRunner = AndroidCompressionTrialRunner(),
    )

    override suspend fun compress(
        request: CompressionRequest,
        onProgress: (CompressionProgress) -> Unit,
    ): CompressionResult = withContext(Dispatchers.IO) {
        currentCoroutineContext().ensureActive()

        if (request.targetBytes < TargetSizePolicy.MIN_TARGET_BYTES) {
            throw InvalidTargetSizeException(
                "Target bytes must be at least ${TargetSizePolicy.MIN_TARGET_BYTES} bytes."
            )
        }

        onProgress(
            CompressionProgress(
                stage = CompressionStage.VALIDATING,
                completedUnits = 0,
                totalUnits = 1,
            )
        )
        val docInfo = inspector.inspect(request.sourceFile, request.sourceFile.name)
        val originalBytes = docInfo.sizeBytes
        onProgress(
            CompressionProgress(
                stage = CompressionStage.VALIDATING,
                completedUnits = 1,
                totalUnits = 1,
            )
        )

        if (originalBytes <= request.targetBytes) {
            val outputFile = promoteCopyToFinalOutput(request.sourceFile)
            return@withContext CompressionResult(
                outputFile = outputFile,
                originalBytes = originalBytes,
                compressedBytes = outputFile.length(),
                pageCount = docInfo.pageCount,
                status = CompressionStatus.ALREADY_WITHIN_TARGET,
            )
        }

        val jobDir = cacheManager.createJobDir()
        var stage1Outcome: BinarySearchOutcome<File>? = null
        var stage2Outcome: BinarySearchOutcome<File>? = null

        try {
            onProgress(
                CompressionProgress(
                    stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
                    completedUnits = 0,
                    totalUnits = docInfo.pageCount,
                )
            )
            stage1Outcome = runStage1SmartOptimization(
                sourceFile = request.sourceFile,
                targetBytes = request.targetBytes,
                grayscale = request.grayscale,
                pageCount = docInfo.pageCount,
                jobDir = jobDir,
                onProgress = onProgress,
            )

            if (stage1Outcome.metTarget) {
                val finalOutput = promoteTrialToFinalOutput(stage1Outcome.artifact, prefix = "stage1")
                return@withContext CompressionResult(
                    outputFile = finalOutput,
                    originalBytes = originalBytes,
                    compressedBytes = finalOutput.length(),
                    pageCount = docInfo.pageCount,
                    status = CompressionStatus.TEXT_PRESERVED,
                )
            }

            onProgress(
                CompressionProgress(
                    stage = CompressionStage.STAGE_2_RASTER_FALLBACK,
                    completedUnits = 0,
                    totalUnits = docInfo.pageCount,
                )
            )
            stage2Outcome = runStage2RasterFallback(
                sourceFile = request.sourceFile,
                targetBytes = request.targetBytes,
                grayscale = request.grayscale,
                jobDir = jobDir,
                onProgress = onProgress,
            )

            if (stage2Outcome.metTarget) {
                cacheManager.deleteQuietly(stage1Outcome.artifact)
                val finalOutput = promoteTrialToFinalOutput(stage2Outcome.artifact, prefix = "stage2")
                return@withContext CompressionResult(
                    outputFile = finalOutput,
                    originalBytes = originalBytes,
                    compressedBytes = finalOutput.length(),
                    pageCount = docInfo.pageCount,
                    status = CompressionStatus.RASTERIZED_EXACT,
                )
            }

            val finalOutput = when (
                CompressionOutcomePolicy.selectBestEffortSource(
                    originalBytes = originalBytes,
                    stage1Bytes = stage1Outcome.sizeBytes,
                    stage2Bytes = stage2Outcome.sizeBytes,
                )
            ) {
                BestEffortCandidateSource.STAGE_1 -> {
                    cacheManager.deleteQuietly(stage2Outcome.artifact)
                    promoteTrialToFinalOutput(stage1Outcome.artifact, prefix = "best_effort")
                }
                BestEffortCandidateSource.STAGE_2 -> {
                    cacheManager.deleteQuietly(stage1Outcome.artifact)
                    promoteTrialToFinalOutput(stage2Outcome.artifact, prefix = "best_effort")
                }
                BestEffortCandidateSource.ORIGINAL -> {
                    cacheManager.deleteQuietly(stage1Outcome.artifact)
                    cacheManager.deleteQuietly(stage2Outcome.artifact)
                    promoteCopyToFinalOutput(request.sourceFile, prefix = "best_effort")
                }
            }
            return@withContext CompressionResult(
                outputFile = finalOutput,
                originalBytes = originalBytes,
                compressedBytes = finalOutput.length(),
                pageCount = docInfo.pageCount,
                status = CompressionStatus.BEST_EFFORT_OVER_TARGET,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: PdfProcessingException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "PDF compression failed (${e.javaClass.simpleName}).")
            throw InvalidPdfException("Unable to compress PDF document.", cause = e)
        } finally {
            cacheManager.deleteQuietly(stage1Outcome?.artifact)
            cacheManager.deleteQuietly(stage2Outcome?.artifact)
            cacheManager.deleteQuietly(jobDir)
        }
    }

    private suspend fun runStage1SmartOptimization(
        sourceFile: File,
        targetBytes: Long,
        grayscale: Boolean,
        pageCount: Int,
        jobDir: File,
        onProgress: (CompressionProgress) -> Unit,
    ): BinarySearchOutcome<File> =
        CompressionBinarySearch.findBestCandidate(
            profiles = CompressionProfiles.stage1Profiles(grayscale = grayscale),
            targetBytes = targetBytes,
            evaluate = { profile, attemptIndex ->
                val trialFile = cacheManager.createTempPdfFile(jobDir, "stage1_$attemptIndex")
                try {
                    trialRunner.encodeStage1Trial(
                        sourceFile = sourceFile,
                        outputFile = trialFile,
                        profile = profile,
                        grayscale = grayscale,
                        pageCount = pageCount,
                        onProgress = onProgress,
                    )
                    CandidateEvaluation(artifact = trialFile, sizeBytes = trialFile.length())
                } catch (t: Throwable) {
                    cacheManager.deleteQuietly(trialFile)
                    throw t
                }
            },
            onDiscard = { file -> cacheManager.deleteQuietly(file) },
        )

    private suspend fun runStage2RasterFallback(
        sourceFile: File,
        targetBytes: Long,
        grayscale: Boolean,
        jobDir: File,
        onProgress: (CompressionProgress) -> Unit,
    ): BinarySearchOutcome<File> =
        trialRunner.withStage2Context(sourceFile) { encoder ->
            CompressionBinarySearch.findBestCandidate(
                profiles = CompressionProfiles.stage2Profiles(grayscale = grayscale),
                targetBytes = targetBytes,
                evaluate = { profile, attemptIndex ->
                    val trialFile = cacheManager.createTempPdfFile(jobDir, "stage2_$attemptIndex")
                    try {
                        encoder.encode(
                            outputFile = trialFile,
                            profile = profile,
                            grayscale = grayscale,
                            onProgress = onProgress,
                        )
                        CandidateEvaluation(artifact = trialFile, sizeBytes = trialFile.length())
                    } catch (t: Throwable) {
                        cacheManager.deleteQuietly(trialFile)
                        throw t
                    }
                },
                onDiscard = { file -> cacheManager.deleteQuietly(file) },
            )
        }

    private fun promoteTrialToFinalOutput(trialFile: File, prefix: String): File {
        val finalFile = cacheManager.createFinalOutputFile(prefix)
        return try {
            if (!trialFile.renameTo(finalFile)) {
                trialFile.copyTo(finalFile, overwrite = true)
                cacheManager.deleteQuietly(trialFile)
            }
            finalFile
        } catch (t: Throwable) {
            cacheManager.deleteQuietly(finalFile)
            throw t
        }
    }

    private fun promoteCopyToFinalOutput(
        sourceFile: File,
        prefix: String = "passthrough",
    ): File {
        val finalFile = cacheManager.createFinalOutputFile(prefix)
        return try {
            sourceFile.copyTo(finalFile, overwrite = true)
            finalFile
        } catch (t: Throwable) {
            cacheManager.deleteQuietly(finalFile)
            throw t
        }
    }

    private companion object {
        private const val TAG = "HybridPdfEngine"
    }
}

private class AndroidCompressionTrialRunner : CompressionTrialRunner {

    override suspend fun encodeStage1Trial(
        sourceFile: File,
        outputFile: File,
        profile: Stage1Profile,
        grayscale: Boolean,
        pageCount: Int,
        onProgress: (CompressionProgress) -> Unit,
    ) {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { document ->
            document.documentInformation = PDDocumentInformation()
            document.documentCatalog.metadata = null

            val visitedResources = Collections.newSetFromMap(IdentityHashMap<COSDictionary, Boolean>())
            val optimizedImages = IdentityHashMap<COSStream, PDImageXObject?>()

            val totalPages = document.numberOfPages.coerceAtLeast(pageCount)
            for (pageIndex in 0 until document.numberOfPages) {
                currentCoroutineContext().ensureActive()
                val page = document.getPage(pageIndex)
                page.cosObject.removeItem(COSName.THUMB)

                page.resources?.let { resources ->
                    optimizeResources(
                        document = document,
                        resources = resources,
                        profile = profile,
                        grayscale = grayscale,
                        visitedResources = visitedResources,
                        optimizedImages = optimizedImages,
                    )
                }

                onProgress(
                    CompressionProgress(
                        stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
                        completedUnits = pageIndex + 1,
                        totalUnits = totalPages,
                    )
                )
            }

            currentCoroutineContext().ensureActive()
            document.save(outputFile)
        }
    }

    override suspend fun <T> withStage2Context(
        sourceFile: File,
        block: suspend (Stage2TrialEncoder) -> T,
    ): T =
        ParcelFileDescriptor.open(sourceFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount < 1) {
                    throw InvalidPdfException("PDF document has no renderable pages.")
                }

                val encoder = Stage2TrialEncoder { outputFile, profile, grayscale, onProgress ->
                    encodeStage2Trial(
                        renderer = renderer,
                        outputFile = outputFile,
                        dpi = CompressionProfiles.effectiveStage2Dpi(profile, grayscale),
                        jpegQuality = CompressionProfiles.effectiveStage2JpegQuality(profile, grayscale),
                        grayscale = grayscale,
                        onProgress = onProgress,
                    )
                }
                block(encoder)
            }
        }

    private suspend fun optimizeResources(
        document: PDDocument,
        resources: PDResources,
        profile: Stage1Profile,
        grayscale: Boolean,
        visitedResources: MutableSet<COSDictionary>,
        optimizedImages: IdentityHashMap<COSStream, PDImageXObject?>,
    ) {
        if (!visitedResources.add(resources.cosObject)) {
            return
        }

        val names = resources.xObjectNames?.toList().orEmpty()
        for (name in names) {
            currentCoroutineContext().ensureActive()
            val xObject = runCatching { resources.getXObject(name) }.getOrNull() ?: continue

            when (xObject) {
                is PDImageXObject -> {
                    val stream = xObject.cosObject
                    if (optimizedImages.containsKey(stream)) {
                        optimizedImages[stream]?.let { cached ->
                            resources.put(name, cached)
                        }
                        continue
                    }

                    val replacement = tryReencodeImageXObject(
                        document = document,
                        imageXObject = xObject,
                        profile = profile,
                        grayscale = grayscale,
                    )
                    optimizedImages[stream] = replacement
                    if (replacement != null) {
                        resources.put(name, replacement)
                    }
                }

                is PDFormXObject -> {
                    xObject.resources?.let { nested ->
                        optimizeResources(
                            document = document,
                            resources = nested,
                            profile = profile,
                            grayscale = grayscale,
                            visitedResources = visitedResources,
                            optimizedImages = optimizedImages,
                        )
                    }
                }
            }
        }
    }

    private suspend fun tryReencodeImageXObject(
        document: PDDocument,
        imageXObject: PDImageXObject,
        profile: Stage1Profile,
        grayscale: Boolean,
    ): PDImageXObject? {
        if (imageXObject.isStencil) {
            return null
        }

        val originalStreamBytes = imageXObject.cosObject.length
        if (CompressionProfiles.shouldSkipStage1ImageReencode(originalStreamBytes, grayscale)) {
            return null
        }

        var currentBitmap: Bitmap? = null
        return try {
            currentCoroutineContext().ensureActive()
            val decodedBitmap = imageXObject.image ?: return null
            currentBitmap = decodedBitmap

            val srcWidth = decodedBitmap.width
            val srcHeight = decodedBitmap.height
            if (srcWidth <= 0 || srcHeight <= 0) {
                return null
            }

            val effectiveMaxLongEdgePx = CompressionProfiles.effectiveStage1MaxLongEdgePx(profile, grayscale)
            val targetDimensions = CompressionProfiles.computeStage1TargetDimensions(
                width = srcWidth,
                height = srcHeight,
                maxLongEdgePx = effectiveMaxLongEdgePx,
            )
            val dstWidth = targetDimensions.first
            val dstHeight = targetDimensions.second
            val targetQuality = CompressionProfiles.effectiveStage1JpegQuality(profile, grayscale)
            val needsDownscale = dstWidth < srcWidth || dstHeight < srcHeight

            if (needsDownscale) {
                val steps = CompressionProfiles.computeProgressiveScaleSteps(
                    srcWidth = srcWidth,
                    srcHeight = srcHeight,
                    dstWidth = dstWidth,
                    dstHeight = dstHeight,
                )
                for ((stepIndex, step) in steps.withIndex()) {
                    currentCoroutineContext().ensureActive()
                    val previousBitmap = currentBitmap ?: return null
                    val nextBitmap = Bitmap.createBitmap(
                        step.first,
                        step.second,
                        Bitmap.Config.ARGB_8888,
                    )
                    try {
                        drawBitmapOnWhiteBackground(
                            source = previousBitmap,
                            destination = nextBitmap,
                            applyGrayscale = grayscale && stepIndex == steps.lastIndex,
                        )
                    } catch (t: Throwable) {
                        nextBitmap.recycle()
                        throw t
                    }
                    previousBitmap.recycle()
                    currentBitmap = nextBitmap
                }
            } else if (decodedBitmap.hasAlpha() || grayscale) {
                currentCoroutineContext().ensureActive()
                val compositedBitmap = Bitmap.createBitmap(
                    dstWidth,
                    dstHeight,
                    Bitmap.Config.ARGB_8888,
                )
                try {
                    drawBitmapOnWhiteBackground(
                        source = decodedBitmap,
                        destination = compositedBitmap,
                        applyGrayscale = grayscale,
                    )
                } catch (t: Throwable) {
                    compositedBitmap.recycle()
                    throw t
                }
                decodedBitmap.recycle()
                currentBitmap = compositedBitmap
            }

            currentCoroutineContext().ensureActive()
            val finalBitmap = currentBitmap
            val jpegBytes = ByteArrayOutputStream().use { baos ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, targetQuality, baos)
                baos.toByteArray()
            }
            finalBitmap.recycle()
            currentBitmap = null

            if (!CompressionProfiles.shouldReplaceEmbeddedImageStream(originalStreamBytes, jpegBytes.size)) {
                return null
            }

            JPEGFactory.createFromByteArray(document, jpegBytes)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Skip exotic or unsupported embedded image streams without failing the whole document.
            null
        } finally {
            currentBitmap?.takeIf { !it.isRecycled }?.recycle()
        }
    }

    private fun drawBitmapOnWhiteBackground(
        source: Bitmap,
        destination: Bitmap,
        applyGrayscale: Boolean,
    ) {
        val canvas = Canvas(destination)
        // Flatten transparency onto white before JPEG compression so transparent logos do not turn black.
        canvas.drawColor(Color.WHITE)
        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG,
        )
        if (applyGrayscale) {
            paint.colorFilter = createGrayscaleColorFilter()
        }
        val destRect = Rect(0, 0, destination.width, destination.height)
        canvas.drawBitmap(source, null, destRect, paint)
    }

    private suspend fun encodeStage2Trial(
        renderer: PdfRenderer,
        outputFile: File,
        dpi: Int,
        jpegQuality: Int,
        grayscale: Boolean,
        onProgress: (CompressionProgress) -> Unit,
    ) {
        val totalPages = renderer.pageCount
        PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { outDoc ->
            for (pageIndex in 0 until totalPages) {
                currentCoroutineContext().ensureActive()
                renderer.openPage(pageIndex).use { pdfPage ->
                    val pageWidthPt = pdfPage.width.toFloat().coerceAtLeast(1f)
                    val pageHeightPt = pdfPage.height.toFloat().coerceAtLeast(1f)
                    val jpegBytes = renderPageToJpegBytes(
                        pdfPage = pdfPage,
                        pageWidthPt = pageWidthPt,
                        pageHeightPt = pageHeightPt,
                        dpi = dpi,
                        jpegQuality = jpegQuality,
                        grayscale = grayscale,
                    )

                    val page = PDPage(PDRectangle(pageWidthPt, pageHeightPt))
                    outDoc.addPage(page)
                    val pdImage = JPEGFactory.createFromByteArray(outDoc, jpegBytes)
                    PDPageContentStream(outDoc, page).use { contentStream ->
                        contentStream.drawImage(pdImage, 0f, 0f, pageWidthPt, pageHeightPt)
                    }
                }

                onProgress(
                    CompressionProgress(
                        stage = CompressionStage.STAGE_2_RASTER_FALLBACK,
                        completedUnits = pageIndex + 1,
                        totalUnits = totalPages,
                    )
                )
            }

            currentCoroutineContext().ensureActive()
            outDoc.save(outputFile)
        }
    }

    private fun renderPageToJpegBytes(
        pdfPage: PdfRenderer.Page,
        pageWidthPt: Float,
        pageHeightPt: Float,
        dpi: Int,
        jpegQuality: Int,
        grayscale: Boolean,
    ): ByteArray {
        val scale = dpi / POINTS_PER_INCH
        val rawWidth = (pageWidthPt * scale).roundToInt().coerceAtLeast(1)
        val rawHeight = (pageHeightPt * scale).roundToInt().coerceAtLeast(1)
        val maxDim = maxOf(rawWidth, rawHeight)
        val clampFactor = if (maxDim > MAX_RASTER_DIMENSION_PX) {
            MAX_RASTER_DIMENSION_PX.toFloat() / maxDim.toFloat()
        } else {
            1f
        }
        val bitmapWidth = (rawWidth * clampFactor).roundToInt().coerceAtLeast(1)
        val bitmapHeight = (rawHeight * clampFactor).roundToInt().coerceAtLeast(1)

        var renderBitmap: Bitmap? = null
        var grayscaleBitmap: Bitmap? = null
        return try {
            renderBitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
            renderBitmap.eraseColor(Color.WHITE)
            pdfPage.render(
                renderBitmap,
                null,
                null,
                PdfRenderer.Page.RENDER_MODE_FOR_PRINT,
            )

            val bitmapToEncode = if (grayscale) {
                Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888).also { gray ->
                    grayscaleBitmap = gray
                    val canvas = Canvas(gray)
                    val paint = Paint().apply {
                        colorFilter = createGrayscaleColorFilter()
                    }
                    canvas.drawBitmap(renderBitmap, 0f, 0f, paint)
                }
            } else {
                renderBitmap
            }

            ByteArrayOutputStream().use { baos ->
                bitmapToEncode.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
                baos.toByteArray()
            }
        } finally {
            grayscaleBitmap?.recycle()
            renderBitmap?.recycle()
        }
    }

    private fun createGrayscaleColorFilter(): ColorMatrixColorFilter =
        ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })

    private companion object {
        private const val POINTS_PER_INCH = 72f
        private const val MAX_RASTER_DIMENSION_PX = 2480
    }
}
