package com.airi.pdfknight.ui.splash

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.components.RoyalShieldCrownEmblem
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.SplashChampagneText
import com.airi.pdfknight.ui.theme.SplashGoldCrown
import com.airi.pdfknight.ui.theme.SplashRoyalRose
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Full-screen Compose splash overlay rendering on the unified Royal Rose canvas (#972844)
 * with the royal emblem reveal, brand wordmark, and "Only For Princess" dedication.
 */
@Composable
fun PdfKnightSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val reducedMotion = rememberReducedMotionEnabled()
    val currentOnFinished by rememberUpdatedState(onFinished)

    val haloProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val crownProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val titleProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val dividerProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val dedicationProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(isInspectionMode, reducedMotion) {
        if (isInspectionMode) return@LaunchedEffect
        if (reducedMotion) {
            currentOnFinished()
            return@LaunchedEffect
        }

        val startMs = SystemClock.uptimeMillis()
        coroutineScope {
            launch {
                haloProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 420,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(120.milliseconds)
                crownProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 400,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(340.milliseconds)
                titleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 360,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(520.milliseconds)
                dividerProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 260,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(580.milliseconds)
                dedicationProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }

        val elapsedMs = SystemClock.uptimeMillis() - startMs
        val remainingHoldMs = (PdfKnightMotion.SPLASH_TOTAL_HOLD_MS - elapsedMs).coerceAtLeast(0L)
        if (remainingHoldMs > 0L) {
            delay(remainingHoldMs.milliseconds)
        }

        exitProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = PdfKnightMotion.SPLASH_EXIT_FADE_MS,
                easing = FastOutSlowInEasing,
            ),
        )
        currentOnFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = 1f - exitProgress.value
            }
            .background(SplashRoyalRose)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    val exitScale = 1f + (exitProgress.value * 0.03f)
                    scaleX = exitScale
                    scaleY = exitScale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer {
                        val progress = haloProgress.value
                        val scale = 0.88f + (0.12f * progress)
                        alpha = progress
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        color = SoftIvory.copy(alpha = 0.12f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                RoyalShieldCrownEmblem(
                    modifier = Modifier
                        .size(68.dp)
                        .graphicsLayer {
                            val progress = haloProgress.value
                            val scale = 0.90f + (0.10f * progress)
                            alpha = progress
                            scaleX = scale
                            scaleY = scale
                        },
                    shieldFillColor = SoftIvory,
                    shieldStrokeColor = SplashRoyalRose,
                    crownColor = SplashGoldCrown,
                    crownSettleProgress = crownProgress.value,
                    crownSettleTravel = 8.dp,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    lineHeight = 40.sp,
                ),
                color = SoftIvory,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    val progress = titleProgress.value
                    alpha = progress
                    translationY = (1f - progress) * 10.dp.toPx()
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(1.5.dp)
                    .graphicsLayer {
                        val progress = dividerProgress.value
                        alpha = progress
                        scaleX = progress
                    }
                    .background(
                        color = SplashGoldCrown.copy(alpha = 0.85f),
                        shape = CircleShape,
                    ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.splash_dedication),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 1.2.sp,
                ),
                color = SplashChampagneText,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    val progress = dedicationProgress.value
                    alpha = progress
                    translationY = (1f - progress) * 8.dp.toPx()
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashOverlayPreview() {
    PdfKnightTheme {
        PdfKnightSplashOverlay(onFinished = {})
    }
}
