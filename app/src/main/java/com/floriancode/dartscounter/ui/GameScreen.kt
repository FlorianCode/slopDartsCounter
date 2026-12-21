package com.floriancode.dartscounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floriancode.dartscounter.game.BustReason
import com.floriancode.dartscounter.game.GameState
import com.floriancode.dartscounter.game.GameViewModel
import com.floriancode.dartscounter.game.Multiplier
import com.floriancode.dartscounter.game.PlayerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: GameViewModel, state: GameState) {
    var input by rememberSaveable { mutableStateOf("") }
    var confirmNewGame by rememberSaveable { mutableStateOf(false) }
    val currentPlayer = state.players[state.currentPlayerIndex]
    val winner = state.winnerIndex?.let { state.players[it] }

    LaunchedEffect(state.revision) {
        input = ""
    }

    fun appendNumber(value: String) {
        val candidate = when {
            value == "25" -> "25"
            input == "0" -> value
            else -> input + value
        }
        val number = candidate.toIntOrNull()
        if (candidate.length <= 2 && number != null && number in 0..25) {
            input = candidate
        }
    }

    fun canThrow(multiplier: Multiplier): Boolean {
        val number = input.toIntOrNull() ?: return false
        return number in 1..20 || number == 25 && multiplier != Multiplier.TRIPLE
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Darts") },
                navigationIcon = {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = state.revision > 0
                    ) {
                        Text(text = "↶", fontSize = 26.sp)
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
        ) {
            PlayerScoreRow(state)
            Spacer(modifier = Modifier.height(12.dp))
            ScoreDisplay(state, currentPlayer, input)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = resultMessage(state),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (input.isNotEmpty()) {
                    TextButton(onClick = { input = "" }) {
                        Text("C")
                    }
                }
            }
            Text(
                text = if (state.currentTurn.isEmpty()) {
                    "Noch kein Dart in diesem Zug"
                } else {
                    "Dieser Zug: ${state.currentTurn.joinToString(" · ") { it.displayName() }}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (winner != null) {
                WinnerCard(viewModel, state, winner)
            } else {
                CalculatorKeypad(
                    input = input,
                    canThrow = ::canThrow,
                    onNumber = ::appendNumber,
                    onBackspace = { input = input.dropLast(1) },
                    onMiss = { viewModel.throwDart(0, Multiplier.SINGLE) },
                    onThrow = { number, multiplier ->
                        viewModel.throwDart(number, multiplier)
                    }
                )
                TextButton(
                    onClick = viewModel::endTurn,
                    enabled = state.currentTurn.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Zug vorzeitig beenden")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
private fun PlayerScoreRow(state: GameState) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(state.players) { index, player ->
            val active = index == state.currentPlayerIndex && state.winnerIndex == null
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
                }
            }
        }
    }
}

@Composable
private fun ScoreDisplay(state: GameState, currentPlayer: PlayerState, input: String) {
    val inputNumber = input.toIntOrNull()
    val invalidInput = input.isNotEmpty() && inputNumber != null &&
        inputNumber !in 1..20 && inputNumber != 25 && inputNumber != 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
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
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = input.ifEmpty { currentPlayer.remaining.toString() },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontSize = 64.sp,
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
private fun CalculatorKeypad(
    input: String,
    canThrow: (Multiplier) -> Boolean,
    onNumber: (String) -> Unit,
    onBackspace: () -> Unit,
    onMiss: () -> Unit,
    onThrow: (Int, Multiplier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KeypadRow(
            numbers = listOf("7", "8", "9"),
            actionText = "S",
            actionEnabled = canThrow(Multiplier.SINGLE),
            onNumber = onNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.SINGLE) }
            }
        )
        KeypadRow(
            numbers = listOf("4", "5", "6"),
            actionText = "D",
            actionEnabled = canThrow(Multiplier.DOUBLE),
            onNumber = onNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.DOUBLE) }
            }
        )
        KeypadRow(
            numbers = listOf("1", "2", "3"),
            actionText = "T",
            actionEnabled = canThrow(Multiplier.TRIPLE),
            onNumber = onNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.TRIPLE) }
            }
        )
        KeypadRow(
            numbers = listOf("0", "25", "⌫"),
            actionText = "Miss",
            actionEnabled = true,
            actionRole = KeyRole.ACTION,
            onNumber = { value ->
                if (value == "⌫") onBackspace() else onNumber(value)
            },
            onAction = onMiss
        )
    }
}

@Composable
private fun KeypadRow(
    numbers: List<String>,
    actionText: String,
    actionEnabled: Boolean,
    onNumber: (String) -> Unit,
    onAction: () -> Unit,
    actionRole: KeyRole = KeyRole.MULTIPLIER
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { number ->
            CalculatorButton(
                text = number,
                onClick = { onNumber(number) },
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f),
                role = KeyRole.NUMBER
            )
        }
        CalculatorButton(
            text = actionText,
            onClick = onAction,
            enabled = actionEnabled,
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f),
            role = actionRole
        )
    }
}

private enum class KeyRole {
    NUMBER,
    MULTIPLIER,
    ACTION
}

@Composable
private fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: KeyRole
) {
    val containerColor = when (role) {
        KeyRole.NUMBER -> MaterialTheme.colorScheme.surfaceContainerHighest
        KeyRole.MULTIPLIER -> MaterialTheme.colorScheme.primaryContainer
        KeyRole.ACTION -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (role) {
        KeyRole.NUMBER -> MaterialTheme.colorScheme.onSurface
        KeyRole.MULTIPLIER -> MaterialTheme.colorScheme.onPrimaryContainer
        KeyRole.ACTION -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.38f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = PaddingValues(2.dp)
    ) {
        Text(
            text = text,
            fontSize = if (text.length > 2) 16.sp else 24.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun WinnerCard(viewModel: GameViewModel, state: GameState, winner: PlayerState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Game Shot!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${winner.name} gewinnt",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${state.startingScore} · ${state.finishRule.displayName()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = viewModel::newGame,
                shape = CircleShape
            ) {
                Text("Neues Spiel")
            }
        }
    }
}

private fun resultMessage(state: GameState): String {
    val result = state.lastResult ?: return "Zahl eingeben, dann S, D oder T wählen."
    val name = state.players[result.playerIndex].name
    return when (result.bustReason) {
        BustReason.OVER_SCORE -> "$name: Bust – zu viele Punkte."
        BustReason.INVALID_FINISH -> "$name: Bust – Finish nicht erlaubt."
        BustReason.DEAD_SCORE -> "$name: Bust – Restscore nicht auscheckbar."
        null -> if (result.won) {
            "$name: Game Shot!"
        } else {
            "$name: ${result.dart.displayName()} · ${result.dart.score} Punkte"
        }
    }
}
