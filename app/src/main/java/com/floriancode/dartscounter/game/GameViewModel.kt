package com.floriancode.dartscounter.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class InputMethod {
    NUMBER_THEN_MULTIPLIER,
    MULTIPLIER_THEN_NUMBER
}

class GameViewModel : ViewModel() {
    var scoreMode by mutableStateOf(ScoreMode.SCORE_501)
        private set

    var customScore by mutableStateOf("701")
        private set

    var finishRule by mutableStateOf(FinishRule.DOUBLE)
        private set

    var inputMethod by mutableStateOf(InputMethod.NUMBER_THEN_MULTIPLIER)
        private set

    var playerNames by mutableStateOf(List(2) { "" })
        private set

    var gameState by mutableStateOf<GameState?>(null)
        private set

    private var game: DartsGame? = null

    val startingScore: Int
        get() = when (scoreMode) {
            ScoreMode.SCORE_301 -> 301
            ScoreMode.SCORE_501 -> 501
            ScoreMode.CUSTOM -> customScore.toIntOrNull() ?: 0
        }

    val canStart: Boolean
        get() = playerNames.all { it.isNotBlank() } && startingScore in 1..2000

    fun updateScoreMode(mode: ScoreMode) {
        scoreMode = mode
    }

    fun updateCustomScore(value: String) {
        customScore = value.filter { it.isDigit() }.take(4)
    }

    fun updateFinishRule(rule: FinishRule) {
        finishRule = rule
    }

    fun updateInputMethod(method: InputMethod) {
        inputMethod = method
    }

    fun toggleInputMethod() {
        inputMethod = when (inputMethod) {
            InputMethod.NUMBER_THEN_MULTIPLIER -> InputMethod.MULTIPLIER_THEN_NUMBER
            InputMethod.MULTIPLIER_THEN_NUMBER -> InputMethod.NUMBER_THEN_MULTIPLIER
        }
    }

    fun setPlayerCount(count: Int) {
        val safeCount = count.coerceIn(1, 8)
        playerNames = List(safeCount) { index -> playerNames.getOrElse(index) { "" } }
    }

    fun updateName(index: Int, value: String) {
        playerNames = playerNames.toMutableList().also { names ->
            names[index] = value.take(24)
        }
    }

    fun startGame() {
        require(canStart)
        val newGame = DartsGame(
            startingScore = startingScore,
            finishRule = finishRule,
            playerNames = playerNames.map { it.trim() }
        )
        game = newGame
        gameState = newGame.state
    }

    fun restartGame() {
        val currentState = game?.state ?: return
        val newGame = DartsGame(
            startingScore = currentState.startingScore,
            finishRule = currentState.finishRule,
            playerNames = currentState.players.map { it.name }
        )
        game = newGame
        gameState = newGame.state
    }

    fun throwDart(number: Int, multiplier: Multiplier) {
        val currentGame = game ?: return
        currentGame.throwDart(number, multiplier)
        gameState = currentGame.state
    }

    fun endTurn() {
        val currentGame = game ?: return
        currentGame.endTurn()
        gameState = currentGame.state
    }

    fun undo() {
        val currentGame = game ?: return
        currentGame.undo()
        gameState = currentGame.state
    }

    fun newGame() {
        game = null
        gameState = null
        playerNames = List(playerNames.size) { "" }
    }
}
