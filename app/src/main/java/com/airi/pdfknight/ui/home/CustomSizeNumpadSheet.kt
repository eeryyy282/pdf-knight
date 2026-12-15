package com.airi.pdfknight.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.CustomNumpadReducer
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.model.TargetSizeUnit
import com.airi.pdfknight.ui.theme.BodySansFontFamily
import com.airi.pdfknight.ui.theme.ChampagneTint
import com.airi.pdfknight.ui.theme.CrimsonError
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnChampagneTint
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SageSuccess
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import com.airi.pdfknight.ui.theme.withTabularNumerals

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomSizeNumpadSheet(
    initialInput: String,
    initialUnit: TargetSizeUnit,
    originalFileBytes: Long,
    onDismiss: () -> Unit,
    onApply: (String, TargetSizeUnit) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftInput by remember(initialInput) { mutableStateOf(initialInput) }
    var draftUnit by remember(initialUnit) { mutableStateOf(initialUnit) }
    val validation = CompressionViewModel.validateCustomSizeInput(draftInput, draftUnit)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SoftIvory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        CustomSizeNumpadContent(
            rawInput = draftInput,
            unit = draftUnit,
            originalFileBytes = originalFileBytes,
            draftTargetBytes = validation.targetBytes,
            draftError = validation.error,
            onDigitClick = { digit ->
                draftInput = CustomNumpadReducer.appendDigit(draftInput, digit)
            },
            onDecimalClick = {
                draftInput = CustomNumpadReducer.appendDecimalSeparator(draftInput)
            },
            onBackspaceClick = {
                draftInput = CustomNumpadReducer.backspace(draftInput)
            },
            onClearClick = {
                draftInput = CustomNumpadReducer.clear()
            },
            onUnitChanged = { newUnit ->
                draftUnit = newUnit
            },
            onApplyClick = {
                if (validation.targetBytes != null && validation.error == null) {
                    onApply(draftInput, draftUnit)
                    onDismiss()
                }
            },
        )
    }
}

