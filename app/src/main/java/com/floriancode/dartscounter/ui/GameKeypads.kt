package com.floriancode.dartscounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floriancode.dartscounter.game.InputMethod
import com.floriancode.dartscounter.game.Multiplier

@Composable
fun GameBottomBar(
    modifier: Modifier,
    inputMethod: InputMethod,
    input: String,
    selectedMultiplier: Multiplier,
    canUndo: Boolean,
    canEndTurn: Boolean,
    onInputChange: (String) -> Unit,
    onMultiplierChange: (Multiplier) -> Unit,
    onThrow: (Int, Multiplier) -> Unit,
    onUndo: () -> Unit,
    onEndTurn: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            when (inputMethod) {
                InputMethod.NUMBER_THEN_MULTIPLIER -> NumberThenMultiplierKeypad(
                    modifier = Modifier.fillMaxSize(),
                    input = input,
                    canUndo = canUndo,
                    canEndTurn = canEndTurn,
                    onInputChange = onInputChange,
                    onThrow = onThrow,
                    onUndo = onUndo,
                    onEndTurn = onEndTurn
                )
                InputMethod.MULTIPLIER_THEN_NUMBER -> MultiplierThenNumberKeypad(
                    modifier = Modifier.fillMaxSize(),
                    selectedMultiplier = selectedMultiplier,
                    canUndo = canUndo,
                    canEndTurn = canEndTurn,
                    onMultiplierChange = onMultiplierChange,
                    onThrow = onThrow,
                    onUndo = onUndo,
                    onEndTurn = onEndTurn
                )
            }
        }
    }
}

@Composable
private fun NumberThenMultiplierKeypad(
    modifier: Modifier,
    input: String,
    canUndo: Boolean,
    canEndTurn: Boolean,
    onInputChange: (String) -> Unit,
    onThrow: (Int, Multiplier) -> Unit,
    onUndo: () -> Unit,
    onEndTurn: () -> Unit
) {
    fun canThrow(multiplier: Multiplier): Boolean {
        val number = input.toIntOrNull() ?: return false
        return number in 1..20 || number == 25 && multiplier != Multiplier.TRIPLE
    }

    fun appendNumber(value: String) {
        val candidate = when {
            value == "25" -> "25"
            input == "0" -> value
            else -> input + value
        }
        val number = candidate.toIntOrNull()
        if (candidate.length <= 2 && number != null && number in 0..25) {
            onInputChange(candidate)
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        NumberMultiplierRow(
            numbers = listOf("7", "8", "9"),
            actionText = "S",
            actionEnabled = canThrow(Multiplier.SINGLE),
            onNumber = ::appendNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.SINGLE) }
            }
        )
        NumberMultiplierRow(
            numbers = listOf("4", "5", "6"),
            actionText = "D",
            actionEnabled = canThrow(Multiplier.DOUBLE),
            onNumber = ::appendNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.DOUBLE) }
            }
        )
        NumberMultiplierRow(
            numbers = listOf("1", "2", "3"),
            actionText = "T",
            actionEnabled = canThrow(Multiplier.TRIPLE),
            onNumber = ::appendNumber,
            onAction = {
                input.toIntOrNull()?.let { onThrow(it, Multiplier.TRIPLE) }
            }
        )
        NumberMultiplierRow(
            numbers = listOf("0", "25", "⌫"),
            actionText = "Miss",
            actionEnabled = true,
            actionRole = KeyRole.ACTION,
            onNumber = { value ->
                if (value == "⌫") onInputChange(input.dropLast(1)) else appendNumber(value)
            },
            onAction = { onThrow(0, Multiplier.SINGLE) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                CalculatorButton(
                    text = "↶",
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                    role = KeyRole.ACTION
                )
            }
            CalculatorButton(
                text = "Zug vorzeitig beenden",
                onClick = onEndTurn,
                enabled = canEndTurn,
                modifier = Modifier
                    .weight(3f)
                    .height(62.dp),
                role = KeyRole.ACTION
            )
        }
    }
}

