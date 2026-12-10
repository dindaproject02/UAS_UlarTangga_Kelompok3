package com.example.ulartangga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ulartangga.game.GameViewModel
import com.example.ulartangga.ui.game.GameScreen
import com.example.ulartangga.ui.setup.SetupScreen
import com.example.ulartangga.ui.theme.UlarTanggaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UlarTanggaTheme {
                val viewModel: GameViewModel = viewModel()
                val setupState by viewModel.setup.collectAsState()
                val gameState by viewModel.game.collectAsState()

                if (!gameState.started) {
                    SetupScreen(
                        state = setupState,
                        onCount = viewModel::setCount,
                        onName = viewModel::setName,
                        onToken = viewModel::setToken,
                        onStart = viewModel::startGame,
                    )
                } else {
                    GameScreen(
                        state = gameState,
                        onRoll = viewModel::rollDice,
                        onRestart = viewModel::restart,
                        onExit = viewModel::backToSetup,
                    )
                }
            }
        }
    }
}
