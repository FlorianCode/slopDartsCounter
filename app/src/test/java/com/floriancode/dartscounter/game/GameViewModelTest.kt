package com.floriancode.dartscounter.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {
    @Test
    fun restartGameKeepsPlayersAndMode() {
        val viewModel = GameViewModel()
        viewModel.setPlayerCount(2)
        viewModel.updateName(0, "Ada")
        viewModel.updateName(1, "Ben")
        viewModel.updateScoreMode(ScoreMode.CUSTOM)
        viewModel.updateCustomScore("60")
        viewModel.updateFinishRule(FinishRule.MASTER)
        viewModel.updateInputMethod(InputMethod.MULTIPLIER_THEN_NUMBER)
        viewModel.startGame()
        viewModel.throwDart(20, Multiplier.TRIPLE)

        assertEquals(0, viewModel.gameState?.winnerIndex)

        viewModel.restartGame()

        val state = viewModel.gameState ?: error("Game state missing")
        assertEquals(60, state.startingScore)
        assertEquals(FinishRule.MASTER, state.finishRule)
        assertEquals(listOf("Ada", "Ben"), state.players.map { it.name })
        assertEquals(listOf(60, 60), state.players.map { it.remaining })
        assertEquals(0, state.currentPlayerIndex)
        assertEquals(0, state.revision)
        assertNull(state.winnerIndex)
        assertTrue(state.currentTurn.isEmpty())
        assertTrue(state.completedTurns.isEmpty())
        assertEquals(InputMethod.MULTIPLIER_THEN_NUMBER, viewModel.inputMethod)
    }

    @Test
    fun newGameClearsNamesAndReturnsToSetup() {
        val viewModel = GameViewModel()
        viewModel.updateName(0, "Ada")
        viewModel.updateName(1, "Ben")
        viewModel.startGame()

        viewModel.newGame()

        assertNull(viewModel.gameState)
        assertEquals(listOf("", ""), viewModel.playerNames)
    }
}
