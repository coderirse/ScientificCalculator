package com.example.project1.calculator

import kotlin.math.*

/**
 * 科学计算器引擎
 * 支持基本运算和科学函数
 */
class CalculatorEngine {

    // 当前显示的表达式
    var expression: String = ""
        private set

    // 计算结果
    var result: String = "0"
        private set

    // 是否刚计算完结果
    private var justCalculated = false

    // 角度/弧度模式 (true = 角度, false = 弧度)
    var isDegreeMode: Boolean = true
        private set

    /**
     * 追加字符到表达式
     */
    fun append(char: String) {
        if (justCalculated && char !in listOf("+", "-", "×", "÷", "^")) {
            expression = ""
            justCalculated = false
        } else if (justCalculated) {
            justCalculated = false
        }

        expression += char
    }

    /**
     * 追加函数
     */
    fun appendFunction(function: String) {
        if (justCalculated) {
            expression = ""
            justCalculated = false
        }
        expression += "$function("
    }

    /**
     * 清除所有
     */
    fun clear() {
        expression = ""
        result = "0"
        justCalculated = false
    }

    /**
     * 退格
     */
    fun backspace() {
        if (expression.isNotEmpty()) {
            // 检查是否需要删除整个函数名
            val functions = listOf("sin(", "cos(", "tan(", "log(", "ln(", "sqrt(", "abs(")
            for (func in functions) {
                if (expression.endsWith(func)) {
                    expression = expression.dropLast(func.length)
                    return
                }
            }
            expression = expression.dropLast(1)
        }
        justCalculated = false
    }

    /**
     * 切换角度/弧度模式
     */
    fun toggleAngleMode() {
        isDegreeMode = !isDegreeMode
    }

    /**
     * 计算表达式
     */
    fun calculate(): String {
        if (expression.isEmpty()) {
            return result
        }

        try {
            val evalResult = evaluateExpression(expression)
            result = formatResult(evalResult)
            justCalculated = true
        } catch (e: Exception) {
            result = "错误"
        }

        return result
    }

    /**
     * 格式化结果
     */
    private fun formatResult(value: Double): String {
        return if (value.isNaN() || value.isInfinite()) {
            "错误"
        } else if (value == value.toLong().toDouble() && abs(value) < Long.MAX_VALUE) {
            value.toLong().toString()
        } else {
            // 保留适当精度
            val formatted = String.format("%.10f", value).trimEnd('0').trimEnd('.')
            formatted
        }
    }

    /**
     * 表达式求值
     */
    private fun evaluateExpression(expr: String): Double {
        // 先处理科学函数（在替换e之前，避免破坏函数名）
        var processedExpr = processScientificFunctions(expr)

        // 替换显示符号为计算符号
        processedExpr = processedExpr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", PI.toString())
            .replace("e", E.toString())

        // 使用简单的表达式解析器
        return parseAndEvaluate(processedExpr)
    }

    /**
     * 处理科学函数
     */
    private fun processScientificFunctions(expr: String): String {
        var result = expr

        // 处理三角函数
        result = processTrigFunction(result, "sin") { x ->
            val angle = if (isDegreeMode) Math.toRadians(x) else x
            sin(angle)
        }

        result = processTrigFunction(result, "cos") { x ->
            val angle = if (isDegreeMode) Math.toRadians(x) else x
            cos(angle)
        }

        result = processTrigFunction(result, "tan") { x ->
            val angle = if (isDegreeMode) Math.toRadians(x) else x
            tan(angle)
        }

        // 处理其他函数
        result = processFunction(result, "log") { x -> log10(x) }
        result = processFunction(result, "ln") { x -> ln(x) }
        result = processFunction(result, "sqrt") { x -> sqrt(x) }
        result = processFunction(result, "abs") { x -> abs(x) }

        return result
    }

    /**
     * 处理三角函数
     */
    private fun processTrigFunction(expr: String, funcName: String, operation: (Double) -> Double): String {
        var result = expr
        val pattern = "$funcName("

        while (result.contains(pattern)) {
            val startIndex = result.indexOf(pattern)
            val contentStart = startIndex + pattern.length
            val content = extractParenthesesContent(result, contentStart - 1)

            if (content != null) {
                val value = parseAndEvaluate(content)
                val funcResult = operation(value)
                val fullPattern = "$pattern$content)"
                result = result.replaceFirst(fullPattern, formatNumber(funcResult))
            } else {
                break
            }
        }

        return result
    }

