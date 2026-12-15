package com.airi.pdfknight.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate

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
    val containerColor = if (enabled || isLoading) RoyalRose else WarmSand
    val contentColor = if (enabled || isLoading) OnRoyalRose else WarmSlate
    Surface(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = if (enabled && !isLoading) 2.dp else 0.dp,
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

@Composable
internal fun PdfDocumentGlyph(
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
            start = Offset(9.2f * sx, 12.2f * sy),
            end = Offset(14.8f * sx, 12.2f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(9.2f * sx, 15.8f * sy),
            end = Offset(13.2f * sx, 15.8f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}
