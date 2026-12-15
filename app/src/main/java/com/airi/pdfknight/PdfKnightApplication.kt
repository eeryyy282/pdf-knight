package com.airi.pdfknight

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class PdfKnightApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext)
    }
}
