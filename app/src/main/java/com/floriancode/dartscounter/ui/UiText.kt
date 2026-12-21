package com.floriancode.dartscounter.ui

import com.floriancode.dartscounter.game.FinishRule
import com.floriancode.dartscounter.game.ScoreMode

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
