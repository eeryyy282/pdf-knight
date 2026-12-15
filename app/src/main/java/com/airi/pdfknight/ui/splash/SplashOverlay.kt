package com.airi.pdfknight.ui.splash

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.home.KnightWatermarkFooter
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
 * with the Gemooww royal portrait medallion, brand wordmark, and "Only For Princess" dedication.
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
    val portraitProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val starsProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val titleProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val dividerProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val dedicationProgress = remember { Animatable(if (isInspectionMode) 1f else 0f) }
    val exitProgress = remember { Animatable(0f) }

    val aliveMotionActive = !isInspectionMode && !reducedMotion
    val breathingFloatDp: Float
    val twinklePhase: Float
    if (aliveMotionActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "splash_alive_motion")
        val floatState = infiniteTransition.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 2200,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "splash_portrait_float",
        )
        val twinkleState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1600,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "splash_stars_twinkle",
        )
        breathingFloatDp = floatState.value
        twinklePhase = twinkleState.value
    } else {
        breathingFloatDp = remember { mutableFloatStateOf(0f) }.floatValue
        twinklePhase = remember { mutableFloatStateOf(0.85f) }.floatValue
    }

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
                        durationMillis = 460,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(100.milliseconds)
                portraitProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 420,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(240.milliseconds)
                starsProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 440,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(280.milliseconds)
                titleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 380,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(460.milliseconds)
                dividerProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 280,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            launch {
                delay(540.milliseconds)
                dedicationProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 320,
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
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .graphicsLayer {
                            val progress = haloProgress.value
                            val scale = 0.86f + (0.14f * progress)
                            alpha = progress
                            scaleX = scale
                            scaleY = scale
                        }
                        .background(
                            color = SoftIvory.copy(alpha = 0.14f),
                            shape = CircleShape,
                        ),
                )

                SplashStarPerimeterCanvas(
                    revealProgress = starsProgress.value,
                    twinklePhase = twinklePhase,
                    starColor = SplashGoldCrown,
                    modifier = Modifier.fillMaxSize(),
                )

                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            val progress = haloProgress.value
                            val scale = 0.90f + (0.10f * progress)
                            alpha = progress
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(color = SoftIvory, shape = CircleShape)
                        .border(
                            width = 2.dp,
                            color = SplashGoldCrown,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.gemooww_splash),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(126.dp)
                            .graphicsLayer {
                                val progress = portraitProgress.value
                                val scale = 0.90f + (0.10f * progress)
                                alpha = progress
                                scaleX = scale
                                scaleY = scale
                                translationY = ((1f - progress) * 10.dp.toPx()) +
                                    (if (aliveMotionActive) breathingFloatDp.dp.toPx() else 0f)
                            },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 34.sp,
                    lineHeight = 42.sp,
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
                    .width(36.dp)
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
                    letterSpacing = 1.4.sp,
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

        KnightWatermarkFooter(
            textColor = SplashChampagneText.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .graphicsLayer {
                    alpha = dedicationProgress.value
                },
        )
    }
}

@Composable
private fun SplashStarPerimeterCanvas(
    revealProgress: Float,
    twinklePhase: Float,
    starColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (revealProgress <= 0f) return@Canvas

        val stars = listOf(
            SplashStarSpec(xFraction = 0.10f, yFraction = 0.16f, radiusDp = 6.5f, phaseOffset = 0.0f),
            SplashStarSpec(xFraction = 0.90f, yFraction = 0.14f, radiusDp = 5.5f, phaseOffset = 1.0f),
            SplashStarSpec(xFraction = 0.08f, yFraction = 0.82f, radiusDp = 5.0f, phaseOffset = 0.6f),
            SplashStarSpec(xFraction = 0.91f, yFraction = 0.84f, radiusDp = 6.0f, phaseOffset = 0.3f),
        )

        stars.forEach { star ->
            val twinkle = if (star.phaseOffset > 0.5f) 1f - twinklePhase else twinklePhase
            val starAlpha = revealProgress * (0.40f + (0.55f * twinkle))
            val cx = size.width * star.xFraction
            val cy = size.height * star.yFraction
            val r = star.radiusDp.dp.toPx() * (0.85f + 0.15f * twinkle)
            val inner = r * 0.30f

            val path = Path().apply {
                moveTo(cx, cy - r)
                quadraticTo(cx, cy, cx + r, cy)
                quadraticTo(cx, cy, cx, cy + r)
                quadraticTo(cx, cy, cx - r, cy)
                quadraticTo(cx, cy, cx, cy - r)
                close()
            }
            drawPath(
                path = path,
                color = starColor.copy(alpha = starAlpha),
            )
            drawCircle(
                color = starColor.copy(alpha = starAlpha * 0.85f),
                radius = inner * 0.45f,
                center = androidx.compose.ui.geometry.Offset(cx, cy),
            )
        }
    }
}

private data class SplashStarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
)

@Preview(showBackground = true)
@Composable
private fun SplashOverlayPreview() {
    PdfKnightTheme {
        PdfKnightSplashOverlay(onFinished = {})
    }
}
