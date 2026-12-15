package com.airi.pdfknight.ui.theme

import android.animation.ValueAnimator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode

object PdfKnightMotion {
    const val SHORT_DURATION_MS = 160
    const val DOCK_ENTRANCE_DURATION_MS = 280
    const val MEDIUM_DURATION_MS = 320
    const val STAGGER_DELAY_MS = 70
    const val IDLE_FLOAT_DURATION_MS = 2600
    const val IDLE_RING_DURATION_MS = 2600
    const val SPLASH_TOTAL_HOLD_MS = 1350L
    const val SPLASH_EXIT_FADE_MS = 320
    const val PRESS_SCALE_CARD = 0.985f
    const val PRESS_SCALE_BUTTON = 0.98f
}

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val isInspectionMode = LocalInspectionMode.current
    return remember(isInspectionMode) {
        !isInspectionMode && !ValueAnimator.areAnimatorsEnabled()
    }
}
