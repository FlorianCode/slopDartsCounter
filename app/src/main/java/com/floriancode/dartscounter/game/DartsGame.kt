package com.floriancode.dartscounter.game

enum class ScoreMode {
    SCORE_301,
    SCORE_501,
    CUSTOM
}

enum class FinishRule {
    STRAIGHT,
    SINGLE,
    DOUBLE,
    TRIPLE,
    MASTER
}

enum class Multiplier(val factor: Int) {
    SINGLE(1),
    DOUBLE(2),
    TRIPLE(3)
}

enum class BustReason {
    OVER_SCORE,
    INVALID_FINISH,
    DEAD_SCORE
}

data class Dart(val number: Int, val multiplier: Multiplier) {
    val score: Int
        get() = number * multiplier.factor

    fun displayName(): String = when {
        number == 0 -> "Miss"
        number == 25 && multiplier == Multiplier.DOUBLE -> "Bull"
        number == 25 && multiplier == Multiplier.SINGLE -> "25"
        else -> "${multiplier.name.first()}$number"
    }
}

data class PlayerState(val name: String, val remaining: Int)

data class ThrowResult(
    val playerIndex: Int,
    val dart: Dart,
    val scoreBefore: Int,
    val scoreAfter: Int,
    val bustReason: BustReason?,
    val won: Boolean
) {
    val bust: Boolean
        get() = bustReason != null
}

data class Turn(
    val playerIndex: Int,
    val darts: List<Dart>,
    val startRemaining: Int,
    val endRemaining: Int,
    val bust: Boolean,
    val won: Boolean
)

data class GameState(
    val startingScore: Int,
    val finishRule: FinishRule,
    val players: List<PlayerState>,
    val currentPlayerIndex: Int = 0,
    val currentTurn: List<Dart> = emptyList(),
    val completedTurns: List<Turn> = emptyList(),
    val turnStartRemaining: Int = startingScore,
    val winnerIndex: Int? = null,
    val lastResult: ThrowResult? = null,
    val revision: Int = 0
)

