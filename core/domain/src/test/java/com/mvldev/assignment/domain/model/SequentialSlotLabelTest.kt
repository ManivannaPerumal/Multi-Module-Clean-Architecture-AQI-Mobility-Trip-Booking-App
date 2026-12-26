package com.mvldev.assignment.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [sequentialSlotLabel] A–Z wrap and history pair indices. */
class SequentialSlotLabelTest {
    @Test
    fun `first cycle is A through Z`() {
        assertEquals("A", sequentialSlotLabel(0))
        assertEquals("B", sequentialSlotLabel(1))
        assertEquals("Y", sequentialSlotLabel(24))
        assertEquals("Z", sequentialSlotLabel(25))
    }

    @Test
    fun `wraps to A1 then B1 and later cycles`() {
        assertEquals("A1", sequentialSlotLabel(26))
        assertEquals("B1", sequentialSlotLabel(27))
        assertEquals("Z1", sequentialSlotLabel(51))
        assertEquals("A2", sequentialSlotLabel(52))
    }

    @Test
    fun `history booking index uses a pair of consecutive labels`() {
        assertEquals("A" to "B", historyPairLabels(0))
        assertEquals("C" to "D", historyPairLabels(1))
        assertEquals("Y" to "Z", historyPairLabels(12))
        assertEquals("A1" to "B1", historyPairLabels(13))
    }

    private fun historyPairLabels(bookingIndex: Int): Pair<String, String> =
        sequentialSlotLabel(bookingIndex * 2) to sequentialSlotLabel(bookingIndex * 2 + 1)
}
