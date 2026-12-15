package com.airi.pdfknight

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.airi.pdfknight.ui.home.HomeScreen
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = WarmCream.toArgb(),
                darkScrim = WarmCream.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = SoftIvory.toArgb(),
                darkScrim = SoftIvory.toArgb(),
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            PdfKnightTheme {
                HomeScreen(
                    onPickPdfClick = { /* Wired to SAF PDF picker in Milestone 2 */ },
                )
            }
        }
    }
}
