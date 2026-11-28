package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LoveQuranDarkColorScheme = darkColorScheme(
    primary = LuminousViolet,
    onPrimary = SoftWhite,
    primaryContainer = RoyalPurple,
    onPrimaryContainer = SoftWhite,
    secondary = SacredGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepMidnightNavy,
    onSecondaryContainer = SoftLavender,
    tertiary = EmeraldPeace,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = SoftWhite,
    surface = DeepMidnightNavy,
    onSurface = SoftWhite,
    surfaceVariant = GlassSurfaceElevated,
    onSurfaceVariant = MutedGrey,
    outline = GlassBorder,
    outlineVariant = PurpleGlowBorder,
    error = ErrorRose,
    onError = ObsidianBlack
)

val LoveQuranShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LoveQuranTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LoveQuranDarkColorScheme,
        typography = LoveQuranTypography,
        shapes = LoveQuranShapes,
        content = content
    )
}
