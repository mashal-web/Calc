package com.cwengineering.calculator.engine

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext

/** Exact rational arithmetic for arithmetic-only expressions. Unsupported functions fall back to the numeric engine. */
data class ExactRational private constructor(val numerator: BigInteger, val denominator: BigInteger) {
    val isInteger: Boolean get() = denominator == BigInteger.ONE

    operator fun plus(other: ExactRational) = of(
        numerator * other.denominator + other.numerator * denominator,
        denominator * other.denominator
    )
    operator fun minus(other: ExactRational) = of(
        numerator * other.denominator - other.numerator * denominator,
        denominator * other.denominator
    )
    operator fun times(other: ExactRational) = of(numerator * other.numerator, denominator * other.denominator)
    operator fun div(other: ExactRational): ExactRational {
        require(other.numerator != BigInteger.ZERO) { "Cannot divide by zero" }
        return of(numerator * other.denominator, denominator * other.numerator)
    }
    fun pow(exponent: Int): ExactRational {
        require(exponent in -100..100) { "Exact exponent is outside the supported range" }
        if (exponent == 0) return of(BigInteger.ONE, BigInteger.ONE)
        if (exponent > 0) return of(numerator.pow(exponent), denominator.pow(exponent))
        require(numerator != BigInteger.ZERO) { "Cannot raise zero to a negative power" }
        return of(denominator.pow(-exponent), numerator.pow(-exponent))
    }
    fun factorial(): ExactRational {
        require(isInteger && numerator >= BigInteger.ZERO && numerator <= BigInteger.valueOf(170)) {
            "Exact factorial requires an integer from 0 to 170"
        }
        var value = BigInteger.ONE
        for (n in 2..numerator.toInt()) value *= BigInteger.valueOf(n.toLong())
        return of(value, BigInteger.ONE)
    }
    fun toDouble(): Double = BigDecimal(numerator).divide(BigDecimal(denominator), MathContext.DECIMAL64).toDouble()
    fun format(): String = if (isInteger) numerator.toString() else "$numerator/$denominator"

    companion object {
        fun of(numerator: BigInteger, denominator: BigInteger): ExactRational {
            require(denominator != BigInteger.ZERO) { "Cannot divide by zero" }
            val sign = if (denominator.signum() < 0) BigInteger.valueOf(-1) else BigInteger.ONE
            val n = numerator * sign
            val d = denominator * sign
            val gcd = n.gcd(d)
            val normalized = ExactRational(n / gcd, d / gcd)
            require(normalized.numerator.bitLength() <= 16384 && normalized.denominator.bitLength() <= 16384) {
                "Exact result exceeds the supported precision"
            }
            return normalized
        }
        fun decimal(source: String): ExactRational {
            require(source.length <= 100) { "Number is too long for exact evaluation" }
            val value = BigDecimal(source)
            val scale = value.scale()
            return if (scale >= 0) of(value.unscaledValue(), BigInteger.TEN.pow(scale))
            else of(value.unscaledValue() * BigInteger.TEN.pow(-scale), BigInteger.ONE)
        }
    }
}

object ExactArithmetic {
    fun evaluateOrNull(expression: String): ExactRational? {
        if (expression.length > 300) return null
        return try {
            val value = ExactParser(expression).parse()
            if (value.toDouble().isFinite()) value else null
        } catch (_: RuntimeException) {
            null
        }
    }
}

private class ExactParser(private val source: String) {
    private var index = 0

    fun parse(): ExactRational {
        if (source.isBlank()) throw IllegalArgumentException("Empty expression")
        val value = expression()
        whitespace()
        if (index != source.length) throw IllegalArgumentException("Not an exact arithmetic expression")
        return value
    }

    private fun expression(): ExactRational {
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

    private fun term(): ExactRational {
        var value = unary()
        while (true) {
            whitespace()
            value = when {
                take('*') || take('×') -> value * unary()
                take('/') || take('÷') -> value / unary()
                startsPrimary() -> value * unary()
                else -> return value
            }
        }
    }

    private fun unary(): ExactRational {
        whitespace()
        return when {
            take('+') -> unary()
            take('-') -> ExactRational.of(BigInteger.valueOf(-1), BigInteger.ONE) * unary()
            else -> power()
        }
    }

    private fun power(): ExactRational {
        val base = postfix()
        whitespace()
        if (!take('^')) return base
        val exponent = unary()
        require(exponent.isInteger && exponent.numerator >= BigInteger.valueOf(-100) &&
            exponent.numerator <= BigInteger.valueOf(100)) { "Exact powers require an integer exponent from -100 to 100" }
        return base.pow(exponent.numerator.toInt())
    }

    private fun postfix(): ExactRational {
        var value = primary()
        while (true) {
            whitespace()
            when {
                take('!') -> value = value.factorial()
                take('%') -> value /= ExactRational.of(BigInteger.valueOf(100), BigInteger.ONE)
                else -> return value
            }
        }
    }

    private fun primary(): ExactRational {
        whitespace()
        if (take('(')) {
            val value = expression()
            whitespace()
            require(take(')')) { "Expected ')'" }
            return value
        }
        if (index < source.length && (source[index].isDigit() || source[index] == '.')) return number()
        throw IllegalArgumentException("Expression requires a function or constant; exact rational mode skipped")
    }

    private fun number(): ExactRational {
        val start = index
        var digits = false
        while (index < source.length && source[index].isDigit()) { index++; digits = true }
        if (index < source.length && source[index] == '.') {
            index++
            while (index < source.length && source[index].isDigit()) { index++; digits = true }
        }
        require(digits) { "Invalid number" }
        if (index < source.length && source[index] in "eE") {
            index++
            if (index < source.length && source[index] in "+-") index++
            val exponentStart = index
            while (index < source.length && source[index].isDigit()) index++
            require(exponentStart < index) { "Invalid scientific notation" }
        }
        return ExactRational.decimal(source.substring(start, index))
    }

    private fun startsPrimary(): Boolean {
        whitespace()
        return index < source.length && (source[index].isDigit() || source[index] == '.' || source[index] == '(')
    }
    private fun whitespace() { while (index < source.length && source[index].isWhitespace()) index++ }
    private fun take(char: Char): Boolean {
        if (index < source.length && source[index] == char) { index++; return true }
        return false
    }
}
