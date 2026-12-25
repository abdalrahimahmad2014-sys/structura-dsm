package com.structura.app.core.solver

import kotlin.math.abs

object LinearSystemSolver {
    fun solve(a: Array<DoubleArray>, b: DoubleArray): DoubleArray {
        val n = b.size
        require(n > 0 && a.size == n && a.all { it.size == n }) { "Invalid matrix dimensions" }

        val aug = Array(n) { i ->
            DoubleArray(n + 1) { j -> if (j < n) a[i][j] else b[i] }
        }

        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(aug[col][col])
            for (row in col + 1 until n) {
                val v = abs(aug[row][col])
                if (v > maxVal) {
                    maxVal = v
                    pivotRow = row
                }
            }
            require(maxVal > 1e-12) { "Structure is unstable or singular at DOF $col" }

            if (pivotRow != col) {
                val tmp = aug[col]
                aug[col] = aug[pivotRow]
                aug[pivotRow] = tmp
            }

            val pivot = aug[col][col]
            for (row in col + 1 until n) {
                val factor = aug[row][col] / pivot
                if (factor != 0.0) {
                    for (j in col..n) {
                        aug[row][j] -= factor * aug[col][j]
                    }
                }
            }
        }

        val x = DoubleArray(n)
        for (i in n - 1 downTo 0) {
            var sum = aug[i][n]
            for (j in i + 1 until n) {
                sum -= aug[i][j] * x[j]
            }
            x[i] = sum / aug[i][i]
        }
        return x
    }
}
