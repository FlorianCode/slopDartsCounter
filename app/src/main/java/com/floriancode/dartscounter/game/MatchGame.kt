package com.floriancode.dartscounter.game

enum class LegFormat {
    FIRST_TO,
    BEST_OF
}

data class MatchConfig(
    val setsToWin: Int = 1,
    val legFormat: LegFormat = LegFormat.FIRST_TO,
    val legsTarget: Int = 1
) {
    init {
        require(setsToWin > 0)
        require(legsTarget > 0)
        require(legFormat == LegFormat.FIRST_TO || legsTarget % 2 == 1)
    }

    val isSingleLeg: Boolean
        get() = setsToWin == 1 && legFormat == LegFormat.FIRST_TO && legsTarget == 1
}

data class PlayerStatistics(
    val dartsThrown: Int,
    val totalScored: Int,
    val first9Average: Double?,
    val doubleAttempts: Int,
    val doubleHits: Int,
    val highestCheckout: Int?,
    val one80s: Int,
    val busts: Int,
    val legsWon: Int,
    val setsWon: Int
) {
    val threeDartAverage: Double?
        get() = if (dartsThrown == 0) null else totalScored * 3.0 / dartsThrown

    val doubleQuote: Double?
        get() = if (doubleAttempts == 0) null else doubleHits * 100.0 / doubleAttempts
}

data class MatchState(
    val config: MatchConfig,
    val setsWon: List<Int>,
    val legsWon: List<Int>,
    val setsPlayed: Int,
    val legsPlayedInSet: Int,
    val totalLegsPlayed: Int,
    val matchWinnerIndex: Int?,
    val legSetWinnerIndex: Int?,
    val statistics: List<PlayerStatistics>
)

class MatchGame(
    val startingScore: Int,
    val finishRule: FinishRule,
    playerNames: List<String>,
    val config: MatchConfig = MatchConfig()
) {
    val playerNames: List<String> = playerNames.map { it.trim() }

    private var completedLegs: List<GameState> = emptyList()
    private var currentGame = DartsGame(startingScore, finishRule, this.playerNames)

    val gameState: GameState
        get() = currentGame.state

    val state: MatchState
        get() = buildState()

    fun throwDart(number: Int, multiplier: Multiplier): ThrowResult =
        currentGame.throwDart(number, multiplier)

    fun endTurn() {
        currentGame.endTurn()
    }

    fun undo(): Boolean {
        if (currentGame.state.winnerIndex != null) return false
        return currentGame.undo()
    }

    fun nextLeg() {
        check(currentGame.state.winnerIndex != null)
        check(state.matchWinnerIndex == null)
        completedLegs = completedLegs + currentGame.state
        val startingPlayerIndex = completedLegs.size % playerNames.size
        currentGame = DartsGame(
            startingScore = startingScore,
            finishRule = finishRule,
            playerNames = playerNames,
            startingPlayerIndex = startingPlayerIndex
        )
    }

    private fun buildState(): MatchState {
        val current = currentGame.state
        val legsForStatistics = completedLegs + current
        val scoredLegs = completedLegs + listOfNotNull(current.takeIf { it.winnerIndex != null })
        val playerCount = playerNames.size
        val setsWon = IntArray(playerCount)
        val totalLegsWon = IntArray(playerCount)
        var legsWon = IntArray(playerCount)
        var setsPlayed = 0
        var legsInSet = 0
        var matchWinnerIndex: Int? = null
        var legSetWinnerIndex: Int? = null

        for (leg in scoredLegs) {
            if (matchWinnerIndex != null) break
            val winnerIndex = leg.winnerIndex ?: continue
            legsWon[winnerIndex] += 1
            totalLegsWon[winnerIndex] += 1
            legsInSet += 1
            val setWinnerIndex = findSetWinner(legsWon, legsInSet, winnerIndex)
            legSetWinnerIndex = setWinnerIndex
            if (setWinnerIndex != null) {
                setsWon[setWinnerIndex] += 1
                setsPlayed += 1
                legsWon = IntArray(playerCount)
                legsInSet = 0
                if (setsWon[setWinnerIndex] >= config.setsToWin) {
                    matchWinnerIndex = setWinnerIndex
                }
            }
        }

        if (current.winnerIndex == null) {
            legSetWinnerIndex = null
        }

        return MatchState(
            config = config,
            setsWon = setsWon.toList(),
            legsWon = legsWon.toList(),
            setsPlayed = setsPlayed,
            legsPlayedInSet = legsInSet,
            totalLegsPlayed = scoredLegs.size,
            matchWinnerIndex = matchWinnerIndex,
            legSetWinnerIndex = legSetWinnerIndex,
            statistics = calculateStatistics(
                legs = legsForStatistics,
                legsWon = totalLegsWon.toList(),
                setsWon = setsWon.toList()
            )
        )
    }

    private fun findSetWinner(
        legsWon: IntArray,
        legsInSet: Int,
        lastLegWinnerIndex: Int
    ): Int? {
        when (config.legFormat) {
            LegFormat.FIRST_TO -> {
                if (legsWon[lastLegWinnerIndex] >= config.legsTarget) {
                    return lastLegWinnerIndex
                }
            }
            LegFormat.BEST_OF -> {
                if (legsWon[lastLegWinnerIndex] > config.legsTarget / 2) {
                    return lastLegWinnerIndex
                }
                if (legsInSet >= config.legsTarget) {
                    val maxWins = legsWon.maxOrNull() ?: return null
                    val leaders = legsWon.indices.filter { legsWon[it] == maxWins }
                    if (leaders.size == 1) {
                        return leaders.first()
                    }
                }
            }
        }
        return null
    }
}

