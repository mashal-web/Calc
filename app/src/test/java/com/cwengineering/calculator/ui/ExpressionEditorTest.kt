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
    @Test fun cursorSkipsEmptyNumeratorDirectlyToDenominator() {
        assertEquals(4, moveExpressionCursor("()/()", 1, 1))
    }

    @Test fun cursorReturnsFromEmptyDenominatorToEmptyNumerator() {
        assertEquals(1, moveExpressionCursor("()/()", 4, -1))
    }

    @Test fun cursorNavigationHandlesNestedFractions() {
        val expression = "((1)/(2))/()"
        assertEquals(6, moveExpressionCursor(expression, 5, 1))
        assertEquals(5, moveExpressionCursor(expression, 7, -1))
    }

    @Test fun cursorNavigationClampsInvalidPositions() {
        assertEquals(0, moveExpressionCursor("x", -10, -1))
        assertEquals(1, moveExpressionCursor("x", 10, 1))
        assertEquals(0, moveExpressionCursor("x", -10, 0))
    }

    @Test fun backspaceRemovesAnEmptyParenthesisPair() {
        assertEquals("sin" to 3, deleteExpressionBefore("sin()", 4))
    }

    @Test fun backspaceInsideAnEmptyPairRemovesBothBrackets() {
        assertEquals("x" to 1, deleteExpressionBefore("x()", 2))
    }

    @Test fun backspaceInsideNonEmptyParenthesesRemovesOnlyPreviousCharacter() {
        assertEquals("(1" to 2, deleteExpressionBefore("(12)", 3))
    }

    @Test fun malformedFractionFallsBackToSingleCharacterDeletion() {
        assertEquals("()/(" to 4, deleteExpressionBefore("()/()", 5)?.let { it.first to it.second })
    }

    @Test fun editingAfterAnErrorResetsOnlyTheDisplayedErrorResult() {
        assertEquals("0", resultAfterExpressionEdit("Error"))
    }

    @Test fun editingAfterAValidResultPreservesThatResultUntilRecalculation() {
        assertEquals("42", resultAfterExpressionEdit("42"))
    }

}
