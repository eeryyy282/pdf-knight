package com.airi.pdfknight.data.pdf

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfFileStoreNamingTest {

    @Test
    fun suggestCompressedPdfFileName_handlesExtensionsSpacesAndBlankNames() {
        assertEquals(
            "CV_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName("CV.pdf"),
        )
        assertEquals(
            "CV_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName("CV"),
        )
        assertEquals(
            "Lamaran Kerja_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName("Lamaran Kerja.pdf"),
        )
        assertEquals(
            "REPORT_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName("REPORT.PDF"),
        )
        assertEquals(
            "document_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName("   "),
        )
        assertEquals(
            "document_compressed.pdf",
            AndroidPdfFileStore.suggestCompressedPdfFileName(".pdf"),
        )
    }
}