private fun calculateStatistics(
    legs: List<GameState>,
    legsWon: List<Int>,
    setsWon: List<Int>
): List<PlayerStatistics> {
    val turnsByPlayer = Array(legsWon.size) { mutableListOf<Turn>() }
    legs.forEach { leg ->
        leg.completedTurns.forEach { turn ->
            turnsByPlayer[turn.playerIndex] += turn
        }
        if (leg.currentTurn.isNotEmpty()) {
            val playerIndex = leg.currentPlayerIndex
            turnsByPlayer[playerIndex] += Turn(
                playerIndex = playerIndex,
                darts = leg.currentTurn,
                startRemaining = leg.turnStartRemaining,
                endRemaining = leg.players[playerIndex].remaining,
                bust = false,
                won = false
            )
        }
    }

    return List(legsWon.size) { playerIndex ->
        val turns = turnsByPlayer[playerIndex]
        val darts = turns.flatMap { it.darts }
        val orderedScores = turns.flatMap { turn ->
            turn.darts.map { dart -> if (turn.bust) 0 else dart.score }
        }
        val totalScored = turns.sumOf { turn ->
            if (turn.bust) 0 else turn.darts.sumOf { it.score }
        }
        PlayerStatistics(
            dartsThrown = darts.size,
            totalScored = totalScored,
            first9Average = if (orderedScores.size >= 9) {
                orderedScores.take(9).sum() / 3.0
            } else {
                null
            },
            doubleAttempts = darts.count { it.multiplier == Multiplier.DOUBLE },
            doubleHits = darts.count {
                it.multiplier == Multiplier.DOUBLE && it.number > 0
            },
            highestCheckout = turns.filter { it.won }.maxOfOrNull { it.startRemaining },
            one80s = turns.count { turn ->
                !turn.bust && turn.darts.size == 3 && turn.darts.all {
                    it.number == 20 && it.multiplier == Multiplier.TRIPLE
                }
            },
            busts = turns.count { it.bust },
            legsWon = legsWon[playerIndex],
            setsWon = setsWon[playerIndex]
        )
    }
}
