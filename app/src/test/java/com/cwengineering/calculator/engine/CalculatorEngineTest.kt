package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorEngineTest {
    private fun close(expected: Double, expression: String, degrees: Boolean = true) {
        val actual = CalculatorEngine.evaluate(expression, degrees)
        assertEquals("$expression (degrees=$degrees)", expected, actual, 1e-9)
    }
    @Test fun respectsOperatorPrecedence() = close(14.0, "2+3*4")
    @Test fun handlesParentheses() = close(20.0, "(2+3)*4")
    @Test fun handlesPowerAndUnaryMinus() = close(-4.0, "-2^2")
    @Test fun handlesRightAssociativePower() = close(512.0, "2^3^2")
    @Test fun evaluatesDegreeTrigonometry() = close(1.0, "sin(90)")
    @Test fun evaluatesRadianTrigonometry() = close(1.0, "sin(pi/2)", false)
    @Test fun evaluatesInverseTrigonometry() = close(30.0, "asin(0.5)")
    @Test fun evaluatesLogarithms() = close(3.0, "log(1000)")
    @Test fun evaluatesNaturalLogarithm() = close(1.0, "ln(e)")
    @Test fun evaluatesFactorial() = close(120.0, "5!")
    @Test fun evaluatesPercent() = close(0.5, "50%")
    @Test fun evaluatesImplicitMultiplicationWithPi() = close(2.0 * Math.PI, "2π")
    @Test fun evaluatesImplicitMultiplicationWithParentheses() = close(12.0, "3(2+2)")
    @Test fun evaluatesImplicitMultiplicationWithFunctions() = close(1.0, "2sin(30)")
    @Test fun evaluatesConstants() = close(Math.PI * 2.0, "2*pi")
    @Test fun evaluatesStoredVariable() {
        assertEquals(14.0, CalculatorEngine.evaluate("2*x", variables = mapOf("x" to 7.0)), 1e-9)
    }
    @Test fun rejectsUnstoredVariable() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("x+2") }
    }
    @Test fun evaluatesCubeRootSecondaryFunction() = close(3.0, "cbrt(27)")
    @Test fun evaluatesLogarithmWithCustomBase() = close(3.0, "log(2,8)")
    @Test fun evaluatesHyperbolicFunctions() = close(kotlin.math.sinh(1.0), "sinh(1)", false)
    @Test fun inverseHyperbolicFunctionsIgnoreAngleMode() {
        close(-7.600902709541988, "asinh(-1000)", true)
        close(-7.600902709541988, "asinh(-1000)", false)
        close(1.3169578969248166, "acosh(2)", true)
        close(1.3169578969248166, "acosh(2)", false)
        close(0.5493061443340548, "atanh(0.5)", true)
        close(0.5493061443340548, "atanh(0.5)", false)
    }
    @Test fun inverseHyperbolicSineHandlesLargeInputsWithoutIntermediateOverflow() {
        close(-709.889355822726, "asinh(-1e308)")
        close(461.2101657793691, "asinh(1e200)")
        close(-461.2101657793691, "asinh(-1e200)")
    }
    @Test fun evaluatesStoredAlphaVariables() {
        assertEquals(15.0, CalculatorEngine.evaluate("a+b", variables = mapOf("a" to 6.0, "b" to 9.0)), 1e-9)
    }
    @Test fun evaluatesMinAndMaxFunctions() = close(9.0, "max(3,9)")

    @Test fun inverseHyperbolicFunctionsRetainSmallAndNearBoundaryPrecision() {
        close(1e-16, "asinh(1e-16)", true)
        close(1e-16, "asinh(1e-16)", false)
        close(kotlin.math.acosh(1.000000000001), "acosh(1.000000000001)")
        close(kotlin.math.atanh(0.999999), "atanh(0.999999)")
    }

    @Test fun rejectsTangentAtKnownPoles() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("tan(90)") }
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("tan(pi/2)", degrees = false) }
    }

    @Test fun parsesScientificNotationAndNegativeExponents() {
        close(0.001, "1e-3")
        close(0.25, "2^-2")
    }

    @Test fun rejectsSquareRootOfNegativeNumber() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("sqrt(-1)") }
    }
    @Test fun rejectsLogarithmOfZero() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("log(0)") }
    }
    @Test fun rejectsNaturalLogarithmOfNegativeNumber() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("ln(-2)") }
    }
    @Test fun rejectsInvalidInverseSineDomain() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("asin(2)") }
    }
    @Test fun rejectsInvalidInverseHyperbolicCosineDomain() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("acosh(0.5)") }
    }
    @Test fun rejectsInverseHyperbolicTangentBoundary() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("atanh(1)") }
    }
    @Test fun rejectsCustomLogarithmBaseOne() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("log(1,8)") }
    }

    @Test fun rejectsNegativeFactorial() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("(-1)!") }
    }
    @Test fun rejectsDivisionByZero() {
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("5/0") }
    }
    @Test fun rejectsUnknownFunction() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("foo(2)") }
    }
    @Test fun evaluatesFactorialBoundaries() {
        close(1.0, "0!")
        close(1.0, "1!")
        assertEquals(7.257415615307994e306, CalculatorEngine.evaluate("170!"), 1e294)
    }

    @Test fun rejectsFactorialsOutsideSupportedIntegerRange() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("171!") }
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("3.5!") }
    }

    @Test fun evaluatesInverseTrigonometricBoundaryValuesInBothAngleModes() {
        close(90.0, "asin(1)")
        close(-90.0, "asin(-1)")
        close(90.0, "acos(0)")
        close(Math.PI / 2.0, "asin(1)", degrees = false)
    }

    @Test fun evaluatesCustomLogarithmAndRejectsInvalidArguments() {
        close(4.0, "log(3,81)")
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("log(-2,8)") }
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("log(2,0)") }
    }

    @Test fun rejectsNonRealFractionalPowersAndOverflowingResults() {
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("(-2)^0.5") }
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("10^1000") }
    }

    @Test fun percentageOperatorWorksWithMultiplicationAndDivision() {
        close(20.0, "200*10%")
        close(200.0, "20/10%")
    }

}
