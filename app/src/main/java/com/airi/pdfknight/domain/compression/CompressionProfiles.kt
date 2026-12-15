package com.airi.pdfknight.domain.compression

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
 * Ordered compression candidate ladders from highest visual fidelity to minimum readability floor.
 */
object CompressionProfiles {
    const val MIN_STAGE2_DPI: Int = 72
    const val MIN_STAGE2_JPEG_QUALITY: Int = 25

    val stage1Profiles: List<Stage1Profile> = listOf(
        Stage1Profile(imageScale = 1.00f, jpegQuality = 88),
        Stage1Profile(imageScale = 0.92f, jpegQuality = 82),
        Stage1Profile(imageScale = 0.85f, jpegQuality = 76),
        Stage1Profile(imageScale = 0.78f, jpegQuality = 70),
        Stage1Profile(imageScale = 0.70f, jpegQuality = 64),
        Stage1Profile(imageScale = 0.62f, jpegQuality = 58),
        Stage1Profile(imageScale = 0.55f, jpegQuality = 52),
        Stage1Profile(imageScale = 0.48f, jpegQuality = 46),
        Stage1Profile(imageScale = 0.42f, jpegQuality = 40),
        Stage1Profile(imageScale = 0.38f, jpegQuality = 35),
        Stage1Profile(imageScale = 0.35f, jpegQuality = 30),
    )

    val stage2Profiles: List<Stage2Profile> = listOf(
        Stage2Profile(dpi = 150, jpegQuality = 80),
        Stage2Profile(dpi = 120, jpegQuality = 75),
        Stage2Profile(dpi = 100, jpegQuality = 70),
        Stage2Profile(dpi = 85, jpegQuality = 65),
        Stage2Profile(dpi = 72, jpegQuality = 60),
        Stage2Profile(dpi = 72, jpegQuality = 50),
        Stage2Profile(dpi = 72, jpegQuality = 42),
        Stage2Profile(dpi = 72, jpegQuality = 35),
        Stage2Profile(dpi = 72, jpegQuality = 30),
        Stage2Profile(dpi = 72, jpegQuality = 25),
    )
}
