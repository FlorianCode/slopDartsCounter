package com.floriancode.dartscounter.ui

import com.floriancode.dartscounter.game.FinishRule
import com.floriancode.dartscounter.game.InputMethod
import com.floriancode.dartscounter.game.LegFormat
import com.floriancode.dartscounter.game.MatchConfig
import com.floriancode.dartscounter.game.Multiplier
import com.floriancode.dartscounter.game.ScoreMode
import java.util.Locale

fun ScoreMode.displayName(): String = when (this) {
    ScoreMode.SCORE_301 -> "301"
    ScoreMode.SCORE_501 -> "501"
    ScoreMode.CUSTOM -> "Custom"
}

fun FinishRule.displayName(): String = when (this) {
    FinishRule.STRAIGHT -> "Straight Out"
    FinishRule.SINGLE -> "Single Out"
    FinishRule.DOUBLE -> "Double Out"
    FinishRule.TRIPLE -> "Triple Out"
    FinishRule.MASTER -> "Master Out"
}

fun FinishRule.description(): String = when (this) {
    FinishRule.STRAIGHT -> "Beliebiger letzter Dart"
    FinishRule.SINGLE -> "Letzten Dart als Single werfen"
    FinishRule.DOUBLE -> "Letzten Dart als Double oder Bull werfen"
    FinishRule.TRIPLE -> "Letzten Dart als Triple werfen"
    FinishRule.MASTER -> "Letzten Dart als Double oder Triple werfen"
}

fun InputMethod.displayName(): String = when (this) {
    InputMethod.NUMBER_THEN_MULTIPLIER -> "Zahl → S/D/T"
    InputMethod.MULTIPLIER_THEN_NUMBER -> "Direkt · S/D/T"
}

fun InputMethod.description(): String = when (this) {
    InputMethod.NUMBER_THEN_MULTIPLIER -> "Ziffern eingeben und danach Single, Double oder Triple antippen"
    InputMethod.MULTIPLIER_THEN_NUMBER -> "Standard ist Single. Optional vor dem nächsten Wurf Double oder Triple wählen, dann eine Zahl antippen"
}

fun Multiplier.shortDisplayName(): String = when (this) {
    Multiplier.SINGLE -> "S"
    Multiplier.DOUBLE -> "D"
    Multiplier.TRIPLE -> "T"
}

fun LegFormat.displayName(): String = when (this) {
    LegFormat.FIRST_TO -> "First to X"
    LegFormat.BEST_OF -> "Best of X"
}

fun MatchConfig.displayName(): String {
    if (isSingleLeg) return "1 Leg"
    val legs = when (legFormat) {
        LegFormat.FIRST_TO -> "First to $legsTarget Legs"
        LegFormat.BEST_OF -> "Best of $legsTarget Legs"
    }
    return "First to $setsToWin Sets · $legs"
}

fun formatAverage(value: Double?): String = value?.let {
    String.format(Locale.GERMANY, "%.2f", it)
} ?: "—"

fun formatPercent(value: Double?): String = value?.let {
    String.format(Locale.GERMANY, "%.1f %%", it)
} ?: "—"
