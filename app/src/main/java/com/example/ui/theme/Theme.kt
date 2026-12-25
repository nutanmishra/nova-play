package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NovaDarkColorScheme = darkColorScheme(
    primary = CoralFlare,
    onPrimary = Color.White,
    primaryContainer = CoralFlareContainer,
    onPrimaryContainer = CoralFlareLight,
    secondary = ElectricIndigo,
    onSecondary = Color.White,
    secondaryContainer = ElectricIndigoContainer,
    onSecondaryContainer = Color(0xFFD5DAFF),
    tertiary = SunsetAmber,
    onTertiary = Color(0xFF1F1400),
    tertiaryContainer = SunsetAmberContainer,
    onTertiaryContainer = Color(0xFFFFD98A),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
)

private val NovaLightColorScheme = lightColorScheme(
    primary = CoralFlare,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD2),
    onPrimaryContainer = Color(0xFF3E0A00),
    secondary = Color(0xFF4A57D6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E3FF),
    onSecondaryContainer = Color(0xFF0A1466),
    tertiary = Color(0xFFB57200),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE0A3),
    onTertiaryContainer = Color(0xFF3A2200),
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFD0D5E2),
    outlineVariant = Color(0xFFE4E7F0),
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NovaPlayTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NovaDarkColorScheme else NovaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = NovaShapes,
        content = content,
    )
}
