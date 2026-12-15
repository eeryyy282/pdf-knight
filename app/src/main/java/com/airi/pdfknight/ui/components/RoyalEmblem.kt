package com.airi.pdfknight.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose

/**
 * Shared folded-corner PDF shield paired with the royal three-point crown.
 */
@Composable
fun RoyalShieldCrownEmblem(
    modifier: Modifier = Modifier,
    shieldFillColor: Color = Color.Transparent,
    shieldStrokeColor: Color = RoyalRose,
    crownColor: Color = RoyalGold,
    crownSettleProgress: Float = 1f,
    crownSettleTravel: Dp = 4.dp,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 48f
        val sy = size.height / 48f
        val crownOffsetY = -(1f - crownSettleProgress) * crownSettleTravel.toPx()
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
                color = crownColor,
                radius = 1.1f * sx,
                center = Offset(16.4f * sx, 8.2f * sy),
            )
            drawCircle(
                color = crownColor,
                radius = 1.25f * sx,
                center = Offset(24.0f * sx, 5.5f * sy),
            )
            drawCircle(
                color = crownColor,
                radius = 1.1f * sx,
                center = Offset(31.6f * sx, 8.2f * sy),
            )
            drawPath(path = crownBodyPath, color = crownColor)
            drawRoundRect(
                color = crownColor,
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
        drawPath(path = shieldOuterPath, color = shieldStrokeColor, style = stroke)
        drawPath(path = foldCreasePath, color = shieldStrokeColor, style = stroke)
    }
}
