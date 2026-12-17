package com.airi.pdfknight.domain.compression

/**
 * Candidate source selected when neither Stage 1 nor Stage 2 can fit under the target size
 * without violating document readability floors.
 */
enum class BestEffortCandidateSource {
    STAGE_1,
    STAGE_2,
    ORIGINAL,
}

/**
 * Readability-first selection policy for best-effort compression outcomes.
 */
object CompressionOutcomePolicy {
    /**
     * Maximum relative size overhead where selectable-text Stage 1 output is still preferred
     * over rasterized Stage 2 output when neither stage fits within the requested byte target.
     */
    const val STAGE1_PREFERENCE_MARGIN_RATIO: Double = 0.03

    fun selectBestEffortSource(
        originalBytes: Long,
        stage1Bytes: Long,
        stage2Bytes: Long,
    ): BestEffortCandidateSource {
        val stage1WithinOriginal = stage1Bytes in 1L..originalBytes
        val stage2WithinOriginal = stage2Bytes in 1L..originalBytes

        return when {
            stage1WithinOriginal && stage2WithinOriginal -> {
                val stage1WithinMarginOfStage2 =
                    stage1Bytes <= stage2Bytes ||
                        (stage1Bytes - stage2Bytes).toDouble() <=
                        stage2Bytes.toDouble() * STAGE1_PREFERENCE_MARGIN_RATIO
                if (stage1WithinMarginOfStage2) {
                    BestEffortCandidateSource.STAGE_1
                } else {
                    BestEffortCandidateSource.STAGE_2
                }
            }
            stage1WithinOriginal -> BestEffortCandidateSource.STAGE_1
            stage2WithinOriginal -> BestEffortCandidateSource.STAGE_2
            else -> BestEffortCandidateSource.ORIGINAL
        }
    }
}
