package com.cwengineering.calculator.engine

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sqrt

data class StatisticsSummary(
    val count: Int,
    val mean: Double,
    val median: Double,
    val modes: List<Double>,
    val minimum: Double,
    val maximum: Double,
    val populationVariance: Double,
    val populationStandardDeviation: Double,
    val sampleVariance: Double?,
    val sampleStandardDeviation: Double?
)

object StatisticsTools {
    fun summarize(values: List<Double>): StatisticsSummary {
        require(values.isNotEmpty() && values.size <= 10000) { "Provide between 1 and 10,000 values" }
        require(values.all { it.isFinite() }) { "All values must be finite" }
        val sorted = values.sorted()
        val scale = values.maxOf { abs(it) }
        val normalized = if (scale == 0.0) values else values.map { it / scale }
        val normalizedMean = normalized.average()
        val mean = normalizedMean * scale
        require(mean.isFinite()) { "Statistics exceed the supported numeric range" }
        val median = if (sorted.size % 2 == 1) sorted[sorted.size / 2]
            else sorted[sorted.size / 2 - 1] / 2.0 + sorted[sorted.size / 2] / 2.0
        val frequencies = values.groupingBy { it }.eachCount()
        val maxFrequency = frequencies.values.maxOrNull() ?: 1
        val modes = if (maxFrequency < 2) emptyList() else frequencies.filterValues { it == maxFrequency }.keys.sorted()
        val normalizedVariance = normalized.sumOf { (it - normalizedMean) * (it - normalizedMean) } / values.size
        val populationStandardDeviation = scale * sqrt(normalizedVariance)
        val populationVariance = populationStandardDeviation * populationStandardDeviation
        require(populationStandardDeviation.isFinite() && populationVariance.isFinite()) { "Variance exceeds the supported numeric range" }
        val sampleStandardDeviation = if (values.size > 1) populationStandardDeviation * sqrt(values.size.toDouble() / (values.size - 1)) else null
        val sampleVariance = sampleStandardDeviation?.let { it * it }
        require(sampleStandardDeviation == null || (sampleStandardDeviation.isFinite() && sampleVariance!!.isFinite())) {
            "Sample variance exceeds the supported numeric range"
        }
        return StatisticsSummary(values.size, mean, median, modes, sorted.first(), sorted.last(),
            populationVariance, populationStandardDeviation, sampleVariance, sampleStandardDeviation)
    }
}

data class TableValue(val x: Double, val y: Double)

data class LinearRegressionSummary(
    val count: Int,
    val slope: Double,
    val intercept: Double,
    val correlation: Double?,
    val coefficientOfDetermination: Double?,
    val xMean: Double,
    val yMean: Double
)

object RegressionTools {
    fun linear(xValues: List<Double>, yValues: List<Double>): LinearRegressionSummary {
        require(xValues.size == yValues.size && xValues.size in 2..10000) {
            "Provide 2–10,000 paired x and y values"
        }
        require(xValues.all { it.isFinite() } && yValues.all { it.isFinite() }) {
            "Regression values must be finite"
        }
        val xScale = xValues.maxOf { abs(it) }
        val yScale = yValues.maxOf { abs(it) }
        require(xScale > 0.0) { "Regression requires at least two distinct x values" }
        val xs = xValues.map { it / xScale }
        val ys = if (yScale == 0.0) yValues else yValues.map { it / yScale }
        val xMeanN = xs.average()
        val yMeanN = ys.average()
        val centeredX = xs.map { it - xMeanN }
        val centeredY = ys.map { it - yMeanN }
        val varianceX = centeredX.sumOf { it * it }
        require(varianceX > 0.0) { "Regression requires at least two distinct x values" }
        val covariance = centeredX.indices.sumOf { centeredX[it] * centeredY[it] }
        val varianceY = centeredY.sumOf { it * it }
        val normalizedSlope = covariance / varianceX
        val slope = if (yScale == 0.0) 0.0 else (yScale / xScale) * normalizedSlope
        val xMean = xMeanN * xScale
        val yMean = yMeanN * yScale
        val intercept = yMean - slope * xMean
        require(slope.isFinite() && intercept.isFinite()) { "Regression result exceeds the supported numeric range" }
        val correlation = if (varianceY > 0.0) {
            (covariance / kotlin.math.sqrt(varianceX * varianceY)).coerceIn(-1.0, 1.0)
        } else null
        val rSquared = correlation?.let { it * it }
        return LinearRegressionSummary(xValues.size, slope, intercept, correlation, rSquared, xMean, yMean)
    }
}

