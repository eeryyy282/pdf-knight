package com.airi.pdfknight.domain.compression

import kotlin.math.roundToInt

/**
 * Candidate configuration for Stage 1 embedded-image optimization while preserving text.
 */
data class Stage1Profile(
    val maxLongEdgePx: Int,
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
    const val MIN_STAGE1_COLOR_JPEG_QUALITY: Int = 58
    const val MIN_STAGE1_GRAYSCALE_JPEG_QUALITY: Int = 54
    const val MIN_STAGE1_COLOR_LONG_EDGE_PX: Int = 1200
    const val MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX: Int = 1100
    const val MIN_RECOMPRESS_STREAM_BYTES: Long = 15_000L

    const val MIN_STAGE2_COLOR_DPI: Int = 105
    const val MIN_STAGE2_GRAYSCALE_DPI: Int = 96
    const val MIN_STAGE2_COLOR_JPEG_QUALITY: Int = 50
    const val MIN_STAGE2_GRAYSCALE_JPEG_QUALITY: Int = 48

    private val stage1ColorProfiles: List<Stage1Profile> = listOf(
        Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 85),
        Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 78),
        Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 72),
        Stage1Profile(maxLongEdgePx = 2200, jpegQuality = 74),
        Stage1Profile(maxLongEdgePx = 1950, jpegQuality = 72),
        Stage1Profile(maxLongEdgePx = 1750, jpegQuality = 70),
        Stage1Profile(maxLongEdgePx = 1600, jpegQuality = 68),
        Stage1Profile(maxLongEdgePx = 1450, jpegQuality = 65),
        Stage1Profile(maxLongEdgePx = 1320, jpegQuality = 62),
        Stage1Profile(maxLongEdgePx = 1200, jpegQuality = 60),
        Stage1Profile(
            maxLongEdgePx = MIN_STAGE1_COLOR_LONG_EDGE_PX,
            jpegQuality = MIN_STAGE1_COLOR_JPEG_QUALITY,
        ),
    )

    private val stage1GrayscaleProfiles: List<Stage1Profile> = listOf(
        Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 82),
        Stage1Profile(maxLongEdgePx = 2480, jpegQuality = 75),
        Stage1Profile(maxLongEdgePx = 2200, jpegQuality = 72),
        Stage1Profile(maxLongEdgePx = 1950, jpegQuality = 70),
        Stage1Profile(maxLongEdgePx = 1750, jpegQuality = 68),
        Stage1Profile(maxLongEdgePx = 1600, jpegQuality = 65),
        Stage1Profile(maxLongEdgePx = 1450, jpegQuality = 62),
        Stage1Profile(maxLongEdgePx = 1320, jpegQuality = 60),
        Stage1Profile(maxLongEdgePx = 1200, jpegQuality = 58),
        Stage1Profile(maxLongEdgePx = 1100, jpegQuality = 56),
        Stage1Profile(
            maxLongEdgePx = MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX,
            jpegQuality = MIN_STAGE1_GRAYSCALE_JPEG_QUALITY,
        ),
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

    fun effectiveStage1MaxLongEdgePx(profile: Stage1Profile, grayscale: Boolean): Int {
        val floor = if (grayscale) MIN_STAGE1_GRAYSCALE_LONG_EDGE_PX else MIN_STAGE1_COLOR_LONG_EDGE_PX
        return profile.maxLongEdgePx.coerceAtLeast(floor)
    }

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
     * Skips Stage 1 re-encoding for small color images (logos, stamps, ID thumbnails) to avoid
     * JPEG generation loss. Grayscale conversion still re-encodes so output becomes monochrome.
     */
    fun shouldSkipStage1ImageReencode(
        originalStreamBytes: Long,
        grayscale: Boolean,
    ): Boolean = !grayscale && (originalStreamBytes in 1L until MIN_RECOMPRESS_STREAM_BYTES)

    /**
     * Computes Stage 1 target dimensions capped by [maxLongEdgePx] while preserving aspect ratio
     * and never upscaling or shrinking images already within the ceiling.
     */
    fun computeStage1TargetDimensions(
        width: Int,
        height: Int,
        maxLongEdgePx: Int,
    ): Pair<Int, Int> {
        require(width > 0 && height > 0) {
            "Image dimensions must be positive ($width x $height)"
        }
        require(maxLongEdgePx > 0) {
            "maxLongEdgePx must be positive ($maxLongEdgePx)"
        }
        val longEdge = maxOf(width, height)
        if (longEdge <= maxLongEdgePx) {
            return width to height
        }
        val scale = maxLongEdgePx.toFloat() / longEdge.toFloat()
        val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
        val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
        return targetWidth to targetHeight
    }

    /**
     * Returns progressive halving dimensions ending with [dstWidth] x [dstHeight] when reducing
     * beyond 2x on either axis, or a single final step when reduction is at most 2x.
     */
    fun computeProgressiveScaleSteps(
        srcWidth: Int,
        srcHeight: Int,
        dstWidth: Int,
        dstHeight: Int,
    ): List<Pair<Int, Int>> {
        require(srcWidth > 0 && srcHeight > 0) {
            "Source dimensions must be positive ($srcWidth x $srcHeight)"
        }
        require(dstWidth > 0 && dstHeight > 0) {
            "Target dimensions must be positive ($dstWidth x $dstHeight)"
        }
        val steps = mutableListOf<Pair<Int, Int>>()
        var currentWidth = srcWidth
        var currentHeight = srcHeight
        while (currentWidth.toLong() > dstWidth.toLong() * 2L ||
            currentHeight.toLong() > dstHeight.toLong() * 2L
        ) {
            val nextWidth = (currentWidth / 2).coerceAtLeast(dstWidth)
            val nextHeight = (currentHeight / 2).coerceAtLeast(dstHeight)
            if (nextWidth == dstWidth && nextHeight == dstHeight) {
                break
            }
            if (nextWidth == currentWidth && nextHeight == currentHeight) {
                break
            }
            steps.add(nextWidth to nextHeight)
            currentWidth = nextWidth
            currentHeight = nextHeight
        }
        steps.add(dstWidth to dstHeight)
        return steps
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
