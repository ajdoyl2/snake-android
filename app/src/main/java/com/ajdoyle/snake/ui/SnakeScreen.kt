package com.ajdoyle.snake.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajdoyle.snake.game.Direction
import com.ajdoyle.snake.game.GameState
import com.ajdoyle.snake.game.GameStatus
import com.ajdoyle.snake.ui.theme.BoardBg
import com.ajdoyle.snake.ui.theme.BoardGrid
import com.ajdoyle.snake.ui.theme.Emerald
import com.ajdoyle.snake.ui.theme.EmeraldDeep
import com.ajdoyle.snake.ui.theme.EmeraldDim
import com.ajdoyle.snake.ui.theme.FoodGlow
import com.ajdoyle.snake.ui.theme.FoodRed
import com.ajdoyle.snake.ui.theme.Ink
import com.ajdoyle.snake.ui.theme.Muted
import kotlin.math.abs

@Composable
fun SnakeScreen(
    state: GameState,
    onDirection: (Direction) -> Unit,
    onPlayPause: () -> Unit,
    onRestart: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF04110C), BoardBg, Color(0xFF020806))
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(state = state, onPlayPause = onPlayPause, onRestart = onRestart)

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .weight(1f, fill = true)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            GameBoard(
                state = state,
                onSwipe = onDirection,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(state.cols.toFloat() / state.rows.toFloat())
            )

            when (state.status) {
                GameStatus.Ready -> OverlayCard(
                    title = "SNAKE",
                    subtitle = "Swipe or use the pad.\nEat the red dots. Don't hit walls — or yourself.",
                    actionLabel = "START",
                    onAction = onPlayPause,
                )
                GameStatus.Paused -> OverlayCard(
                    title = "PAUSED",
                    subtitle = "Catch your breath.",
                    actionLabel = "RESUME",
                    onAction = onPlayPause,
                )
                GameStatus.GameOver -> OverlayCard(
                    title = "GAME OVER",
                    subtitle = "Score ${state.score}" +
                        if (state.score >= state.highScore && state.score > 0) " · New best" else "",
                    actionLabel = "PLAY AGAIN",
                    onAction = onRestart,
                )
                GameStatus.Running -> Unit
            }
        }

        Spacer(Modifier.height(8.dp))
        DPad(onDirection = onDirection)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "v1.0 · swipe anywhere on the board",
            color = Muted.copy(alpha = 0.55f),
            fontSize = 11.sp,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun Header(
    state: GameState,
    onPlayPause: () -> Unit,
    onRestart: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ScoreChip(label = "SCORE", value = state.score.toString())
        ScoreChip(label = "BEST", value = state.highScore.toString())
        ScoreChip(label = "LEN", value = state.length.toString())

        Spacer(Modifier.width(4.dp))

        FilledIconButton(
            onClick = onPlayPause,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = EmeraldDeep,
                contentColor = Emerald,
            ),
        ) {
            Icon(
                imageVector = if (state.status == GameStatus.Running) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play / Pause",
            )
        }
        FilledIconButton(
            onClick = onRestart,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = EmeraldDeep,
                contentColor = Ink,
            ),
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Restart")
        }
    }
}

