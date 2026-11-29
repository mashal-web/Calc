package com.cwengineering.calculator.engine

import java.math.BigDecimal
import java.util.Locale
import kotlin.math.*

/** Small dependency-free scientific expression evaluator. */
object CalculatorEngine {
    fun evaluate(
        expression: String,
        degrees: Boolean = true,
        variables: Map<String, Double> = emptyMap()
    ): Double {
        val value = Parser(expression, degrees, variables).parse()
        if (!value.isFinite()) throw ArithmeticException("Result is outside the real number range")
        return value
    }

    fun format(value: Double): String {
        if (!value.isFinite()) return "Error"
        if (value == 0.0) return "0"
        val absolute = abs(value)
        if (absolute >= 1e10 || absolute < 1e-8) return String.format(Locale.US, "%.8g", value)
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    }
}

private class Parser(
    private val source: String,
    private val degrees: Boolean,
    private val variables: Map<String, Double>
) {
    private var index = 0

    fun parse(): Double {
        if (source.isBlank()) fail("Enter an expression")
        val result = expression()
        whitespace()
        if (index != source.length) fail("Unexpected character '${source[index]}'")
        return result
    }

    private fun expression(): Double {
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

    private fun term(): Double {
        var value = unary()
        while (true) {
            whitespace()
            value = when {
                take('*') || take('×') -> value * unary()
                take('/') || take('÷') -> {
                    val divisor = unary()
                    if (divisor == 0.0) throw ArithmeticException("Cannot divide by zero")
                    value / divisor
                }
                startsPrimary() -> value * unary()
                else -> return value
            }
        }
    }

    private fun unary(): Double {
        whitespace()
        return when {
            take('+') -> unary()
            take('-') -> -unary()
            else -> power()
        }
    }

    private fun power(): Double {
        val base = postfix()
        whitespace()
        return if (take('^')) base.pow(unary()) else base
    }

    private fun postfix(): Double {
        var value = primary()
        while (true) {
            whitespace()
            when {
                take('!') -> {
                    if (value < 0.0 || value > 170.0 || value % 1.0 != 0.0) {
                        fail("Factorial requires an integer from 0 to 170")
                    }
                    var product = 1.0
                    for (n in 2..value.toInt()) product *= n
                    value = product
                }
                take('%') -> value /= 100.0
                else -> return value
            }
        }
    }

    private fun primary(): Double {
        whitespace()
        if (take('(')) {
            val value = expression()
            whitespace()
            expect(')')
            return value
        }
        if (index >= source.length) fail("Expression is incomplete")
        val current = source[index]
        if (current.isDigit() || current == '.') return number()
        if (current.isLetter() || current == 'π') return identifier()
        fail("Expected a number, function or '('")
    }

    private fun startsPrimary(): Boolean {
        whitespace()
        if (index >= source.length) return false
        val c = source[index]
        return c == '(' || c == 'π' || c.isLetter() || c.isDigit() || c == '.'
    }

    private fun number(): Double {
        val start = index
        var digits = false
        while (index < source.length && source[index].isDigit()) { digits = true; index++ }
        if (index < source.length && source[index] == '.') {
            index++
            while (index < source.length && source[index].isDigit()) { digits = true; index++ }
        }
        if (!digits) fail("Invalid number")
        if (index < source.length && source[index] in "eE") {
            val exponent = index++
            if (index < source.length && source[index] in "+-") index++
            val digitStart = index
            while (index < source.length && source[index].isDigit()) index++
            if (digitStart == index) index = exponent
        }
        return source.substring(start, index).toDoubleOrNull() ?: fail("Invalid number")
    }

    private fun identifier(): Double {
        val start = index
        if (source[index] == 'π') { index++; return PI }
        while (index < source.length && source[index].isLetter()) index++
        val name = source.substring(start, index).lowercase()
        if (name == "pi") return PI
        if (name == "e") return E
        if (name.length == 1 && name[0] in "abcdefxyz") return variables[name] ?: variables[name.uppercase()] ?: fail("Store a value in " + name.uppercase() + " first")
        whitespace()
        expect('(')
        val first = expression()
        whitespace()
        val second = if (take(',')) expression() else null
        whitespace()
        expect(')')
        val angle = if (degrees) PI / 180.0 else 1.0
        return when (name) {
            "sin" -> sin(first * angle)
            "cos" -> cos(first * angle)
            "tan" -> {
                val radians = first * angle
                requireDomain(abs(cos(radians)) > 1e-12, "Tangent is undefined at this angle")
                tan(radians)
            }
            "asin" -> { requireDomain(first in -1.0..1.0, "asin input must be between -1 and 1"); asin(first) / angle }
            "acos" -> { requireDomain(first in -1.0..1.0, "acos input must be between -1 and 1"); acos(first) / angle }
            "atan" -> atan(first) / angle
            "sinh" -> sinh(first)
            "cosh" -> cosh(first)
            "tanh" -> tanh(first)
            "asinh" -> {
                val magnitude = abs(first)
                // The direct identity squares the input; that overflows for values
                // above roughly sqrt(Double.MAX_VALUE), even though asinh(x) is finite.
                // For this range, asinh(x) is indistinguishable from ln(2|x|) at
                // Double precision.
                val value = if (magnitude > 1.0e154) {
                    ln(magnitude) + ln(2.0)
                } else {
                    ln1p(magnitude + magnitude * magnitude / (1.0 + hypot(magnitude, 1.0)))
                }
                Math.copySign(value, first)
            }
            "acosh" -> {
                requireDomain(first >= 1.0, "acosh input must be at least 1")
                if (first > Double.MAX_VALUE / 2.0) ln(first) + ln(2.0)
                else {
                    val offset = first - 1.0
                    ln1p(offset + sqrt(offset) * sqrt(first + 1.0))
                }
            }
            "atanh" -> {
                requireDomain(first > -1.0 && first < 1.0, "atanh input must be between -1 and 1")
                0.5 * (ln1p(first) - ln1p(-first))
            }
            "sqrt" -> { requireDomain(first >= 0.0, "Square root requires a non-negative value"); sqrt(first) }
            "cbrt" -> cbrt(first)
            "abs" -> abs(first)
            "log" -> {
                if (second == null) {
                    requireDomain(first > 0.0, "Logarithm requires a positive value")
                    log10(first)
                } else {
                    requireDomain(first > 0.0 && first != 1.0, "Logarithm base must be positive and cannot be 1")
                    requireDomain(second > 0.0, "Logarithm requires a positive value")
                    ln(second) / ln(first)
                }
            }
            "ln" -> { requireDomain(first > 0.0, "Natural logarithm requires a positive value"); ln(first) }
            "exp" -> exp(first)
            "floor" -> floor(first)
            "ceil" -> ceil(first)
            "round" -> round(first)
            "sign" -> sign(first)
            "min" -> second?.let { min(first, it) } ?: fail("min requires two arguments")
            "max" -> second?.let { max(first, it) } ?: fail("max requires two arguments")
            else -> fail("Unknown function: $name")
        }
    }

    private fun requireDomain(condition: Boolean, message: String) {
        if (!condition) fail(message)
    }

    private fun whitespace() { while (index < source.length && source[index].isWhitespace()) index++ }
    private fun take(c: Char): Boolean {
        if (index < source.length && source[index] == c) { index++; return true }
        return false
    }
    private fun expect(c: Char) { if (!take(c)) fail("Expected '$c'") }
    private fun fail(message: String): Nothing = throw IllegalArgumentException("$message (position ${index + 1})")
}
