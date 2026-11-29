package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class NumericalCalculusTest {
    @Test fun differentiatesPolynomialAndTrigonometricFunctions() {
        assertEquals(6.0, NumericalCalculus.derivative("x^2", 3.0), 1e-8)
        assertEquals(0.0, NumericalCalculus.derivative("sin(x)", PI / 2, degrees = false), 1e-8)
        assertEquals(1.0, NumericalCalculus.derivative("sin(x)", 0.0, degrees = false), 1e-8)
    }

    @Test fun integratesPolynomialAndTrigonometricFunctions() {
        val polynomial = NumericalCalculus.integrate("x^2", 0.0, 3.0)
        assertEquals(9.0, polynomial.value, 1e-9)
        assertTrue(polynomial.estimatedAbsoluteError >= 0.0)
        assertEquals(2.0, NumericalCalculus.integrate("sin(x)", 0.0, PI, degrees = false).value, 1e-8)
    }

    @Test fun handlesReversedAndEqualIntegrationLimits() {
        assertEquals(-9.0, NumericalCalculus.integrate("x^2", 3.0, 0.0).value, 1e-9)
        assertEquals(0.0, NumericalCalculus.integrate("x", 2.0, 2.0).value, 0.0)
    }

    @Test fun rejectsInvalidCalculusInputs() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { NumericalCalculus.derivative("x", Double.NaN) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { NumericalCalculus.integrate("x", 0.0, 1.0, intervals = 1) }
    }
    @Test fun derivativeAvoidsOverflowInWeightedIntermediateValues() {
        assertEquals(1.0, NumericalCalculus.derivative("x", 3.0e307), 1e-8)
        assertEquals(2.0, NumericalCalculus.derivative("2*x", 3.0e307), 1e-8)
    }

    @Test fun derivativeUsesTheSuppliedVariableMapForOtherSymbols() {
        assertEquals(12.0, NumericalCalculus.derivative("a*x^2", 3.0, variables = mapOf("a" to 2.0)), 1e-7)
    }

    @Test fun integrationErrorEstimateTracksSimpsonConvergence() {
        val result = NumericalCalculus.integrate("x^4", 0.0, 1.0, intervals = 20)
        assertEquals(0.2, result.value, 1e-5)
        assertTrue(result.estimatedAbsoluteError > 0.0)
        assertTrue(result.estimatedAbsoluteError < 1e-4)
    }

}
