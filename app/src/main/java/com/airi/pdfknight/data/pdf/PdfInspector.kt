package com.airi.pdfknight.data.pdf

import android.util.Log
import com.airi.pdfknight.domain.model.EncryptedPdfException
import com.airi.pdfknight.domain.model.InvalidPdfException
import com.airi.pdfknight.domain.model.PdfDocumentInfo
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Inspects a local PDF file and validates that it is readable and non-encrypted.
 */
interface PdfInspector {
    suspend fun inspect(file: File, displayName: String): PdfDocumentInfo
}

/**
 * [PdfInspector] backed by disk-buffered PDFBox loading to minimize heap pressure.
 */
class PdfBoxPdfInspector : PdfInspector {
    override suspend fun inspect(file: File, displayName: String): PdfDocumentInfo =
        withContext(Dispatchers.IO) {
            currentCoroutineContext().ensureActive()

            if (!file.exists() || !file.isFile || file.length() <= 0L) {
                throw InvalidPdfException("Input file is missing or empty.")
            }

            try {
                PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly()).use { document ->
                    currentCoroutineContext().ensureActive()
                    if (document.isEncrypted) {
                        throw EncryptedPdfException()
                    }
                    val pageCount = document.numberOfPages
                    if (pageCount < 1) {
                        throw InvalidPdfException("PDF document has no pages.")
                    }
                    PdfDocumentInfo(
                        displayName = displayName,
                        sizeBytes = file.length(),
                        pageCount = pageCount,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: EncryptedPdfException) {
                throw e
            } catch (e: InvalidPdfException) {
                throw e
            } catch (e: InvalidPasswordException) {
                Log.w(TAG, "Rejected encrypted PDF document.")
                throw EncryptedPdfException(cause = e)
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to inspect PDF document (${e.javaClass.simpleName}).")
                throw InvalidPdfException("Unable to parse PDF document.", cause = e)
            }
        }

    private companion object {
        private const val TAG = "PdfBoxPdfInspector"
    }
}
