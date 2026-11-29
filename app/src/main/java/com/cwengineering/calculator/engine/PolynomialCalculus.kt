package com.cwengineering.calculator.engine

import kotlin.math.abs

/** Bounded symbolic calculus for real polynomials in x (degree at most 12). */
object PolynomialCalculus {
    fun derivative(expression: String): String = parse(expression).derivative().format()
    fun integral(expression: String): String = parse(expression).integral().format() + " + C"

    private fun parse(source: String): Polynomial {
        require(source.isNotBlank() && source.length <= 300) { "Enter a polynomial expression (up to 300 characters)" }
        return PolynomialParser(source).parse()
    }
}

private class PolynomialParser(private val source: String) {
    private var index = 0

    fun parse(): Polynomial {
        val result = expression()
        whitespace()
        if (index != source.length) fail("Symbolic polynomial calculus supports only x, numbers and arithmetic")
        return result
    }

    private fun expression(): Polynomial {
        var value = term()
        while (true) {
            whitespace()
            value = when {
                take('+') -> value + term()
                take('-') -> value - term()
                else -> return value
            }
        }
    }

    private fun term(): Polynomial {
        var value = unary()
        while (true) {
            whitespace()
            value = when {
                take('*') -> value * unary()
                take('/') -> value.divideByConstant(unary())
                startsPrimary() -> value * unary()
                else -> return value
            }
        }
    }

    private fun unary(): Polynomial {
        whitespace()
        return when {
            take('+') -> unary()
            take('-') -> unary().scale(-1.0)
            else -> power()
        }
    }

    private fun power(): Polynomial {
        val base = primary()
        whitespace()
        if (!take('^')) return base
        whitespace()
        val start = index
        while (index < source.length && source[index].isDigit()) index++
        if (start == index) fail("Polynomial powers must be non-negative integers")
        val exponent = source.substring(start, index).toIntOrNull() ?: fail("Invalid polynomial power")
        if (exponent !in 0..12) fail("Symbolic polynomial degree is limited to 12")
        return base.pow(exponent)
    }

    private fun primary(): Polynomial {
        whitespace()
        if (take('(')) {
            val value = expression()
            whitespace()
            if (!take(')')) fail("Expected ')'")
            return value
        }
        if (index < source.length && source[index] == 'x') {
            index++
            return Polynomial.variable()
        }
        if (index < source.length && (source[index].isDigit() || source[index] == '.')) return Polynomial.constant(number())
        fail("Expected x, a number or '('")
    }

    private fun number(): Double {
        val start = index
        var digits = false
        while (index < source.length && source[index].isDigit()) { index++; digits = true }
        if (index < source.length && source[index] == '.') {
            index++
            while (index < source.length && source[index].isDigit()) { index++; digits = true }
        }
        if (!digits) fail("Invalid number")
        val value = source.substring(start, index).toDoubleOrNull() ?: fail("Invalid number")
        if (!value.isFinite()) fail("Polynomial coefficients must be finite")
        return value
    }

    private fun startsPrimary(): Boolean {
        whitespace()
        if (index >= source.length) return false
        return source[index] == 'x' || source[index] == '(' || source[index].isDigit() || source[index] == '.'
    }

    private fun whitespace() { while (index < source.length && source[index].isWhitespace()) index++ }
    private fun take(char: Char): Boolean {
        if (index < source.length && source[index] == char) { index++; return true }
        return false
    }
    private fun fail(message: String): Nothing = throw IllegalArgumentException("$message (position ${index + 1})")
}

private data class Polynomial(private val terms: Map<Int, Double>) {
    init {
        require(terms.keys.all { it in 0..12 } && terms.values.all { it.isFinite() }) { "Polynomial exceeds supported limits" }
    }

    operator fun plus(other: Polynomial) = combine(other, 1.0)
    operator fun minus(other: Polynomial) = combine(other, -1.0)

    private fun combine(other: Polynomial, sign: Double): Polynomial {
        val result = terms.toMutableMap()
        other.terms.forEach { (power, coefficient) -> result[power] = (result[power] ?: 0.0) + sign * coefficient }
        return normalized(result)
    }

    operator fun times(other: Polynomial): Polynomial {
        val result = mutableMapOf<Int, Double>()
        terms.forEach { (leftPower, leftValue) ->
            other.terms.forEach { (rightPower, rightValue) ->
                val power = leftPower + rightPower
                require(power <= 12) { "Symbolic polynomial degree is limited to 12" }
                result[power] = (result[power] ?: 0.0) + leftValue * rightValue
            }
        }
        return normalized(result)
    }

    fun scale(factor: Double) = normalized(terms.mapValues { it.value * factor })
    fun divideByConstant(divisor: Polynomial): Polynomial {
        require(divisor.terms.keys.all { it == 0 } && (divisor.terms[0] ?: 0.0) != 0.0) {
            "Symbolic polynomial division is supported only by a non-zero constant"
        }
        return scale(1.0 / divisor.terms.getValue(0))
    }

    fun pow(exponent: Int): Polynomial {
        var result = constant(1.0)
        repeat(exponent) { result *= this }
        return result
    }

    fun derivative(): Polynomial = normalized(terms.mapNotNull { (power, coefficient) ->
        if (power == 0) null else (power - 1) to (coefficient * power)
    }.toMap())

    fun integral(): Polynomial = normalized(terms.map { (power, coefficient) ->
        (power + 1) to (coefficient / (power + 1))
    }.toMap())

    fun format(): String {
        val nonZero = terms.filterValues { it != 0.0 }.toSortedMap(compareByDescending { it })
        if (nonZero.isEmpty()) return "0"
        val output = StringBuilder()
        nonZero.forEach { (power, coefficient) ->
            val negative = coefficient < 0.0
            val magnitude = abs(coefficient)
            if (output.isNotEmpty()) output.append(if (negative) " - " else " + ")
            else if (negative) output.append("-")
            if (power == 0 || magnitude != 1.0) output.append(CalculatorEngine.format(magnitude))
            if (power > 0) {
                output.append("x")
                if (power > 1) output.append("^").append(power)
            }
        }
        return output.toString()
    }

    private fun normalized(values: Map<Int, Double>) = Polynomial(values.filterValues { it != 0.0 })
    companion object {
        fun constant(value: Double) = Polynomial(if (value == 0.0) emptyMap() else mapOf(0 to value))
        fun variable() = Polynomial(mapOf(1 to 1.0))
    }
}