object TableTools {
    fun generate(expression: String, start: Double, end: Double, step: Double, degrees: Boolean = true, maxRows: Int = 201): List<TableValue> {
        require(start.isFinite() && end.isFinite() && step.isFinite()) { "Table values must be finite" }
        require(step != 0.0) { "Step cannot be zero" }
        require(maxRows in 2..1001) { "Table size limit is invalid" }
        require((end - start) * step >= 0.0) { "Step must move from start toward end" }
        val estimated = kotlin.math.floor((end - start) / step) + 1.0
        require(estimated <= maxRows) { "Table would exceed $maxRows rows" }
        val count = estimated.toInt().coerceAtLeast(0)
        return (0 until count).map { index ->
            val x = start + index * step
            val y = CalculatorEngine.evaluate(expression, degrees, mapOf("x" to x))
            TableValue(x, y)
        }
    }
}

data class EquationRoot(val value: Double, val residual: Double, val iterations: Int)

object EquationSolver {
    /** Finds one real root near the supplied initial guess using damped Newton iteration. */
    fun solve(expression: String, initialGuess: Double, degrees: Boolean = true, tolerance: Double = 1e-10, maxIterations: Int = 100): EquationRoot {
        require(initialGuess.isFinite()) { "Initial guess must be finite" }
        require(tolerance.isFinite() && tolerance > 0.0) { "Tolerance must be positive and finite" }
        require(maxIterations in 1..500) { "Iteration limit must be between 1 and 500" }
        var x = initialGuess
        repeat(maxIterations) { iteration ->
            val y = CalculatorEngine.evaluate(expression, degrees, mapOf("x" to x))
            if (abs(y) <= tolerance) return EquationRoot(x, abs(y), iteration)
            val slope = NumericalCalculus.derivative(expression, x, degrees)
            require(abs(slope) > 1e-14) { "Derivative is too small near the current estimate" }
            var next = x - y / slope
            require(next.isFinite()) { "Solver diverged; try another initial guess" }
            // Limit an unstable Newton jump instead of allowing an uncontrolled escape.
            val maximumJump = 10.0 * maxOf(1.0, abs(x))
            if (abs(next - x) > maximumJump) next = x + (next - x).coerceIn(-maximumJump, maximumJump)
            x = next
        }
        val residual = abs(CalculatorEngine.evaluate(expression, degrees, mapOf("x" to x)))
        if (residual <= tolerance * 10) return EquationRoot(x, residual, maxIterations)
        throw IllegalArgumentException("No convergence after $maxIterations iterations. Try a different initial guess.")
    }

    /** Finds a real root in a sign-changing interval using bisection. */
    fun solveBracketed(
        expression: String,
        lower: Double,
        upper: Double,
        degrees: Boolean = true,
        tolerance: Double = 1e-10,
        maxIterations: Int = 200
    ): EquationRoot {
        require(lower.isFinite() && upper.isFinite() && lower < upper) { "Provide finite bounds with lower < upper" }
        require(tolerance.isFinite() && tolerance > 0.0) { "Tolerance must be positive and finite" }
        require(maxIterations in 1..2000) { "Iteration limit must be between 1 and 2,000" }
        var left = lower
        var right = upper
        var fLeft = CalculatorEngine.evaluate(expression, degrees, mapOf("x" to left))
        var fRight = CalculatorEngine.evaluate(expression, degrees, mapOf("x" to right))
        if (abs(fLeft) <= tolerance) return EquationRoot(left, abs(fLeft), 0)
        if (abs(fRight) <= tolerance) return EquationRoot(right, abs(fRight), 0)
        require((fLeft < 0.0) != (fRight < 0.0)) { "The interval must contain a sign change" }
        repeat(maxIterations) { iteration ->
            val middle = left / 2.0 + right / 2.0
            val fMiddle = CalculatorEngine.evaluate(expression, degrees, mapOf("x" to middle))
            if (abs(fMiddle) <= tolerance || right - left <= tolerance * maxOf(1.0, abs(middle))) {
                return EquationRoot(middle, abs(fMiddle), iteration + 1)
            }
            if ((fLeft < 0.0) != (fMiddle < 0.0)) {
                right = middle
                fRight = fMiddle
            } else {
                left = middle
                fLeft = fMiddle
            }
        }
        val value = left / 2.0 + right / 2.0
        val residual = abs(CalculatorEngine.evaluate(expression, degrees, mapOf("x" to value)))
        if (residual <= tolerance * 10) return EquationRoot(value, residual, maxIterations)
        throw IllegalArgumentException("Bisection did not converge within $maxIterations iterations")
    }
}