@Composable
internal fun CustomSizeNumpadContent(
    rawInput: String,
    unit: TargetSizeUnit,
    originalFileBytes: Long,
    draftTargetBytes: Long?,
    draftError: CustomSizeError?,
    onDigitClick: (Char) -> Unit,
    onDecimalClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    onUnitChanged: (TargetSizeUnit) -> Unit,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val haptic = LocalHapticFeedback.current
    val canApply = draftTargetBytes != null && draftError == null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.label_custom_target_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepCharcoal,
            )

            NumpadUnitSegmentedPill(
                selectedUnit = unit,
                reducedMotion = reducedMotion,
                onUnitSelected = { selectedUnit ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUnitChanged(selectedUnit)
                },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = PdfKnightCardShape,
            color = WarmCream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    val isEmpty = rawInput.isEmpty()
                    Text(
                        text = if (isEmpty) "0" else rawInput,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = BodySansFontFamily,
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.Bold,
                        ).withTabularNumerals(),
                        color = if (isEmpty) WarmSlate.copy(alpha = 0.5f) else DeepCharcoal,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (unit == TargetSizeUnit.KB) R.string.unit_kb else R.string.unit_mb,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalRose,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                NumpadLiveStatusLine(
                    rawInput = rawInput,
                    originalFileBytes = originalFileBytes,
                    draftTargetBytes = draftTargetBytes,
                    draftError = draftError,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val digitRows = listOf(
                listOf('1', '2', '3'),
                listOf('4', '5', '6'),
                listOf('7', '8', '9'),
            )
            digitRows.forEach { rowDigits ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowDigits.forEach { digit ->
                        NumpadDigitKey(
                            label = digit.toString(),
                            reducedMotion = reducedMotion,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDigitClick(digit)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NumpadDigitKey(
                    label = ",",
                    reducedMotion = reducedMotion,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDecimalClick()
                    },
                    modifier = Modifier.weight(1f),
                )
                NumpadDigitKey(
                    label = "0",
                    reducedMotion = reducedMotion,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDigitClick('0')
                    },
                    modifier = Modifier.weight(1f),
                )
                NumpadBackspaceKey(
                    reducedMotion = reducedMotion,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackspaceClick()
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClearClick()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        KnightPrimaryButton(
            text = stringResource(R.string.btn_apply_custom_target),
            enabled = canApply,
            onClick = onApplyClick,
            leadingIcon = {
                CheckGlyph(
                    tint = if (canApply) OnRoyalRose else WarmSlate,
                    modifier = Modifier.size(18.dp),
                )
            },
        )
    }
}

@Composable
private fun NumpadUnitSegmentedPill(
    selectedUnit: TargetSizeUnit,
    reducedMotion: Boolean,
    onUnitSelected: (TargetSizeUnit) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WarmSand,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TargetSizeUnit.entries.forEach { entry ->
                val isSelected = selectedUnit == entry
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) RoyalRose else Color.Transparent,
                    animationSpec = tween(
                        durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
                        easing = FastOutSlowInEasing,
                    ),
                    label = "numpad_unit_bg",
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) OnRoyalRose else DeepCharcoal,
                    animationSpec = tween(
                        durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
                        easing = FastOutSlowInEasing,
                    ),
                    label = "numpad_unit_fg",
                )
                Surface(
                    onClick = { onUnitSelected(entry) },
                    shape = RoundedCornerShape(10.dp),
                    color = containerColor,
                    contentColor = textColor,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 52.dp)
                        .semantics {
                            selected = isSelected
                        },
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                if (entry == TargetSizeUnit.KB) R.string.unit_kb else R.string.unit_mb,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumpadLiveStatusLine(
    rawInput: String,
    originalFileBytes: Long,
    draftTargetBytes: Long?,
    draftError: CustomSizeError?,
) {
    when {
        rawInput.isNotEmpty() && draftError != null -> {
            Text(
                text = stringResource(draftError.toMessageRes()),
                style = MaterialTheme.typography.bodySmall,
                color = CrimsonError,
                textAlign = TextAlign.Center,
            )
        }
        draftTargetBytes != null && draftTargetBytes >= originalFileBytes -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ChampagneTint,
            ) {
                Text(
                    text = stringResource(R.string.notice_already_smaller),
                    style = MaterialTheme.typography.labelMedium,
                    color = OnChampagneTint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        draftTargetBytes != null -> {
            val savingsPercent = FileSizeFormatter.calculateSavingsPercent(
                originalBytes = originalFileBytes,
                compressedBytes = draftTargetBytes,
            )
            Text(
                text = stringResource(R.string.badge_estimated_savings, savingsPercent),
                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                color = SageSuccess,
                textAlign = TextAlign.Center,
            )
        }
        else -> {
            Text(
                text = stringResource(R.string.placeholder_custom_size),
                style = MaterialTheme.typography.bodySmall,
                color = WarmSlate,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NumpadDigitKey(
    label: String,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.95f else 1f,
        animationSpec = tween(
            durationMillis = 120,
            easing = FastOutSlowInEasing,
        ),
        label = "numpad_key_scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = PdfKnightButtonShape,
        color = WarmSand,
        contentColor = DeepCharcoal,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.withTabularNumerals(),
                color = DeepCharcoal,
            )
        }
    }
}

@Composable
private fun NumpadBackspaceKey(
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.95f else 1f,
        animationSpec = tween(
            durationMillis = 120,
            easing = FastOutSlowInEasing,
        ),
        label = "numpad_backspace_scale",
    )
    val backspaceCd = stringResource(R.string.cd_backspace)
    val clearAllLabel = stringResource(R.string.cd_clear_all)

    Surface(
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = PdfKnightButtonShape,
        color = WarmSand,
        contentColor = DeepCharcoal,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .combinedClickable(
                    interactionSource = interactionSource,
                    onClick = onClick,
                    onLongClick = onLongClick,
                    onLongClickLabel = clearAllLabel,
                )
                .semantics {
                    role = Role.Button
                    contentDescription = backspaceCd
                },
            contentAlignment = Alignment.Center,
        ) {
            BackspaceGlyph(
                tint = DeepCharcoal,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun BackspaceGlyph(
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
        val outline = Path().apply {
            moveTo(9.2f * sx, 5.5f * sy)
            lineTo(19.0f * sx, 5.5f * sy)
            quadraticTo(20.6f * sx, 5.5f * sy, 20.6f * sx, 7.1f * sy)
            lineTo(20.6f * sx, 16.9f * sy)
            quadraticTo(20.6f * sx, 18.5f * sy, 19.0f * sx, 18.5f * sy)
            lineTo(9.2f * sx, 18.5f * sy)
            lineTo(3.4f * sx, 12.0f * sy)
            close()
        }
        drawPath(path = outline, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(12.2f * sx, 9.5f * sy),
            end = Offset(16.8f * sx, 14.5f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(16.8f * sx, 9.5f * sy),
            end = Offset(12.2f * sx, 14.5f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun CheckGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val path = Path().apply {
            moveTo(5.0f * sx, 12.5f * sy)
            lineTo(9.8f * sx, 17.2f * sy)
            lineTo(19.0f * sx, 7.2f * sy)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Preview(name = "Custom Size Numpad", showBackground = true)
@Composable
private fun CustomSizeNumpadPreview() {
    PdfKnightTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
                .statusBarsPadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = SoftIvory,
                shadowElevation = 4.dp,
            ) {
                CustomSizeNumpadContent(
                    rawInput = "350",
                    unit = TargetSizeUnit.KB,
                    originalFileBytes = 2_450_000L,
                    draftTargetBytes = 350_000L,
                    draftError = null,
                    onDigitClick = {},
                    onDecimalClick = {},
                    onBackspaceClick = {},
                    onClearClick = {},
                    onUnitChanged = {},
                    onApplyClick = {},
                )
            }
        }
    }
}
