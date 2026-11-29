package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PolynomialCalculusTest {
    @Test fun differentiatesPolynomialsSymbolically() {
        assertEquals("3x^2 + 4x - 5", PolynomialCalculus.derivative("x^3 + 2x^2 - 5x + 7"))
        assertEquals("0", PolynomialCalculus.derivative("9"))
        assertEquals("2x + 2", PolynomialCalculus.derivative("(x+1)^2 - 1"))
    }

    @Test fun integratesPolynomialsSymbolically() {
        assertEquals("0.5x^3 + C", PolynomialCalculus.integral("1.5x^2"))
        assertEquals("0.5x^2 + C", PolynomialCalculus.integral("x"))
    }

    @Test fun rejectsUnsupportedSymbolicExpressions() {
        assertThrows(IllegalArgumentException::class.java) { PolynomialCalculus.derivative("sin(x)") }
        assertThrows(IllegalArgumentException::class.java) { PolynomialCalculus.integral("x^-1") }
        assertThrows(IllegalArgumentException::class.java) { PolynomialCalculus.derivative("x^13") }
    }
}