object MatrixTools {
    private fun checked(input: List<List<Double>>): Array<DoubleArray> {
        require(input.isNotEmpty() && input.size <= 6) { "Matrix must have 1–6 rows" }
        require(input.all { it.isNotEmpty() && it.size <= 6 }) { "Matrix must have 1–6 columns" }
        require(input.map { it.size }.distinct().size == 1) { "Matrix rows must have equal lengths" }
        require(input.flatten().all { it.isFinite() }) { "Matrix values must be finite" }
        return input.map { it.toDoubleArray() }.toTypedArray()
    }

    fun transpose(input: List<List<Double>>): List<List<Double>> {
        val a = checked(input)
        return a[0].indices.map { col -> a.indices.map { row -> a[row][col] } }
    }

    fun add(left: List<List<Double>>, right: List<List<Double>>): List<List<Double>> {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size && a[0].size == b[0].size) { "Addition requires equal dimensions" }
        val result = a.indices.map { i -> a[i].indices.map { j -> a[i][j] + b[i][j] } }
        require(result.flatten().all { it.isFinite() }) { "Matrix result exceeds the supported numeric range" }
        return result
    }

    fun subtract(left: List<List<Double>>, right: List<List<Double>>): List<List<Double>> {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size && a[0].size == b[0].size) { "Subtraction requires equal dimensions" }
        val result = a.indices.map { i -> a[i].indices.map { j -> a[i][j] - b[i][j] } }
        require(result.flatten().all { it.isFinite() }) { "Matrix result exceeds the supported numeric range" }
        return result
    }

    fun multiply(left: List<List<Double>>, right: List<List<Double>>): List<List<Double>> {
        val a = checked(left); val b = checked(right)
        require(a[0].size == b.size) { "Columns of A must equal rows of B" }
        val result = a.indices.map { i ->
            b[0].indices.map { j -> b.indices.sumOf { k -> a[i][k] * b[k][j] } }
        }
        require(result.flatten().all { it.isFinite() }) { "Matrix result exceeds the supported numeric range" }
        return result
    }

    /** Solves A·x=b using scaled partial-pivot Gaussian elimination. */
    fun solve(left: List<List<Double>>, right: List<List<Double>>): List<Double> {
        val source = checked(left)
        val rhs = checked(right)
        require(source.size == source[0].size) { "Linear-system matrix A must be square" }
        require(rhs.size == source.size && rhs[0].size == 1) { "B must be a single-column vector matching A" }
        val n = source.size
        val a = Array(n) { row -> DoubleArray(n + 1) { col ->
            if (col < n) source[row][col] else rhs[row][0]
        } }
        val rowScales = DoubleArray(n) { row -> (0 until n).maxOf { col -> abs(a[row][col]) } }
        require(rowScales.all { it > 0.0 }) { "Linear system is singular" }
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { row ->
                abs(a[row][column]) / rowScales[row]
            }!!
            require(abs(a[pivot][column]) > rowScales[pivot] * 1e-14) {
                "Linear system is singular or numerically unstable"
            }
            if (pivot != column) {
                val tmp = a[pivot]; a[pivot] = a[column]; a[column] = tmp
                val scaleTmp = rowScales[pivot]; rowScales[pivot] = rowScales[column]; rowScales[column] = scaleTmp
            }
            for (row in column + 1 until n) {
                val factor = a[row][column] / a[column][column]
                for (j in column until n + 1) a[row][j] -= factor * a[column][j]
            }
        }
        val solution = DoubleArray(n)
        for (row in n - 1 downTo 0) {
            var value = a[row][n]
            for (column in row + 1 until n) value -= a[row][column] * solution[column]
            solution[row] = value / a[row][row]
        }
        require(solution.all { it.isFinite() }) { "Solution exceeds the supported numeric range" }
        return solution.toList()
    }

    fun determinant(input: List<List<Double>>): Double {
        val a = checked(input)
        require(a.size == a[0].size) { "Determinant requires a square matrix" }
        val n = a.size
        var sign = 1.0
        var determinant = 1.0
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { abs(a[it][column]) }!!
            if (a[pivot][column] == 0.0) return 0.0
            if (pivot != column) { val tmp = a[pivot]; a[pivot] = a[column]; a[column] = tmp; sign = -sign }
            val pivotValue = a[column][column]
            determinant *= pivotValue
            for (row in column + 1 until n) {
                val factor = a[row][column] / pivotValue
                for (j in column + 1 until n) a[row][j] -= factor * a[column][j]
            }
        }
        val result = determinant * sign
        require(result.isFinite()) { "Determinant exceeds the supported numeric range" }
        return result
    }

    fun inverse(input: List<List<Double>>): List<List<Double>> {
        val source = checked(input)
        require(source.size == source[0].size) { "Inverse requires a square matrix" }
        val n = source.size
        val matrixScale = source.maxOf { row -> row.maxOf { abs(it) } }
        require(matrixScale > 0.0) { "Matrix is singular and has no inverse" }
        val pivotTolerance = matrixScale * 1e-14
        val a = Array(n) { row -> DoubleArray(2 * n) { col -> when {
            col < n -> source[row][col]
            col - n == row -> 1.0
            else -> 0.0
        } } }
        for (column in 0 until n) {
            val pivot = (column until n).maxByOrNull { abs(a[it][column]) }!!
            require(abs(a[pivot][column]) > pivotTolerance) { "Matrix is singular or numerically unstable" }
            if (pivot != column) { val tmp = a[pivot]; a[pivot] = a[column]; a[column] = tmp }
            val divisor = a[column][column]
            for (j in 0 until 2 * n) a[column][j] /= divisor
            for (row in 0 until n) if (row != column) {
                val factor = a[row][column]
                for (j in 0 until 2 * n) a[row][j] -= factor * a[column][j]
            }
        }
        val result = a.map { row -> row.slice(n until 2 * n) }
        require(result.flatten().all { it.isFinite() }) { "Inverse exceeds the supported numeric range" }
        return result
    }
}

