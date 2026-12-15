package com.airi.pdfknight.ui.home

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.compression.FileSizeFormatter
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.ui.components.RoyalShieldCrownEmblem
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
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
    val floatActive = !reducedMotion && !LocalInspectionMode.current
    val floatDp: State<Float> = if (floatActive) {
        val transition = rememberInfiniteTransition(label = "compressing_emblem_float")
        transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compressing_float_y",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val stageCopyRes = when (state.stage) {
        CompressionStage.VALIDATING -> R.string.status_validating_pdf
        CompressionStage.STAGE_1_SMART_OPTIMIZATION -> R.string.status_compressing_stage1
        CompressionStage.STAGE_2_RASTER_FALLBACK -> R.string.status_compressing_stage2
    }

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
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(color = BlushTint, shape = CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        RoyalShieldCrownEmblem(
                            modifier = Modifier
                                .size(52.dp)
                                .graphicsLayer {
                                    if (floatActive) {
                                        translationY = floatDp.value.dp.toPx()
                                    }
                                },
                            shieldFillColor = SoftIvory,
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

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

                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = RoyalRose,
                        trackColor = BlushContainer,
                        strokeCap = StrokeCap.Round,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(stageCopyRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        onClick = onCancelClick,
                        modifier = Modifier
                            .widthIn(max = 240.dp)
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = PdfKnightButtonShape,
                        color = WarmSand,
                        contentColor = DeepCharcoal,
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.btn_cancel),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
