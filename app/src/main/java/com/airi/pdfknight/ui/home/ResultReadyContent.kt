package com.airi.pdfknight.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.model.CompressionStatus
import com.airi.pdfknight.ui.theme.AmberTint
import com.airi.pdfknight.ui.theme.AmberWarning
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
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
import com.airi.pdfknight.ui.theme.WarmBorder
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import com.airi.pdfknight.ui.theme.withTabularNumerals
import kotlin.math.roundToInt

@Composable
internal fun ResultReadyContent(
    state: CompressionUiState.ResultReady,
    onSavePdfClick: () -> Unit,
    onOpenPreviewClick: () -> Unit,
    onSharePdfClick: () -> Unit,
    onAdjustSettingsClick: () -> Unit,
    onCompressAnotherClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val skipMotion = reducedMotion || LocalInspectionMode.current
    val result = state.result
    val isBestEffort = result.status == CompressionStatus.BEST_EFFORT_OVER_TARGET

    val savingsPercent = FileSizeFormatter.calculateSavingsPercent(
        originalBytes = result.originalBytes,
        compressedBytes = result.compressedBytes,
    )

    val badgeStyle = when (result.status) {
        CompressionStatus.TEXT_PRESERVED -> StatusBadgeStyle(
            labelRes = R.string.badge_text_preserved,
            containerColor = SageTint,
            contentColor = SageSuccess,
        )
        CompressionStatus.ALREADY_WITHIN_TARGET -> StatusBadgeStyle(
            labelRes = R.string.badge_already_within_target,
            containerColor = SageTint,
            contentColor = SageSuccess,
        )
        CompressionStatus.RASTERIZED_EXACT,
        CompressionStatus.BEST_EFFORT_OVER_TARGET -> StatusBadgeStyle(
            labelRes = R.string.badge_rasterized_exact,
            containerColor = ChampagneTint,
            contentColor = OnChampagneTint,
        )
    }

    val titleRes = if (isBestEffort) {
        R.string.result_title_best_effort
    } else {
        R.string.result_title_success
    }

    val saveButtonLabelRes = if (state.hasSavedResult) {
        R.string.btn_save_pdf_again
    } else {
        R.string.btn_save_pdf
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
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
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ResultMascotMedallion(
                        isBestEffort = isBestEffort,
                        skipMotion = skipMotion,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepCharcoal,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = state.documentInfo.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = PdfKnightChipShape,
                            color = badgeStyle.containerColor,
                        ) {
                            Text(
                                text = stringResource(badgeStyle.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = badgeStyle.contentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }

                        when (state.exportState) {
                            ResultExportState.SAVED -> Surface(
                                shape = PdfKnightChipShape,
                                color = SageTint,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    CheckmarkGlyph(
                                        tint = SageSuccess,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.badge_result_saved),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SageSuccess,
                                    )
                                }
                            }
                            ResultExportState.SHARED_ONLY -> Surface(
                                shape = PdfKnightChipShape,
                                color = BlushTint,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    ShareNodesGlyph(
                                        tint = OnBlushContainer,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.badge_result_shared),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnBlushContainer,
                                    )
                                }
                            }
                            ResultExportState.UNSAVED -> Unit
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    VisualComparisonCard(
                        originalBytes = result.originalBytes,
                        compressedBytes = result.compressedBytes,
                        savingsPercent = savingsPercent,
                        isBestEffort = isBestEffort,
                        skipMotion = skipMotion,
                        resultKey = result.outputFile.absolutePath,
                    )

                    if (isBestEffort) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = PdfKnightButtonShape,
                            color = AmberTint,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                AlertCircleGlyph(
                                    tint = AmberWarning,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.warning_best_effort),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberWarning,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    KnightPrimaryButton(
                        text = stringResource(saveButtonLabelRes),
                        isLoading = state.isSaving,
                        onClick = onSavePdfClick,
                        leadingIcon = {
                            DownloadSaveGlyph(
                                tint = OnRoyalRose,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TonalActionButton(
                            text = stringResource(R.string.btn_preview_short),
                            containerColor = BlushContainer,
                            contentColor = OnBlushContainer,
                            reducedMotion = reducedMotion,
                            onClick = onOpenPreviewClick,
                            icon = {
                                EyePreviewGlyph(
                                    tint = OnBlushContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        TonalActionButton(
                            text = stringResource(R.string.btn_share_pdf),
                            containerColor = WarmSand,
                            contentColor = DeepCharcoal,
                            reducedMotion = reducedMotion,
                            onClick = onSharePdfClick,
                            icon = {
                                ShareNodesGlyph(
                                    tint = DeepCharcoal,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NextActionsSectionCard(
                reducedMotion = reducedMotion,
                onAdjustSettingsClick = onAdjustSettingsClick,
                onCompressAnotherClick = onCompressAnotherClick,
            )
        }
    }
}

@Composable
private fun ResultMascotMedallion(
    isBestEffort: Boolean,
    skipMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val entranceScale = remember(isBestEffort) {
        Animatable(if (skipMotion) 1f else 0.92f)
    }

    LaunchedEffect(isBestEffort, skipMotion) {
        if (skipMotion) {
            entranceScale.snapTo(1f)
        } else {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = PdfKnightMotion.gentleSpring(),
            )
        }
    }

    val floatDp = if (!skipMotion) {
        val transition = rememberInfiniteTransition(label = "result_gemooww_float")
        transition.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "result_float_y",
        ).value
    } else {
        0f
    }

    val outerRingColor = if (isBestEffort) AmberTint else SageTint
    val drawableRes = if (isBestEffort) R.drawable.gemooww_alert else R.drawable.gemooww_success

    Box(
        modifier = modifier
            .size(104.dp)
            .graphicsLayer {
                if (!skipMotion) {
                    scaleX = entranceScale.value
                    scaleY = entranceScale.value
                }
            }
            .background(color = outerRingColor, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(94.dp)
                .background(color = SoftIvory, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = stringResource(R.string.cd_gemooww_mascot),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(86.dp)
                    .graphicsLayer {
                        if (!skipMotion) {
                            translationY = floatDp.dp.toPx()
                        }
                    },
            )
        }
    }
}

@Composable
private fun VisualComparisonCard(
    originalBytes: Long,
    compressedBytes: Long,
    savingsPercent: Int,
    isBestEffort: Boolean,
    skipMotion: Boolean,
    resultKey: String,
    modifier: Modifier = Modifier,
) {
    val targetRatio = FileSizeFormatter
        .calculateCompressedRatio(originalBytes, compressedBytes)
        .coerceAtLeast(0.06f)

    var entered by remember(resultKey, compressedBytes) { mutableStateOf(skipMotion) }
    LaunchedEffect(resultKey, compressedBytes, skipMotion) {
        entered = true
    }

    val animatedRatio by animateFloatAsState(
        targetValue = if (entered || skipMotion) targetRatio else 1f,
        animationSpec = PdfKnightMotion.gentleSpring(),
        label = "comparison_bar_ratio",
    )

    val animatedSavings = remember(resultKey, savingsPercent) {
        Animatable(if (skipMotion) savingsPercent.toFloat() else 0f)
    }
    LaunchedEffect(resultKey, savingsPercent, skipMotion) {
        if (skipMotion) {
            animatedSavings.snapTo(savingsPercent.toFloat())
        } else {
            animatedSavings.animateTo(
                targetValue = savingsPercent.toFloat(),
                animationSpec = tween(
                    durationMillis = 480,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    val resultAccentColor = if (isBestEffort) AmberWarning else SageSuccess

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PdfKnightCardShape,
        color = WarmSand,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.label_before_size),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = FileSizeFormatter.formatBytes(originalBytes),
                        style = MaterialTheme.typography.titleLarge.withTabularNumerals(),
                        color = DeepCharcoal,
                    )
                }

                ArrowRightGlyph(
                    tint = WarmSlate,
                    modifier = Modifier.size(18.dp),
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.label_after_size),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = FileSizeFormatter.formatBytes(compressedBytes),
                        style = MaterialTheme.typography.titleLarge.withTabularNumerals(),
                        color = resultAccentColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_comparison_bar_caption),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmSlate,
                )

                if (savingsPercent > 0) {
                    val displaySavings = if (skipMotion) {
                        savingsPercent
                    } else {
                        animatedSavings.value.roundToInt()
                    }
                    Surface(
                        shape = PdfKnightChipShape,
                        color = SageTint,
                    ) {
                        Text(
                            text = stringResource(R.string.badge_savings_percent, displaySavings),
                            style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                            color = SageSuccess,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val displayedRatio = if (skipMotion) targetRatio else animatedRatio
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = WarmBorder,
                    cornerRadius = radius,
                )
                val fillWidth = (size.width * displayedRatio.coerceIn(0.06f, 1f))
                    .coerceAtLeast(size.height)
                drawRoundRect(
                    color = resultAccentColor,
                    size = Size(width = fillWidth, height = size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@Composable
private fun TonalActionButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetScale = if (isPressed && !reducedMotion) 0.98f else 1f
    val pressScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = PdfKnightMotion.tactileSpring(),
        label = "tonal_action_press_scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 50.dp)
            .graphicsLayer {
                if (!reducedMotion) {
                    scaleX = pressScale
                    scaleY = pressScale
                }
            },
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            icon()
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NextActionsSectionCard(
    reducedMotion: Boolean,
    onAdjustSettingsClick: () -> Unit,
    onCompressAnotherClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SoftIvory,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.label_next_actions_section),
                style = MaterialTheme.typography.labelMedium,
                color = WarmSlate,
                modifier = Modifier.padding(start = 10.dp, top = 2.dp, end = 10.dp, bottom = 6.dp),
            )

            NextActionRow(
                title = stringResource(R.string.btn_adjust_target),
                subtitle = stringResource(R.string.desc_adjust_target_action),
                iconContainerColor = BlushTint,
                reducedMotion = reducedMotion,
                onClick = onAdjustSettingsClick,
                icon = {
                    TuneSlidersGlyph(
                        tint = RoyalRose,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            NextActionRow(
                title = stringResource(R.string.btn_compress_another),
                subtitle = stringResource(R.string.desc_compress_another_action),
                iconContainerColor = WarmSand,
                reducedMotion = reducedMotion,
                onClick = onCompressAnotherClick,
                icon = {
                    NewFilePlusGlyph(
                        tint = RoyalGold,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun NextActionRow(
    title: String,
    subtitle: String,
    iconContainerColor: Color,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetScale = if (isPressed && !reducedMotion) PdfKnightMotion.PRESS_SCALE_CARD else 1f
    val pressScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = PdfKnightMotion.tactileSpring(),
        label = "next_action_row_press_scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .graphicsLayer {
                if (!reducedMotion) {
                    scaleX = pressScale
                    scaleY = pressScale
                }
            },
        shape = PdfKnightButtonShape,
        color = Color.Transparent,
        contentColor = DeepCharcoal,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color = iconContainerColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepCharcoal,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSlate,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            ChevronRightGlyph(
                tint = WarmSlate,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ArrowRightGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(4f * sx, 12f * sy),
            end = Offset(19f * sx, 12f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(14f * sx, 7f * sy),
            end = Offset(19f * sx, 12f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(14f * sx, 17f * sy),
            end = Offset(19f * sx, 12f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun CheckmarkGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val path = Path().apply {
            moveTo(5.2f * sx, 12.6f * sy)
            lineTo(10.0f * sx, 17.4f * sy)
            lineTo(19.0f * sx, 7.6f * sy)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun DownloadSaveGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.9.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 4.2f * sy),
            end = Offset(12f * sx, 15.2f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        val arrowHead = Path().apply {
            moveTo(7.5f * sx, 11.0f * sy)
            lineTo(12f * sx, 15.5f * sy)
            lineTo(16.5f * sx, 11.0f * sy)
        }
        drawPath(path = arrowHead, color = tint, style = stroke)
        val tray = Path().apply {
            moveTo(4.5f * sx, 15.5f * sy)
            lineTo(4.5f * sx, 18.8f * sy)
            lineTo(19.5f * sx, 18.8f * sy)
            lineTo(19.5f * sx, 15.5f * sy)
        }
        drawPath(path = tray, color = tint, style = stroke)
    }
}

@Composable
private fun EyePreviewGlyph(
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
        val eyePath = Path().apply {
            moveTo(2.5f * sx, 12f * sy)
            cubicTo(
                5.4f * sx, 6.8f * sy,
                9.0f * sx, 5.2f * sy,
                12f * sx, 5.2f * sy,
            )
            cubicTo(
                15.0f * sx, 5.2f * sy,
                18.6f * sx, 6.8f * sy,
                21.5f * sx, 12f * sy,
            )
            cubicTo(
                18.6f * sx, 17.2f * sy,
                15.0f * sx, 18.8f * sy,
                12f * sx, 18.8f * sy,
            )
            cubicTo(
                9.0f * sx, 18.8f * sy,
                5.4f * sx, 17.2f * sy,
                2.5f * sx, 12f * sy,
            )
            close()
        }
        drawPath(path = eyePath, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = 2.8f * sx,
            center = Offset(12f * sx, 12f * sy),
            style = stroke,
        )
    }
}

@Composable
private fun ShareNodesGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.85.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawCircle(
            color = tint,
            radius = 2.6f * sx,
            center = Offset(17.5f * sx, 5.5f * sy),
            style = stroke,
        )
        drawCircle(
            color = tint,
            radius = 2.6f * sx,
            center = Offset(6.5f * sx, 12.0f * sy),
            style = stroke,
        )
        drawCircle(
            color = tint,
            radius = 2.6f * sx,
            center = Offset(17.5f * sx, 18.5f * sy),
            style = stroke,
        )
        drawLine(
            color = tint,
            start = Offset(8.8f * sx, 10.6f * sy),
            end = Offset(15.2f * sx, 6.9f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(8.8f * sx, 13.4f * sy),
            end = Offset(15.2f * sx, 17.1f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun TuneSlidersGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.85.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = tint,
            start = Offset(4f * sx, 8f * sy),
            end = Offset(6.6f * sx, 8f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(11.4f * sx, 8f * sy),
            end = Offset(20f * sx, 8f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = tint,
            radius = 2.3f * sx,
            center = Offset(9f * sx, 8f * sy),
            style = stroke,
        )
        drawLine(
            color = tint,
            start = Offset(4f * sx, 16f * sy),
            end = Offset(12.6f * sx, 16f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(17.4f * sx, 16f * sy),
            end = Offset(20f * sx, 16f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = tint,
            radius = 2.3f * sx,
            center = Offset(15f * sx, 16f * sy),
            style = stroke,
        )
    }
}

@Composable
private fun NewFilePlusGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.85.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val documentPath = Path().apply {
            moveTo(6.0f * sx, 4.8f * sy)
            quadraticTo(6.0f * sx, 3.2f * sy, 7.6f * sx, 3.2f * sy)
            lineTo(14.2f * sx, 3.2f * sy)
            lineTo(18.0f * sx, 7.0f * sy)
            lineTo(18.0f * sx, 19.2f * sy)
            quadraticTo(18.0f * sx, 20.8f * sy, 16.4f * sx, 20.8f * sy)
            lineTo(7.6f * sx, 20.8f * sy)
            quadraticTo(6.0f * sx, 20.8f * sy, 6.0f * sx, 19.2f * sy)
            close()
        }
        val foldPath = Path().apply {
            moveTo(14.2f * sx, 3.2f * sy)
            lineTo(14.2f * sx, 5.8f * sy)
            quadraticTo(14.2f * sx, 7.0f * sy, 15.4f * sx, 7.0f * sy)
            lineTo(18.0f * sx, 7.0f * sy)
        }
        drawPath(path = documentPath, color = tint, style = stroke)
        drawPath(path = foldPath, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(12f * sx, 10.5f * sy),
            end = Offset(12f * sx, 16.5f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(9f * sx, 13.5f * sy),
            end = Offset(15f * sx, 13.5f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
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
        val path = Path().apply {
            moveTo(9.2f * sx, 6.5f * sy)
            lineTo(14.8f * sx, 12.0f * sy)
            lineTo(9.2f * sx, 17.5f * sy)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.9.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

private data class StatusBadgeStyle(
    val labelRes: Int,
    val containerColor: Color,
    val contentColor: Color,
)
