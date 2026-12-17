package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MahoganyLeatherColorScheme = darkColorScheme(
    primary = ChessGreen,
    onPrimary = Color(0xFF0F1B06),
    primaryContainer = Color(0xFF344E1E),
    onPrimaryContainer = Color(0xFFDDF3C3),
    secondary = RoyalGold,
    onSecondary = Color(0xFF281600),
    secondaryContainer = MahoganyCard,
    onSecondaryContainer = RoyalGold,
    tertiary = AlphaCyan,
    onTertiary = MahoganyVoid,
    error = OmegaCrimson,
    onError = TextPrimary,
    background = MahoganyDeep,
    onBackground = TextPrimary,
    surface = MahoganyMid,
    onSurface = TextPrimary,
    surfaceVariant = MahoganyCard,
    onSurfaceVariant = TextSecondary,
    outline = MahoganyBorder
)

private val TacticalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun WarChessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MahoganyLeatherColorScheme,
        typography = WarChessTypography,
        shapes = TacticalShapes,
        content = content
    )
}

@Composable
fun LeatherBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MahoganyDeep,
                        Color(0xFF3F1610),
                        MahoganyVoid
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 44f
            val cols = (size.width / step).toInt() + 1
            val rows = (size.height / step).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val hash = (r * 73 + c * 137) % 11
                    val x = c * step + (hash - 5) * 2.5f
                    val y = r * step + ((hash * 3) % 7 - 3) * 2.5f
                    if (hash % 2 == 0) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.14f),
                            start = Offset(x, y),
                            end = Offset(x + 14f, y + 7f),
                            strokeWidth = 1.4f
                        )
                    } else {
                        drawLine(
                            color = Color(0xFF8A4234).copy(alpha = 0.08f),
                            start = Offset(x + 10f, y),
                            end = Offset(x, y + 11f),
                            strokeWidth = 1.2f
                        )
                    }
                }
            }
        }
        content()
    }
}
