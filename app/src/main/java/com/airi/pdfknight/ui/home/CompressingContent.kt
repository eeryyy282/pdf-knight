package com.airi.pdfknight.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.ChampagneTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.OnChampagneTint
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import com.airi.pdfknight.ui.theme.withTabularNumerals

@Composable
internal fun CompressingContent(
    state: CompressionUiState.Compressing,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val idleMotionActive = !reducedMotion && !LocalInspectionMode.current

    val stageCopyRes = when (state.stage) {
        CompressionStage.VALIDATING -> R.string.status_validating_pdf
        CompressionStage.STAGE_1_SMART_OPTIMIZATION -> R.string.status_compressing_stage1
        CompressionStage.STAGE_2_RASTER_FALLBACK -> R.string.status_compressing_stage2
    }
    val isStageTwo = state.stage == CompressionStage.STAGE_2_RASTER_FALLBACK

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PdfKnightPickerShape,
                color = SoftIvory,
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CompressingGemoowwMedallion(
                        idleMotionActive = idleMotionActive,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.label_compressing_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepCharcoal,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = state.documentInfo.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = PdfKnightChipShape,
                        color = BlushTint,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.label_compressing_target,
                                FileSizeFormatter.formatBytes(state.targetBytes),
                            ),
                            style = MaterialTheme.typography.labelSmall.withTabularNumerals(),
                            color = OnBlushContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    AnimatedContent(
                        targetState = isStageTwo,
                        transitionSpec = {
                            if (reducedMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                fadeIn(
                                    animationSpec = tween(durationMillis = PdfKnightMotion.SHORT_DURATION_MS),
                                ) togetherWith fadeOut(
                                    animationSpec = tween(durationMillis = PdfKnightMotion.SHORT_DURATION_MS),
                                )
                            }
                        },
                        label = "stage_step_pill_transition",
                    ) { stageTwo ->
                        val pillContainer = if (stageTwo) ChampagneTint else BlushContainer
                        val pillContent = if (stageTwo) OnChampagneTint else OnBlushContainer
                        val dotColor = if (stageTwo) RoyalGold else RoyalRose
                        val stageLabelRes = if (stageTwo) {
                            R.string.stage_step_2_label
                        } else {
                            R.string.stage_step_1_label
                        }
                        Surface(
                            shape = PdfKnightChipShape,
                            color = pillContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Canvas(modifier = Modifier.size(6.dp)) {
                                    drawCircle(color = dotColor)
                                }
                                Text(
                                    text = stringResource(stageLabelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = pillContent,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = RoyalRose,
                        trackColor = BlushContainer,
                        strokeCap = StrokeCap.Round,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = stageCopyRes,
                        transitionSpec = {
                            if (reducedMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                fadeIn(
                                    animationSpec = tween(durationMillis = PdfKnightMotion.SHORT_DURATION_MS),
                                ) togetherWith fadeOut(
                                    animationSpec = tween(durationMillis = PdfKnightMotion.SHORT_DURATION_MS),
                                )
                            }
                        },
                        label = "stage_description_transition",
                    ) { copyRes ->
                        Text(
                            text = stringResource(copyRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    CompressingCancelButton(
                        reducedMotion = reducedMotion,
                        onClick = onCancelClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompressingGemoowwMedallion(
    idleMotionActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val ringProgress: Float
    val floatDp: Float
    val tiltDeg: Float
    val sparklePulse: Float

    if (idleMotionActive) {
        val transition = rememberInfiniteTransition(label = "compressing_gemooww_idle")
        ringProgress = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 2400,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "compressing_ring_progress",
        ).value
        floatDp = transition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1800,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compressing_float_y",
        ).value
        tiltDeg = transition.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1800,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compressing_tilt_deg",
        ).value
        sparklePulse = transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1800,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compressing_sparkle_pulse",
        ).value
    } else {
        ringProgress = 0f
        floatDp = 0f
        tiltDeg = 0f
        sparklePulse = 0.72f
    }

    Box(
        modifier = modifier.size(128.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (idleMotionActive) {
                val minRadiusPx = 48.dp.toPx()
                val maxRadiusPx = 63.dp.toPx()
                val ringRadiusPx = minRadiusPx + ((maxRadiusPx - minRadiusPx) * ringProgress)
                val ringAlpha = 0.22f * (1f - ringProgress)
                if (ringAlpha > 0f) {
                    drawCircle(
                        color = RoyalRose.copy(alpha = ringAlpha),
                        radius = ringRadiusPx,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            val sparkleScale = if (idleMotionActive) 0.85f + (0.25f * sparklePulse) else 1f
            drawFourPointSparkle(
                center = Offset(size.width * 0.85f, size.height * 0.20f),
                radius = 5.dp.toPx() * sparkleScale,
                color = RoyalGold.copy(alpha = sparklePulse),
            )
            drawFourPointSparkle(
                center = Offset(size.width * 0.16f, size.height * 0.79f),
                radius = 4.dp.toPx() * sparkleScale,
                color = RoyalGold.copy(alpha = sparklePulse * 0.85f),
            )
        }

        Box(
            modifier = Modifier
                .size(102.dp)
                .background(color = BlushTint, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .background(color = SoftIvory, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.gemooww_compressing),
                    contentDescription = stringResource(R.string.cd_gemooww_mascot),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            if (idleMotionActive) {
                                translationY = floatDp.dp.toPx()
                                rotationZ = tiltDeg
                            }
                        },
                )
            }
        }
    }
}

@Composable
private fun CompressingCancelButton(
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetScale = if (isPressed && !reducedMotion) 0.98f else 1f
    val pressScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = PdfKnightMotion.tactileSpring(),
        label = "cancel_button_press_scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .widthIn(max = 260.dp)
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .graphicsLayer {
                if (!reducedMotion) {
                    scaleX = pressScale
                    scaleY = pressScale
                }
            },
        shape = PdfKnightButtonShape,
        color = WarmSand,
        contentColor = DeepCharcoal,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CloseCrossGlyph(
                tint = DeepCharcoal,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.btn_cancel),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}
