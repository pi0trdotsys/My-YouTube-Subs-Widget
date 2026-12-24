package com.devqube.mysubs.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class FittingSizeTest {
    /** Każda cyfra ma szerokość połowy rozmiaru czcionki, jak mniej więcej w Roboto. */
    private fun size(digits: Int, room: Float, largest: Int = 28) = fittingSize(largest, room) { it * digits * 0.5f }

    @Test fun `a number that fits keeps its full size`() = assertEquals(28, size(digits = 6, room = 100f))

    @Test fun `a long number gets smaller instead of being cut`() {
        val fitted = size(digits = 9, room = 100f)
        assertEquals(21, fitted)
        assert(fitted * 9 * 0.5f <= 100f)
    }

    @Test fun `it never gets too small to read`() = assertEquals(12, size(digits = 9, room = 10f))
}
