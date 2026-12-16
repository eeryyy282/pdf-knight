package com.airi.pdfknight.domain.compression

import org.junit.Assert.assertEquals
import org.junit.Test

class FileSizeFormatterTest {

    @Test
    fun formatBytes_handlesZeroNegativeBytesKbAndMbDeterministically() {
        assertEquals("0 B", FileSizeFormatter.formatBytes(-50L))
        assertEquals("0 B", FileSizeFormatter.formatBytes(0L))
        assertEquals("1 B", FileSizeFormatter.formatBytes(1L))
        assertEquals("999 B", FileSizeFormatter.formatBytes(999L))
        assertEquals("1 KB", FileSizeFormatter.formatBytes(1_000L))
        assertEquals("1.5 KB", FileSizeFormatter.formatBytes(1_500L))
        assertEquals("500 KB", FileSizeFormatter.formatBytes(500_000L))
        assertEquals("1 MB", FileSizeFormatter.formatBytes(1_000_000L))
        assertEquals("1.5 MB", FileSizeFormatter.formatBytes(1_500_000L))
        assertEquals("2.35 MB", FileSizeFormatter.formatBytes(2_345_678L))
    }

    @Test
    fun calculateSavingsPercent_clampsAndHandlesEdgeCases() {
        assertEquals(0, FileSizeFormatter.calculateSavingsPercent(0L, 100L))
        assertEquals(0, FileSizeFormatter.calculateSavingsPercent(-10L, 5L))
        assertEquals(0, FileSizeFormatter.calculateSavingsPercent(1_000L, 1_000L))
        assertEquals(0, FileSizeFormatter.calculateSavingsPercent(1_000L, 1_200L))
        assertEquals(50, FileSizeFormatter.calculateSavingsPercent(1_000L, 500L))
        assertEquals(99, FileSizeFormatter.calculateSavingsPercent(10_000L, 100L))
        assertEquals(100, FileSizeFormatter.calculateSavingsPercent(1_000L, 0L))
    }

    @Test
    fun calculateCompressedRatio_handlesBoundariesAndClampsCorrectly() {
        assertEquals(1f, FileSizeFormatter.calculateCompressedRatio(0L, 100L), 0.0001f)
        assertEquals(1f, FileSizeFormatter.calculateCompressedRatio(-50L, 10L), 0.0001f)
        assertEquals(1f, FileSizeFormatter.calculateCompressedRatio(0L, 0L), 0.0001f)
        assertEquals(1f, FileSizeFormatter.calculateCompressedRatio(1_000L, 1_000L), 0.0001f)
        assertEquals(1f, FileSizeFormatter.calculateCompressedRatio(1_000L, 1_500L), 0.0001f)
        assertEquals(0.5f, FileSizeFormatter.calculateCompressedRatio(1_000L, 500L), 0.0001f)
        assertEquals(0.01f, FileSizeFormatter.calculateCompressedRatio(10_000L, 100L), 0.0001f)
        assertEquals(0f, FileSizeFormatter.calculateCompressedRatio(1_000L, 0L), 0.0001f)
        assertEquals(0f, FileSizeFormatter.calculateCompressedRatio(1_000L, -10L), 0.0001f)
    }
}
