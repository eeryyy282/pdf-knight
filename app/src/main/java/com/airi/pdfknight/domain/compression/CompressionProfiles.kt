package com.airi.pdfknight.domain.compression

import kotlin.math.roundToInt

/**
 * Pixel dimensions computed for an embedded image candidate.
 */
data class ImageDimensions(
    val width: Int,
    val height: Int,
)

/**
 * Candidate configuration for Stage 1 embedded-image optimization while preserving text.
 */
data class Stage1Profile(
    val imageScale: Float,
    val jpegQuality: Int,
)

/**
 * Candidate configuration for Stage 2 page rasterization fallback.
 */
data class Stage2Profile(
    val dpi: Int,
    val jpegQuality: Int,
)

/**
 * Ordered compression candidate ladders and readability floors from highest visual fidelity
 * down to the minimum legible document threshold.
 */
object CompressionProfiles {
    const val MIN_STAGE1_COLOR_JPEG_QUALITY: Int = 50
    const val MIN_STAGE1_GRAYSCALE_JPEG_QUALITY: Int = 48
    const val MIN_STAGE1_IMAGE_LONG_EDGE_PX: Int = 1240

    const val MIN_STAGE2_COLOR_DPI: Int = 105
    const val MIN_STAGE2_GRAYSCALE_DPI: Int = 96
    const val MIN_STAGE2_COLOR_JPEG_QUALITY: Int = 50
    const val MIN_STAGE2_GRAYSCALE_JPEG_QUALITY: Int = 48

    private val stage1ColorProfiles: List<Stage1Profile> = listOf(
        Stage1Profile(imageScale = 1.00f, jpegQuality = 88),
        Stage1Profile(imageScale = 0.90f, jpegQuality = 82),
        Stage1Profile(imageScale = 0.80f, jpegQuality = 76),
        Stage1Profile(imageScale = 0.72f, jpegQuality = 70),
        Stage1Profile(imageScale = 0.64f, jpegQuality = 65),
        Stage1Profile(imageScale = 0.56f, jpegQuality = 60),
        Stage1Profile(imageScale = 0.50f, jpegQuality = 56),
        Stage1Profile(imageScale = 0.44f, jpegQuality = 53),
        Stage1Profile(imageScale = 0.38f, jpegQuality = 51),
        Stage1Profile(imageScale = 0.35f, jpegQuality = MIN_STAGE1_COLOR_JPEG_QUALITY),
    )

    private val stage1GrayscaleProfiles: List<Stage1Profile> = listOf(
        Stage1Profile(imageScale = 1.00f, jpegQuality = 88),
        Stage1Profile(imageScale = 0.90f, jpegQuality = 82),
        Stage1Profile(imageScale = 0.80f, jpegQuality = 76),
        Stage1Profile(imageScale = 0.72f, jpegQuality = 70),
        Stage1Profile(imageScale = 0.64f, jpegQuality = 65),
        Stage1Profile(imageScale = 0.56f, jpegQuality = 60),
        Stage1Profile(imageScale = 0.50f, jpegQuality = 55),
        Stage1Profile(imageScale = 0.44f, jpegQuality = 52),
        Stage1Profile(imageScale = 0.38f, jpegQuality = 50),
        Stage1Profile(imageScale = 0.35f, jpegQuality = MIN_STAGE1_GRAYSCALE_JPEG_QUALITY),
    )

    private val stage2ColorProfiles: List<Stage2Profile> = listOf(
        Stage2Profile(dpi = 150, jpegQuality = 80),
        Stage2Profile(dpi = 140, jpegQuality = 75),
        Stage2Profile(dpi = 130, jpegQuality = 70),
        Stage2Profile(dpi = 122, jpegQuality = 65),
        Stage2Profile(dpi = 116, jpegQuality = 60),
        Stage2Profile(dpi = 110, jpegQuality = 56),
        Stage2Profile(dpi = 108, jpegQuality = 53),
        Stage2Profile(dpi = MIN_STAGE2_COLOR_DPI, jpegQuality = MIN_STAGE2_COLOR_JPEG_QUALITY),
    )

