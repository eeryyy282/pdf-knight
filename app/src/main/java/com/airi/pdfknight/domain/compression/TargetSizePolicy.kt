package com.airi.pdfknight.domain.compression

import com.airi.pdfknight.domain.model.InvalidTargetSizeException
import com.airi.pdfknight.domain.model.TargetSizeUnit
import kotlin.math.roundToLong

/**
 * Pure policy for converting user-selected target sizes into conservative decimal byte limits.
 */
object TargetSizePolicy {
    val PRESET_KB_VALUES: List<Int> = listOf(200, 500, 1000, 2000)

    const val MIN_TARGET_BYTES: Long = 10_000L
    private const val DECIMAL_KB_BYTES: Double = 1_000.0
    private const val DECIMAL_MB_BYTES: Double = 1_000_000.0
    private const val ACCEPTANCE_LOWER_RATIO: Double = 0.90
    private const val ACCEPTANCE_UPPER_RATIO: Double = 0.96

    /**
     * Converts a user-supplied target [amount] and [unit] into conservative decimal bytes.
     *
     * Throws [InvalidTargetSizeException] when [amount] is non-finite, non-positive,
     * overflows [Long], or falls below [MIN_TARGET_BYTES] (10 KB).
     */
    fun toConservativeTargetBytes(amount: Double, unit: TargetSizeUnit): Long {
        if (!amount.isFinite() || amount <= 0.0) {
            throw InvalidTargetSizeException("Target size must be a finite positive number.")
        }

        val multiplier = when (unit) {
            TargetSizeUnit.KB -> DECIMAL_KB_BYTES
            TargetSizeUnit.MB -> DECIMAL_MB_BYTES
        }
        val rawBytes = amount * multiplier
        if (!rawBytes.isFinite() || rawBytes >= Long.MAX_VALUE.toDouble()) {
            throw InvalidTargetSizeException("Target size exceeds maximum supported limit.")
        }

        val roundedBytes = rawBytes.roundToLong()
        if (roundedBytes < MIN_TARGET_BYTES) {
            throw InvalidTargetSizeException(
                "Target size must be at least $MIN_TARGET_BYTES bytes (10 KB)."
            )
        }
        return roundedBytes
    }

    /**
     * Returns the early-stop byte window (`90%`..`96%` of [maxAllowedBytes]) where output
     * stays sharp while comfortably clearing strict decimal/binary upload limits.
     */
    fun acceptanceWindow(maxAllowedBytes: Long): LongRange {
        if (maxAllowedBytes <= 0L) {
            throw InvalidTargetSizeException("Target byte limit must be positive.")
        }
        val lower = (maxAllowedBytes * ACCEPTANCE_LOWER_RATIO).toLong()
        val upper = (maxAllowedBytes * ACCEPTANCE_UPPER_RATIO).toLong()
        return lower..upper
    }
}
