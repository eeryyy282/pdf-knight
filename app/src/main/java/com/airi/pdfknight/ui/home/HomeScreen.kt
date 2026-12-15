package com.airi.pdfknight.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmBorder
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSlate

@Composable
fun HomeScreen(
    onPickPdfClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HomeTopBar() },
        bottomBar = { BottomPickActionDock(onPickPdfClick = onPickPdfClick) },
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
                DocumentPickerSurface(onClick = onPickPdfClick)

                Spacer(modifier = Modifier.height(16.dp))

                HomeFeatureInfoSurface()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            expandedHeight = 72.dp,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = WarmCream,
                titleContentColor = DeepCharcoal,
            ),
            title = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalShieldCrownEmblem(
                            modifier = Modifier.size(24.dp),
                            shieldFillColor = Color.Transparent,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                            ),
                            color = DeepCharcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
        )
        HorizontalDivider(thickness = 1.dp, color = WarmBorder)
    }
}

@Composable
private fun DocumentPickerSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = PdfKnightPickerShape,
        color = SoftIvory,
        border = BorderStroke(width = 1.dp, color = WarmBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color = BlushTint, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                RoyalShieldCrownEmblem(
                    modifier = Modifier.size(48.dp),
                    shieldFillColor = SoftIvory,
                )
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

            Text(
                text = stringResource(R.string.home_tap_to_select),
                style = MaterialTheme.typography.labelMedium,
                color = RoyalRose,
                textAlign = TextAlign.Center,
            )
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
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SoftIvory,
        modifier = modifier.fillMaxWidth(),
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
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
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
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 48f
        val sy = size.height / 48f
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

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PdfKnightTheme {
        HomeScreen(onPickPdfClick = {})
    }
}
