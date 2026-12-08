package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val InnerAtlasDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = MidnightBg,
    primaryContainer = ElevatedPanel,
    onPrimaryContainer = StarlightWhite,
    secondary = SolarGold,
    onSecondary = MidnightBg,
    secondaryContainer = CosmicPanel,
    onSecondaryContainer = SolarGold,
    tertiary = CrownLavender,
    onTertiary = MidnightBg,
    tertiaryContainer = ElevatedPanel,
    onTertiaryContainer = CrownLavender,
    background = MidnightBg,
    onBackground = StarlightWhite,
    surface = CosmicPanel,
    onSurface = StarlightWhite,
    surfaceVariant = ElevatedPanel,
    onSurfaceVariant = StarlightMuted,
    outline = PanelBorder,
    outlineVariant = NeonCyan.copy(alpha = 0.45f),
    error = RootRed,
    onError = StarlightWhite
)

private val InnerAtlasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun InnerAtlasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = InnerAtlasDarkColorScheme,
        typography = InnerAtlasTypography,
        shapes = InnerAtlasShapes,
        content = content
    )
}
