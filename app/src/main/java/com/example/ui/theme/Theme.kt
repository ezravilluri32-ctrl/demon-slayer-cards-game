package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KimetsuDarkColorScheme = darkColorScheme(
    primary = NichirinGold,
    onPrimary = ObsidianBg,
    primaryContainer = NichirinGoldContainer,
    onPrimaryContainer = NichirinGold,
    secondary = CrimsonBlade,
    onSecondary = ParchmentText,
    secondaryContainer = CrimsonBladeContainer,
    onSecondaryContainer = FlamePrimary,
    tertiary = WisteriaAccent,
    onTertiary = ObsidianBg,
    tertiaryContainer = WisteriaContainer,
    onTertiaryContainer = WisteriaAccent,
    background = ObsidianBg,
    onBackground = ParchmentText,
    surface = LacquerSurface,
    onSurface = ParchmentText,
    surfaceVariant = LacquerSurfaceElevated,
    onSurfaceVariant = MutedAshText,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = LacquerSurface,
    surfaceContainer = LacquerSurfaceElevated,
    surfaceContainerHigh = LacquerSurfaceHigh,
    outline = HairlineBorder,
    outlineVariant = HairlineBorderSubtle,
    error = CrimsonBlade,
    onError = ParchmentText
)

private val KimetsuShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KimetsuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KimetsuDarkColorScheme,
        typography = KimetsuTypography,
        shapes = KimetsuShapes,
        content = content
    )
}
