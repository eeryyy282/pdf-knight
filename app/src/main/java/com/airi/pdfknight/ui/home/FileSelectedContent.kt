package com.airi.pdfknight.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.compression.TargetSizePolicy
import com.airi.pdfknight.domain.model.TargetSizeUnit
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.BodySansFontFamily
import com.airi.pdfknight.ui.theme.ChampagneTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.OnChampagneTint
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SageSuccess
import com.airi.pdfknight.ui.theme.SageTint
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import com.airi.pdfknight.ui.theme.withTabularNumerals

@Composable
internal fun FileSelectedContent(
    state: CompressionUiState.FileSelected,
    onChangeFileClick: () -> Unit,
    onPresetSelected: (Int) -> Unit,
    onApplyCustomTarget: (String, TargetSizeUnit) -> Unit,
    onGrayscaleChanged: (Boolean) -> Unit,
    onStartCompressionClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    var showNumpadSheet by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.error != null) {
                ErrorBannerCard(
                    error = state.error,
                    onDismiss = onDismissError,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            SelectedDocumentHeaderCard(
                displayName = state.documentInfo.displayName,
                sizeBytes = state.documentInfo.sizeBytes,
                pageCount = state.documentInfo.pageCount,
                reducedMotion = reducedMotion,
                onChangeFileClick = onChangeFileClick,
            )

            Spacer(modifier = Modifier.height(6.dp))

            TargetSetupCard(
                state = state,
                reducedMotion = reducedMotion,
                onPresetSelected = onPresetSelected,
                onOpenNumpadClick = { showNumpadSheet = true },
            )

            Spacer(modifier = Modifier.height(6.dp))

            GrayscaleOptionCard(
                grayscaleEnabled = state.grayscaleEnabled,
                reducedMotion = reducedMotion,
                onGrayscaleChanged = onGrayscaleChanged,
            )

            Spacer(modifier = Modifier.height(10.dp))

            KnightPrimaryButton(
                text = stringResource(R.string.btn_compress_now),
                enabled = state.canStartCompression,
                onClick = onStartCompressionClick,
                leadingIcon = {
                    CompressSparkleGlyph(
                        tint = if (state.canStartCompression) OnRoyalRose else WarmSlate,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (showNumpadSheet) {
        CustomSizeNumpadSheet(
            initialInput = state.customInput,
            initialUnit = state.customUnit,
            originalFileBytes = state.documentInfo.sizeBytes,
            onDismiss = { showNumpadSheet = false },
            onApply = onApplyCustomTarget,
        )
    }
}

@Composable
private fun SelectedDocumentHeaderCard(
    displayName: String,
    sizeBytes: Long,
    pageCount: Int,
    reducedMotion: Boolean,
    onChangeFileClick: () -> Unit,
) {
    val idleMotionActive = !reducedMotion && !LocalInspectionMode.current
    val floatDp: State<Float> = if (idleMotionActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "setup_gemooww_float")
        infiniteTransition.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "setup_float_dp",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PdfKnightPickerShape,
        color = SoftIvory,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(color = BlushTint, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(color = SoftIvory, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.gemooww_setup),
                        contentDescription = stringResource(R.string.cd_gemooww_mascot),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(50.dp)
                            .graphicsLayer {
                                if (idleMotionActive) {
                                    translationY = floatDp.value.dp.toPx()
                                }
                            },
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepCharcoal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.meta_file_summary,
                        FileSizeFormatter.formatBytes(sizeBytes),
                        pageCount,
                    ),
                    style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                    color = WarmSlate,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                onClick = onChangeFileClick,
                shape = PdfKnightChipShape,
                color = WarmSand,
                contentColor = DeepCharcoal,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SwapDocumentGlyph(
                        tint = DeepCharcoal,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.btn_change_short),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetSetupCard(
    state: CompressionUiState.FileSelected,
    reducedMotion: Boolean,
    onPresetSelected: (Int) -> Unit,
    onOpenNumpadClick: () -> Unit,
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
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.label_target_size),
                style = MaterialTheme.typography.titleMedium,
                color = DeepCharcoal,
            )

            Spacer(modifier = Modifier.height(4.dp))

            TargetHeroReadoutBanner(
                originalBytes = state.documentInfo.sizeBytes,
                resolvedTargetBytes = state.resolvedTargetBytes,
                isAlreadyWithinTarget = state.isAlreadyWithinTarget,
                reducedMotion = reducedMotion,
                onClick = onOpenNumpadClick,
            )

            Spacer(modifier = Modifier.height(6.dp))

            val presetRows = TargetSizePolicy.PRESET_KB_VALUES.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                presetRows.forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowPresets.forEach { presetKb ->
                            val isSelected = !state.isCustomTarget && state.selectedPresetKb == presetKb
                            PresetGridTile(
                                label = stringResource(presetLabelRes(presetKb)),
                                isSelected = isSelected,
                                reducedMotion = reducedMotion,
                                onClick = { onPresetSelected(presetKb) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTargetTriggerRow(
                isCustomTarget = state.isCustomTarget,
                resolvedTargetBytes = state.resolvedTargetBytes,
                reducedMotion = reducedMotion,
                onClick = onOpenNumpadClick,
            )
        }
    }
}

@Composable
private fun TargetHeroReadoutBanner(
    originalBytes: Long,
    resolvedTargetBytes: Long?,
    isAlreadyWithinTarget: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val editCd = stringResource(R.string.cd_edit_custom_size)
    val formattedTarget = if (resolvedTargetBytes != null) {
        FileSizeFormatter.formatBytes(resolvedTargetBytes)
    } else {
        "—"
    }

    Surface(
        onClick = onClick,
        shape = PdfKnightCardShape,
        color = WarmCream,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = editCd },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_selected_target_caption),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate,
                )
                KeypadGridBadgeGlyph(
                    badgeColor = BlushTint,
                    glyphColor = RoyalRose,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = formattedTarget,
                    transitionSpec = {
                        if (reducedMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                slideInVertically(tween(200, easing = FastOutSlowInEasing)) { it / 3 }) togetherWith
                                fadeOut(tween(140, easing = FastOutSlowInEasing))
                        }
                    },
                    label = "hero_target_value_transition",
                ) { targetLabel ->
                    Text(
                        text = targetLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = BodySansFontFamily,
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold,
                        ).withTabularNumerals(),
                        color = DeepCharcoal,
                        maxLines = 2,
                    )
                }

                if (isAlreadyWithinTarget) {
                    Surface(
                        shape = PdfKnightChipShape,
                        color = ChampagneTint,
                    ) {
                        Text(
                            text = stringResource(R.string.notice_already_smaller),
                            style = MaterialTheme.typography.labelMedium,
                            color = OnChampagneTint,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                } else if (resolvedTargetBytes != null) {
                    val savingsPercent = FileSizeFormatter.calculateSavingsPercent(
                        originalBytes = originalBytes,
                        compressedBytes = resolvedTargetBytes,
                    )
                    Surface(
                        shape = PdfKnightChipShape,
                        color = SageTint,
                    ) {
                        Text(
                            text = stringResource(R.string.badge_estimated_savings, savingsPercent),
                            style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                            color = SageSuccess,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetGridTile(
    label: String,
    isSelected: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.97f else 1f,
        animationSpec = tween(
            durationMillis = PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "preset_tile_scale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) BlushContainer else WarmSand,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "preset_tile_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) OnBlushContainer else DeepCharcoal,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "preset_tile_content",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
        border = if (isSelected) BorderStroke(1.5.dp, RoyalRose) else null,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { selected = isSelected },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.withTabularNumerals(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(6.dp))
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = RoyalRose)
                }
            }
        }
    }
}

@Composable
private fun CustomTargetTriggerRow(
    isCustomTarget: Boolean,
    resolvedTargetBytes: Long?,
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isCustomTarget) BlushContainer else WarmSand,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "custom_trigger_bg",
    )
    val titleColor = if (isCustomTarget) OnBlushContainer else DeepCharcoal
    val iconColor = if (isCustomTarget) RoyalRose else WarmSlate
    val subtitle = if (isCustomTarget && resolvedTargetBytes != null) {
        val activeSize = FileSizeFormatter.formatBytes(resolvedTargetBytes)
        "$activeSize · ${stringResource(R.string.label_custom_target_active_hint)}"
    } else {
        stringResource(R.string.label_custom_target_subtitle)
    }

    Surface(
        onClick = onClick,
        shape = PdfKnightButtonShape,
        color = containerColor,
        border = if (isCustomTarget) BorderStroke(1.5.dp, RoyalRose) else null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .semantics { selected = isCustomTarget },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeypadGridGlyph(
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_custom_target_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                    color = if (isCustomTarget) OnBlushContainer else WarmSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ChevronRightGlyph(
                tint = iconColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun GrayscaleOptionCard(
    grayscaleEnabled: Boolean,
    reducedMotion: Boolean,
    onGrayscaleChanged: (Boolean) -> Unit,
) {
    val cardShape = RoundedCornerShape(20.dp)
    val trackColor by animateColorAsState(
        targetValue = if (grayscaleEnabled) RoyalRose else WarmSlate,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "grayscale_track_color",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (grayscaleEnabled) 36.dp else 16.dp,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "grayscale_thumb_offset",
    )
    val thumbRadius by animateDpAsState(
        targetValue = if (grayscaleEnabled) 12.dp else 8.dp,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "grayscale_thumb_radius",
    )

    Surface(
        onClick = { onGrayscaleChanged(!grayscaleEnabled) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                toggleableState = if (grayscaleEnabled) {
                    ToggleableState.On
                } else {
                    ToggleableState.Off
                }
            },
        shape = cardShape,
        color = SoftIvory,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ContrastCircleGlyph(
                tint = RoyalGold,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_grayscale_toggle),
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepCharcoal,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.desc_grayscale_toggle),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSlate,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Canvas(modifier = Modifier.size(width = 52.dp, height = 32.dp)) {
                val cornerPx = size.height / 2f
                drawRoundRect(
                    color = trackColor,
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                )
                drawCircle(
                    color = SoftIvory,
                    radius = thumbRadius.toPx(),
                    center = Offset(thumbOffset.toPx(), size.height / 2f),
                )
            }
        }
    }
}

@Composable
private fun SwapDocumentGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.85.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = tint,
            start = Offset(4.5f * sx, 8.0f * sy),
            end = Offset(19.5f * sx, 8.0f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val topArrow = Path().apply {
            moveTo(15.5f * sx, 4.5f * sy)
            lineTo(19.5f * sx, 8.0f * sy)
            lineTo(15.5f * sx, 11.5f * sy)
        }
        drawPath(path = topArrow, color = tint, style = stroke)

        drawLine(
            color = tint,
            start = Offset(19.5f * sx, 16.0f * sy),
            end = Offset(4.5f * sx, 16.0f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val bottomArrow = Path().apply {
            moveTo(8.5f * sx, 12.5f * sy)
            lineTo(4.5f * sx, 16.0f * sy)
            lineTo(8.5f * sx, 19.5f * sy)
        }
        drawPath(path = bottomArrow, color = tint, style = stroke)
    }
}

@Composable
private fun KeypadGridBadgeGlyph(
    badgeColor: Color,
    glyphColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(color = badgeColor)
        val iconSize = size.width * 0.50f
        val offset = (size.width - iconSize) / 2f
        val sx = iconSize / 24f
        val sy = iconSize / 24f
        val cellSize = Size(4.2f * sx, 4.2f * sy)
        val corner = CornerRadius(1.2f * sx, 1.2f * sy)
        val coords = listOf(4.2f, 9.9f, 15.6f)
        for (y in coords) {
            for (x in coords) {
                drawRoundRect(
                    color = glyphColor,
                    topLeft = Offset(offset + (x * sx), offset + (y * sy)),
                    size = cellSize,
                    cornerRadius = corner,
                )
            }
        }
    }
}

@Composable
private fun KeypadGridGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val cellSize = Size(4.2f * sx, 4.2f * sy)
        val corner = CornerRadius(1.2f * sx, 1.2f * sy)
        val coords = listOf(4.2f, 9.9f, 15.6f)
        for (y in coords) {
            for (x in coords) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(x * sx, y * sy),
                    size = cellSize,
                    cornerRadius = corner,
                )
            }
        }
    }
}

