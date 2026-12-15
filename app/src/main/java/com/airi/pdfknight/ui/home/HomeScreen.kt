package com.airi.pdfknight.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmBorder
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    onPickPdfClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEntranceReady: Boolean = true,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val skipEntrance = reducedMotion || LocalInspectionMode.current

    val pickerProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }
    val crownSettleProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }
    val infoProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }
    val dockProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }

    LaunchedEffect(isEntranceReady, skipEntrance) {
        if (skipEntrance) {
            pickerProgress.snapTo(1f)
            crownSettleProgress.snapTo(1f)
            infoProgress.snapTo(1f)
            dockProgress.snapTo(1f)
        } else if (isEntranceReady) {
            val mediumSpec = tween<Float>(
                durationMillis = PdfKnightMotion.MEDIUM_DURATION_MS,
                easing = FastOutSlowInEasing,
            )
            launch { pickerProgress.animateTo(targetValue = 1f, animationSpec = mediumSpec) }
            launch { crownSettleProgress.animateTo(targetValue = 1f, animationSpec = mediumSpec) }
            launch {
                delay(PdfKnightMotion.STAGGER_DELAY_MS.milliseconds)
                infoProgress.animateTo(targetValue = 1f, animationSpec = mediumSpec)
            }
            launch {
                dockProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = PdfKnightMotion.DOCK_ENTRANCE_DURATION_MS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HomeTopBar() },
        bottomBar = {
            BottomPickActionDock(
                onPickPdfClick = onPickPdfClick,
                entranceProgress = dockProgress.value,
                reducedMotion = reducedMotion,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
            ) {
                DocumentPickerSurface(
                    onClick = onPickPdfClick,
                    entranceProgress = pickerProgress.value,
                    crownSettleProgress = crownSettleProgress.value,
                    reducedMotion = reducedMotion,
                )

                Spacer(modifier = Modifier.height(16.dp))

                HomeFeatureInfoSurface(
                    modifier = Modifier.graphicsLayer {
                        val progress = infoProgress.value
                        alpha = progress
                        translationY = (1f - progress) * 12.dp.toPx()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            expandedHeight = 76.dp,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = WarmCream,
                titleContentColor = DeepCharcoal,
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = PdfKnightButtonShape,
                        color = BlushTint,
                        border = BorderStroke(width = 1.dp, color = WarmBorder),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            RoyalShieldCrownEmblem(
                                modifier = Modifier.size(30.dp),
                                shieldFillColor = SoftIvory,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                lineHeight = 24.sp,
                            ),
                            color = DeepCharcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
        )
        HorizontalDivider(thickness = 1.dp, color = WarmBorder)
    }
}

@Composable
private fun DocumentPickerSurface(
    onClick: () -> Unit,
    entranceProgress: Float,
    crownSettleProgress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val idleMotionActive = !reducedMotion && !LocalInspectionMode.current
    val idleFloatDp: State<Float>
    val idleRingProgress: State<Float>
    if (idleMotionActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "picker_idle_motion")
        idleFloatDp = infiniteTransition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "picker_idle_float",
        )
        idleRingProgress = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_RING_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "picker_idle_ring",
        )
    } else {
        idleFloatDp = remember { mutableFloatStateOf(0f) }
        idleRingProgress = remember { mutableFloatStateOf(0f) }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) PdfKnightMotion.PRESS_SCALE_CARD else 1f,
        animationSpec = tween(
            durationMillis = PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "picker_press_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) RoyalRose else WarmBorder,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "picker_border_color",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entranceProgress
                translationY = (1f - entranceProgress) * 12.dp.toPx()
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = PdfKnightPickerShape,
        color = SoftIvory,
        border = BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (idleMotionActive) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val progress = idleRingProgress.value
                        val minRadiusPx = 32.dp.toPx()
                        val maxRadiusPx = 40.dp.toPx() - 0.5.dp.toPx()
                        val radiusPx = minRadiusPx + ((maxRadiusPx - minRadiusPx) * progress)
                        val alpha = 0.26f * (1f - progress)
                        if (alpha > 0f) {
                            drawCircle(
                                color = RoyalRose.copy(alpha = alpha),
                                radius = radiusPx,
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(color = BlushTint, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    RoyalShieldCrownEmblem(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                if (idleMotionActive) {
                                    translationY = idleFloatDp.value.dp.toPx()
                                }
                            },
                        shieldFillColor = SoftIvory,
                        crownSettleProgress = crownSettleProgress,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.home_card_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepCharcoal,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.home_card_description),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSlate,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_tap_to_select),
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalRose,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(modifier = Modifier.width(4.dp))
                DownwardCueGlyph(
                    tint = RoyalRose,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            if (idleMotionActive) {
                                val chevronGlideDp = (idleFloatDp.value + 2.5f) * 0.5f
                                translationY = chevronGlideDp.dp.toPx()
                            }
                        },
                )
            }
        }
    }
}

