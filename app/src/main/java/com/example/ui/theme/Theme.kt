package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OledBlueColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueLight,
    secondary = ToolPlaylistTeal,
    onSecondary = Color(0xFF00211A),
    secondaryContainer = Color(0xFF0D2E2B),
    onSecondaryContainer = Color(0xFF96F2DE),
    tertiary = ToolPrivacyGold,
    onTertiary = Color(0xFF231700),
    tertiaryContainer = Color(0xFF3A2A0A),
    onTertiaryContainer = Color(0xFFFFDC93),
    background = OledBlack,
    onBackground = TextPrimary,
    surface = OledSurface,
    onSurface = TextPrimary,
    surfaceVariant = OledSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = OledBlack,
    surfaceContainerLow = OledSurface,
    surfaceContainer = OledSurfaceContainer,
    surfaceContainerHigh = OledSurfaceHigh,
    surfaceContainerHighest = OledSurfaceHighest,
    outline = OledOutline,
    outlineVariant = OledOutlineSubtle,
)

private val ObsidianCoralColorScheme = darkColorScheme(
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

private val MidnightIndigoColorScheme = OledBlueColorScheme.copy(
    primary = ElectricIndigo,
    primaryContainer = ElectricIndigoContainer,
    onPrimaryContainer = Color(0xFFD5DAFF),
    background = Color(0xFF070914),
    surface = Color(0xFF0E1224),
    surfaceContainer = Color(0xFF161B33),
    surfaceContainerHigh = Color(0xFF1F2647),
)

private val WarmAmberColorScheme = OledBlueColorScheme.copy(
    primary = SunsetAmber,
    onPrimary = Color(0xFF1C1300),
    primaryContainer = SunsetAmberContainer,
    onPrimaryContainer = Color(0xFFFFDD94),
    background = Color(0xFF0C0906),
    surface = Color(0xFF16110B),
    surfaceContainer = Color(0xFF201810),
    surfaceContainerHigh = Color(0xFF2B2015),
)

private val NovaLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF002454),
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCEEE9),
    onSecondaryContainer = Color(0xFF002923),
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
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF8F9FD),
    surfaceContainer = Color(0xFFEEF2F9),
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDCE3F0),
    outline = Color(0xFFC8D1E2),
    outlineVariant = Color(0xFFE0E6F0),
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NovaPlayTheme(
    themeKey: String = "oled_blue",
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        !darkTheme || themeKey == "light" -> NovaLightColorScheme
        themeKey == "obsidian_coral" -> ObsidianCoralColorScheme
        themeKey == "midnight_indigo" -> MidnightIndigoColorScheme
        themeKey == "warm_amber" -> WarmAmberColorScheme
        else -> OledBlueColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = NovaShapes,
        content = content,
    )
}
