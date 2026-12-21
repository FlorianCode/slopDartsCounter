package com.floriancode.dartscounter.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.floriancode.dartscounter.game.GameViewModel

@Composable
fun DartsApp(gameViewModel: GameViewModel = viewModel()) {
    val state = gameViewModel.gameState
    if (state == null) {
        SetupScreen(gameViewModel)
    } else {
        GameScreen(gameViewModel, state)
    }
}
