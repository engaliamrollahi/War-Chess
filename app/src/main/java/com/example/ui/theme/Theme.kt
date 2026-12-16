package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TacticalDarkColorScheme = darkColorScheme(
    primary = AlphaCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = BunkerSurface,
    onPrimaryContainer = AlphaCyan,
    secondary = OmegaAmber,
    onSecondary = ObsidianVoid,
    secondaryContainer = TacticalSlate,
    onSecondaryContainer = OmegaAmber,
    tertiary = TacticalEmerald,
    onTertiary = ObsidianVoid,
    error = OmegaCrimson,
    onError = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = TacticalSlate,
    onSurface = TextPrimary,
    surfaceVariant = BunkerSurface,
    onSurfaceVariant = TextSecondary,
    outline = ArmorBorder
)

private val TacticalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun WarChessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = WarChessTypography,
        shapes = TacticalShapes,
        content = content
    )
}
