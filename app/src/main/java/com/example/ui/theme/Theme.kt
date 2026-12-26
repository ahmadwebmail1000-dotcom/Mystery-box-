package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = CrimsonAbyss,
    primaryContainer = BurnishedGold,
    onPrimaryContainer = IvoryCream,
    secondary = VelvetLight,
    onSecondary = IvoryCream,
    secondaryContainer = CrimsonSurfaceElevated,
    onSecondaryContainer = RoyalGold,
    tertiary = RoyalGoldHighlight,
    onTertiary = CrimsonAbyss,
    background = CrimsonAbyss,
    onBackground = IvoryCream,
    surface = CrimsonSurface,
    onSurface = IvoryCream,
    surfaceVariant = CrimsonSurfaceElevated,
    onSurfaceVariant = IvoryMuted,
    outline = BurnishedGold,
    outlineVariant = CrimsonCardBorder,
)

private val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MysteryBoxesTheme(
    content: @Composable () -> Unit,
) {
    // Always use the bespoke royal crimson & gold palette so wallpaper dynamic color never alters it
    MaterialTheme(
        colorScheme = RoyalColorScheme,
        typography = AppTypography,
        shapes = RoyalShapes,
        content = content,
    )
}
