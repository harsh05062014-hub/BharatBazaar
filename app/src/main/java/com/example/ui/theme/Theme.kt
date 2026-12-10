package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = WarmGoldContainer,
    onPrimaryContainer = OnWarmGoldContainer,
    secondary = SaffronAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE6D6),
    onSecondaryContainer = Color(0xFF4A1800),
    tertiary = EmeraldVerified,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFF002114),
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = SandstoneSurface,
    onSurface = InkPrimary,
    surfaceVariant = SandstoneVariant,
    onSurfaceVariant = InkSecondary,
    outline = SubtleBorderLight,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFF410008)
)

private val DarkColorScheme = darkColorScheme(
    primary = MarigoldGold,
    onPrimary = RoyalIndigo,
    primaryContainer = Color(0xFF3E2D0B),
    onPrimaryContainer = WarmGoldContainer,
    secondary = SaffronAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A200C),
    onSecondaryContainer = Color(0xFFFFDBCA),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF002114),
    tertiaryContainer = Color(0xFF08422E),
    onTertiaryContainer = EmeraldContainer,
    background = RoyalIndigo,
    onBackground = DarkTextPrimary,
    surface = DeepIndigoSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ElevatedIndigoCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = SubtleBorderDark,
    error = Color(0xFFFF6B7A),
    onError = Color(0xFF410008),
    errorContainer = Color(0xFF5A1019),
    onErrorContainer = CrimsonContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatBazaarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
