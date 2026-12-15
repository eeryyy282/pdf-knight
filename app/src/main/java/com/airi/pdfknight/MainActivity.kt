package com.airi.pdfknight

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.airi.pdfknight.ui.home.HomeScreen
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream

class MainActivity : ComponentActivity() {

    private var isSplashFinished by mutableStateOf(value = false)
    private var coldStartTimestampMs: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        coldStartTimestampMs = SystemClock.uptimeMillis()
        val animatorsEnabled = ValueAnimator.areAnimatorsEnabled()
        isSplashFinished = (savedInstanceState != null) || !animatorsEnabled

        splashScreen.setKeepOnScreenCondition {
            (savedInstanceState == null) &&
                ValueAnimator.areAnimatorsEnabled() &&
                ((SystemClock.uptimeMillis() - coldStartTimestampMs) < SPLASH_HOLD_DURATION_MS)
        }

        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            isSplashFinished = true
            if (!ValueAnimator.areAnimatorsEnabled()) {
                splashScreenViewProvider.remove()
                return@setOnExitAnimationListener
            }

            splashScreenViewProvider.view.setBackgroundColor(WarmCream.toArgb())

            val fadeOut = ObjectAnimator.ofFloat(
                splashScreenViewProvider.view,
                View.ALPHA,
                1f,
                0f,
            )
            val scaleX = ObjectAnimator.ofFloat(
                splashScreenViewProvider.iconView,
                View.SCALE_X,
                1f,
                SPLASH_EXIT_ICON_SCALE,
            )
            val scaleY = ObjectAnimator.ofFloat(
                splashScreenViewProvider.iconView,
                View.SCALE_Y,
                1f,
                SPLASH_EXIT_ICON_SCALE,
            )

            AnimatorSet().apply {
                duration = SPLASH_EXIT_DURATION_MS
                interpolator = AnimationUtils.loadInterpolator(
                    this@MainActivity,
                    android.R.interpolator.fast_out_slow_in,
                )
                playTogether(fadeOut, scaleX, scaleY)
                var removed = false
                val removeOnce = {
                    if (!removed) {
                        removed = true
                        splashScreenViewProvider.remove()
                    }
                }
                addListener(
                    object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            removeOnce()
                        }

                        override fun onAnimationCancel(animation: Animator) {
                            removeOnce()
                        }
                    },
                )
                start()
            }
        }

        if (!isSplashFinished) {
            window.decorView.postDelayed(
                { isSplashFinished = true },
                SPLASH_HOLD_DURATION_MS + SPLASH_FALLBACK_BUFFER_MS,
            )
        }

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
                    isEntranceReady = isSplashFinished,
                )
            }
        }
    }

    private companion object {
        const val SPLASH_HOLD_DURATION_MS = 1000L
        const val SPLASH_EXIT_DURATION_MS = 300L
        const val SPLASH_FALLBACK_BUFFER_MS = 120L
        const val SPLASH_EXIT_ICON_SCALE = 1.06f
    }
}
