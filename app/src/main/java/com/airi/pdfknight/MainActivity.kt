package com.airi.pdfknight

import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.airi.pdfknight.ui.home.HomeScreen
import com.airi.pdfknight.ui.splash.PdfKnightSplashOverlay
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.WarmCream

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition { false }
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            splashScreenViewProvider.remove()
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = WarmCream.toArgb(),
                darkScrim = WarmCream.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = WarmCream.toArgb(),
                darkScrim = WarmCream.toArgb(),
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            PdfKnightTheme {
                var showComposeSplash by rememberSaveable {
                    mutableStateOf(
                        (savedInstanceState == null) && ValueAnimator.areAnimatorsEnabled(),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmCream),
                ) {
                    HomeScreen(
                        onPickPdfClick = { /* Wired to SAF PDF picker in Milestone 2 */ },
                        isEntranceReady = !showComposeSplash,
                    )

                    if (showComposeSplash) {
                        PdfKnightSplashOverlay(
                            onFinished = { showComposeSplash = false },
                        )
                    }
                }
            }
        }
    }
}
