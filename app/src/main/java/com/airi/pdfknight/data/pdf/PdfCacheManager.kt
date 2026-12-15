package com.airi.pdfknight.data.pdf

import android.content.Context
import java.io.File
import java.util.UUID

/**
 * Manages isolated temporary working directories and output files for PDF compression jobs.
 */
class PdfCacheManager(
    private val workDir: File,
) {
    constructor(context: Context) : this(File(context.cacheDir, WORK_DIR_NAME))

    fun createJobDir(): File {
        if (!workDir.exists()) {
            workDir.mkdirs()
        }
        val jobDir = File(workDir, "$JOB_DIR_PREFIX${UUID.randomUUID()}")
        if (!jobDir.mkdirs() && !jobDir.isDirectory) {
            throw IllegalStateException("Unable to create PDF job working directory.")
        }
        return jobDir
    }

    fun createTempPdfFile(jobDir: File, prefix: String): File {
        if (!jobDir.exists()) {
            jobDir.mkdirs()
        }
        val safePrefix = sanitizePrefix(prefix, fallback = "trial")
        return File.createTempFile("${safePrefix}_", PDF_EXTENSION, jobDir)
    }

    fun createSourcePdfFile(prefix: String = "source"): File =
        createWorkPdfFile(prefix = prefix, fallback = "source")

    fun createFinalOutputFile(prefix: String): File =
        createWorkPdfFile(prefix = prefix, fallback = "compressed")

    private fun createWorkPdfFile(prefix: String, fallback: String): File {
        if (!workDir.exists()) {
            workDir.mkdirs()
        }
        val safePrefix = sanitizePrefix(prefix, fallback = fallback)
        return File.createTempFile("${safePrefix}_", PDF_EXTENSION, workDir)
    }

    fun deleteQuietly(file: File?) {
        if (file == null || !file.exists()) return
        try {
            if (file.isDirectory) {
                file.deleteRecursively()
            } else {
                file.delete()
            }
        } catch (_: Exception) {
            // Best-effort cache cleanup should not fail callers.
        }
    }

    fun cleanupStaleFiles(maxAgeMillis: Long = 0L) {
        if (!workDir.exists() || !workDir.isDirectory) return
        val children = workDir.listFiles() ?: return

        if (maxAgeMillis <= 0L) {
            for (child in children) {
                deleteQuietly(child)
            }
            return
        }

        val now = System.currentTimeMillis()
        for (child in children) {
            val ageMillis = now - latestModifiedMillis(child)
            if (ageMillis >= maxAgeMillis) {
                deleteQuietly(child)
            }
        }
    }

    private fun latestModifiedMillis(file: File): Long {
        if (!file.isDirectory) return file.lastModified()
        var latest = file.lastModified()
        val children = file.listFiles() ?: return latest
        for (child in children) {
            val childModified = latestModifiedMillis(child)
            if (childModified > latest) {
                latest = childModified
            }
        }
        return latest
    }

    private fun sanitizePrefix(prefix: String, fallback: String): String {
        val cleaned = prefix
            .replace(INVALID_PREFIX_CHARS, "_")
            .trim('_')
            .take(MAX_PREFIX_LENGTH)
        return if (cleaned.length >= MIN_PREFIX_LENGTH) cleaned else fallback
    }

    companion object {
        private const val WORK_DIR_NAME = "pdfknight_work"
        private const val JOB_DIR_PREFIX = "job_"
        private const val PDF_EXTENSION = ".pdf"
        private const val MIN_PREFIX_LENGTH = 3
        private const val MAX_PREFIX_LENGTH = 24
        private val INVALID_PREFIX_CHARS = Regex("[^A-Za-z0-9_-]")
    }
}