    private val stage2GrayscaleProfiles: List<Stage2Profile> = listOf(
        Stage2Profile(dpi = 150, jpegQuality = 80),
        Stage2Profile(dpi = 140, jpegQuality = 74),
        Stage2Profile(dpi = 130, jpegQuality = 68),
        Stage2Profile(dpi = 120, jpegQuality = 62),
        Stage2Profile(dpi = 112, jpegQuality = 57),
        Stage2Profile(dpi = 105, jpegQuality = 53),
        Stage2Profile(dpi = 100, jpegQuality = 50),
        Stage2Profile(dpi = MIN_STAGE2_GRAYSCALE_DPI, jpegQuality = MIN_STAGE2_GRAYSCALE_JPEG_QUALITY),
    )

    fun stage1Profiles(grayscale: Boolean = false): List<Stage1Profile> =
        if (grayscale) stage1GrayscaleProfiles else stage1ColorProfiles

    fun stage2Profiles(grayscale: Boolean = false): List<Stage2Profile> =
        if (grayscale) stage2GrayscaleProfiles else stage2ColorProfiles

    fun effectiveStage1JpegQuality(profile: Stage1Profile, grayscale: Boolean): Int {
        val floor = if (grayscale) MIN_STAGE1_GRAYSCALE_JPEG_QUALITY else MIN_STAGE1_COLOR_JPEG_QUALITY
        return profile.jpegQuality.coerceIn(floor, 100)
    }

    fun effectiveStage2Dpi(profile: Stage2Profile, grayscale: Boolean): Int {
        val floor = if (grayscale) MIN_STAGE2_GRAYSCALE_DPI else MIN_STAGE2_COLOR_DPI
        return profile.dpi.coerceAtLeast(floor)
    }

    fun effectiveStage2JpegQuality(profile: Stage2Profile, grayscale: Boolean): Int {
        val floor = if (grayscale) MIN_STAGE2_GRAYSCALE_JPEG_QUALITY else MIN_STAGE2_COLOR_JPEG_QUALITY
        return profile.jpegQuality.coerceIn(floor, 100)
    }

    /**
     * Computes Stage 1 target dimensions while enforcing the long-edge readability floor
     * ([minLongEdgePx]) and never upscaling images that are already smaller than the target.
     */
    fun computeStage1TargetDimensions(
        sourceWidth: Int,
        sourceHeight: Int,
        imageScale: Float,
        minLongEdgePx: Int = MIN_STAGE1_IMAGE_LONG_EDGE_PX,
    ): ImageDimensions {
        require(sourceWidth > 0 && sourceHeight > 0) {
            "Image dimensions must be positive ($sourceWidth x $sourceHeight)"
        }
        require(minLongEdgePx > 0) { "minLongEdgePx must be positive" }

        val clampedScale = imageScale.coerceIn(0f, 1f)
        val sourceLongEdge = maxOf(sourceWidth, sourceHeight)
        val floorLongEdge = minOf(sourceLongEdge, minLongEdgePx)
        val desiredLongEdge = (sourceLongEdge * clampedScale).roundToInt()
        val targetLongEdge = desiredLongEdge.coerceIn(floorLongEdge, sourceLongEdge)

        if (targetLongEdge == sourceLongEdge) {
            return ImageDimensions(width = sourceWidth, height = sourceHeight)
        }

        val effectiveScale = targetLongEdge.toFloat() / sourceLongEdge.toFloat()
        val targetWidth = (sourceWidth * effectiveScale).roundToInt().coerceIn(1, sourceWidth)
        val targetHeight = (sourceHeight * effectiveScale).roundToInt().coerceIn(1, sourceHeight)
        return ImageDimensions(width = targetWidth, height = targetHeight)
    }

    /**
     * Guards against inflating embedded image streams when recompression produces equal or
     * larger output than the original PDF stream.
     */
    fun shouldReplaceEmbeddedImageStream(
        originalStreamBytes: Long,
        recompressedBytes: Int,
    ): Boolean = originalStreamBytes > 0L && recompressedBytes > 0 && recompressedBytes.toLong() < originalStreamBytes
}
