package com.cwengineering.calculator.engine

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

object AngleFormatting {
    fun degreesMinutesSeconds(value: Double): String {
        require(value.isFinite()) { "Angle must be finite" }
        require(abs(value) <= Long.MAX_VALUE.toDouble()) { "DMS format supports angles up to 9.22e18 degrees" }
        val sign = if (value < 0.0) "−" else ""
        val totalSeconds = round(abs(value) * 360000.0) / 100.0
        val degrees = floor(totalSeconds / 3600.0).toLong()
        val remainder = totalSeconds - degrees * 3600.0
        val minutes = floor(remainder / 60.0).toInt()
        val seconds = remainder - minutes * 60.0
        return sign + degrees + "° " + minutes + "' " + String.format(Locale.US, "%.2f", seconds) + '"'
    }
}
