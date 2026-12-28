package com.ajdoyle.snake

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ajdoyle.snake.data.HighScoreStore
import com.ajdoyle.snake.game.Direction
import com.ajdoyle.snake.game.GameState
import com.ajdoyle.snake.game.GameStatus
import com.ajdoyle.snake.game.SnakeEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SnakeViewModel(application: Application) : AndroidViewModel(application) {
    private val store = HighScoreStore(application)

    private val _state = MutableStateFlow(SnakeEngine.newGame())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var loopJob: Job? = null

    init {
        viewModelScope.launch {
            val high = store.highScore.first()
            _state.value = SnakeEngine.newGame(highScore = high)
        }
    }

    fun onDirection(direction: Direction) {
        _state.update { current ->
            val next = SnakeEngine.queueDirection(current, direction)
            if (next.status == GameStatus.Ready) {
                SnakeEngine.start(next)
            } else next
        }
        ensureLoop()
    }

    fun onPlayPause() {
        _state.update { SnakeEngine.togglePause(it) }
        ensureLoop()
    }

    fun onRestart() {
        viewModelScope.launch {
            val high = store.highScore.first()
            loopJob?.cancel()
            loopJob = null
            _state.value = SnakeEngine.newGame(highScore = high).let { SnakeEngine.start(it) }
            ensureLoop()
        }
    }

    private fun ensureLoop() {
        val status = _state.value.status
        if (status != GameStatus.Running) return
        if (loopJob?.isActive == true) return

        loopJob = viewModelScope.launch {
            while (isActive) {
                val snapshot = _state.value
                if (snapshot.status != GameStatus.Running) break
                delay(snapshot.tickMs)
                var becameGameOver = false
                _state.update { current ->
                    if (current.status != GameStatus.Running) current
                    else {
                        val next = SnakeEngine.tick(current)
                        if (next.status == GameStatus.GameOver) becameGameOver = true
                        next
                    }
                }
                if (becameGameOver) {
                    store.save(_state.value.score)
                    break
                }
            }
        }
    }

    override fun onCleared() {
        loopJob?.cancel()
        super.onCleared()
    }
}
