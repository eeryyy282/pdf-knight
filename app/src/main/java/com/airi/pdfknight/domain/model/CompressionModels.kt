package com.airi.pdfknight.domain.model

import java.io.File

/**
 * Units supported for specifying a target compressed file size.
 */
enum class TargetSizeUnit {
    KB,
    MB,
}

/**
 * Basic structural metadata extracted from a validated PDF document.
 */
data class PdfDocumentInfo(
    val displayName: String,
    val sizeBytes: Long,
    val pageCount: Int,
)

/**
 * Input parameters for compressing a PDF file toward a conservative byte limit.
 */
data class CompressionRequest(
    val sourceFile: File,
    val targetBytes: Long,
    val grayscale: Boolean = false,
)

/**
 * Execution phases reported during a compression run.
 */
enum class CompressionStage {
    VALIDATING,
    STAGE_1_SMART_OPTIMIZATION,
    STAGE_2_RASTER_FALLBACK,
}

/**
 * Progress snapshot emitted by the compression engine.
 */
data class CompressionProgress(
    val stage: CompressionStage,
    val completedUnits: Int,
    val totalUnits: Int,
)

/**
 * Outcome classification describing how the engine satisfied (or approximated) the target size.
 */
enum class CompressionStatus {
    ALREADY_WITHIN_TARGET,
    TEXT_PRESERVED,
    RASTERIZED_EXACT,
    BEST_EFFORT_OVER_TARGET,
}

/**
 * Final result of a completed PDF compression job.
 */
data class CompressionResult(
    val outputFile: File,
    val originalBytes: Long,
    val compressedBytes: Long,
    val pageCount: Int,
    val status: CompressionStatus,
)
