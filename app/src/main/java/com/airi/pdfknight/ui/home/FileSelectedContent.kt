package com.airi.pdfknight.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.compression.TargetSizePolicy
import com.airi.pdfknight.domain.model.TargetSizeUnit
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.ChampagneTint
import com.airi.pdfknight.ui.theme.CrimsonError
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.OnChampagneTint
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmBorder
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
    onCustomModeSelected: () -> Unit,
    onCustomInputChanged: (String) -> Unit,
    onCustomUnitChanged: (TargetSizeUnit) -> Unit,
    onToggleAdvancedOptions: () -> Unit,
    onGrayscaleChanged: (Boolean) -> Unit,
    onStartCompressionClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val focusManager = LocalFocusManager.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.error != null) {
                ErrorBannerCard(
                    error = state.error,
                    onDismiss = onDismissError,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            SelectedDocumentSummaryCard(
                displayName = state.documentInfo.displayName,
                sizeBytes = state.documentInfo.sizeBytes,
                pageCount = state.documentInfo.pageCount,
                onChangeFileClick = onChangeFileClick,
            )

            Spacer(modifier = Modifier.height(16.dp))

            TargetSetupCard(
                state = state,
                reducedMotion = reducedMotion,
                onPresetSelected = { kb ->
                    focusManager.clearFocus()
                    onPresetSelected(kb)
                },
                onCustomModeSelected = onCustomModeSelected,
                onCustomInputChanged = onCustomInputChanged,
                onCustomUnitChanged = onCustomUnitChanged,
                onToggleAdvancedOptions = onToggleAdvancedOptions,
                onGrayscaleChanged = onGrayscaleChanged,
                onDoneImeAction = { focusManager.clearFocus() },
            )

            Spacer(modifier = Modifier.height(20.dp))

            KnightPrimaryButton(
                text = stringResource(R.string.btn_compress_now),
                enabled = state.canStartCompression,
                onClick = {
                    focusManager.clearFocus()
                    onStartCompressionClick()
                },
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SelectedDocumentSummaryCard(
    displayName: String,
    sizeBytes: Long,
    pageCount: Int,
    onChangeFileClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PdfKnightPickerShape,
        color = SoftIvory,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color = BlushTint, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                PdfDocumentGlyph(
                    tint = RoyalRose,
                    modifier = Modifier.size(22.dp),
                )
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

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                onClick = onChangeFileClick,
                shape = PdfKnightChipShape,
                color = WarmSand,
                contentColor = DeepCharcoal,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.btn_change_pdf),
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
    onCustomModeSelected: () -> Unit,
    onCustomInputChanged: (String) -> Unit,
    onCustomUnitChanged: (TargetSizeUnit) -> Unit,
    onToggleAdvancedOptions: () -> Unit,
    onGrayscaleChanged: (Boolean) -> Unit,
    onDoneImeAction: () -> Unit,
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
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(R.string.label_target_size),
                style = MaterialTheme.typography.titleMedium,
                color = DeepCharcoal,
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TargetSizePolicy.PRESET_KB_VALUES.forEach { presetKb ->
                    val isSelected = !state.isCustomTarget && state.selectedPresetKb == presetKb
                    SelectableTargetChip(
                        label = stringResource(presetLabelRes(presetKb)),
                        isSelected = isSelected,
                        onClick = { onPresetSelected(presetKb) },
                    )
                }

                SelectableTargetChip(
                    label = stringResource(R.string.label_target_custom_chip),
                    isSelected = state.isCustomTarget,
                    onClick = onCustomModeSelected,
                )
            }

            AnimatedVisibility(visible = state.isCustomTarget) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.label_custom_size),
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepCharcoal,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = state.customInput,
                            onValueChange = onCustomInputChanged,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            isError = state.customSizeError != null,
                            textStyle = MaterialTheme.typography.bodyLarge.withTabularNumerals(),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_custom_size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmSlate,
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onDoneImeAction() },
                            ),
                            shape = PdfKnightButtonShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = RoyalRose,
                                unfocusedBorderColor = WarmBorder,
                                errorBorderColor = CrimsonError,
                                focusedContainerColor = WarmCream,
                                unfocusedContainerColor = WarmCream,
                                errorContainerColor = WarmCream,
                                cursorColor = RoyalRose,
                            ),
                        )

                        UnitTogglePill(
                            label = stringResource(R.string.unit_kb),
                            isSelected = state.customUnit == TargetSizeUnit.KB,
                            onClick = { onCustomUnitChanged(TargetSizeUnit.KB) },
                        )

                        UnitTogglePill(
                            label = stringResource(R.string.unit_mb),
                            isSelected = state.customUnit == TargetSizeUnit.MB,
                            onClick = { onCustomUnitChanged(TargetSizeUnit.MB) },
                        )
                    }

                    if (state.customSizeError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(state.customSizeError.toMessageRes()),
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AdvancedOptionsPanel(
                expanded = state.advancedExpanded,
                grayscaleEnabled = state.grayscaleEnabled,
                reducedMotion = reducedMotion,
                onToggleExpanded = onToggleAdvancedOptions,
                onGrayscaleChanged = onGrayscaleChanged,
            )

            if (state.isAlreadyWithinTarget) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PdfKnightButtonShape,
                    color = ChampagneTint,
                ) {
                    Text(
                        text = stringResource(R.string.notice_already_smaller),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnChampagneTint,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableTargetChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = PdfKnightChipShape,
        color = if (isSelected) BlushContainer else WarmSand,
        contentColor = if (isSelected) OnBlushContainer else DeepCharcoal,
        border = if (isSelected) BorderStroke(1.5.dp, RoyalRose) else null,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { selected = isSelected },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UnitTogglePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = PdfKnightChipShape,
        color = if (isSelected) BlushContainer else WarmSand,
        contentColor = if (isSelected) OnBlushContainer else DeepCharcoal,
        border = if (isSelected) BorderStroke(1.5.dp, RoyalRose) else null,
        modifier = Modifier
            .heightIn(min = 52.dp)
            .semantics { selected = isSelected },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun AdvancedOptionsPanel(
    expanded: Boolean,
    grayscaleEnabled: Boolean,
    reducedMotion: Boolean,
    onToggleExpanded: () -> Unit,
    onGrayscaleChanged: (Boolean) -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "advanced_chevron_rotation",
    )

    val stateLabel = if (expanded) {
        stringResource(R.string.label_grayscale_toggle)
    } else {
        stringResource(R.string.label_advanced_options)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PdfKnightButtonShape),
        shape = PdfKnightButtonShape,
        color = WarmSand,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggleExpanded)
                    .semantics { stateDescription = stateLabel }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_advanced_options),
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepCharcoal,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier.size(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ChevronDownGlyph(
                        tint = WarmSlate,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation },
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                    Switch(
                        checked = grayscaleEnabled,
                        onCheckedChange = onGrayscaleChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SoftIvory,
                            checkedTrackColor = RoyalRose,
                            uncheckedThumbColor = SoftIvory,
                            uncheckedTrackColor = WarmSlate,
                            uncheckedBorderColor = Color.Transparent,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChevronDownGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(6f * sx, 9f * sy),
            end = Offset(12f * sx, 15f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 15f * sy),
            end = Offset(18f * sx, 9f * sy),
            strokeWidth = strokeWidth,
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
