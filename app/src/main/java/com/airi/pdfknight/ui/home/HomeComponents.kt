package com.airi.pdfknight.ui.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.theme.CrimsonError
import com.airi.pdfknight.ui.theme.CrimsonTint
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled

@StringRes
internal fun CompressionUiError.toMessageRes(): Int = when (this) {
    CompressionUiError.ENCRYPTED_PDF -> R.string.error_encrypted_pdf
    CompressionUiError.INVALID_PDF -> R.string.error_invalid_pdf
    CompressionUiError.SAVE_FAILED -> R.string.error_save_failed
    CompressionUiError.SHARE_FAILED -> R.string.error_share_failed
    CompressionUiError.GENERIC -> R.string.error_generic
}

@StringRes
internal fun CustomSizeError.toMessageRes(): Int = when (this) {
    CustomSizeError.EMPTY -> R.string.error_custom_size_empty
    CustomSizeError.INVALID_NUMBER -> R.string.error_custom_size_invalid
    CustomSizeError.TOO_SMALL -> R.string.error_custom_size_too_small
    CustomSizeError.TOO_LARGE -> R.string.error_custom_size_too_large
}

@Composable
internal fun ErrorBannerCard(
    error: CompressionUiError,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissDescription = stringResource(R.string.cd_dismiss_error)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PdfKnightCardShape,
        color = CrimsonTint,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlertCircleGlyph(
                tint = CrimsonError,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(error.toMessageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = CrimsonError,
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onDismiss,
                shape = PdfKnightButtonShape,
                color = Color.Transparent,
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = dismissDescription
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CloseCrossGlyph(
                        tint = CrimsonError,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun KnightWatermarkFooter(
    textColor: Color = WarmSlate,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.watermark_footer),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
internal fun KnightPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isInteractive = enabled && !isLoading
    val targetScale = if (isPressed && isInteractive && !reducedMotion) {
        PdfKnightMotion.PRESS_SCALE_CARD
    } else {
        1f
    }
    val pressScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = PdfKnightMotion.tactileSpring(),
        label = "primary_button_press_scale",
    )

    val containerColor = if (enabled || isLoading) RoyalRose else WarmSand
    val contentColor = if (enabled || isLoading) OnRoyalRose else WarmSlate
    Surface(
        onClick = onClick,
        enabled = isInteractive,
        interactionSource = interactionSource,
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .graphicsLayer {
                if (!reducedMotion) {
                    scaleX = pressScale
                    scaleY = pressScale
                }
            },
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = if (isInteractive) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = OnRoyalRose,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun AlertCircleGlyph(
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
            radius = 8.5f * sx,
            center = Offset(12f * sx, 12f * sy),
            style = stroke,
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 8f * sy),
            end = Offset(12f * sx, 12.6f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = tint,
            radius = 1.0f * sx,
            center = Offset(12f * sx, 15.8f * sy),
        )
    }
}

@Composable
internal fun CloseCrossGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(6f * sx, 6f * sy),
            end = Offset(18f * sx, 18f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(18f * sx, 6f * sy),
            end = Offset(6f * sx, 18f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
