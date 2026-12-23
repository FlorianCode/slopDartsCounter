package com.floriancode.dartscounter.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutFinderTest {
    @Test
    fun findsOneDartDoubleCheckout() {
        val result = CheckoutFinder.find(40, FinishRule.DOUBLE, 1)

        assertEquals(listOf(listOf(Dart(20, Multiplier.DOUBLE))), result)
    }

    @Test
    fun findsBullCheckout() {
        val result = CheckoutFinder.find(50, FinishRule.DOUBLE, 1)

        assertEquals(listOf(listOf(Dart(25, Multiplier.DOUBLE))), result)
    }

    @Test
    fun findsTwoDartCheckout() {
        val result = CheckoutFinder.find(100, FinishRule.DOUBLE, 2)

        assertEquals(
            listOf(Dart(20, Multiplier.TRIPLE), Dart(20, Multiplier.DOUBLE)),
            result.first()
        )
    }

    @Test
    fun findsThreeDartCheckout() {
        val result = CheckoutFinder.find(170, FinishRule.DOUBLE, 3)

        assertEquals(
            listOf(
                Dart(20, Multiplier.TRIPLE),
                Dart(20, Multiplier.TRIPLE),
                Dart(25, Multiplier.DOUBLE)
            ),
            result.first()
        )
    }

    @Test
    fun returnsOnlyShortestCheckouts() {
        val result = CheckoutFinder.find(40, FinishRule.DOUBLE, 3)

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.size == 1 })
    }

    @Test
    fun respectsSingleAndMasterFinishRules() {
        val singleResult = CheckoutFinder.find(20, FinishRule.SINGLE, 1)
        val masterResult = CheckoutFinder.find(20, FinishRule.MASTER, 1)

        assertEquals(listOf(listOf(Dart(20, Multiplier.SINGLE))), singleResult)
        assertEquals(listOf(listOf(Dart(10, Multiplier.DOUBLE))), masterResult)
    }

    @Test
    fun respectsTripleFinishRule() {
        val result = CheckoutFinder.find(60, FinishRule.TRIPLE, 1)

        assertEquals(listOf(listOf(Dart(20, Multiplier.TRIPLE))), result)
        assertTrue(CheckoutFinder.find(2, FinishRule.TRIPLE, 3).isEmpty())
    }

    @Test
    fun respectsAvailableDartsAndMaximumScore() {
        assertTrue(CheckoutFinder.find(100, FinishRule.DOUBLE, 1).isEmpty())
        assertTrue(CheckoutFinder.find(100, FinishRule.DOUBLE, 0).isEmpty())
        assertTrue(CheckoutFinder.find(181, FinishRule.DOUBLE, 3).isEmpty())
    }

    @Test
    fun honorsResultLimit() {
        val result = CheckoutFinder.find(20, FinishRule.STRAIGHT, 1, limit = 1)

        assertEquals(1, result.size)
        assertEquals(Dart(10, Multiplier.DOUBLE), result.first().first())
    }
}
