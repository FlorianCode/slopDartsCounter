package com.floriancode.dartscounter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floriancode.dartscounter.game.FinishRule
import com.floriancode.dartscounter.game.GameViewModel
import com.floriancode.dartscounter.game.InputMethod
import com.floriancode.dartscounter.game.LegFormat
import com.floriancode.dartscounter.game.ScoreMode

@Composable
fun SetupScreen(viewModel: GameViewModel) {
    var finishMenuOpen by remember { mutableStateOf(false) }
    val setsInputValid = viewModel.setsToWinInput.toIntOrNull()?.let { it > 0 } == true
    val legsTarget = viewModel.legsTargetInput.toIntOrNull()
    val legsInputValid = legsTarget != null && legsTarget > 0 &&
        (viewModel.legFormat == LegFormat.FIRST_TO || legsTarget % 2 == 1)

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Darts Counter",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Material You · werbefrei · ohne Profile",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Spielmodus", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreMode.entries.forEach { mode ->
                    FilterChip(
                        selected = viewModel.scoreMode == mode,
                        onClick = { viewModel.updateScoreMode(mode) },
                        label = {
                            Text(
                                text = mode.displayName(),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            if (viewModel.scoreMode == ScoreMode.CUSTOM) {
                OutlinedTextField(
                    value = viewModel.customScore,
                    onValueChange = viewModel::updateCustomScore,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Startscore") },
                    supportingText = { Text("Beliebiger Wert von 1 bis 2000") },
                    isError = viewModel.startingScore !in 1..2000,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )
            }

            Text(text = "Finish", style = MaterialTheme.typography.titleMedium)
            Box {
                OutlinedButton(
                    onClick = { finishMenuOpen = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(viewModel.finishRule.displayName())
                        Text(
                            text = viewModel.finishRule.description(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = "▾", fontSize = 20.sp)
                }
                DropdownMenu(
                    expanded = finishMenuOpen,
                    onDismissRequest = { finishMenuOpen = false }
                ) {
                    FinishRule.entries.forEach { rule ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(rule.displayName())
                                    Text(
                                        text = rule.description(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                viewModel.updateFinishRule(rule)
                                finishMenuOpen = false
                            }
                        )
                    }
                }
            }

            Text(text = "Eingabemethode", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InputMethod.entries.forEach { method ->
                    FilterChip(
                        selected = viewModel.inputMethod == method,
                        onClick = { viewModel.updateInputMethod(method) },
                        label = {
                            Text(
                                text = method.displayName(),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
            Text(
                text = viewModel.inputMethod.description(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(text = "Legs & Sets", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = viewModel::toggleSetsConfiguration,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Configure Sets")
                    Text(
                        text = viewModel.matchConfig?.displayName() ?: "Ungültige Konfiguration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (viewModel.setsConfigured) "▴" else "▾",
                    fontSize = 20.sp
                )
            }

            if (viewModel.setsConfigured) {
                OutlinedTextField(
                    value = viewModel.setsToWinInput,
                    onValueChange = viewModel::updateSetsToWin,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Sets: Y") },
                    supportingText = { Text("First to Y Sets · Y ab 1") },
                    isError = !setsInputValid,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )
                Text(text = "Legs pro Set", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegFormat.entries.forEach { format ->
                        FilterChip(
                            selected = viewModel.legFormat == format,
                            onClick = { viewModel.updateLegFormat(format) },
                            label = {
                                Text(
                                    text = format.displayName(),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = viewModel.legsTargetInput,
                    onValueChange = viewModel::updateLegsTarget,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            if (viewModel.legFormat == LegFormat.FIRST_TO) {
                                "First to X Legs"
                            } else {
                                "Best of X Legs"
                            }
                        )
                    },
                    supportingText = {
                        Text(
                            if (viewModel.legFormat == LegFormat.BEST_OF) {
                                "Ungerade Zahl ab 1 · bei Gleichstand Verlängerung"
                            } else {
                                "X ab 1"
                            }
                        )
                    },
                    isError = !legsInputValid,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )
            }

            Text(text = "Spieler", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.setPlayerCount(viewModel.playerNames.size - 1) },
                    enabled = viewModel.playerNames.size > 1,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "−", fontSize = 24.sp)
                }
                Text(
                    text = "${viewModel.playerNames.size} Spieler",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = { viewModel.setPlayerCount(viewModel.playerNames.size + 1) },
                    enabled = viewModel.playerNames.size < 8,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "+", fontSize = 24.sp)
                }
            }

            viewModel.playerNames.forEachIndexed { index, name ->
                OutlinedTextField(
                    value = name,
                    onValueChange = { viewModel.updateName(index, it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name Spieler ${index + 1}") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = if (index == viewModel.playerNames.lastIndex) ImeAction.Done else ImeAction.Next
                    )
                )
            }

            Text(
                text = "Namen werden nur für dieses Spiel im Arbeitsspeicher gehalten und nicht gespeichert.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = viewModel::startGame,
                enabled = viewModel.canStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape
            ) {
                Text(text = "Spiel starten", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
