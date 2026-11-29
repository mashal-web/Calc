package com.cwengineering.calculator.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExpressionEditorTest {
    @Test fun rightArrowMovesFromNumeratorToDenominator() {
        assertEquals(4, moveExpressionCursor("()/()", 2, 1))
    }

    @Test fun leftArrowMovesFromDenominatorToNumerator() {
        assertEquals(2, moveExpressionCursor("()/()", 4, -1))
    }

    @Test fun navigationRespectsNestedFractionBoundaries() {
        assertEquals(7, moveExpressionCursor("(1+2)/()", 5, 1))
    }

    @Test fun backspaceAtEmptyNumeratorRemovesWholeFractionTemplate() {
        assertEquals("" to 0, deleteExpressionBefore("()/()", 2))
    }

    @Test fun backspaceAtEmptyDenominatorRemovesWholeFractionTemplate() {
        assertEquals("" to 0, deleteExpressionBefore("()/()", 5))
    }

    @Test fun backspaceInsideNonEmptyNumeratorRemovesOnlyPreviousCharacter() {
        assertEquals("(1)/()" to 2, deleteExpressionBefore("(12)/()", 3))
    }

    @Test fun backspaceAtStartDoesNothing() {
        assertNull(deleteExpressionBefore("x", 0))
    }
}
