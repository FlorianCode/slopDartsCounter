package com.floriancode.dartscounter.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DartsGameTest {
    @Test
    fun initialStateUsesStartingScoreAndFirstPlayer() {
        val game = DartsGame(501, FinishRule.DOUBLE, listOf("Ada", "Ben"))

        assertEquals(501, game.state.players[0].remaining)
        assertEquals(501, game.state.players[1].remaining)
        assertEquals(0, game.state.currentPlayerIndex)
        assertNull(game.state.winnerIndex)
    }

    @Test
    fun threeDartsAdvanceToNextPlayer() {
        val game = DartsGame(501, FinishRule.DOUBLE, listOf("Ada", "Ben"))

        game.throwDart(20, Multiplier.TRIPLE)
        game.throwDart(20, Multiplier.TRIPLE)
        game.throwDart(20, Multiplier.TRIPLE)

        assertEquals(321, game.state.players[0].remaining)
        assertEquals(1, game.state.currentPlayerIndex)
        assertEquals(1, game.state.completedTurns.size)
        assertTrue(game.state.currentTurn.isEmpty())
    }

    @Test
    fun doubleOutWinsWithDouble() {
        val game = DartsGame(50, FinishRule.DOUBLE, listOf("Ada"))

        val result = game.throwDart(25, Multiplier.DOUBLE)

        assertTrue(result.won)
        assertEquals(0, game.state.players[0].remaining)
        assertEquals(0, game.state.winnerIndex)
    }

    @Test
    fun doubleOutRejectsSingleFinishAndResetsTurn() {
        val game = DartsGame(40, FinishRule.DOUBLE, listOf("Ada", "Ben"))
        game.throwDart(20, Multiplier.SINGLE)

        val result = game.throwDart(20, Multiplier.SINGLE)

        assertEquals(BustReason.INVALID_FINISH, result.bustReason)
        assertEquals(40, game.state.players[0].remaining)
        assertEquals(1, game.state.currentPlayerIndex)
        assertTrue(game.state.completedTurns.last().bust)
    }

    @Test
    fun overScoreIsBustAndResetsCompleteTurn() {
        val game = DartsGame(100, FinishRule.DOUBLE, listOf("Ada", "Ben"))
        game.throwDart(20, Multiplier.TRIPLE)

        val result = game.throwDart(20, Multiplier.TRIPLE)

        assertEquals(BustReason.OVER_SCORE, result.bustReason)
        assertEquals(100, game.state.players[0].remaining)
        assertEquals(1, game.state.currentPlayerIndex)
    }

    @Test
    fun straightOutAllowsSingleFinish() {
        val game = DartsGame(20, FinishRule.STRAIGHT, listOf("Ada"))

        val result = game.throwDart(20, Multiplier.SINGLE)

        assertTrue(result.won)
        assertEquals(0, game.state.winnerIndex)
    }

    @Test
    fun singleOutRequiresSingleFinish() {
        val game = DartsGame(40, FinishRule.SINGLE, listOf("Ada"))

        val result = game.throwDart(20, Multiplier.DOUBLE)

        assertEquals(BustReason.INVALID_FINISH, result.bustReason)
        assertNull(game.state.winnerIndex)
    }

    @Test
    fun tripleOutRequiresTripleFinish() {
        val game = DartsGame(60, FinishRule.TRIPLE, listOf("Ada"))

        val result = game.throwDart(20, Multiplier.TRIPLE)

        assertTrue(result.won)
        assertEquals(0, game.state.winnerIndex)
    }

    @Test
    fun masterOutAllowsDoubleAndTripleButNotSingle() {
        val doubleGame = DartsGame(40, FinishRule.MASTER, listOf("Ada"))
        val tripleGame = DartsGame(60, FinishRule.MASTER, listOf("Ada"))
        val singleGame = DartsGame(20, FinishRule.MASTER, listOf("Ada"))

        assertTrue(doubleGame.throwDart(20, Multiplier.DOUBLE).won)
        assertTrue(tripleGame.throwDart(20, Multiplier.TRIPLE).won)
        assertEquals(
            BustReason.INVALID_FINISH,
            singleGame.throwDart(20, Multiplier.SINGLE).bustReason
        )
    }

    @Test
    fun doubleOutLeavesOneIsBust() {
        val game = DartsGame(3, FinishRule.DOUBLE, listOf("Ada", "Ben"))

        val result = game.throwDart(2, Multiplier.SINGLE)

        assertEquals(BustReason.DEAD_SCORE, result.bustReason)
        assertEquals(3, game.state.players[0].remaining)
    }

    @Test
    fun tripleOutLeavesTwoIsBust() {
        val game = DartsGame(3, FinishRule.TRIPLE, listOf("Ada", "Ben"))

        val result = game.throwDart(1, Multiplier.SINGLE)

        assertEquals(BustReason.DEAD_SCORE, result.bustReason)
        assertEquals(3, game.state.players[0].remaining)
    }

    @Test
    fun tripleBullIsRejectedWithoutChangingState() {
        val game = DartsGame(501, FinishRule.DOUBLE, listOf("Ada"))
        val before = game.state

        assertThrows(IllegalArgumentException::class.java) {
            game.throwDart(25, Multiplier.TRIPLE)
        }

        assertEquals(before, game.state)
    }

    @Test
    fun missCountsAsDart() {
        val game = DartsGame(501, FinishRule.DOUBLE, listOf("Ada"))

        val result = game.throwDart(0, Multiplier.SINGLE)

        assertEquals(0, result.dart.score)
        assertEquals(501, game.state.players[0].remaining)
        assertEquals(1, game.state.currentTurn.size)
    }

    @Test
    fun earlyEndTurnAdvancesAndUndoRestoresSnapshot() {
        val game = DartsGame(301, FinishRule.DOUBLE, listOf("Ada", "Ben"))
        game.throwDart(20, Multiplier.SINGLE)
        val beforeEnd = game.state

        game.endTurn()
        assertEquals(1, game.state.currentPlayerIndex)
        assertEquals(281, game.state.players[0].remaining)

        assertTrue(game.undo())
        assertEquals(beforeEnd, game.state)
        assertTrue(game.undo())
        assertEquals(0, game.state.revision)
        assertFalse(game.undo())
    }

    @Test
    fun undoAfterBustRestoresPlayerAndScore() {
        val game = DartsGame(40, FinishRule.DOUBLE, listOf("Ada", "Ben"))
        game.throwDart(20, Multiplier.SINGLE)
        val beforeBust = game.state

        game.throwDart(20, Multiplier.SINGLE)
        assertTrue(game.undo())

        assertEquals(beforeBust, game.state)
        assertEquals(20, game.state.players[0].remaining)
        assertEquals(0, game.state.currentPlayerIndex)
    }

    @Test
    fun customStartingScoreIsSupported() {
        val game = DartsGame(701, FinishRule.MASTER, listOf("Ada", "Ben", "Cy"))

        assertEquals(701, game.state.startingScore)
        assertEquals(3, game.state.players.size)
        assertEquals(FinishRule.MASTER, game.state.finishRule)
    }
}
