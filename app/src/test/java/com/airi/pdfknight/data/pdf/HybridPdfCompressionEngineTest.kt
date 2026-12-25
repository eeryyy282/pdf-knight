package com.airi.pdfknight.data.pdf

import com.airi.pdfknight.domain.compression.CompressionProfiles
import com.airi.pdfknight.domain.compression.Stage1Profile
import com.airi.pdfknight.domain.compression.Stage2Profile
import com.airi.pdfknight.domain.model.CompressionProgress
import com.airi.pdfknight.domain.model.CompressionRequest
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.domain.model.CompressionStatus
import com.airi.pdfknight.domain.model.PdfDocumentInfo
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HybridPdfCompressionEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun mixedPdfStage1ExceedsTargetAtReadabilityFloor_failsOverToStage2AndReturnsRasterizedExact() =
        runTest {
            val workDir = File(tempFolder.root, "work")
            val cacheManager = PdfCacheManager(workDir)
            val sourceFile = createSizedFile("mixed.pdf", 2_000_000)
            val targetBytes = 500_000L

            val runner = RecordingTrialRunner(
                stage1Sizer = { profile ->
                    // Even at Stage 1's readability floor (q=58), scanned pages keep Stage 1 above 500 KB.
                    600_000 + (profile.jpegQuality * 2_000)
                },
                stage2Sizer = { profile ->
                    // Stage 2 distributes budget evenly across pages and meets 500 KB at 122 DPI / q=65.
                    when {
                        profile.dpi >= 140 -> 640_000
                        profile.dpi >= 130 -> 540_000
                        profile.dpi >= 122 -> 472_000 // Within 90%-96% acceptance window (450k..480k)
                        else -> 380_000
                    }
                },
            )
            val engine = HybridPdfCompressionEngine(
                cacheManager = cacheManager,
                inspector = StubPdfInspector(
                    PdfDocumentInfo(displayName = "mixed.pdf", sizeBytes = 2_000_000L, pageCount = 3),
                ),
                trialRunner = runner,
            )

            val stagesSeen = mutableListOf<CompressionStage>()
            val result = engine.compress(
                request = CompressionRequest(
                    sourceFile = sourceFile,
                    targetBytes = targetBytes,
                    grayscale = false,
                ),
                onProgress = { progress -> stagesSeen.add(progress.stage) },
            )

            assertEquals(CompressionStatus.RASTERIZED_EXACT, result.status)
            assertTrue(result.compressedBytes <= targetBytes)
            assertEquals(472_000L, result.compressedBytes)
            assertTrue(stagesSeen.contains(CompressionStage.STAGE_1_SMART_OPTIMIZATION))
            assertTrue(stagesSeen.contains(CompressionStage.STAGE_2_RASTER_FALLBACK))

            // Verify neither Stage 1 nor Stage 2 ever evaluated profiles below readability floors.
            assertTrue(runner.stage1ProfilesSeen.isNotEmpty())
            assertTrue(
                runner.stage1ProfilesSeen.all {
                    it.maxLongEdgePx >= CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX &&
                        it.jpegQuality >= CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY
                },
            )
            assertTrue(runner.stage2ProfilesSeen.isNotEmpty())
            assertTrue(
                runner.stage2ProfilesSeen.all {
                    it.dpi >= CompressionProfiles.MIN_STAGE2_COLOR_DPI &&
                        it.jpegQuality >= CompressionProfiles.MIN_STAGE2_COLOR_JPEG_QUALITY
                },
            )

            // Verify all temporary job directories and losing candidates were cleaned up.
            val remaining = workDir.listFiles().orEmpty().toList()
            assertEquals(listOf(result.outputFile), remaining)
        }

    @Test
    fun grayscaleCompression_enforcesGrayscaleReadabilityFloorsInBothStages() = runTest {
        val workDir = File(tempFolder.root, "work_gray")
        val cacheManager = PdfCacheManager(workDir)
        val sourceFile = createSizedFile("gray.pdf", 1_500_000)

        val runner = RecordingTrialRunner(
            stage1Sizer = { 700_000 },
            stage2Sizer = { 650_000 },
        )
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = StubPdfInspector(
                PdfDocumentInfo(displayName = "gray.pdf", sizeBytes = 1_500_000L, pageCount = 2),
            ),
            trialRunner = runner,
        )

        val result = engine.compress(
            CompressionRequest(
                sourceFile = sourceFile,
                targetBytes = 200_000L,
                grayscale = true,
            ),
        )

        assertEquals(CompressionStatus.BEST_EFFORT_OVER_TARGET, result.status)
        assertTrue(
            runner.stage1ProfilesSeen.all {
                it.maxLongEdgePx >= CompressionProfiles.MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX &&
                    it.jpegQuality >= CompressionProfiles.MIN_STAGE1_GRAYSCALE_JPEG_QUALITY
            },
        )
        assertTrue(
            runner.stage2ProfilesSeen.all {
                it.dpi >= CompressionProfiles.MIN_STAGE2_GRAYSCALE_DPI &&
                    it.jpegQuality >= CompressionProfiles.MIN_STAGE2_GRAYSCALE_JPEG_QUALITY
            },
        )
    }

    @Test
    fun unreachableTightTarget_prefersStage1WhenWithinThreePercentOfStage2() = runTest {
        val workDir = File(tempFolder.root, "work_prefer_stage1")
        val cacheManager = PdfCacheManager(workDir)
        val sourceFile = createSizedFile("text_heavy.pdf", 1_200_000)

        val runner = RecordingTrialRunner(
            // Smallest Stage 1 is 408 KB, smallest Stage 2 is 400 KB (+2.0% <= 3% margin).
            stage1Sizer = { profile ->
                408_000 + (profile.jpegQuality - CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY) * 1_000
            },
            stage2Sizer = { profile -> 400_000 + (profile.dpi - 105) * 1_000 },
        )
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = StubPdfInspector(
                PdfDocumentInfo(displayName = "text_heavy.pdf", sizeBytes = 1_200_000L, pageCount = 4),
            ),
            trialRunner = runner,
        )

        val result = engine.compress(
            CompressionRequest(
                sourceFile = sourceFile,
                targetBytes = 200_000L,
                grayscale = false,
            ),
        )

        assertEquals(CompressionStatus.BEST_EFFORT_OVER_TARGET, result.status)
        assertEquals(408_000L, result.compressedBytes)
        assertEquals("stage1", result.outputFile.readText().substringBefore(':'))
        assertEquals(listOf(result.outputFile), workDir.listFiles().orEmpty().toList())
    }

    @Test
    fun unreachableTightTarget_prefersStage2WhenMeaningfullySmallerThanStage1() = runTest {
        val workDir = File(tempFolder.root, "work_prefer_stage2")
        val cacheManager = PdfCacheManager(workDir)
        val sourceFile = createSizedFile("mixed_heavy.pdf", 1_500_000)

        val runner = RecordingTrialRunner(
            // Smallest Stage 1 is 520 KB, smallest Stage 2 is 340 KB (-34.6%, >3% savings).
            stage1Sizer = { profile ->
                520_000 + (profile.jpegQuality - CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY) * 1_000
            },
            stage2Sizer = { profile -> 340_000 + (profile.dpi - 105) * 1_000 },
        )
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = StubPdfInspector(
                PdfDocumentInfo(displayName = "mixed_heavy.pdf", sizeBytes = 1_500_000L, pageCount = 3),
            ),
            trialRunner = runner,
        )

        val result = engine.compress(
            CompressionRequest(
                sourceFile = sourceFile,
                targetBytes = 200_000L,
                grayscale = false,
            ),
        )

        assertEquals(CompressionStatus.BEST_EFFORT_OVER_TARGET, result.status)
        assertEquals(340_000L, result.compressedBytes)
        assertEquals("stage2", result.outputFile.readText().substringBefore(':'))
        assertEquals(listOf(result.outputFile), workDir.listFiles().orEmpty().toList())
    }

    @Test
    fun unreachableTightTarget_neverReturnsLargerThanOriginalAndCleansCache() = runTest {
        val workDir = File(tempFolder.root, "work_never_larger")
        val cacheManager = PdfCacheManager(workDir)
        val sourceFile = createSizedFile("already_dense.pdf", 350_000)

        val runner = RecordingTrialRunner(
            // Both readable outputs end up larger than the 350 KB original.
            stage1Sizer = { 370_000 },
            stage2Sizer = { 390_000 },
        )
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = StubPdfInspector(
                PdfDocumentInfo(displayName = "already_dense.pdf", sizeBytes = 350_000L, pageCount = 2),
            ),
            trialRunner = runner,
        )

        val result = engine.compress(
            CompressionRequest(
                sourceFile = sourceFile,
                targetBytes = 200_000L,
                grayscale = false,
            ),
        )

        assertEquals(CompressionStatus.BEST_EFFORT_OVER_TARGET, result.status)
        assertEquals(350_000L, result.compressedBytes)
        assertEquals(listOf(result.outputFile), workDir.listFiles().orEmpty().toList())
    }

    @Test
    fun mixedPdfStage1FitsAtResolutionCap_returnsTextPreservedWithoutRunningStage2() = runTest {
        val workDir = File(tempFolder.root, "work_stage1_cap")
        val cacheManager = PdfCacheManager(workDir)
        val sourceFile = createSizedFile("mixed_10mb.pdf", 10_000_000)
        val targetBytes = 2_000_000L

        val runner = RecordingTrialRunner(
            stage1Sizer = { profile ->
                when {
                    profile.maxLongEdgePx >= 1950 -> 2_400_000
                    profile.maxLongEdgePx == 1750 -> 1_880_000 // Inside 90%..96% acceptance window (1.8M..1.92M)
                    else -> 1_500_000
                }
            },
            stage2Sizer = { error("Stage 2 should not run when Stage 1 fits") },
        )
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = StubPdfInspector(
                PdfDocumentInfo(displayName = "mixed_10mb.pdf", sizeBytes = 10_000_000L, pageCount = 8),
            ),
            trialRunner = runner,
        )

        val result = engine.compress(
            CompressionRequest(
                sourceFile = sourceFile,
                targetBytes = targetBytes,
                grayscale = false,
            ),
        )

        assertEquals(CompressionStatus.TEXT_PRESERVED, result.status)
        assertEquals(1_880_000L, result.compressedBytes)
        assertTrue(runner.stage1ProfilesSeen.isNotEmpty())
        assertTrue(
            runner.stage1ProfilesSeen.all {
                it.maxLongEdgePx >= CompressionProfiles.MIN_STAGE1_COLOR_LONG_EDGE_PX &&
                    it.jpegQuality >= CompressionProfiles.MIN_STAGE1_COLOR_JPEG_QUALITY
            },
        )
        assertTrue(runner.stage2ProfilesSeen.isEmpty())
        assertEquals(listOf(result.outputFile), workDir.listFiles().orEmpty().toList())
    }

    private fun createSizedFile(name: String, sizeBytes: Int): File {
        val file = tempFolder.newFile(name)
        file.writeBytes(ByteArray(sizeBytes) { 'P'.code.toByte() })
        return file
    }

    private class StubPdfInspector(
        private val info: PdfDocumentInfo,
    ) : PdfInspector {
        override suspend fun inspect(file: File, displayName: String): PdfDocumentInfo = info
    }

    private class RecordingTrialRunner(
        private val stage1Sizer: (Stage1Profile) -> Int,
        private val stage2Sizer: (Stage2Profile) -> Int,
    ) : CompressionTrialRunner {
        val stage1ProfilesSeen = mutableListOf<Stage1Profile>()
        val stage2ProfilesSeen = mutableListOf<Stage2Profile>()

        override suspend fun encodeStage1Trial(
            sourceFile: File,
            outputFile: File,
            profile: Stage1Profile,
            grayscale: Boolean,
            pageCount: Int,
            onProgress: (CompressionProgress) -> Unit,
        ) {
            stage1ProfilesSeen.add(profile)
            val targetSize = stage1Sizer(profile)
            writeTaggedBytes(outputFile, "stage1:${profile.jpegQuality}:", targetSize)
            onProgress(
                CompressionProgress(
                    stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
                    completedUnits = pageCount,
                    totalUnits = pageCount,
                ),
            )
        }

        override suspend fun <T> withStage2Context(
            sourceFile: File,
            block: suspend (Stage2TrialEncoder) -> T,
        ): T {
            val encoder = Stage2TrialEncoder { outputFile, profile, _, onProgress ->
                stage2ProfilesSeen.add(profile)
                val targetSize = stage2Sizer(profile)
                writeTaggedBytes(outputFile, "stage2:${profile.dpi}:", targetSize)
                onProgress(
                    CompressionProgress(
                        stage = CompressionStage.STAGE_2_RASTER_FALLBACK,
                        completedUnits = 1,
                        totalUnits = 1,
                    ),
                )
            }
            return block(encoder)
        }

        private fun writeTaggedBytes(file: File, prefix: String, totalBytes: Int) {
            val header = prefix.toByteArray()
            val bytes = ByteArray(totalBytes.coerceAtLeast(header.size)) { '0'.code.toByte() }
            header.copyInto(bytes)
            file.writeBytes(bytes)
        }
    }
}
