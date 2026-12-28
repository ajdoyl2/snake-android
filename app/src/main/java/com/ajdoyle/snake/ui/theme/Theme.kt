package com.ajdoyle.snake.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Emerald = Color(0xFF2EE59D)
val EmeraldDim = Color(0xFF1B8F63)
val EmeraldDeep = Color(0xFF0B3D2E)
val BoardBg = Color(0xFF07140F)
val BoardGrid = Color(0xFF0F2A20)
val FoodRed = Color(0xFFFF5A5F)
val FoodGlow = Color(0xFFFF8A8E)
val Ink = Color(0xFFE8FFF4)
val Muted = Color(0xFF8BBFA8)
val Danger = Color(0xFFFF6B6B)

private val DarkColors = darkColorScheme(
    primary = Emerald,
    onPrimary = Color(0xFF003822),
    secondary = EmeraldDim,
    background = BoardBg,
    surface = EmeraldDeep,
    onBackground = Ink,
    onSurface = Ink,
    error = Danger,
)

@Composable
fun SnakeTheme(content: @Composable () -> Unit) {
    // Always dark — arcade boards don't do light mode.
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}
