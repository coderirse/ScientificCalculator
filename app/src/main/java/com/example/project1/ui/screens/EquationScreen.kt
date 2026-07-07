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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project1.calculator.EquationSolver

@Composable
fun EquationScreen(modifier: Modifier = Modifier) {
    val solver = remember { EquationSolver() }
    var mode by remember { mutableIntStateOf(0) } // 0=一次, 1=二次, 2=二元方程组, 3=三元方程组
    var resultText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("解方程", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // 模式选择
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("一元一次", "一元二次", "二元方程组", "三元方程组").forEachIndexed { index, label ->
                FilterChip(
                    selected = mode == index,
                    onClick = { mode = index; resultText = "" },
                    label = { Text(label, fontSize = 12.sp) }
                )
            }
        }

        when (mode) {
            0 -> LinearInput(solver) { resultText = it }
            1 -> QuadraticInput(solver) { resultText = it }
            2 -> System2Input(solver) { resultText = it }
            3 -> System3Input(solver) { resultText = it }
        }

        if (resultText.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("求解结果", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(resultText, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun LinearInput(solver: EquationSolver, onResult: (String) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }

    Text("ax + b = 0", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CoeffField("a", a) { a = it }
        CoeffField("b", b) { b = it }
    }
    SolveButton {
        val av = a.toDoubleOrNull() ?: return@SolveButton
        val bv = b.toDoubleOrNull() ?: return@SolveButton
        val result = solver.solveLinear(av, bv)
        onResult(solver.formatResult(result))
    }
}

@Composable
private fun QuadraticInput(solver: EquationSolver, onResult: (String) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }

    Text("ax² + bx + c = 0", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CoeffField("a", a) { a = it }
        CoeffField("b", b) { b = it }
        CoeffField("c", c) { c = it }
    }
    SolveButton {
        val av = a.toDoubleOrNull() ?: return@SolveButton
        val bv = b.toDoubleOrNull() ?: return@SolveButton
        val cv = c.toDoubleOrNull() ?: return@SolveButton
        val result = solver.solveQuadratic(av, bv, cv)
        onResult(solver.formatResult(result))
    }
}

@Composable
private fun System2Input(solver: EquationSolver, onResult: (String) -> Unit) {
    var a1 by remember { mutableStateOf("") }; var b1 by remember { mutableStateOf("") }; var c1 by remember { mutableStateOf("") }
    var a2 by remember { mutableStateOf("") }; var b2 by remember { mutableStateOf("") }; var c2 by remember { mutableStateOf("") }

    Text("方程1: a₁x + b₁y = c₁", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CoeffField("a₁", a1) { a1 = it }
        CoeffField("b₁", b1) { b1 = it }
        CoeffField("c₁", c1) { c1 = it }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text("方程2: a₂x + b₂y = c₂", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CoeffField("a₂", a2) { a2 = it }
        CoeffField("b₂", b2) { b2 = it }
        CoeffField("c₂", c2) { c2 = it }
    }
    SolveButton {
        val ra1 = a1.toDoubleOrNull() ?: return@SolveButton
        val rb1 = b1.toDoubleOrNull() ?: return@SolveButton
        val rc1 = c1.toDoubleOrNull() ?: return@SolveButton
        val ra2 = a2.toDoubleOrNull() ?: return@SolveButton
        val rb2 = b2.toDoubleOrNull() ?: return@SolveButton
        val rc2 = c2.toDoubleOrNull() ?: return@SolveButton
        val result = solver.solveSystem2(ra1, rb1, rc1, ra2, rb2, rc2)
        onResult(solver.formatResult(result))
    }
}

@Composable
private fun System3Input(solver: EquationSolver, onResult: (String) -> Unit) {
    var a1 by remember { mutableStateOf("") }; var b1 by remember { mutableStateOf("") }
    var c1 by remember { mutableStateOf("") }; var d1 by remember { mutableStateOf("") }
    var a2 by remember { mutableStateOf("") }; var b2 by remember { mutableStateOf("") }
    var c2 by remember { mutableStateOf("") }; var d2 by remember { mutableStateOf("") }
    var a3 by remember { mutableStateOf("") }; var b3 by remember { mutableStateOf("") }
    var c3 by remember { mutableStateOf("") }; var d3 by remember { mutableStateOf("") }

    Text("方程1: a₁x + b₁y + c₁z = d₁", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        CoeffField("a₁", a1) { a1 = it }; CoeffField("b₁", b1) { b1 = it }
        CoeffField("c₁", c1) { c1 = it }; CoeffField("d₁", d1) { d1 = it }
    }
    Text("方程2: a₂x + b₂y + c₂z = d₂", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        CoeffField("a₂", a2) { a2 = it }; CoeffField("b₂", b2) { b2 = it }
        CoeffField("c₂", c2) { c2 = it }; CoeffField("d₂", d2) { d2 = it }
    }
    Text("方程3: a₃x + b₃y + c₃z = d₃", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        CoeffField("a₃", a3) { a3 = it }; CoeffField("b₃", b3) { b3 = it }
        CoeffField("c₃", c3) { c3 = it }; CoeffField("d₃", d3) { d3 = it }
    }
    SolveButton {
        val ra1 = a1.toDoubleOrNull() ?: return@SolveButton
        val rb1 = b1.toDoubleOrNull() ?: return@SolveButton
        val rc1 = c1.toDoubleOrNull() ?: return@SolveButton
        val rd1 = d1.toDoubleOrNull() ?: return@SolveButton
        val ra2 = a2.toDoubleOrNull() ?: return@SolveButton
        val rb2 = b2.toDoubleOrNull() ?: return@SolveButton
        val rc2 = c2.toDoubleOrNull() ?: return@SolveButton
        val rd2 = d2.toDoubleOrNull() ?: return@SolveButton
        val ra3 = a3.toDoubleOrNull() ?: return@SolveButton
        val rb3 = b3.toDoubleOrNull() ?: return@SolveButton
        val rc3 = c3.toDoubleOrNull() ?: return@SolveButton
        val rd3 = d3.toDoubleOrNull() ?: return@SolveButton
        val result = solver.solveSystem3(ra1, rb1, rc1, rd1, ra2, rb2, rc2, rd2, ra3, rb3, rc3, rd3)
        onResult(solver.formatResult(result))
    }
}

@Composable
private fun RowScope.CoeffField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.weight(1f),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun SolveButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("求解", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
