package com.airi.pdfknight.ui.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.airi.pdfknight.ui.theme.ChampagneTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.OnChampagneTint
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SageSuccess
import com.airi.pdfknight.ui.theme.SageTint
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.withTabularNumerals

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
    val result = state.result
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.result_title_success),
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepCharcoal,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = state.documentInfo.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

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

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = PdfKnightButtonShape,
                        color = WarmSand,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.label_before_size),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = FileSizeFormatter.formatBytes(result.originalBytes),
                                        style = MaterialTheme.typography.titleLarge.withTabularNumerals(),
                                        color = DeepCharcoal,
                                    )
                                }

                                ArrowRightGlyph(
                                    tint = WarmSlate,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .size(20.dp),
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End,
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_after_size),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = FileSizeFormatter.formatBytes(result.compressedBytes),
                                        style = MaterialTheme.typography.titleLarge.withTabularNumerals(),
                                        color = if (result.status == CompressionStatus.BEST_EFFORT_OVER_TARGET) {
                                            AmberWarning
                                        } else {
                                            SageSuccess
                                        },
                                    )
                                }
                            }

                            if (savingsPercent > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = PdfKnightChipShape,
                                    color = SageTint,
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.badge_savings_percent,
                                            savingsPercent,
                                        ),
                                        style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                                        color = SageSuccess,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 4.dp,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    if (result.status == CompressionStatus.BEST_EFFORT_OVER_TARGET) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = PdfKnightButtonShape,
                            color = AmberTint,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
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

                    Spacer(modifier = Modifier.height(16.dp))

                    KnightPrimaryButton(
                        text = stringResource(R.string.btn_save_pdf),
                        isLoading = state.isSaving,
                        onClick = onSavePdfClick,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TonalActionButton(
                            text = stringResource(R.string.btn_preview),
                            containerColor = BlushContainer,
                            contentColor = OnBlushContainer,
                            onClick = onOpenPreviewClick,
                            modifier = Modifier.weight(1f),
                        )
                        TonalActionButton(
                            text = stringResource(R.string.btn_share_pdf),
                            containerColor = WarmSand,
                            contentColor = DeepCharcoal,
                            onClick = onSharePdfClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onAdjustSettingsClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.btn_adjust_target),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalRose,
                    )
                }

                TextButton(
                    onClick = onCompressAnotherClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.btn_compress_another),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmSlate,
                    )
                }
            }
        }
    }
}

@Composable
private fun TonalActionButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

private data class StatusBadgeStyle(
    val labelRes: Int,
    val containerColor: Color,
    val contentColor: Color,
)

