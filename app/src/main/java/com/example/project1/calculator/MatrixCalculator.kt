package com.example.project1.calculator

import kotlin.math.abs

/**
 * 矩阵计算引擎
 * 支持2x2和3x3矩阵的加、减、乘、行列式、逆矩阵、转置
 */
class MatrixCalculator {

    data class Matrix(val rows: Int, val cols: Int, val data: MutableList<MutableList<Double>>) {
        operator fun get(r: Int, c: Int) = data[r][c]
        operator fun set(r: Int, c: Int, v: Double) { data[r][c] = v }

        fun copy(): Matrix {
            return Matrix(rows, cols, data.map { it.toMutableList() }.toMutableList())
        }

        override fun toString(): String {
            return data.joinToString("\n") { row ->
                row.joinToString("  ") { Companion.formatNum(it) }
            }
        }
    }

    companion object {
        fun create(rows: Int, cols: Int): Matrix {
            return Matrix(rows, cols,
                MutableList(rows) { MutableList(cols) { 0.0 } })
        }

        fun identity(n: Int): Matrix {
            val m = create(n, n)
            for (i in 0 until n) m[i, i] = 1.0
            return m
        }

        fun formatNum(v: Double): String {
            if (v.isNaN() || v.isInfinite()) return "错误"
            return if (abs(v - v.toLong().toDouble()) < 1e-10 && abs(v) < Long.MAX_VALUE) {
                v.toLong().toString()
            } else {
                String.format("%.4f", v).trimEnd('0').trimEnd('.')
            }
        }
    }

    fun add(a: Matrix, b: Matrix): Result<Matrix> {
        if (a.rows != b.rows || a.cols != b.cols)
            return Result.failure(IllegalArgumentException("矩阵维度不匹配"))
        val result = create(a.rows, a.cols)
        for (i in 0 until a.rows)
            for (j in 0 until a.cols)
                result[i, j] = a[i, j] + b[i, j]
        return Result.success(result)
    }

    fun subtract(a: Matrix, b: Matrix): Result<Matrix> {
        if (a.rows != b.rows || a.cols != b.cols)
            return Result.failure(IllegalArgumentException("矩阵维度不匹配"))
        val result = create(a.rows, a.cols)
        for (i in 0 until a.rows)
            for (j in 0 until a.cols)
                result[i, j] = a[i, j] - b[i, j]
        return Result.success(result)
    }

    fun multiply(a: Matrix, b: Matrix): Result<Matrix> {
        if (a.cols != b.rows)
            return Result.failure(IllegalArgumentException("矩阵维度不匹配: ${a.rows}x${a.cols} 与 ${b.rows}x${b.cols}"))
        val result = create(a.rows, b.cols)
        for (i in 0 until a.rows)
            for (j in 0 until b.cols) {
                var sum = 0.0
                for (k in 0 until a.cols) sum += a[i, k] * b[k, j]
                result[i, j] = sum
            }
        return Result.success(result)
    }

    fun scalarMultiply(scalar: Double, m: Matrix): Matrix {
        val result = create(m.rows, m.cols)
        for (i in 0 until m.rows)
            for (j in 0 until m.cols)
                result[i, j] = scalar * m[i, j]
        return result
    }

    fun transpose(m: Matrix): Matrix {
        val result = create(m.cols, m.rows)
        for (i in 0 until m.rows)
            for (j in 0 until m.cols)
                result[j, i] = m[i, j]
        return result
    }

    fun determinant(m: Matrix): Result<Double> {
        if (m.rows != m.cols)
            return Result.failure(IllegalArgumentException("非方阵无法计算行列式"))
        return Result.success(detRecursive(m))
    }

    private fun detRecursive(m: Matrix): Double {
        val n = m.rows
        if (n == 1) return m[0, 0]
        if (n == 2) return m[0, 0] * m[1, 1] - m[0, 1] * m[1, 0]

        var det = 0.0
        for (j in 0 until n) {
            val sub = create(n - 1, n - 1)
            for (si in 1 until n)
                for (sj in 0 until n)
                    if (sj < j) sub[si - 1, sj] = m[si, sj]
                    else if (sj > j) sub[si - 1, sj - 1] = m[si, sj]
            det += if (j % 2 == 0) m[0, j] * detRecursive(sub)
            else -m[0, j] * detRecursive(sub)
        }
        return det
    }

    fun inverse(m: Matrix): Result<Matrix> {
        if (m.rows != m.cols)
            return Result.failure(IllegalArgumentException("非方阵无法求逆"))
        val n = m.rows
        val det = detRecursive(m)
        if (abs(det) < 1e-10)
            return Result.failure(IllegalArgumentException("行列式为0，矩阵不可逆"))

        // 伴随矩阵法
        val adj = create(n, n)
        for (i in 0 until n)
            for (j in 0 until n) {
                val cofactor = create(n - 1, n - 1)
                for (ci in 0 until n)
                    for (cj in 0 until n) {
                        if (ci == i || cj == j) continue
                        val ri = if (ci < i) ci else ci - 1
                        val rj = if (cj < j) cj else cj - 1
                        cofactor[ri, rj] = m[ci, cj]
                    }
                val sign = if ((i + j) % 2 == 0) 1.0 else -1.0
                adj[j, i] = sign * detRecursive(cofactor) / det
            }
        return Result.success(adj)
    }

    fun rank(m: Matrix): Int {
        val copy = m.copy()
        var r = 0
        for (col in 0 until copy.cols) {
            if (r >= copy.rows) break
            var pivotRow = -1
            for (row in r until copy.rows) {
                if (abs(copy[row, col]) > 1e-10) {
                    pivotRow = row
                    break
                }
            }
            if (pivotRow == -1) continue
            // 交换行
            if (pivotRow != r) {
                for (j in 0 until copy.cols) {
                    val tmp = copy[r, j]
                    copy[r, j] = copy[pivotRow, j]
                    copy[pivotRow, j] = tmp
                }
            }
            val pivot = copy[r, col]
            for (j in 0 until copy.cols) copy[r, j] /= pivot
            for (row in 0 until copy.rows) {
                if (row == r) continue
                val factor = copy[row, col]
                for (j in 0 until copy.cols) copy[row, j] -= factor * copy[r, j]
            }
            r++
        }
        return r
    }

    fun formatMatrix(m: Matrix): String {
        val colWidths = IntArray(m.cols) { j ->
            m.data.maxOf { row -> Companion.formatNum(row[j]).length }
        }
        return m.data.joinToString("\n") { row ->
            row.mapIndexed { j, v -> Companion.formatNum(v).padStart(colWidths[j]) }.joinToString("  ")
        }
    }
}