@Composable
private fun ChevronRightGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val path = Path().apply {
            moveTo(9.0f * sx, 6.0f * sy)
            lineTo(15.0f * sx, 12.0f * sy)
            lineTo(9.0f * sx, 18.0f * sy)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
private fun ContrastCircleGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val radius = 8.5f * sx
        val center = Offset(12f * sx, 12f * sy)
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = 1.85.dp.toPx()),
        )
        drawArc(
            color = tint,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
    }
}

@Composable
private fun CompressSparkleGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.9.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val topLeftArrow = Path().apply {
            moveTo(4.0f * sx, 9.0f * sy)
            lineTo(9.0f * sx, 9.0f * sy)
            lineTo(9.0f * sx, 4.0f * sy)
        }
        val bottomRightArrow = Path().apply {
            moveTo(20.0f * sx, 15.0f * sy)
            lineTo(15.0f * sx, 15.0f * sy)
            lineTo(15.0f * sx, 20.0f * sy)
        }
        drawPath(path = topLeftArrow, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(4.0f * sx, 4.0f * sy),
            end = Offset(9.0f * sx, 9.0f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawPath(path = bottomRightArrow, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(20.0f * sx, 20.0f * sy),
            end = Offset(15.0f * sx, 15.0f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

private fun presetLabelRes(presetKb: Int): Int = when (presetKb) {
    200 -> R.string.home_preset_200kb
    500 -> R.string.home_preset_500kb
    1000 -> R.string.home_preset_1mb
    2000 -> R.string.home_preset_2mb
    else -> R.string.home_preset_500kb
}
