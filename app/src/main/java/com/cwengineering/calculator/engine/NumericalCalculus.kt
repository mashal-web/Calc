package com.cwengineering.calculator.engine

import kotlin.math.abs
import kotlin.math.max

/** Numerical differentiation and integration using the calculator's own evaluator. */
object NumericalCalculus {
    data class IntegralResult(val value: Double, val estimatedAbsoluteError: Double, val intervals: Int)

    fun derivative(expression: String, at: Double, degrees: Boolean = true, variables: Map<String, Double> = emptyMap()): Double {
        require(at.isFinite()) { "Evaluation point must be finite" }
        val h = max(1e-5, max(1.0, abs(at)) * 1e-4)
        fun f(x: Double) = CalculatorEngine.evaluate(expression, degrees, variables + ("x" to x))
        val fMinusTwo = f(at - 2 * h)
        val fMinusOne = f(at - h)
        val fPlusOne = f(at + h)
        val fPlusTwo = f(at + 2 * h)

        // Pair nearby samples before applying stencil weights. The expanded
        // expression can overflow at 8*f(x) even when the derivative is finite.
        val numerator = (fMinusTwo - fPlusTwo) + 8.0 * (fPlusOne - fMinusOne)
        val value = numerator / (12.0 * h)
        if (!value.isFinite()) throw ArithmeticException("Derivative is outside the supported numeric range")
        return value
    }

    fun integrate(expression: String, lower: Double, upper: Double, degrees: Boolean = true, variables: Map<String, Double> = emptyMap(), intervals: Int = 1000): IntegralResult {
        require(lower.isFinite() && upper.isFinite()) { "Integration limits must be finite" }
        require(intervals in 2..100000) { "Use between 2 and 100,000 intervals" }
        if (lower == upper) return IntegralResult(0.0, 0.0, intervals)
        val count = if (intervals % 2 == 0) intervals else intervals + 1
        fun simpson(n: Int): Double {
            val step = (upper - lower) / n
            fun f(x: Double) = CalculatorEngine.evaluate(expression, degrees, variables + ("x" to x))
            var sum = f(lower) + f(upper)
            for (i in 1 until n) sum += (if (i % 2 == 0) 2.0 else 4.0) * f(lower + i * step)
            return sum * step / 3.0
        }
        val value = simpson(count)
        val coarse = simpson(max(2, count / 2))
        if (!value.isFinite() || !coarse.isFinite()) throw ArithmeticException("Integral is outside the supported numeric range")
        return IntegralResult(value, abs(value - coarse) / 15.0, count)
    }
}
