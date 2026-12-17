package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AureliaDarkColorScheme = darkColorScheme(
    primary = BrushedGold,
    onPrimary = ObsidianBg,
    primaryContainer = DeepBronze,
    onPrimaryContainer = ChampagneGold,
    secondary = EmeraldAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = IvoryText,
    tertiary = RubyAccent,
    onTertiary = IvoryText,
    tertiaryContainer = CrimsonVelvet,
    onTertiaryContainer = IvoryText,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = VelvetSurface,
    onSurface = IvoryText,
    surfaceVariant = CabinetSurface,
    onSurfaceVariant = PewterText,
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = CabinetSurface,
    surfaceContainerHigh = CabinetElevated,
    outline = SubtleBorder,
    outlineVariant = DeepBronze
)

val AureliaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AureliaSlotsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AureliaDarkColorScheme,
        typography = AureliaTypography,
        shapes = AureliaShapes,
        content = content
    )
}
