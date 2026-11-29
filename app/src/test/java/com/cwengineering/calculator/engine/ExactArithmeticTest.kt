package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExactArithmeticTest {
    @Test fun evaluatesReducedFractionsAndDecimalsExactly() {
        assertEquals("1/3", ExactArithmetic.evaluateOrNull("1/6 + 1/6")?.format())
        assertEquals("1/2", ExactArithmetic.evaluateOrNull("0.25 + 25%")?.format())
        assertEquals("1/4", ExactArithmetic.evaluateOrNull("2^-2")?.format())
    }

    @Test fun supportsImplicitMultiplicationFactorialAndPowers() {
        assertEquals("24", ExactArithmetic.evaluateOrNull("2(3+1)!/2")?.format())
        assertEquals("120", ExactArithmetic.evaluateOrNull("5!")?.format())
    }

    @Test fun skipsFunctionsAndConstantsWithoutPretendingTheyAreExact() {
        assertNull(ExactArithmetic.evaluateOrNull("sin(30)"))
        assertNull(ExactArithmetic.evaluateOrNull("2π"))
    }
}