@Composable
private fun NumberMultiplierRow(
    numbers: List<String>,
    actionText: String,
    actionEnabled: Boolean,
    onNumber: (String) -> Unit,
    onAction: () -> Unit,
    actionRole: KeyRole = KeyRole.MULTIPLIER
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { number ->
            Box(modifier = Modifier.weight(1f)) {
                CalculatorButton(
                    text = number,
                    onClick = { onNumber(number) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                    role = KeyRole.NUMBER
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            CalculatorButton(
                text = actionText,
                onClick = onAction,
                enabled = actionEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                role = actionRole
            )
        }
    }
}

@Composable
private fun MultiplierThenNumberKeypad(
    modifier: Modifier,
    selectedMultiplier: Multiplier,
    canUndo: Boolean,
    canEndTurn: Boolean,
    onMultiplierChange: (Multiplier) -> Unit,
    onThrow: (Int, Multiplier) -> Unit,
    onUndo: () -> Unit,
    onEndTurn: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Multiplier.DOUBLE, Multiplier.TRIPLE).forEach { multiplier ->
                Box(modifier = Modifier.weight(1f)) {
                    CalculatorButton(
                        text = multiplier.shortDisplayName(),
                        onClick = {
                            onMultiplierChange(
                                if (selectedMultiplier == multiplier) {
                                    Multiplier.SINGLE
                                } else {
                                    multiplier
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        role = if (selectedMultiplier == multiplier) {
                            KeyRole.SELECTED
                        } else {
                            KeyRole.MODIFIER
                        }
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                CalculatorButton(
                    text = "Miss",
                    onClick = { onThrow(0, selectedMultiplier) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    role = KeyRole.ACTION
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                CalculatorButton(
                    text = "↶",
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    role = KeyRole.ACTION
                )
            }
        }

        listOf(
            listOf(1, 2, 3, 4, 5),
            listOf(6, 7, 8, 9, 10),
            listOf(11, 12, 13, 14, 15),
            listOf(16, 17, 18, 19, 20)
        ).forEach { numbers ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                numbers.forEach { number ->
                    Box(modifier = Modifier.weight(1f)) {
                        CalculatorButton(
                            text = number.toString(),
                            onClick = { onThrow(number, selectedMultiplier) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            role = KeyRole.NUMBER
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                CalculatorButton(
                    text = "25",
                    onClick = { onThrow(25, selectedMultiplier) },
                    enabled = selectedMultiplier != Multiplier.TRIPLE,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    role = KeyRole.NUMBER
                )
            }
            CalculatorButton(
                text = "Zug vorzeitig beenden",
                onClick = onEndTurn,
                enabled = canEndTurn,
                modifier = Modifier
                    .weight(4f)
                    .height(56.dp),
                role = KeyRole.ACTION
            )
        }
    }
}

private enum class KeyRole {
    NUMBER,
    MULTIPLIER,
    MODIFIER,
    SELECTED,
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
        KeyRole.NUMBER, KeyRole.MODIFIER -> MaterialTheme.colorScheme.surfaceContainerHighest
        KeyRole.MULTIPLIER -> MaterialTheme.colorScheme.primaryContainer
        KeyRole.SELECTED -> MaterialTheme.colorScheme.primary
        KeyRole.ACTION -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (role) {
        KeyRole.NUMBER, KeyRole.MODIFIER -> MaterialTheme.colorScheme.onSurface
        KeyRole.MULTIPLIER -> MaterialTheme.colorScheme.onPrimaryContainer
        KeyRole.SELECTED -> MaterialTheme.colorScheme.onPrimary
        KeyRole.ACTION -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val alpha = if (enabled) 1f else 0.38f

    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = containerColor.copy(alpha = alpha),
        contentColor = contentColor.copy(alpha = alpha),
        border = if (role == KeyRole.SELECTED) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = if (text.length > 2) 16.sp else 24.sp,
                fontWeight = if (role == KeyRole.SELECTED) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
