package com.ajdoyle.snake.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeEngineTest {
    @Test
    fun newGame_startsWithThreeSegmentSnakeFacingRight() {
        val state = SnakeEngine.newGame(highScore = 42)
        assertEquals(3, state.snake.size)
        assertEquals(Direction.RIGHT, state.direction)
        assertEquals(GameStatus.Ready, state.status)
        assertEquals(42, state.highScore)
        assertEquals(0, state.score)
    }

    @Test
    fun queueDirection_rejectsImmediateReversal() {
        val state = SnakeEngine.newGame().copy(
            status = GameStatus.Running,
            direction = Direction.RIGHT,
            pendingDirection = Direction.RIGHT,
        )
        val next = SnakeEngine.queueDirection(state, Direction.LEFT)
        assertEquals(Direction.RIGHT, next.pendingDirection)
    }

    @Test
    fun tick_movesHeadAndLeavesTailWhenNotEating() {
        var state = SnakeEngine.newGame().let { SnakeEngine.start(it) }
        val oldTail = state.snake.last()
        val oldHead = state.snake.first()
        state = SnakeEngine.tick(state)
        assertEquals(Cell(oldHead.x + 1, oldHead.y), state.snake.first())
        assertFalse(state.snake.contains(oldTail))
        assertEquals(3, state.snake.size)
    }

    @Test
    fun tick_growsAndScoresWhenEating() {
        var state = SnakeEngine.newGame().let { SnakeEngine.start(it) }
        val head = state.snake.first()
        // Place food one cell ahead of the head.
        state = state.copy(food = Cell(head.x + 1, head.y))
        state = SnakeEngine.tick(state)
        assertEquals(4, state.snake.size)
        assertTrue(state.score > 0)
        assertEquals(1, state.foodsEaten)
    }

    @Test
    fun tick_hitsWall_isGameOver() {
        var state = SnakeEngine.newGame(cols = 5, rows = 5).let { SnakeEngine.start(it) }
        // Drive into the right wall.
        state = state.copy(
            snake = listOf(Cell(4, 2), Cell(3, 2), Cell(2, 2)),
            direction = Direction.RIGHT,
            pendingDirection = Direction.RIGHT,
            food = Cell(0, 0),
        )
        state = SnakeEngine.tick(state)
        assertEquals(GameStatus.GameOver, state.status)
    }
}
