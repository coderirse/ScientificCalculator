package com.example.project1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project1.calculator.CalculatorEngine

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    val engine = remember { CalculatorEngine() }
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var isDegree by remember { mutableStateOf(true) }
    var showScientific by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .imePadding()
    ) {
        // 显示区域
        DisplayArea(expression, result, isDegree)

        Spacer(modifier = Modifier.height(6.dp))

        // DEG/RAD 切换
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = {
                engine.toggleAngleMode()
                isDegree = !isDegree
            }) {
                Text(if (isDegree) "DEG" else "RAD", fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { showScientific = !showScientific }) {
                Text(if (showScientific) "基本 ▲" else "科学 ▼", fontWeight = FontWeight.Bold)
            }
        }

        // 科学函数区（可展开）
        if (showScientific) {
            ScientificPanel { text ->
                if (text == "!") {
                    // 阶乘暂不支持，跳过
                } else {
                    engine.appendFunction(text)
                    expression = engine.expression
                }
            }
        }

        // 基本按钮区（占据剩余空间，自适应高度）
        BasicButtonGrid(
            modifier = Modifier.weight(1f),
            onInput = { text ->
                engine.append(text)
                expression = engine.expression
            },
            onClear = {
                engine.clear()
                expression = engine.expression
                result = engine.result
            },
            onBackspace = {
                engine.backspace()
                expression = engine.expression
            },
            onCalculate = {
                result = engine.calculate()
                expression = engine.expression
            },
            onPercent = {
                result = engine.percent()
                expression = engine.expression
            },
            onToggleSign = {
                expression = engine.toggleSign()
            }
        )
    }
}

@Composable
private fun DisplayArea(expression: String, result: String, isDegree: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "= $result",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun ScientificPanel(onInput: (String) -> Unit) {
    val buttons = listOf(
        listOf("sin", "cos", "tan", "log"),
        listOf("ln", "sqrt", "abs", "^"),
        listOf("(", ")", "π", "e")
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { label ->
                    CalcButton(
                        text = label,
                        modifier = Modifier.weight(1f),
                        isScientific = true,
                        onClick = { onInput(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BasicButtonGrid(
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onCalculate: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit
) {
    val buttons = listOf(
        listOf("C" to "func", "⌫" to "func", "%" to "func", "÷" to "op"),
        listOf("7" to "num", "8" to "num", "9" to "num", "×" to "op"),
        listOf("4" to "num", "5" to "num", "6" to "num", "-" to "op"),
        listOf("1" to "num", "2" to "num", "3" to "num", "+" to "op"),
        listOf("±" to "func", "0" to "num", "." to "num", "=" to "eq")
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { (label, type) ->
                    CalcButton(
                        text = label,
                        modifier = Modifier.weight(1f),
                        buttonType = type,
                        onClick = {
                            when (label) {
                                "C" -> onClear()
                                "⌫" -> onBackspace()
                                "%" -> onPercent()
                                "±" -> onToggleSign()
                                "=" -> onCalculate()
                                else -> onInput(label)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    text: String,
    modifier: Modifier = Modifier,
    buttonType: String = "num",
    isScientific: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = when {
        isScientific -> MaterialTheme.colorScheme.tertiaryContainer
        buttonType == "op" -> MaterialTheme.colorScheme.secondaryContainer
        buttonType == "func" -> MaterialTheme.colorScheme.errorContainer
        buttonType == "eq" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        isScientific -> MaterialTheme.colorScheme.onTertiaryContainer
        buttonType == "op" -> MaterialTheme.colorScheme.onSecondaryContainer
        buttonType == "func" -> MaterialTheme.colorScheme.onErrorContainer
        buttonType == "eq" -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Button(
        onClick = onClick,
        modifier = modifier.fillMaxHeight().fillMaxWidth(),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = if (isScientific) 14.sp else 20.sp,
            fontWeight = if (buttonType == "eq") FontWeight.Bold else FontWeight.Medium
        )
    }
}
