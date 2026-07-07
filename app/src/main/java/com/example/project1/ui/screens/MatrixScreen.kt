package com.example.project1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project1.calculator.MatrixCalculator

@Composable
fun MatrixScreen(modifier: Modifier = Modifier) {
    val calc = remember { MatrixCalculator() }
    var size by remember { mutableIntStateOf(2) }
    var operation by remember { mutableIntStateOf(0) }
    var resultText by remember { mutableStateOf("") }

    val matrixA = remember { mutableStateListOf<List<String>>() }
    val matrixB = remember { mutableStateListOf<List<String>>() }

    // 重建矩阵输入
    LaunchedEffect(size) {
        matrixA.clear()
        matrixB.clear()
        repeat(size) {
            matrixA.add(List(size) { "" })
            matrixB.add(List(size) { "" })
        }
        resultText = ""
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("矩阵计算", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // 矩阵大小
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("矩阵大小: ", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(selected = size == 2, onClick = { size = 2 }, label = { Text("2×2") })
            Spacer(modifier = Modifier.width(4.dp))
            FilterChip(selected = size == 3, onClick = { size = 3 }, label = { Text("3×3") })
        }

        // 运算选择
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("A+B", "A-B", "A×B", "det(A)", "A⁻¹", "Aᵀ", "rank(A)", "k×A").forEachIndexed { index, label ->
                FilterChip(
                    selected = operation == index,
                    onClick = { operation = index; resultText = "" },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        // 矩阵A输入
        Text("矩阵 A", fontWeight = FontWeight.Bold)
        MatrixInput(size, matrixA)

        // 矩阵B输入（部分运算需要）
        if (operation in listOf(0, 1, 2)) {
            Text("矩阵 B", fontWeight = FontWeight.Bold)
            MatrixInput(size, matrixB)
        }

        // 标量输入（k×A）
        var scalarK by remember { mutableStateOf("") }
        if (operation == 7) {
            OutlinedTextField(
                value = scalarK,
                onValueChange = { scalarK = it },
                label = { Text("k") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // 计算按钮
        Button(
            onClick = {
                val a = parseMatrix(size, matrixA) ?: return@Button
                val result = when (operation) {
                    0 -> { val b = parseMatrix(size, matrixB) ?: return@Button; calc.add(a, b) }
                    1 -> { val b = parseMatrix(size, matrixB) ?: return@Button; calc.subtract(a, b) }
                    2 -> { val b = parseMatrix(size, matrixB) ?: return@Button; calc.multiply(a, b) }
                    3 -> calc.determinant(a).map { MatrixCalculator.formatNum(it) }
                    4 -> calc.inverse(a)
                    5 -> Result.success(calc.transpose(a))
                    6 -> Result.success(calc.rank(a))
                    7 -> {
                        val k = scalarK.toDoubleOrNull() ?: return@Button
                        Result.success(calc.scalarMultiply(k, a))
                    }
                    else -> return@Button
                }
                resultText = result.fold(
                    onSuccess = { if (it is MatrixCalculator.Matrix) calc.formatMatrix(it) else it.toString() },
                    onFailure = { "错误: ${it.message}" }
                )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("计算", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // 结果
        if (resultText.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("结果", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        resultText,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun MatrixInput(size: Int, cells: MutableList<List<String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            for (i in 0 until size) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (j in 0 until size) {
                        val value = cells.getOrNull(i)?.getOrNull(j) ?: ""
                        OutlinedTextField(
                            value = value,
                            onValueChange = { newText ->
                                if (i < cells.size) {
                                    val row = cells[i].toMutableList()
                                    if (j < row.size) row[j] = newText
                                    cells[i] = row
                                }
                            },
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }
                }
            }
        }
    }
}

private fun parseMatrix(size: Int, cells: List<List<String>>): MatrixCalculator.Matrix? {
    val m = MatrixCalculator.create(size, size)
    for (i in 0 until size) {
        for (j in 0 until size) {
            val v = cells.getOrNull(i)?.getOrNull(j)?.toDoubleOrNull() ?: return null
            m[i, j] = v
        }
    }
    return m
}
