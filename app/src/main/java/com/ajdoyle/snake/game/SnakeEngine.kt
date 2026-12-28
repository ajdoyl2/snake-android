package com.ajdoyle.snake.game

enum class Direction {
    UP, DOWN, LEFT, RIGHT;

    fun isOpposite(other: Direction): Boolean = when (this) {
        UP -> other == DOWN
        DOWN -> other == UP
        LEFT -> other == RIGHT
        RIGHT -> other == LEFT
    }
}

data class Cell(val x: Int, val y: Int) {
    fun moved(direction: Direction): Cell = when (direction) {
        Direction.UP -> copy(y = y - 1)
        Direction.DOWN -> copy(y = y + 1)
        Direction.LEFT -> copy(x = x - 1)
        Direction.RIGHT -> copy(x = x + 1)
    }
}

enum class GameStatus {
    Ready,
    Running,
    Paused,
    GameOver
}

data class GameState(
    val cols: Int = 20,
    val rows: Int = 28,
    val snake: List<Cell> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val pendingDirection: Direction = Direction.RIGHT,
    val food: Cell = Cell(0, 0),
    val score: Int = 0,
    val highScore: Int = 0,
    val status: GameStatus = GameStatus.Ready,
    val tickMs: Long = 140L,
    val foodsEaten: Int = 0,
) {
    val length: Int get() = snake.size
}

object SnakeEngine {
    fun newGame(highScore: Int = 0, cols: Int = 20, rows: Int = 28): GameState {
        val startX = cols / 2
        val startY = rows / 2
        val snake = listOf(
            Cell(startX, startY),
            Cell(startX - 1, startY),
            Cell(startX - 2, startY),
        )
        val food = spawnFood(snake, cols, rows)
        return GameState(
            cols = cols,
            rows = rows,
            snake = snake,
            direction = Direction.RIGHT,
            pendingDirection = Direction.RIGHT,
            food = food,
            score = 0,
            highScore = highScore,
            status = GameStatus.Ready,
            tickMs = 140L,
            foodsEaten = 0,
        )
    }

    fun queueDirection(state: GameState, next: Direction): GameState {
        if (state.status != GameStatus.Running && state.status != GameStatus.Ready) return state
        // Reject 180° turns against the *current* heading, not a pending queue.
        if (next.isOpposite(state.direction)) return state
        return state.copy(pendingDirection = next)
    }

    fun start(state: GameState): GameState =
        if (state.status == GameStatus.Ready || state.status == GameStatus.Paused) {
            state.copy(status = GameStatus.Running)
        } else state

    fun pause(state: GameState): GameState =
        if (state.status == GameStatus.Running) state.copy(status = GameStatus.Paused) else state

    fun togglePause(state: GameState): GameState = when (state.status) {
        GameStatus.Running -> state.copy(status = GameStatus.Paused)
        GameStatus.Paused -> state.copy(status = GameStatus.Running)
        GameStatus.Ready -> state.copy(status = GameStatus.Running)
        GameStatus.GameOver -> state
    }

    fun tick(state: GameState): GameState {
        if (state.status != GameStatus.Running) return state

        val direction = state.pendingDirection
        val head = state.snake.first().moved(direction)

        // Wall collision
        if (head.x !in 0 until state.cols || head.y !in 0 until state.rows) {
            return gameOver(state)
        }

        val willEat = head == state.food
        // Self collision: allow moving into the tail cell only when it will vacate (no growth).
        val bodyToCheck = if (willEat) state.snake else state.snake.dropLast(1)
        if (head in bodyToCheck) {
            return gameOver(state)
        }

        val grown = listOf(head) + if (willEat) state.snake else state.snake.dropLast(1)
        if (!willEat) {
            return state.copy(
                snake = grown,
                direction = direction,
            )
        }

        val foodsEaten = state.foodsEaten + 1
        val score = state.score + pointsFor(foodsEaten)
        val highScore = maxOf(state.highScore, score)
        val tickMs = (140L - (foodsEaten / 4) * 8L).coerceAtLeast(70L)
        val food = spawnFood(grown, state.cols, state.rows)

        return state.copy(
            snake = grown,
            direction = direction,
            food = food,
            score = score,
            highScore = highScore,
            tickMs = tickMs,
            foodsEaten = foodsEaten,
        )
    }

    private fun gameOver(state: GameState): GameState =
        state.copy(
            status = GameStatus.GameOver,
            highScore = maxOf(state.highScore, state.score),
        )

    private fun pointsFor(foodsEaten: Int): Int = 10 + (foodsEaten / 5) * 5

    fun spawnFood(snake: List<Cell>, cols: Int, rows: Int): Cell {
        val occupied = snake.toHashSet()
        val free = buildList {
            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    val c = Cell(x, y)
                    if (c !in occupied) add(c)
                }
            }
        }
        if (free.isEmpty()) return Cell(0, 0)
        return free.random()
    }
}
