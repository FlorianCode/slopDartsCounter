package com.floriancode.dartscounter.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchGameTest {
    @Test
    fun defaultConfigEndsAfterOneLeg() {
        val game = newGame()

        game.throwDart(20, Multiplier.TRIPLE)

        val state = game.state
        assertEquals(0, state.matchWinnerIndex)
        assertEquals(1, state.totalLegsPlayed)
        assertEquals(listOf(1, 0), state.setsWon)
        assertEquals(180.0, state.statistics[0].threeDartAverage!!, 0.001)
        assertEquals(60, state.statistics[0].highestCheckout)
    }

    @Test
    fun firstToSetsAndLegsAdvancesAndRotatesStartingPlayer() {
        val game = newGame(
            config = MatchConfig(
                setsToWin = 2,
                legFormat = LegFormat.FIRST_TO,
                legsTarget = 2
            )
        )

        game.throwDart(20, Multiplier.TRIPLE)
        assertEquals(listOf(1, 0), game.state.legsWon)
        assertNull(game.state.matchWinnerIndex)

        game.nextLeg()
        assertEquals(1, game.gameState.currentPlayerIndex)
        game.throwDart(20, Multiplier.TRIPLE)
        assertEquals(listOf(1, 1), game.state.legsWon)

        game.nextLeg()
        assertEquals(0, game.gameState.currentPlayerIndex)
        game.throwDart(20, Multiplier.TRIPLE)
        assertEquals(listOf(1, 0), game.state.setsWon)
        assertEquals(0, game.state.legSetWinnerIndex)
        assertNull(game.state.matchWinnerIndex)

        game.nextLeg()
        game.throwDart(0, Multiplier.SINGLE)
        game.endTurn()
        game.throwDart(20, Multiplier.TRIPLE)
        game.nextLeg()
        game.throwDart(20, Multiplier.TRIPLE)

        val state = game.state
        assertEquals(0, state.matchWinnerIndex)
        assertEquals(listOf(2, 0), state.setsWon)
        assertEquals(5, state.totalLegsPlayed)
        assertEquals(listOf(4, 1), state.statistics.map { it.legsWon })
        assertEquals(listOf(2, 0), state.statistics.map { it.setsWon })
    }

    @Test
    fun bestOfThreeEndsAsSoonAsMajorityIsWon() {
        val game = newGame(
            config = MatchConfig(
                setsToWin = 1,
                legFormat = LegFormat.BEST_OF,
                legsTarget = 3
            )
        )

        game.throwDart(20, Multiplier.TRIPLE)
        game.nextLeg()
        game.throwDart(0, Multiplier.SINGLE)
        game.endTurn()
        game.throwDart(20, Multiplier.TRIPLE)

        val state = game.state
        assertEquals(0, state.matchWinnerIndex)
        assertEquals(2, state.totalLegsPlayed)
        assertEquals(listOf(1, 0), state.setsWon)
    }

    @Test
    fun bestOfRequiresOddLegTarget() {
        assertThrows(IllegalArgumentException::class.java) {
            MatchConfig(
                setsToWin = 1,
                legFormat = LegFormat.BEST_OF,
                legsTarget = 4
            )
        }
    }

    @Test
    fun statisticsCalculateAverageAndDoubleQuote() {
        val game = MatchGame(
            startingScore = 201,
            finishRule = FinishRule.DOUBLE,
            playerNames = listOf("Ada", "Ben")
        )

        game.throwDart(20, Multiplier.TRIPLE)
        game.throwDart(20, Multiplier.DOUBLE)
        game.throwDart(0, Multiplier.DOUBLE)

        val statistics = game.state.statistics[0]
        assertEquals(3, statistics.dartsThrown)
        assertEquals(100, statistics.totalScored)
        assertEquals(100.0, statistics.threeDartAverage!!, 0.001)
        assertEquals(2, statistics.doubleAttempts)
        assertEquals(1, statistics.doubleHits)
        assertEquals(50.0, statistics.doubleQuote!!, 0.001)
    }

    @Test
    fun bustTurnCountsDartsButNoScoredPoints() {
        val game = MatchGame(
            startingScore = 30,
            finishRule = FinishRule.DOUBLE,
            playerNames = listOf("Ada", "Ben")
        )

        game.throwDart(20, Multiplier.TRIPLE)

        val statistics = game.state.statistics[0]
        assertEquals(1, statistics.dartsThrown)
        assertEquals(0, statistics.totalScored)
        assertEquals(0.0, statistics.threeDartAverage!!, 0.001)
        assertEquals(1, statistics.busts)
    }

    @Test
    fun statisticsCountOne80AndHighestCheckout() {
        val game = MatchGame(
            startingScore = 180,
            finishRule = FinishRule.STRAIGHT,
            playerNames = listOf("Ada", "Ben")
        )

        repeat(3) {
            game.throwDart(20, Multiplier.TRIPLE)
        }

        val statistics = game.state.statistics[0]
        assertEquals(1, statistics.one80s)
        assertEquals(180, statistics.highestCheckout)
        assertEquals(180.0, statistics.threeDartAverage!!, 0.001)
        assertNull(statistics.first9Average)
    }

    @Test
    fun first9AverageUsesFirstNineMatchDarts() {
        val game = MatchGame(
            startingScore = 901,
            finishRule = FinishRule.STRAIGHT,
            playerNames = listOf("Ada", "Ben")
        )

        repeat(3) { round ->
            repeat(3) {
                game.throwDart(20, Multiplier.TRIPLE)
            }
            if (round < 2) {
                repeat(3) {
                    game.throwDart(0, Multiplier.SINGLE)
                }
            }
        }

        val statistics = game.state.statistics[0]
        assertEquals(9, statistics.dartsThrown)
        assertEquals(180.0, statistics.first9Average!!, 0.001)
        assertEquals(180.0, statistics.threeDartAverage!!, 0.001)
    }

    @Test
    fun undoRecalculatesStatistics() {
        val game = MatchGame(
            startingScore = 201,
            finishRule = FinishRule.DOUBLE,
            playerNames = listOf("Ada", "Ben")
        )
        game.throwDart(20, Multiplier.DOUBLE)
        assertEquals(1, game.state.statistics[0].dartsThrown)

        assertTrue(game.undo())

        val statistics = game.state.statistics[0]
        assertEquals(0, statistics.dartsThrown)
        assertEquals(0, statistics.doubleAttempts)
        assertNull(statistics.threeDartAverage)
        assertEquals(201, game.gameState.players[0].remaining)
    }

    private fun newGame(config: MatchConfig = MatchConfig()): MatchGame = MatchGame(
        startingScore = 60,
        finishRule = FinishRule.MASTER,
        playerNames = listOf("Ada", "Ben"),
        config = config
    )
}
