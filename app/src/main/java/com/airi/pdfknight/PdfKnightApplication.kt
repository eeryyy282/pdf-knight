package com.airi.pdfknight

import android.app.Application
import android.app.UiModeManager
import android.os.Build
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class PdfKnightApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(UiModeManager::class.java)
                ?.setApplicationNightMode(UiModeManager.MODE_NIGHT_NO)
        }
        PDFBoxResourceLoader.init(applicationContext)
    }
}
