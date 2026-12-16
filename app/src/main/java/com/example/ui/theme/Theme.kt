package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlueBright,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueContainerDark,
    onPrimaryContainer = RoyalBlueSoft,
    secondary = AmberGoldBright,
    onSecondary = DeepNavy,
    secondaryContainer = AmberGoldDarkBg,
    onSecondaryContainer = AmberGoldLight,
    tertiary = EmeraldLab,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldLabDarkBg,
    onTertiaryContainer = EmeraldLabSoft,
    background = DarkBg,
    onBackground = OffWhiteBg,
    surface = DarkSurface,
    onSurface = OffWhiteBg,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DeepNavyLight,
    error = RoseError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueSoft,
    onPrimaryContainer = DeepNavy,
    secondary = AmberGold,
    onSecondary = DeepNavy,
    secondaryContainer = AmberGoldLight,
    onSecondaryContainer = AmberGoldDark,
    tertiary = EmeraldLab,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldLabSoft,
    onTertiaryContainer = DeepNavy,
    background = OffWhiteBg,
    onBackground = DeepNavy,
    surface = CrispWhite,
    onSurface = DeepNavy,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateOutline,
    outlineVariant = SlateOutline,
    error = RoseError,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChemistryPortalTheme(
    darkTheme: Boolean,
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