class DartsGame(
    startingScore: Int,
    finishRule: FinishRule,
    playerNames: List<String>,
    startingPlayerIndex: Int = 0
) {
    var state: GameState
        private set

    private val snapshots = mutableListOf<GameState>()

    init {
        require(startingScore > 0)
        require(playerNames.isNotEmpty())
        require(playerNames.all { it.isNotBlank() })
        require(startingPlayerIndex in playerNames.indices)
        state = GameState(
            startingScore = startingScore,
            finishRule = finishRule,
            players = playerNames.map { PlayerState(it.trim(), startingScore) },
            currentPlayerIndex = startingPlayerIndex
        )
    }

    fun throwDart(number: Int, multiplier: Multiplier): ThrowResult {
        check(state.winnerIndex == null)
        val validNumber = number in 1..20 ||
            number == 25 && multiplier != Multiplier.TRIPLE ||
            number == 0
        require(validNumber)

        val playerIndex = state.currentPlayerIndex
        val scoreBefore = state.players[playerIndex].remaining
        val dart = Dart(number, multiplier)
        val exact = dart.score == scoreBefore
        val bustReason = when {
            dart.score > scoreBefore -> BustReason.OVER_SCORE
            exact && !allowsFinish(dart, state.finishRule) -> BustReason.INVALID_FINISH
            dart.score < scoreBefore && isDeadScore(scoreBefore - dart.score, state.finishRule) -> BustReason.DEAD_SCORE
            else -> null
        }
        val won = exact && bustReason == null
        val darts = state.currentTurn + dart
        val result = ThrowResult(
            playerIndex = playerIndex,
            dart = dart,
            scoreBefore = scoreBefore,
            scoreAfter = if (bustReason == null) scoreBefore - dart.score else state.turnStartRemaining,
            bustReason = bustReason,
            won = won
        )

        snapshots += state

        if (bustReason != null) {
            val resetPlayers = state.players.mapIndexed { index, player ->
                if (index == playerIndex) player.copy(remaining = state.turnStartRemaining) else player
            }
            val nextPlayer = (playerIndex + 1) % state.players.size
            val turn = Turn(
                playerIndex = playerIndex,
                darts = darts,
                startRemaining = state.turnStartRemaining,
                endRemaining = state.turnStartRemaining,
                bust = true,
                won = false
            )
            state = state.copy(
                players = resetPlayers,
                currentPlayerIndex = nextPlayer,
                currentTurn = emptyList(),
                completedTurns = state.completedTurns + turn,
                turnStartRemaining = resetPlayers[nextPlayer].remaining,
                lastResult = result,
                revision = state.revision + 1
            )
            return result
        }

        val updatedPlayers = state.players.mapIndexed { index, player ->
            if (index == playerIndex) player.copy(remaining = scoreBefore - dart.score) else player
        }

        if (won) {
            val turn = Turn(
                playerIndex = playerIndex,
                darts = darts,
                startRemaining = state.turnStartRemaining,
                endRemaining = 0,
                bust = false,
                won = true
            )
            state = state.copy(
                players = updatedPlayers,
                currentTurn = emptyList(),
                completedTurns = state.completedTurns + turn,
                winnerIndex = playerIndex,
                lastResult = result,
                revision = state.revision + 1
            )
            return result
        }

        if (darts.size == 3) {
            val nextPlayer = (playerIndex + 1) % state.players.size
            val turn = Turn(
                playerIndex = playerIndex,
                darts = darts,
                startRemaining = state.turnStartRemaining,
                endRemaining = updatedPlayers[playerIndex].remaining,
                bust = false,
                won = false
            )
            state = state.copy(
                players = updatedPlayers,
                currentPlayerIndex = nextPlayer,
                currentTurn = emptyList(),
                completedTurns = state.completedTurns + turn,
                turnStartRemaining = updatedPlayers[nextPlayer].remaining,
                lastResult = result,
                revision = state.revision + 1
            )
            return result
        }

        state = state.copy(
            players = updatedPlayers,
            currentTurn = darts,
            lastResult = result,
            revision = state.revision + 1
        )
        return result
    }

    fun endTurn() {
        check(state.winnerIndex == null)
        check(state.currentTurn.isNotEmpty())
        snapshots += state

        val playerIndex = state.currentPlayerIndex
        val nextPlayer = (playerIndex + 1) % state.players.size
        val turn = Turn(
            playerIndex = playerIndex,
            darts = state.currentTurn,
            startRemaining = state.turnStartRemaining,
            endRemaining = state.players[playerIndex].remaining,
            bust = false,
            won = false
        )
        state = state.copy(
            currentPlayerIndex = nextPlayer,
            currentTurn = emptyList(),
            completedTurns = state.completedTurns + turn,
            turnStartRemaining = state.players[nextPlayer].remaining,
            lastResult = null,
            revision = state.revision + 1
        )
    }

    fun undo(): Boolean {
        if (snapshots.isEmpty()) return false
        state = snapshots.removeAt(snapshots.lastIndex)
        return true
    }

}

internal fun allowsFinish(dart: Dart, finishRule: FinishRule): Boolean = when (finishRule) {
    FinishRule.STRAIGHT -> true
    FinishRule.SINGLE -> dart.multiplier == Multiplier.SINGLE
    FinishRule.DOUBLE -> dart.multiplier == Multiplier.DOUBLE
    FinishRule.TRIPLE -> dart.multiplier == Multiplier.TRIPLE
    FinishRule.MASTER -> dart.multiplier == Multiplier.DOUBLE || dart.multiplier == Multiplier.TRIPLE
}

internal fun isDeadScore(remaining: Int, finishRule: FinishRule): Boolean = when (finishRule) {
    FinishRule.DOUBLE, FinishRule.MASTER -> remaining == 1
    FinishRule.TRIPLE -> remaining <= 2
    FinishRule.STRAIGHT, FinishRule.SINGLE -> false
}