    /**
     * 处理普通函数
     */
    private fun processFunction(expr: String, funcName: String, operation: (Double) -> Double): String {
        var result = expr
        val pattern = "$funcName("

        while (result.contains(pattern)) {
            val startIndex = result.indexOf(pattern)
            val contentStart = startIndex + pattern.length
            val content = extractParenthesesContent(result, contentStart - 1)

            if (content != null) {
                val value = parseAndEvaluate(content)
                val funcResult = operation(value)
                val fullPattern = "$pattern$content)"
                result = result.replaceFirst(fullPattern, formatNumber(funcResult))
            } else {
                break
            }
        }

        return result
    }

    /**
     * 提取括号内容
     */
    private fun extractParenthesesContent(expr: String, openIndex: Int): String? {
        if (openIndex >= expr.length || expr[openIndex] != '(') return null

        var depth = 1
        var i = openIndex + 1

        while (i < expr.length && depth > 0) {
            when (expr[i]) {
                '(' -> depth++
                ')' -> depth--
            }
            i++
        }

        return if (depth == 0) {
            expr.substring(openIndex + 1, i - 1)
        } else {
            null
        }
    }

    /**
     * 格式化数字
     */
    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    /**
     * 简单表达式解析和求值
     */
    private fun parseAndEvaluate(expr: String): Double {
        val tokens = tokenize(expr)
        return evaluateTokens(tokens)
    }

    /**
     * 词法分析
     */
    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var currentNumber = StringBuilder()

        for (char in expr) {
            when {
                char.isDigit() || char == '.' -> currentNumber.append(char)
                char == '-' && (tokens.isEmpty() || tokens.last() in listOf("+", "-", "*", "/", "(")) -> {
                    // 负号
                    currentNumber.append(char)
                }
                char in listOf('+', '-', '*', '/', '^', '(', ')') -> {
                    if (currentNumber.isNotEmpty()) {
                        tokens.add(currentNumber.toString())
                        currentNumber = StringBuilder()
                    }
                    tokens.add(char.toString())
                }
                char.isWhitespace() -> { /* 忽略空格 */ }
                else -> currentNumber.append(char)
            }
        }

        if (currentNumber.isNotEmpty()) {
            tokens.add(currentNumber.toString())
        }

        return tokens
    }

    /**
     * 计算token列表
     */
    private fun evaluateTokens(tokens: List<String>): Double {
        return evaluateExpressionWithPrecedence(tokens)
    }

    /**
     * 带优先级的表达式求值
     */
    private fun evaluateExpressionWithPrecedence(tokens: List<String>): Double {
        val outputQueue = mutableListOf<String>()
        val operatorStack = mutableListOf<String>()

        val precedence = mapOf(
            "+" to 1, "-" to 1,
            "*" to 2, "/" to 2,
            "^" to 3
        )

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null -> outputQueue.add(token)
                token == "(" -> operatorStack.add(token)
                token == ")" -> {
                    while (operatorStack.isNotEmpty() && operatorStack.last() != "(") {
                        outputQueue.add(operatorStack.removeLast())
                    }
                    if (operatorStack.isNotEmpty()) {
                        operatorStack.removeLast() // 移除 "("
                    }
                }
                token in precedence -> {
                    while (operatorStack.isNotEmpty() &&
                        operatorStack.last() != "(" &&
                        (precedence[operatorStack.last()] ?: 0) >= (precedence[token] ?: 0)) {
                        outputQueue.add(operatorStack.removeLast())
                    }
                    operatorStack.add(token)
                }
            }
        }

        while (operatorStack.isNotEmpty()) {
            outputQueue.add(operatorStack.removeLast())
        }

        // 计算后缀表达式
        val stack = mutableListOf<Double>()
        for (token in outputQueue) {
            when {
                token.toDoubleOrNull() != null -> stack.add(token.toDouble())
                token in listOf("+", "-", "*", "/", "^") -> {
                    if (stack.size < 2) throw IllegalArgumentException("无效表达式")
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    val result = when (token) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> a / b
                        "^" -> Math.pow(a, b)
                        else -> throw IllegalArgumentException("未知运算符")
                    }
                    stack.add(result)
                }
            }
        }

        return if (stack.size == 1) stack[0] else throw IllegalArgumentException("无效表达式")
    }

    /**
     * 计算百分比
     */
    fun percent(): String {
        try {
            val value = parseAndEvaluate(expression.replace("×", "*").replace("÷", "/"))
            result = formatResult(value / 100)
            expression = result
            justCalculated = true
        } catch (e: Exception) {
            result = "错误"
        }
        return result
    }

    /**
     * 切换正负号
     */
    fun toggleSign(): String {
        if (expression.isEmpty()) {
            expression = "-"
        } else if (expression.startsWith("-")) {
            expression = expression.drop(1)
        } else {
            expression = "-$expression"
        }
        return expression
    }
}