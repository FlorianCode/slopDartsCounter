package com.floriancode.dartscounter.game

object CheckoutFinder {
    private val darts = buildList {
        for (number in 1..20) {
            add(Dart(number, Multiplier.TRIPLE))
            add(Dart(number, Multiplier.DOUBLE))
            add(Dart(number, Multiplier.SINGLE))
        }
        add(Dart(25, Multiplier.DOUBLE))
        add(Dart(25, Multiplier.SINGLE))
    }.sortedWith(
        compareByDescending<Dart> { it.score }.thenBy { dart ->
            when (dart.multiplier) {
                Multiplier.TRIPLE -> 0
                Multiplier.DOUBLE -> 1
                Multiplier.SINGLE -> 2
            }
        }
    )

    fun find(
        remaining: Int,
        finishRule: FinishRule,
        maxDarts: Int,
        limit: Int = 3
    ): List<List<Dart>> {
        require(limit > 0)
        if (remaining <= 0 || maxDarts <= 0 || remaining > 60 * maxDarts) {
            return emptyList()
        }

        for (depth in 1..maxDarts.coerceAtMost(3)) {
            if (remaining > 60 * depth) continue
            val results = mutableListOf<List<Dart>>()
            search(
                remaining = remaining,
                dartsLeft = depth,
                finishRule = finishRule,
                path = emptyList(),
                results = results,
                limit = limit
            )
            if (results.isNotEmpty()) return results
        }
        return emptyList()
    }

    private fun search(
        remaining: Int,
        dartsLeft: Int,
        finishRule: FinishRule,
        path: List<Dart>,
        results: MutableList<List<Dart>>,
        limit: Int
    ) {
        if (results.size >= limit) return

        if (dartsLeft == 1) {
            for (dart in darts) {
                if (dart.score == remaining && allowsFinish(dart, finishRule)) {
                    results += path + dart
                    if (results.size >= limit) return
                }
            }
            return
        }

        for (dart in darts) {
            val next = remaining - dart.score
            if (next <= 0 || next > 60 * (dartsLeft - 1)) continue
            if (next < dartsLeft - 1 || isDeadScore(next, finishRule)) continue
            search(
                remaining = next,
                dartsLeft = dartsLeft - 1,
                finishRule = finishRule,
                path = path + dart,
                results = results,
                limit = limit
            )
            if (results.size >= limit) return
        }
    }
}