@Composable
private fun HomeFeatureInfoSurface(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PdfKnightCardShape,
        color = SoftIvory,
        border = BorderStroke(width = 1.dp, color = WarmBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FeatureInfoRow(
                title = stringResource(R.string.home_feature_target_title),
                description = stringResource(R.string.home_feature_target_desc),
                glyph = {
                    TargetPrecisionGlyph(
                        tint = RoyalGold,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp),
                    )
                },
            )
            HorizontalDivider(thickness = 1.dp, color = WarmBorder)
            FeatureInfoRow(
                title = stringResource(R.string.home_feature_offline_title),
                description = stringResource(R.string.home_feature_offline_desc),
                glyph = {
                    OfflineShieldGlyph(
                        tint = RoyalGold,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun FeatureInfoRow(
    title: String,
    description: String,
    glyph: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        glyph()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = DeepCharcoal,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = WarmSlate,
            )
        }
    }
}

@Composable
private fun BottomPickActionDock(
    onPickPdfClick: () -> Unit,
    entranceProgress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) PdfKnightMotion.PRESS_SCALE_BUTTON else 1f,
        animationSpec = tween(
            durationMillis = PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "dock_button_press_scale",
    )

    Surface(
        color = SoftIvory,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entranceProgress
                translationY = (1f - entranceProgress) * 8.dp.toPx()
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = WarmBorder)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onPickPdfClick,
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        },
                    shape = PdfKnightButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalRose,
                        contentColor = OnRoyalRose,
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.btn_pick_pdf),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoyalShieldCrownEmblem(
    modifier: Modifier = Modifier,
    shieldFillColor: Color = Color.Transparent,
    crownSettleProgress: Float = 1f,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 48f
        val sy = size.height / 48f
        val crownOffsetY = -(1f - crownSettleProgress) * 4.dp.toPx()
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        val crownBodyPath = Path().apply {
            moveTo(18.0f * sx, 13.2f * sy)
            lineTo(16.6f * sx, 8.8f * sy)
            quadraticTo(20.3f * sx, 12.5f * sy, 24.0f * sx, 6.3f * sy)
            quadraticTo(27.7f * sx, 12.5f * sy, 31.4f * sx, 8.8f * sy)
            lineTo(30.0f * sx, 13.2f * sy)
            close()
        }

        withTransform({ translate(top = crownOffsetY) }) {
            drawCircle(
                color = RoyalGold,
                radius = 1.1f * sx,
                center = Offset(16.4f * sx, 8.2f * sy),
            )
            drawCircle(
                color = RoyalGold,
                radius = 1.25f * sx,
                center = Offset(24.0f * sx, 5.5f * sy),
            )
            drawCircle(
                color = RoyalGold,
                radius = 1.1f * sx,
                center = Offset(31.6f * sx, 8.2f * sy),
            )
            drawPath(path = crownBodyPath, color = RoyalGold)
            drawRoundRect(
                color = RoyalGold,
                topLeft = Offset(18.0f * sx, 14.2f * sy),
                size = Size(12.0f * sx, 1.3f * sy),
                cornerRadius = CornerRadius(0.65f * sx, 0.65f * sy),
            )
        }

        val shieldOuterPath = Path().apply {
            moveTo(13.0f * sx, 20.0f * sy)
            quadraticTo(13.0f * sx, 17.5f * sy, 15.5f * sx, 17.5f * sy)
            lineTo(27.8f * sx, 17.5f * sy)
            lineTo(35.0f * sx, 24.7f * sy)
            lineTo(35.0f * sx, 28.2f * sy)
            cubicTo(
                35.0f * sx, 35.5f * sy,
                30.5f * sx, 40.2f * sy,
                24.0f * sx, 43.0f * sy,
            )
            cubicTo(
                17.5f * sx, 40.2f * sy,
                13.0f * sx, 35.5f * sy,
                13.0f * sx, 28.2f * sy,
            )
            close()
        }

        val foldCreasePath = Path().apply {
            moveTo(27.8f * sx, 17.5f * sy)
            lineTo(27.8f * sx, 22.7f * sy)
            quadraticTo(27.8f * sx, 24.7f * sy, 29.8f * sx, 24.7f * sy)
            lineTo(35.0f * sx, 24.7f * sy)
        }

        if (shieldFillColor != Color.Transparent) {
            drawPath(path = shieldOuterPath, color = shieldFillColor)
        }
        drawPath(path = shieldOuterPath, color = RoyalRose, style = stroke)
        drawPath(path = foldCreasePath, color = RoyalRose, style = stroke)
    }
}

