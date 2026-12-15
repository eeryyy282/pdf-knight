package com.airi.pdfknight.data.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PdfCacheManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun createJobDirAndFiles_createsDistinctFilesUnderWorkDir() {
        val workDir = File(tempFolder.root, "pdfknight_work")
        val cacheManager = PdfCacheManager(workDir)

        val jobDir = cacheManager.createJobDir()
        assertTrue(jobDir.exists() && jobDir.isDirectory)
        assertEquals(workDir, jobDir.parentFile)

        val tempPdf = cacheManager.createTempPdfFile(jobDir, "stage1/attempt")
        assertTrue(tempPdf.exists() && tempPdf.isFile)
        assertTrue(tempPdf.name.endsWith(".pdf"))
        assertEquals(jobDir, tempPdf.parentFile)

        val finalOutput = cacheManager.createFinalOutputFile("final")
        assertTrue(finalOutput.exists() && finalOutput.isFile)
        assertTrue(finalOutput.name.endsWith(".pdf"))
        assertEquals(workDir, finalOutput.parentFile)
    }

    @Test
    fun deleteQuietly_removesFilesDirectoriesAndIgnoresNullOrMissing() {
        val workDir = File(tempFolder.root, "pdfknight_work")
        val cacheManager = PdfCacheManager(workDir)

        cacheManager.deleteQuietly(null)
        cacheManager.deleteQuietly(File(tempFolder.root, "does_not_exist.pdf"))

        val jobDir = cacheManager.createJobDir()
        val nestedFile = cacheManager.createTempPdfFile(jobDir, "trial")
        nestedFile.writeText("sample")

        cacheManager.deleteQuietly(nestedFile)
        assertFalse(nestedFile.exists())

        cacheManager.createTempPdfFile(jobDir, "trial2").writeText("more")
        cacheManager.deleteQuietly(jobDir)
        assertFalse(jobDir.exists())
    }

    @Test
    fun cleanupStaleFiles_removesAllWithZeroAgeAndRespectsMaxAge() {
        val workDir = File(tempFolder.root, "pdfknight_work")
        val cacheManager = PdfCacheManager(workDir)

        val oldJobDir = cacheManager.createJobDir()
        val oldTrial = cacheManager.createTempPdfFile(oldJobDir, "old")
        oldTrial.writeText("stale")

        val freshFile = cacheManager.createFinalOutputFile("fresh")
        freshFile.writeText("recent")

        val tenMinutesAgo = System.currentTimeMillis() - 600_000L
        assertTrue(oldTrial.setLastModified(tenMinutesAgo))
        assertTrue(oldJobDir.setLastModified(tenMinutesAgo))

        // Selective cleanup keeps recent files while deleting aged directories.
        cacheManager.cleanupStaleFiles(maxAgeMillis = 60_000L)
        assertFalse(oldJobDir.exists())
        assertTrue(freshFile.exists())

        // Zero-age cleanup removes all remaining files inside workDir.
        cacheManager.cleanupStaleFiles(maxAgeMillis = 0L)
        assertFalse(freshFile.exists())
        assertTrue(workDir.exists())
        assertEquals(0, workDir.listFiles()?.size ?: 0)
    }
}
