package com.cwengineering.calculator.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PersistenceRulesTest {
    @Test
    fun finiteDoubleRejectsMalformedAndNonFiniteValues() {
        assertEquals(2.5, PersistenceRules.finiteDouble("2.5", 0.0), 0.0)
        assertEquals(0.0, PersistenceRules.finiteDouble("NaN", 0.0), 0.0)
        assertEquals(0.0, PersistenceRules.finiteDouble("Infinity", 0.0), 0.0)
        assertEquals(7.0, PersistenceRules.finiteDouble("bad", 7.0), 0.0)
        assertEquals(7.0, PersistenceRules.finiteDouble(null, 7.0), 0.0)
    }

    @Test
    fun cursorIsClampedToRestoredExpressionBounds() {
        assertEquals(0, PersistenceRules.clampCursor(-4, "2+2"))
        assertEquals(4, PersistenceRules.clampCursor(99, "2+2"))
        assertEquals(2, PersistenceRules.clampCursor(2, "2+2"))
    }

    @Test
    fun historyDropsIncompleteEntriesAndKeepsNewestHundred() {
        val entries = buildList {
            add("" to "1")
            add("2+2" to "")
            repeat(105) { add("expression-$it" to "result-$it") }
        }
        val restored = PersistenceRules.sanitizeHistory(entries)
        assertEquals(100, restored.size)
        assertEquals("expression-0" to "result-0", restored.first())
        assertEquals("expression-99" to "result-99", restored.last())
    }
}
