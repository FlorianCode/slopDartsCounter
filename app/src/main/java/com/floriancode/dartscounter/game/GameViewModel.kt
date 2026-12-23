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

    var setsConfigured by mutableStateOf(false)
        private set

    var setsToWinInput by mutableStateOf("3")
        private set

    var legsTargetInput by mutableStateOf("3")
        private set

    var legFormat by mutableStateOf(LegFormat.FIRST_TO)
        private set

    var playerNames by mutableStateOf(List(2) { "" })
        private set

    var gameState by mutableStateOf<GameState?>(null)
        private set

    var matchState by mutableStateOf<MatchState?>(null)
        private set

    private var game: MatchGame? = null

    val startingScore: Int
        get() = when (scoreMode) {
            ScoreMode.SCORE_301 -> 301
            ScoreMode.SCORE_501 -> 501
            ScoreMode.CUSTOM -> customScore.toIntOrNull() ?: 0
        }

    val matchConfig: MatchConfig?
        get() {
            if (!setsConfigured) return MatchConfig()
            val setsToWin = setsToWinInput.toIntOrNull() ?: return null
            val legsTarget = legsTargetInput.toIntOrNull() ?: return null
            return try {
                MatchConfig(
                    setsToWin = setsToWin,
                    legFormat = legFormat,
                    legsTarget = legsTarget
                )
            } catch (_: IllegalArgumentException) {
                null
            }
        }

    val canStart: Boolean
        get() = playerNames.all { it.isNotBlank() } &&
            startingScore in 1..2000 && matchConfig != null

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

    fun toggleSetsConfiguration() {
        setsConfigured = !setsConfigured
    }

    fun updateSetsToWin(value: String) {
        setsToWinInput = value.filter { it.isDigit() }.take(2)
    }

    fun updateLegsTarget(value: String) {
        legsTargetInput = value.filter { it.isDigit() }.take(2)
    }

    fun updateLegFormat(format: LegFormat) {
        legFormat = format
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
        game = MatchGame(
            startingScore = startingScore,
            finishRule = finishRule,
            playerNames = playerNames.map { it.trim() },
            config = matchConfig ?: MatchConfig()
        )
        publishState()
    }

    fun restartGame() {
        val currentGame = game ?: return
        game = MatchGame(
            startingScore = currentGame.startingScore,
            finishRule = currentGame.finishRule,
            playerNames = currentGame.playerNames,
            config = currentGame.config
        )
        publishState()
    }

    fun nextLeg() {
        val currentGame = game ?: return
        currentGame.nextLeg()
        publishState()
    }

    fun throwDart(number: Int, multiplier: Multiplier) {
        val currentGame = game ?: return
        currentGame.throwDart(number, multiplier)
        publishState()
    }

    fun endTurn() {
        val currentGame = game ?: return
        currentGame.endTurn()
        publishState()
    }

    fun undo() {
        val currentGame = game ?: return
        currentGame.undo()
        publishState()
    }

    fun newGame() {
        game = null
        gameState = null
        matchState = null
        playerNames = List(playerNames.size) { "" }
    }

    private fun publishState() {
        val currentGame = game ?: return
        gameState = currentGame.gameState
        matchState = currentGame.state
    }
}