object VectorTools {
    private fun checked(values: List<Double>): List<Double> {
        require(values.size in 2..3) { "Vectors must have 2 or 3 components" }
        require(values.all { it.isFinite() }) { "Vector components must be finite" }
        return values
    }
    fun magnitude(values: List<Double>): Double {
        val vector = checked(values)
        return if (vector.size == 2) hypot(vector[0], vector[1]) else hypot(hypot(vector[0], vector[1]), vector[2])
    }
    fun dot(left: List<Double>, right: List<Double>): Double {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size) { "Vectors must have equal dimensions" }
        val result = a.indices.sumOf { a[it] * b[it] }
        require(result.isFinite()) { "Vector result exceeds the supported numeric range" }
        return result
    }
    fun add(left: List<Double>, right: List<Double>): List<Double> {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size) { "Vectors must have equal dimensions" }
        return a.indices.map { a[it] + b[it] }.also {
            require(it.all { value -> value.isFinite() }) { "Vector result exceeds the supported numeric range" }
        }
    }
    fun subtract(left: List<Double>, right: List<Double>): List<Double> {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size) { "Vectors must have equal dimensions" }
        return a.indices.map { a[it] - b[it] }.also {
            require(it.all { value -> value.isFinite() }) { "Vector result exceeds the supported numeric range" }
        }
    }
    fun unit(values: List<Double>): List<Double> {
        val vector = checked(values)
        val length = magnitude(vector)
        require(length > 0.0 && length.isFinite()) { "A zero vector has no unit direction" }
        return vector.map { it / length }
    }
    fun projection(left: List<Double>, onto: List<Double>): List<Double> {
        val a = checked(left); val b = checked(onto)
        require(a.size == b.size) { "Vectors must have equal dimensions" }
        val direction = unit(b)
        val component = dot(a, direction)
        return direction.map { it * component }.also {
            require(it.all { value -> value.isFinite() }) { "Projection exceeds the supported numeric range" }
        }
    }
    fun cross(left: List<Double>, right: List<Double>): List<Double> {
        val a = checked(left); val b = checked(right)
        require(a.size == 3 && b.size == 3) { "Cross product requires 3D vectors" }
        val result = listOf(a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0])
        require(result.all { it.isFinite() }) { "Vector result exceeds the supported numeric range" }
        return result
    }
    fun angleDegrees(left: List<Double>, right: List<Double>): Double {
        val a = checked(left); val b = checked(right)
        require(a.size == b.size) { "Vectors must have equal dimensions" }
        val magnitudeA = magnitude(a)
        val magnitudeB = magnitude(b)
        require(magnitudeA > 0.0 && magnitudeB > 0.0) { "Angle is undefined for a zero vector" }
        val cosine = dot(a.map { it / magnitudeA }, b.map { it / magnitudeB })
        return Math.toDegrees(acos(cosine.coerceIn(-1.0, 1.0)))
    }
}

