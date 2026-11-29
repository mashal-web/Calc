package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AngleFormattingTest {
    @Test fun formatsDegreesMinutesAndSeconds() {
        assertEquals("12° 30' 0.00\"", AngleFormatting.degreesMinutesSeconds(12.5))
        assertEquals("−1° 30' 0.00\"", AngleFormatting.degreesMinutesSeconds(-1.5))
    }

    @Test fun carriesRoundedSecondsIntoMinutesAndDegrees() {
        assertEquals("1° 0' 0.00\"", AngleFormatting.degreesMinutesSeconds(1.0 - 0.0000001))
        assertEquals("0° 1' 0.00\"", AngleFormatting.degreesMinutesSeconds(0.0166666667))
    }

    @Test fun rejectsNonFiniteAndUnrepresentableAngles() {
        assertThrows(IllegalArgumentException::class.java) { AngleFormatting.degreesMinutesSeconds(Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { AngleFormatting.degreesMinutesSeconds(Double.POSITIVE_INFINITY) }
        assertThrows(IllegalArgumentException::class.java) { AngleFormatting.degreesMinutesSeconds(1e100) }
    }
}
