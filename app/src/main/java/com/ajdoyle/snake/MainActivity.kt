package com.ajdoyle.snake

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ajdoyle.snake.ui.SnakeScreen
import com.ajdoyle.snake.ui.theme.BoardBg
import com.ajdoyle.snake.ui.theme.SnakeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SnakeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnakeTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    color = BoardBg,
                ) {
                    SnakeScreen(
                        state = state,
                        onDirection = viewModel::onDirection,
                        onPlayPause = viewModel::onPlayPause,
                        onRestart = viewModel::onRestart,
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Auto-pause when leaving the app mid-run.
        val s = viewModel.state.value
        if (s.status == com.ajdoyle.snake.game.GameStatus.Running) {
            viewModel.onPlayPause()
        }
    }
}
