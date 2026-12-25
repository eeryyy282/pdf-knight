package com.airi.pdfknight.data.pdf

import android.app.PendingIntent
import android.content.ClipData
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.airi.pdfknight.domain.model.InvalidPdfException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.Locale

/**
 * Local temporary PDF file imported from SAF into app cache.
 */
data class ImportedPdfFile(
    val file: File,
    val displayName: String,
)

/**
 * Abstraction over Android SAF import/export, FileProvider sharing, and temporary file cleanup.
 */
interface PdfFileStore {
    suspend fun importFromUri(uri: Uri): ImportedPdfFile

    suspend fun exportToUri(sourceFile: File, destinationUri: Uri)

    fun createShareIntent(file: File, chooserTitle: String): Intent

    fun buildSuggestedOutputFileName(originalDisplayName: String): String

    fun deleteFile(file: File?)
}

/**
 * SAF and FileProvider-backed implementation of [PdfFileStore] scoped to [PdfCacheManager].
 */
class AndroidPdfFileStore(
    context: Context,
    private val cacheManager: PdfCacheManager,
) : PdfFileStore {

    private val appContext: Context = context.applicationContext
    private val contentResolver: ContentResolver = appContext.contentResolver

    override suspend fun importFromUri(uri: Uri): ImportedPdfFile = withContext(Dispatchers.IO) {
        currentCoroutineContext().ensureActive()
        val displayName = resolveDisplayName(uri)
        val tempFile = cacheManager.createSourcePdfFile()

        try {
            val inputStream = contentResolver.openInputStream(uri)
                ?: throw InvalidPdfException("Unable to open selected document stream.")
            val coroutineContext = currentCoroutineContext()
            inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    copyStreamWithCancellation(input, output, coroutineContext)
                }
            }
            coroutineContext.ensureActive()
            ImportedPdfFile(file = tempFile, displayName = displayName)
        } catch (t: Throwable) {
            cacheManager.deleteQuietly(tempFile)
            throw t
        }
    }

    override suspend fun exportToUri(sourceFile: File, destinationUri: Uri) {
        withContext(Dispatchers.IO) {
            val coroutineContext = currentCoroutineContext()
            coroutineContext.ensureActive()
            if (!sourceFile.exists() || !sourceFile.isFile) {
                throw IOException("Compressed PDF source file is unavailable.")
            }

            val outputStream = contentResolver.openOutputStream(destinationUri, "w")
                ?: throw IOException("Unable to open destination output stream.")
            outputStream.use { output ->
                sourceFile.inputStream().use { input ->
                    copyStreamWithCancellation(input, output, coroutineContext)
                }
                output.flush()
            }
        }
    }

    override fun createShareIntent(file: File, chooserTitle: String): Intent {
        val authority = "${appContext.packageName}$FILE_PROVIDER_AUTHORITY_SUFFIX"
        val contentUri = FileProvider.getUriForFile(appContext, authority, file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = PDF_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, contentUri)
            clipData = ClipData.newRawUri(file.name, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val callbackIntent = Intent(appContext, ShareTargetChosenReceiver::class.java).putExtra(
            ShareTargetChosenReceiver.EXTRA_SHARED_OUTPUT_NAME,
            file.name,
        )
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val chooserCallback = PendingIntent.getBroadcast(
            appContext,
            SHARE_CHOOSER_REQUEST_CODE,
            callbackIntent,
            pendingIntentFlags,
        )
        return Intent.createChooser(sendIntent, chooserTitle, chooserCallback.intentSender)
    }

    override fun buildSuggestedOutputFileName(originalDisplayName: String): String =
        suggestCompressedPdfFileName(originalDisplayName)

    override fun deleteFile(file: File?) {
        cacheManager.deleteQuietly(file)
    }

    private fun resolveDisplayName(uri: Uri): String {
        try {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (columnIndex >= 0) {
                        val candidate = cursor.getString(columnIndex)?.trim()
                        if (!candidate.isNullOrEmpty()) {
                            return candidate
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Fall back to safe default display name if provider denies or fails metadata query.
        }
        return DEFAULT_DISPLAY_NAME
    }

    private fun copyStreamWithCancellation(
        input: InputStream,
        output: OutputStream,
        coroutineContext: kotlin.coroutines.CoroutineContext,
    ) {
        val buffer = ByteArray(COPY_BUFFER_SIZE_BYTES)
        while (true) {
            coroutineContext.ensureActive()
            val bytesRead = input.read(buffer)
            if (bytesRead == -1) break
            output.write(buffer, 0, bytesRead)
        }
    }

    companion object {
        private const val FILE_PROVIDER_AUTHORITY_SUFFIX = ".fileprovider"
        private const val PDF_MIME_TYPE = "application/pdf"
        private const val DEFAULT_DISPLAY_NAME = "document.pdf"
        private const val DEFAULT_OUTPUT_STEM = "document"
        private const val PDF_EXTENSION = ".pdf"
        private const val OUTPUT_SUFFIX = "_compressed.pdf"
        private const val COPY_BUFFER_SIZE_BYTES = 8 * 1024
        private const val SHARE_CHOOSER_REQUEST_CODE = 1001

        /**
         * Pure helper converting a user-facing PDF display name into a suggested compressed name.
         */
        fun suggestCompressedPdfFileName(originalDisplayName: String): String {
            val trimmed = originalDisplayName.trim()
            if (trimmed.isEmpty()) {
                return "$DEFAULT_OUTPUT_STEM$OUTPUT_SUFFIX"
            }

            val stem = if (trimmed.lowercase(Locale.ROOT).endsWith(PDF_EXTENSION)) {
                trimmed.dropLast(PDF_EXTENSION.length).trimEnd()
            } else {
                trimmed
            }

            val safeStem = stem.ifEmpty { DEFAULT_OUTPUT_STEM }
            return "$safeStem$OUTPUT_SUFFIX"
        }
    }
}
