package com.airi.pdfknight.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode

object PdfKnightMotion {
    const val SHORT_DURATION_MS = 160
    const val MEDIUM_DURATION_MS = 320
    const val STAGGER_DELAY_MS = 70
    const val IDLE_FLOAT_DURATION_MS = 2600
    const val IDLE_RING_DURATION_MS = 2600
    const val SPLASH_TOTAL_HOLD_MS = 1650L
    const val SPLASH_EXIT_FADE_MS = 320
    const val PRESS_SCALE_CARD = 0.985f

    fun <T> tactileSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val isInspectionMode = LocalInspectionMode.current
    return remember(isInspectionMode) {
        !isInspectionMode && !ValueAnimator.areAnimatorsEnabled()
    }
}
