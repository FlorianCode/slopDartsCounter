package com.floriancode.dartscounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floriancode.dartscounter.game.CheckoutFinder
import com.floriancode.dartscounter.game.GameState
import com.floriancode.dartscounter.game.GameViewModel
import com.floriancode.dartscounter.game.InputMethod
import com.floriancode.dartscounter.game.MatchState
import com.floriancode.dartscounter.game.Multiplier
import com.floriancode.dartscounter.game.PlayerState
import com.floriancode.dartscounter.game.PlayerStatistics
import com.floriancode.dartscounter.sound.DartSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: GameViewModel, state: GameState) {
    var input by rememberSaveable { mutableStateOf("") }
    var selectedMultiplier by rememberSaveable { mutableStateOf(Multiplier.SINGLE) }
    var confirmNewGame by rememberSaveable { mutableStateOf(false) }
    val matchState = viewModel.matchState ?: return
    val context = LocalContext.current
    val soundPlayer = remember { DartSoundPlayer(context.applicationContext) }
    val currentPlayer = state.players[state.currentPlayerIndex]
    val winner = state.winnerIndex?.let { state.players[it] }
    val dartsLeft = (3 - state.currentTurn.size).coerceIn(0, 3)
    val checkouts = remember(currentPlayer.remaining, state.finishRule, dartsLeft) {
        CheckoutFinder.find(
            remaining = currentPlayer.remaining,
            finishRule = state.finishRule,
            maxDarts = dartsLeft
        )
    }

    DisposableEffect(soundPlayer) {
        onDispose { soundPlayer.release() }
    }

    val onThrow: (Int, Multiplier) -> Unit = { number, multiplier ->
        viewModel.throwDart(number, multiplier)
        soundPlayer.play()
        if (viewModel.inputMethod == InputMethod.MULTIPLIER_THEN_NUMBER) {
            selectedMultiplier = Multiplier.SINGLE
        }
    }

    val onUndo: () -> Unit = {
        viewModel.undo()
        selectedMultiplier = Multiplier.SINGLE
    }

    val onEndTurn: () -> Unit = {
        viewModel.endTurn()
        selectedMultiplier = Multiplier.SINGLE
    }

    LaunchedEffect(state.revision, viewModel.inputMethod) {
        input = ""
        selectedMultiplier = Multiplier.SINGLE
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Darts", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (matchState.config.isSingleLeg) {
                                viewModel.inputMethod.displayName()
                            } else {
                                "Sets ${matchState.setsWon.joinToString("-")} · " +
                                    "Legs ${matchState.legsWon.joinToString("-")}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            selectedMultiplier = Multiplier.SINGLE
                            viewModel.toggleInputMethod()
                        }
                    ) {
                        Text(text = "⇄", fontSize = 24.sp)
                    }
                },
                actions = {
                    TextButton(onClick = { confirmNewGame = true }) {
                        Text("Neu")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp)
            ) {
                PlayerScoreRow(state, matchState)
                Spacer(modifier = Modifier.height(12.dp))
                ScoreDisplay(
                    state = state,
                    currentPlayer = currentPlayer,
                    input = input
                )
                Spacer(modifier = Modifier.height(8.dp))
                ThrowInfoTile(state, currentPlayer)
                if (winner == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CheckoutInfoTile(checkouts, dartsLeft)
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                    WinnerCard(viewModel, state, matchState)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            if (winner == null) {
                GameBottomBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    inputMethod = viewModel.inputMethod,
                    input = input,
                    selectedMultiplier = selectedMultiplier,
                    canUndo = state.revision > 0,
                    canEndTurn = state.currentTurn.isNotEmpty(),
                    onInputChange = { input = it },
                    onMultiplierChange = { selectedMultiplier = it },
                    onThrow = onThrow,
                    onUndo = onUndo,
                    onEndTurn = onEndTurn
                )
            }
        }
    }

    if (confirmNewGame) {
        AlertDialog(
            onDismissRequest = { confirmNewGame = false },
            title = { Text("Neues Spiel?") },
            text = { Text("Namen und Spielstand werden verworfen.") },
            confirmButton = {
                TextButton(onClick = viewModel::newGame) {
                    Text("Verwerfen")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmNewGame = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@Composable
private fun PlayerScoreRow(state: GameState, matchState: MatchState) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(state.players) { index, player ->
            val active = index == state.currentPlayerIndex && state.winnerIndex == null
            val statistics = matchState.statistics[index]
            Surface(
                modifier = Modifier.width(132.dp),
                shape = RoundedCornerShape(20.dp),
                color = if (active) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = if (active) {
                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = player.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = player.remaining.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ø ${formatAverage(statistics.threeDartAverage)}",
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!matchState.config.isSingleLeg) {
                        Text(
                            text = "Sets ${statistics.setsWon} · Legs ${matchState.legsWon[index]}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreDisplay(
    state: GameState,
    currentPlayer: PlayerState,
    input: String
) {
    val inputNumber = input.toIntOrNull()
    val invalidInput = input.isNotEmpty() && inputNumber != null &&
        inputNumber !in 1..20 && inputNumber != 25 && inputNumber != 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row {
                Text(
                    text = currentPlayer.name,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = state.finishRule.displayName(),
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = input.ifEmpty { currentPlayer.remaining.toString() },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontSize = 60.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1
            )
            Text(
                text = when {
                    invalidInput -> "Gültig sind 1–20 oder 25"
                    input.isNotEmpty() -> "${currentPlayer.remaining} verbleibend · S, D oder T wählen"
                    else -> "${state.startingScore} Start · verbleibender Score"
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = if (invalidInput) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun ThrowInfoTile(state: GameState, currentPlayer: PlayerState) {
    val lastTurn = state.completedTurns.lastOrNull {
        it.playerIndex == state.currentPlayerIndex
    }
    val (title, value) = when {
        state.currentTurn.isNotEmpty() -> {
            "${currentPlayer.name} · dieser Zug" to
                state.currentTurn.joinToString(" · ") { it.displayName() }
        }
        lastTurn != null -> {
            "${currentPlayer.name} · letzter Zug" to buildString {
                append(lastTurn.darts.joinToString(" · ") { it.displayName() })
                if (lastTurn.bust) append(" · Bust")
                if (lastTurn.won) append(" · Game Shot")
                if (!lastTurn.bust && !lastTurn.won) append(" → ${lastTurn.endRemaining}")
            }
        }
        else -> "${currentPlayer.name} · Würfe" to "Noch kein Dart geworfen"
    }
    InfoTile(title = title, value = value)
}

@Composable
private fun CheckoutInfoTile(checkouts: List<List<com.floriancode.dartscounter.game.Dart>>, dartsLeft: Int) {
    val title = if (dartsLeft == 1) {
        "Finish mit 1 Dart"
    } else {
        "Finish mit bis zu $dartsLeft Darts"
    }
    val value = if (checkouts.isEmpty()) {
        "Kein gültiges Finish in diesem Zug"
    } else {
        checkouts.take(2).joinToString("   ·   ") { checkout ->
            checkout.joinToString(" + ") { it.displayName() }
        }
    }
    InfoTile(title = title, value = value)
}

@Composable
private fun InfoTile(title: String, value: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WinnerCard(viewModel: GameViewModel, state: GameState, matchState: MatchState) {
    val matchWinnerIndex = matchState.matchWinnerIndex
    val displayWinnerIndex = matchWinnerIndex
        ?: matchState.legSetWinnerIndex
        ?: state.winnerIndex
        ?: return
    val title = when {
        matchWinnerIndex != null -> "Game Shot!"
        matchState.legSetWinnerIndex != null -> "Set gewonnen!"
        else -> "Leg gewonnen!"
    }
    val resultText = when {
        matchWinnerIndex != null -> "den Match"
        matchState.legSetWinnerIndex != null -> "das Set"
        else -> "das Leg"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${state.players[displayWinnerIndex].name} gewinnt $resultText",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${state.startingScore} · ${state.finishRule.displayName()}",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = matchState.config.displayName(),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!matchState.config.isSingleLeg) {
                Text(
                    text = "Sets ${matchState.setsWon.joinToString(" : ")} · " +
                        "${matchState.totalLegsPlayed} Legs",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            matchState.statistics.forEachIndexed { index, statistics ->
                StatisticsCard(state.players[index].name, statistics)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (matchWinnerIndex == null) {
                Button(
                    onClick = viewModel::nextLeg,
                    shape = CircleShape
                ) {
                    Text("Nächstes Leg")
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = viewModel::restartGame) {
                    Text("Match neu starten")
                }
            } else {
                Button(
                    onClick = viewModel::restartGame,
                    shape = CircleShape
                ) {
                    Text("Nochmal spielen")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            TextButton(onClick = viewModel::newGame) {
                Text("Namen ändern")
            }
        }
    }
}

@Composable
private fun StatisticsCard(playerName: String, statistics: PlayerStatistics) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = playerName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${statistics.dartsThrown} Darts · ${statistics.legsWon} Legs · " +
                    "${statistics.setsWon} Sets",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatisticValue(
                    label = "3-Dart Ø",
                    value = formatAverage(statistics.threeDartAverage),
                    modifier = Modifier.weight(1f)
                )
                StatisticValue(
                    label = "First 9 Ø",
                    value = formatAverage(statistics.first9Average),
                    modifier = Modifier.weight(1f)
                )
                StatisticValue(
                    label = "Double ${statistics.doubleHits}/${statistics.doubleAttempts}",
                    value = formatPercent(statistics.doubleQuote),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatisticValue(
                    label = "180er",
                    value = statistics.one80s.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatisticValue(
                    label = "Bestes Finish",
                    value = statistics.highestCheckout?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
                StatisticValue(
                    label = "Busts",
                    value = statistics.busts.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatisticValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            maxLines = 2,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
