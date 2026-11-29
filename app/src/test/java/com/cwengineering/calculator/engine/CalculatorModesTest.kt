package com.cwengineering.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorModesTest {
    @Test fun calculatesStatisticsIncludingMedianAndModes() {
        val result = StatisticsTools.summarize(listOf(1.0, 2.0, 2.0, 3.0))
        assertEquals(2.0, result.mean, 1e-12)
        assertEquals(2.0, result.median, 1e-12)
        assertEquals(listOf(2.0), result.modes)
        assertEquals(0.5, result.populationVariance, 1e-12)
        val large = StatisticsTools.summarize(listOf(1e308, 1e308))
        assertEquals(1e308, large.mean, 1e294)
        assertEquals(0.0, large.populationStandardDeviation, 0.0)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            StatisticsTools.summarize(listOf(1e308, -1e308))
        }
    }

    @Test fun generatesBoundedValueTable() {
        val rows = TableTools.generate("x^2", -1.0, 1.0, 1.0)
        assertEquals(3, rows.size)
        assertEquals(1.0, rows[0].y, 1e-12)
        assertEquals(0.0, rows[1].y, 1e-12)
    }

    @Test fun findsPolynomialRootNearInitialGuess() {
        val root = EquationSolver.solve("x^2 - 4", 3.0)
        assertEquals(2.0, root.value, 1e-8)
        assertTrue(root.residual < 1e-8)
    }

    @Test fun performsMatrixOperations() {
        val matrix = listOf(listOf(1.0, 2.0), listOf(3.0, 4.0))
        assertEquals(-2.0, MatrixTools.determinant(matrix), 1e-12)
        val inverse = MatrixTools.inverse(matrix)
        assertEquals(-2.0, inverse[0][0], 1e-12)
        assertEquals(1.0, inverse[0][1], 1e-12)
        assertEquals(1.5, inverse[1][0], 1e-12)
        assertEquals(-0.5, inverse[1][1], 1e-12)
        assertEquals(listOf(listOf(7.0, 10.0), listOf(15.0, 22.0)),
            MatrixTools.multiply(matrix, matrix))
    }

    @Test fun matrixOperationsHandleSmallScaleValues() {
        val matrix = listOf(listOf(1e-20, 0.0), listOf(0.0, 1e-20))
        assertEquals(1e-40, MatrixTools.determinant(matrix), 1e-55)
        assertEquals(1e20, MatrixTools.inverse(matrix)[0][0], 1e8)
    }

    @Test fun performsVectorOperations() {
        assertEquals(5.0, VectorTools.magnitude(listOf(3.0, 4.0)), 1e-12)
        assertEquals(32.0, VectorTools.dot(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)), 1e-12)
        assertEquals(listOf(0.0, 0.0, 1.0), VectorTools.cross(listOf(1.0, 0.0, 0.0), listOf(0.0, 1.0, 0.0)))
        assertEquals(90.0, VectorTools.angleDegrees(listOf(1.0, 0.0), listOf(0.0, 1.0)), 1e-12)
        assertEquals(45.0, VectorTools.angleDegrees(listOf(1e308, 0.0), listOf(1e308, 1e308)), 1e-10)
    }

    @Test fun handlesComplexArithmeticAndSquareRoots() {
        val a = ComplexNumber(1.0, 2.0)
        val b = ComplexNumber(3.0, -1.0)
        assertEquals(ComplexNumber(5.0, 5.0), a * b)
        assertEquals(ComplexNumber(1.0, -2.0), a.conjugate())
        val root = ComplexNumber(-4.0, 0.0).squareRoot()
        assertEquals(0.0, root.real, 1e-12)
        assertEquals(2.0, root.imaginary, 1e-12)
        assertEquals("1 + 2i", a.format())
        val largeRoot = ComplexNumber(1e308, 1e308).squareRoot()
        val squared = largeRoot * largeRoot
        assertEquals(1e308, squared.real, 1e294)
        assertEquals(1e308, squared.imaginary, 1e294)
    }

    @Test fun rejectsInvalidModeInputs() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { StatisticsTools.summarize(emptyList()) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { TableTools.generate("x", 0.0, 10.0, 0.0) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { MatrixTools.inverse(listOf(listOf(1.0, 2.0), listOf(2.0, 4.0))) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { VectorTools.cross(listOf(1.0, 2.0), listOf(2.0, 3.0)) }
    }

    @Test fun calculatesLinearRegressionAndRejectsDegenerateData() {
        val fit = RegressionTools.linear(listOf(1.0, 2.0, 3.0, 4.0), listOf(2.0, 4.0, 6.0, 8.0))
        assertEquals(2.0, fit.slope, 1e-12)
        assertEquals(0.0, fit.intercept, 1e-12)
        assertEquals(1.0, fit.correlation!!, 1e-12)
        assertEquals(1.0, fit.coefficientOfDetermination!!, 1e-12)
        val flat = RegressionTools.linear(listOf(1.0, 2.0, 3.0), listOf(5.0, 5.0, 5.0))
        assertEquals(0.0, flat.slope, 1e-12)
        assertEquals(null, flat.correlation)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            RegressionTools.linear(listOf(1.0, 1.0), listOf(2.0, 3.0))
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            RegressionTools.linear(listOf(1.0), listOf(2.0, 3.0))
        }
    }

    @Test fun solvesEquationsWithBracketedBisection() {
        val root = EquationSolver.solveBracketed("x^2 - 2", 1.0, 2.0)
        assertEquals(kotlin.math.sqrt(2.0), root.value, 1e-9)
        assertTrue(root.residual < 1e-9)
        assertEquals(2.0, EquationSolver.solveBracketed("x-2", 2.0, 4.0).value, 0.0)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            EquationSolver.solveBracketed("x^2+1", -1.0, 1.0)
        }
    }

    @Test fun supportsMatrixSubtractionAndLinearSystemSolving() {
        val a = listOf(listOf(2.0, 1.0), listOf(1.0, 3.0))
        val b = listOf(listOf(5.0, 4.0), listOf(2.0, 1.0))
        assertEquals(listOf(listOf(-3.0, -3.0), listOf(-1.0, 2.0)), MatrixTools.subtract(a, b))
        val solution = MatrixTools.solve(a, listOf(listOf(5.0), listOf(7.0)))
        assertEquals(1.6, solution[0], 1e-12)
        assertEquals(1.8, solution[1], 1e-12)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            MatrixTools.solve(listOf(listOf(1.0, 2.0), listOf(2.0, 4.0)), listOf(listOf(1.0), listOf(2.0)))
        }
    }

    @Test fun supportsExpandedVectorOperations() {
        assertEquals(listOf(5.0, 7.0, 9.0), VectorTools.add(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))
        assertEquals(listOf(-3.0, -3.0, -3.0), VectorTools.subtract(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))
        assertEquals(listOf(0.6, 0.8), VectorTools.unit(listOf(3.0, 4.0)))
        assertEquals(listOf(3.0, 0.0), VectorTools.projection(listOf(3.0, 4.0), listOf(1.0, 0.0)))
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            VectorTools.unit(listOf(0.0, 0.0))
        }
    }

    @Test fun supportsAdvancedComplexOperations() {
        val a = ComplexNumber(1.0, 1.0)
        assertEquals(ComplexNumber(0.0, 2.0), a.square())
        assertEquals(ComplexNumber(0.5, -0.5), a.reciprocal())
        assertEquals(ComplexNumber(0.0, 2.0), a.integerPower(2))
        assertEquals(ComplexNumber(0.0, -0.5), a.integerPower(-2))
        assertEquals(90.0, ComplexNumber(0.0, 2.0).argumentDegrees(), 1e-12)
        val polar = ComplexNumber.fromPolar(2.0, 90.0)
        assertEquals(0.0, polar.real, 1e-12)
        assertEquals(2.0, polar.imaginary, 1e-12)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            a.integerPower(101)
        }
    }


    @Test fun solvesWellScaledSystemsWithDifferentRowMagnitudes() {
        val solution = MatrixTools.solve(
            listOf(listOf(1e308, 0.0), listOf(0.0, 1.0)),
            listOf(listOf(1e308), listOf(1.0))
        )
        assertEquals(1.0, solution[0], 1e-12)
        assertEquals(1.0, solution[1], 1e-12)
    }

}
