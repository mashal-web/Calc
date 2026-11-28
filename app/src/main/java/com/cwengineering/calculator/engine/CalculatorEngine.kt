package com.cwengineering.calculator.engine

import kotlin.math.*

/** Dependency-free scientific expression evaluator. */
object CalculatorEngine {
    fun evaluate(expression: String, degrees: Boolean = true): Double {
        val parser = Parser(expression, degrees)
        val value = parser.parse()
        if (!value.isFinite()) throw ArithmeticException("Result is outside the real number range")
        return value
    }

    fun format(value: Double): String {
        if (!value.isFinite()) return "Error"
        if (value == 0.0) return "0"
        val absolute = abs(value)
        if (absolute >= 1e10 || absolute < 1e-8) return String.format(java.util.Locale.US, "%.8g", value)
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    }
}

private class Parser(private val source: String, private val degrees: Boolean) {
    private var index = 0

    fun parse(): Double {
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
        var value = postfix()
        whitespace()
        if (take('^')) value = value.pow(unary())
        return value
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
        val current = source[index]
        return current == '(' || current == 'π' || current.isLetter() || current.isDigit() || current == '.'
    }

    private fun number(): Double {
        val start = index
        var hasDigit = false
        while (index < source.length && source[index].isDigit()) { hasDigit = true; index++ }
        if (index < source.length && source[index] == '.') {
            index++
            while (index < source.length && source[index].isDigit()) { hasDigit = true; index++ }
        }
        if (!hasDigit) fail("Invalid number")
        if (index < source.length && (source[index] == 'e' || source[index] == 'E')) {
            val exponentStart = index++
            if (index < source.length && (source[index] == '+' || source[index] == '-')) index++
            val digitsStart = index
            while (index < source.length && source[index].isDigit()) index++
            if (digitsStart == index) index = exponentStart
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
        whitespace()
        expect('(')
        val argument = expression()
        whitespace()
        expect(')')
        val angle = if (degrees) PI / 180.0 else 1.0
        return when (name) {
            "sin" -> sin(argument * angle)
            "cos" -> cos(argument * angle)
            "tan" -> tan(argument * angle)
            "asin" -> asin(argument) / angle
            "acos" -> acos(argument) / angle
            "atan" -> atan(argument) / angle
            "sqrt" -> sqrt(argument)
            "cbrt" -> cbrt(argument)
            "abs" -> abs(argument)
            "log" -> log10(argument)
            "ln" -> ln(argument)
            "exp" -> exp(argument)
            "floor" -> floor(argument)
            "ceil" -> ceil(argument)
            else -> fail("Unknown function: $name")
        }
    }

    private fun whitespace() { while (index < source.length && source[index].isWhitespace()) index++ }
    private fun take(char: Char): Boolean {
        if (index < source.length && source[index] == char) { index++; return true }
        return false
    }
    private fun expect(char: Char) { if (!take(char)) fail("Expected '$char'") }
    private fun fail(message: String): Nothing = throw IllegalArgumentException("$message (position ${index + 1})")
}
