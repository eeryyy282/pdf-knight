package com.airi.pdfknight.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val PdfKnightCardShape = RoundedCornerShape(18.dp)
val PdfKnightPickerShape = RoundedCornerShape(24.dp)
val PdfKnightButtonShape = RoundedCornerShape(16.dp)
val PdfKnightChipShape = RoundedCornerShape(10.dp)

val PdfKnightShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = PdfKnightButtonShape,
    medium = PdfKnightCardShape,
    large = PdfKnightPickerShape,
    extraLarge = RoundedCornerShape(24.dp),
)

private val PdfKnightLightColorScheme = lightColorScheme(
    primary = RoyalRose,
    onPrimary = OnRoyalRose,
    primaryContainer = BlushContainer,
    onPrimaryContainer = OnBlushContainer,
    secondary = RoyalGold,
    onSecondary = SoftIvory,
    secondaryContainer = ChampagneTint,
    onSecondaryContainer = OnChampagneTint,
    tertiary = SageSuccess,
    onTertiary = SoftIvory,
    tertiaryContainer = SageTint,
    onTertiaryContainer = SageSuccess,
    background = WarmCream,
    onBackground = DeepCharcoal,
    surface = SoftIvory,
    onSurface = DeepCharcoal,
    surfaceVariant = BlushTint,
    onSurfaceVariant = WarmSlate,
    surfaceContainerLowest = SoftIvory,
    surfaceContainerLow = WarmCream,
    surfaceContainer = WarmSand,
    surfaceContainerHigh = BlushTint,
    surfaceContainerHighest = BlushContainer,
    outline = WarmBorder,
    outlineVariant = WarmBorder,
    error = CrimsonError,
    onError = SoftIvory,
    errorContainer = CrimsonTint,
    onErrorContainer = CrimsonError,
)

@Composable
fun PdfKnightTheme(
    dynamicColor: Boolean = false,
    lightSystemBars: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (dynamicColor && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)) {
        dynamicLightColorScheme(LocalContext.current)
    } else {
        PdfKnightLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = lightSystemBars
            insetsController.isAppearanceLightNavigationBars = lightSystemBars
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PdfKnightTypography,
        shapes = PdfKnightShapes,
        content = content,
    )
}