@Composable
private fun TargetPrecisionGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        drawCircle(
            color = tint,
            radius = 7.2f * sx,
            center = Offset(12f * sx, 12f * sy),
            style = stroke,
        )
        drawCircle(
            color = tint,
            radius = 2.0f * sx,
            center = Offset(12f * sx, 12f * sy),
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 2.2f * sy),
            end = Offset(12f * sx, 5.2f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 18.8f * sy),
            end = Offset(12f * sx, 21.8f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(2.2f * sx, 12f * sy),
            end = Offset(5.2f * sx, 12f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(18.8f * sx, 12f * sy),
            end = Offset(21.8f * sx, 12f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun OfflineShieldGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        val shieldPath = Path().apply {
            moveTo(12f * sx, 3.0f * sy)
            lineTo(19f * sx, 6.0f * sy)
            lineTo(19f * sx, 11.6f * sy)
            cubicTo(
                19f * sx, 16.4f * sy,
                16f * sx, 19.4f * sy,
                12f * sx, 21.2f * sy,
            )
            cubicTo(
                8f * sx, 19.4f * sy,
                5f * sx, 16.4f * sy,
                5f * sx, 11.6f * sy,
            )
            lineTo(5f * sx, 6.0f * sy)
            close()
        }

        val checkPath = Path().apply {
            moveTo(9.2f * sx, 12.2f * sy)
            lineTo(11.2f * sx, 14.2f * sy)
            lineTo(15.2f * sx, 10.0f * sy)
        }

        drawPath(path = shieldPath, color = tint, style = stroke)
        drawPath(path = checkPath, color = tint, style = stroke)
    }
}

@Composable
private fun DownwardCueGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        drawLine(
            color = tint,
            start = Offset(12f * sx, 5.0f * sy),
            end = Offset(12f * sx, 18.5f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )

        val chevronPath = Path().apply {
            moveTo(6.5f * sx, 13.5f * sy)
            lineTo(12f * sx, 19.0f * sy)
            lineTo(17.5f * sx, 13.5f * sy)
        }
        drawPath(path = chevronPath, color = tint, style = stroke)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PdfKnightTheme {
        HomeScreen(onPickPdfClick = {})
    }
}