/** Rectangular complex arithmetic; no implicit conversion to a real scalar. */
data class ComplexNumber(val real: Double, val imaginary: Double) {
    init { require(real.isFinite() && imaginary.isFinite()) { "Complex components must be finite" } }
    operator fun plus(other: ComplexNumber) = ComplexNumber(real + other.real, imaginary + other.imaginary)
    operator fun minus(other: ComplexNumber) = ComplexNumber(real - other.real, imaginary - other.imaginary)
    operator fun times(other: ComplexNumber) = ComplexNumber(real * other.real - imaginary * other.imaginary, real * other.imaginary + imaginary * other.real)
    operator fun div(other: ComplexNumber): ComplexNumber {
        val scale = maxOf(abs(other.real), abs(other.imaginary))
        require(scale > 0.0) { "Cannot divide by zero complex number" }
        val c = other.real / scale; val d = other.imaginary / scale
        val denominator = c*c + d*d
        val a = real / scale; val b = imaginary / scale
        return ComplexNumber((a*c + b*d) / denominator, (b*c - a*d) / denominator)
    }
    fun conjugate() = ComplexNumber(real, -imaginary)
    fun magnitude() = hypot(real, imaginary)
    fun argumentRadians() = kotlin.math.atan2(imaginary, real)
    fun argumentDegrees() = Math.toDegrees(argumentRadians())
    fun square() = this * this
    fun reciprocal() = ComplexNumber(1.0, 0.0) / this
    fun integerPower(exponent: Int): ComplexNumber {
        require(exponent in -100..100) { "Complex integer powers are limited to −100…100" }
        if (exponent == 0) return ComplexNumber(1.0, 0.0)
        var base = if (exponent < 0) reciprocal() else this
        var power = kotlin.math.abs(exponent)
        var result = ComplexNumber(1.0, 0.0)
        while (power > 0) {
            if ((power and 1) == 1) result *= base
            power = power ushr 1
            if (power > 0) base *= base
        }
        return result
    }
    companion object {
        fun fromPolar(magnitude: Double, angleDegrees: Double): ComplexNumber {
            require(magnitude.isFinite() && magnitude >= 0.0 && angleDegrees.isFinite()) {
                "Polar values must be finite and magnitude cannot be negative"
            }
            val angle = Math.toRadians(angleDegrees)
            return ComplexNumber(magnitude * kotlin.math.cos(angle), magnitude * kotlin.math.sin(angle))
        }
    }
    fun squareRoot(): ComplexNumber {
        val magnitude = magnitude()
        return if (real >= 0.0) {
            val realPart = sqrt(magnitude / 2.0 + real / 2.0)
            val imaginaryPart = if (realPart == 0.0) 0.0 else imaginary / (2.0 * realPart)
            ComplexNumber(realPart, imaginaryPart)
        } else {
            val imaginaryPart = Math.copySign(sqrt(magnitude / 2.0 - real / 2.0), imaginary)
            val realPart = if (imaginaryPart == 0.0) 0.0 else abs(imaginary) / (2.0 * abs(imaginaryPart))
            ComplexNumber(realPart, imaginaryPart)
        }
    }
    fun format(): String = when {
        imaginary == 0.0 -> CalculatorEngine.format(real)
        real == 0.0 -> CalculatorEngine.format(imaginary) + "i"
        else -> CalculatorEngine.format(real) + (if (imaginary < 0) " − " else " + ") + CalculatorEngine.format(abs(imaginary)) + "i"
    }
}