@Composable
private fun ScoreChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(EmeraldDeep.copy(alpha = 0.65f))
            .border(1.dp, EmeraldDim.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = value,
            color = Ink,
            fontSize = 20.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun GameBoard(
    state: GameState,
    onSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulse by rememberInfiniteTransition(label = "food").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "foodPulse",
    )

    val borderColor by animateColorAsState(
        targetValue = when (state.status) {
            GameStatus.GameOver -> FoodRed
            GameStatus.Paused -> Muted
            else -> EmeraldDim
        },
        label = "border",
    )

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .background(BoardBg)
            .pointerInput(Unit) {
                var totalX = 0f
                var totalY = 0f
                detectDragGestures(
                    onDragStart = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDragEnd = {
                        val threshold = 36f
                        if (abs(totalX) < threshold && abs(totalY) < threshold) return@detectDragGestures
                        if (abs(totalX) > abs(totalY)) {
                            onSwipe(if (totalX > 0) Direction.RIGHT else Direction.LEFT)
                        } else {
                            onSwipe(if (totalY > 0) Direction.DOWN else Direction.UP)
                        }
                    },
                    onDragCancel = {
                        totalX = 0f
                        totalY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalX += dragAmount.x
                        totalY += dragAmount.y
                    },
                )
            },
    ) {
        val cellW = size.width / state.cols
        val cellH = size.height / state.rows
        val pad = minOf(cellW, cellH) * 0.12f
        val radius = CornerRadius(pad * 1.4f, pad * 1.4f)

        // Subtle grid
        for (x in 0..state.cols) {
            val px = x * cellW
            drawLine(
                color = BoardGrid,
                start = Offset(px, 0f),
                end = Offset(px, size.height),
                strokeWidth = 1f,
            )
        }
        for (y in 0..state.rows) {
            val py = y * cellH
            drawLine(
                color = BoardGrid,
                start = Offset(0f, py),
                end = Offset(size.width, py),
                strokeWidth = 1f,
            )
        }

        // Food
        val fx = state.food.x * cellW
        val fy = state.food.y * cellH
        val foodSize = Size(cellW - pad * 2, cellH - pad * 2)
        val cx = fx + cellW / 2
        val cy = fy + cellH / 2
        drawCircle(
            color = FoodGlow.copy(alpha = 0.25f),
            radius = minOf(cellW, cellH) * 0.55f * pulse,
            center = Offset(cx, cy),
        )
        drawRoundRect(
            color = FoodRed,
            topLeft = Offset(fx + pad, fy + pad),
            size = foodSize,
            cornerRadius = radius,
        )

        // Snake body — gradient from head to tail
        state.snake.forEachIndexed { index, cell ->
            val t = if (state.snake.size == 1) 1f else 1f - index.toFloat() / (state.snake.size - 1).coerceAtLeast(1)
            val color = lerp(EmeraldDim, Emerald, 0.35f + 0.65f * t)
            val sx = cell.x * cellW
            val sy = cell.y * cellH
            val inset = if (index == 0) pad * 0.55f else pad
            drawRoundRect(
                color = color,
                topLeft = Offset(sx + inset, sy + inset),
                size = Size(cellW - inset * 2, cellH - inset * 2),
                cornerRadius = radius,
            )
            if (index == 0) {
                // Eyes
                val eyeR = minOf(cellW, cellH) * 0.08f
                val eyeOffset = minOf(cellW, cellH) * 0.18f
                val (e1, e2) = when (state.direction) {
                    Direction.RIGHT -> Offset(cx + eyeOffset, cy - eyeOffset) to Offset(cx + eyeOffset, cy + eyeOffset)
                    Direction.LEFT -> Offset(cx - eyeOffset, cy - eyeOffset) to Offset(cx - eyeOffset, cy + eyeOffset)
                    Direction.UP -> Offset(cx - eyeOffset, cy - eyeOffset) to Offset(cx + eyeOffset, cy - eyeOffset)
                    Direction.DOWN -> Offset(cx - eyeOffset, cy + eyeOffset) to Offset(cx + eyeOffset, cy + eyeOffset)
                }
                drawCircle(Color.Black, eyeR, e1)
                drawCircle(Color.Black, eyeR, e2)
                drawCircle(Ink, eyeR * 0.35f, e1 + Offset(eyeR * 0.25f, -eyeR * 0.15f))
                drawCircle(Ink, eyeR * 0.35f, e2 + Offset(eyeR * 0.25f, -eyeR * 0.15f))
            }
        }

        // Soft inner frame
        drawRoundRect(
            color = Emerald.copy(alpha = 0.12f),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color {
    val x = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * x,
        green = a.green + (b.green - a.green) * x,
        blue = a.blue + (b.blue - a.blue) * x,
        alpha = a.alpha + (b.alpha - a.alpha) * x,
    )
}

@Composable
private fun OverlayCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Surface(
        color = Color(0xE6081A12),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth(0.92f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                color = Emerald,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subtitle,
                color = Muted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color(0xFF003822),
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = actionLabel,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun DPad(onDirection: (Direction) -> Unit) {
    val btnColors = IconButtonDefaults.filledIconButtonColors(
        containerColor = EmeraldDeep,
        contentColor = Emerald,
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = { onDirection(Direction.UP) },
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            colors = btnColors,
        ) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(36.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledIconButton(
                onClick = { onDirection(Direction.LEFT) },
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                colors = btnColors,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Left",
                    modifier = Modifier.size(36.dp),
                )
            }
            Box(Modifier.size(64.dp)) // spacer for visual balance
            FilledIconButton(
                onClick = { onDirection(Direction.RIGHT) },
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                colors = btnColors,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Right",
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        FilledIconButton(
            onClick = { onDirection(Direction.DOWN) },
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            colors = btnColors,
        ) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(36.dp))
        }
    }
}
