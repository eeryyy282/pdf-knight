package com.airi.pdfknight

import android.app.Application
import android.app.UiModeManager
import android.os.Build
import com.airi.pdfknight.data.pdf.PdfCacheManager
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PdfKnightApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(UiModeManager::class.java)
                ?.setApplicationNightMode(UiModeManager.MODE_NIGHT_NO)
        }
        PDFBoxResourceLoader.init(applicationContext)
        val cacheManager = PdfCacheManager(applicationContext)
        applicationScope.launch {
            cacheManager.cleanupStaleFiles()
        }
    }
}
