package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SaffronTerracotta,
    onPrimary = CrispWhite,
    primaryContainer = SaffronContainerLight,
    onPrimaryContainer = OnSaffronContainerLight,
    secondary = PeacockTeal,
    onSecondary = CrispWhite,
    secondaryContainer = PeacockContainerLight,
    onSecondaryContainer = OnPeacockContainerLight,
    tertiary = MarigoldGold,
    onTertiary = CrispWhite,
    tertiaryContainer = MarigoldContainerLight,
    onTertiaryContainer = OnMarigoldContainerLight,
    background = WarmIvory,
    onBackground = EspressoInk,
    surface = CrispWhite,
    onSurface = EspressoInk,
    surfaceVariant = WarmSurfaceContainer,
    onSurfaceVariant = WarmStoneMuted,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = WarmSurfaceLow,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = SaffronDark,
    onPrimary = OnSaffronDark,
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = OnSaffronContainerDark,
    secondary = PeacockDark,
    onSecondary = OnPeacockDark,
    secondaryContainer = PeacockContainerDark,
    onSecondaryContainer = OnPeacockContainerDark,
    tertiary = MarigoldDark,
    onTertiary = OnMarigoldDark,
    tertiaryContainer = MarigoldContainerDark,
    onTertiaryContainer = OnMarigoldContainerDark,
    background = WarmCharcoal,
    onBackground = CreamTextDark,
    surface = WarmCharcoalCard,
    onSurface = CreamTextDark,
    surfaceVariant = WarmCharcoalHigh,
    onSurfaceVariant = StoneMutedDark,
    surfaceContainerLowest = WarmCharcoal,
    surfaceContainerLow = WarmCharcoalLow,
    surfaceContainer = WarmCharcoalCard,
    surfaceContainerHigh = WarmCharcoalHigh,
    outline = OutlineDark,
    outlineVariant = OutlineSubtleDark
)

val SevaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SevaQrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SevaTypography,
        shapes = SevaShapes,
        content = content
    )
}
