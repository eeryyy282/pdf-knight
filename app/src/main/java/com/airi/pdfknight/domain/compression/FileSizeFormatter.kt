package com.airi.pdfknight.domain.compression

import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Pure deterministic formatting and percentage savings utilities using decimal SI units.
 */
object FileSizeFormatter {
    private const val KB_THRESHOLD: Long = 1_000L
    private const val MB_THRESHOLD: Long = 1_000_000L

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        if (bytes < KB_THRESHOLD) return "$bytes B"

        return if (bytes < MB_THRESHOLD) {
            val kb = bytes / KB_THRESHOLD.toDouble()
            val roundedTenths = (kb * 10.0).roundToLong()
            if (roundedTenths % 10L == 0L) {
                "${roundedTenths / 10L} KB"
            } else {
                String.format(Locale.US, "%.1f KB", roundedTenths / 10.0)
            }
        } else {
            val mb = bytes / MB_THRESHOLD.toDouble()
            val formatted = String.format(Locale.US, "%.2f", mb)
                .trimEnd('0')
                .trimEnd('.')
            "$formatted MB"
        }
    }

    fun calculateSavingsPercent(originalBytes: Long, compressedBytes: Long): Int {
        if (originalBytes <= 0L || compressedBytes >= originalBytes) return 0
        if (compressedBytes <= 0L) return 100
        val saved = originalBytes - compressedBytes
        val percent = ((saved.toDouble() / originalBytes.toDouble()) * 100.0).roundToInt()
        return percent.coerceIn(0, 100)
    }

    fun calculateCompressedRatio(originalBytes: Long, compressedBytes: Long): Float {
        if (originalBytes <= 0L || compressedBytes >= originalBytes) return 1f
        if (compressedBytes <= 0L) return 0f
        return (compressedBytes.toFloat() / originalBytes.toFloat()).coerceIn(0f, 1f)
    }
}
