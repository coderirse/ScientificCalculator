package com.example.project1.calculator

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 方程求解引擎
 * 支持一元一次、一元二次、二元/三元一次方程组
 */
class EquationSolver {

    sealed class SolveResult {
        data class Linear(val x: Double) : SolveResult()
        data class Quadratic(val roots: List<Double>) : SolveResult()
        data class System2(val x: Double, val y: Double) : SolveResult()
        data class System3(val x: Double, val y: Double, val z: Double) : SolveResult()
        data class NoSolution(val reason: String) : SolveResult()
        data class InfiniteSolutions(val description: String) : SolveResult()
    }

    /** 一元一次方程: ax + b = 0 */
    fun solveLinear(a: Double, b: Double): SolveResult {
        if (a == 0.0) {
            return if (b == 0.0) SolveResult.InfiniteSolutions("任意实数")
            else SolveResult.NoSolution("无解")
        }
        return SolveResult.Linear(-b / a)
    }

    /** 一元二次方程: ax² + bx + c = 0 */
    fun solveQuadratic(a: Double, b: Double, c: Double): SolveResult {
        if (a == 0.0) return solveLinear(b, c)

        val discriminant = b * b - 4 * a * c
        return when {
            discriminant < 0 -> SolveResult.NoSolution("无实数根 (Δ = ${formatNum(discriminant)} < 0)")
            discriminant == 0.0 -> SolveResult.Quadratic(listOf(-b / (2 * a)))
            else -> {
                val sqrtD = sqrt(discriminant)
                val x1 = (-b + sqrtD) / (2 * a)
                val x2 = (-b - sqrtD) / (2 * a)
                SolveResult.Quadratic(listOf(x1, x2))
            }
        }
    }

    /**
     * 二元一次方程组 (克莱姆法则)
     * a1*x + b1*y = c1
     * a2*x + b2*y = c2
     */
    fun solveSystem2(a1: Double, b1: Double, c1: Double,
                     a2: Double, b2: Double, c2: Double): SolveResult {
        val d = a1 * b2 - a2 * b1
        if (abs(d) < 1e-10) {
            val dx = c1 * b2 - c2 * b1
            return if (abs(dx) < 1e-10) SolveResult.InfiniteSolutions("无穷多解")
            else SolveResult.NoSolution("无解 (系数行列式为0)")
        }
        val dx = c1 * b2 - c2 * b1
        val dy = a1 * c2 - a2 * c1
        return SolveResult.System2(dx / d, dy / d)
    }

    /**
     * 三元一次方程组 (克莱姆法则)
     * a1*x + b1*y + c1*z = d1
     * a2*x + b2*y + c2*z = d2
     * a3*x + b3*y + c3*z = d3
     */
    fun solveSystem3(a1: Double, b1: Double, c1: Double, d1: Double,
                     a2: Double, b2: Double, c2: Double, d2: Double,
                     a3: Double, b3: Double, c3: Double, d3: Double): SolveResult {
        val det = a1 * (b2 * c3 - b3 * c2) - b1 * (a2 * c3 - a3 * c2) + c1 * (a2 * b3 - a3 * b2)
        if (abs(det) < 1e-10) {
            return SolveResult.NoSolution("无解或无穷多解 (系数行列式为0)")
        }
        val detX = d1 * (b2 * c3 - b3 * c2) - b1 * (d2 * c3 - d3 * c2) + c1 * (d2 * b3 - d3 * b2)
        val detY = a1 * (d2 * c3 - d3 * c2) - d1 * (a2 * c3 - a3 * c2) + c1 * (a2 * d3 - a3 * d2)
        val detZ = a1 * (b2 * d3 - b3 * d2) - b1 * (a2 * d3 - a3 * d2) + d1 * (a2 * b3 - a3 * b2)
        return SolveResult.System3(detX / det, detY / det, detZ / det)
    }

    fun formatNum(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "错误"
        return if (v == v.toLong().toDouble() && abs(v) < Long.MAX_VALUE) {
            v.toLong().toString()
        } else {
            String.format("%.6f", v).trimEnd('0').trimEnd('.')
        }
    }

    fun formatResult(result: SolveResult): String {
        return when (result) {
            is SolveResult.Linear -> "x = ${formatNum(result.x)}"
            is SolveResult.Quadratic -> {
                if (result.roots.size == 1) "x = ${formatNum(result.roots[0])} (重根)"
                else result.roots.mapIndexed { i, r -> "x${i + 1} = ${formatNum(r)}" }.joinToString("\n")
            }
            is SolveResult.System2 -> "x = ${formatNum(result.x)}\ny = ${formatNum(result.y)}"
            is SolveResult.System3 -> "x = ${formatNum(result.x)}\ny = ${formatNum(result.y)}\nz = ${formatNum(result.z)}"
            is SolveResult.NoSolution -> result.reason
            is SolveResult.InfiniteSolutions -> result.description
        }
    }
}
