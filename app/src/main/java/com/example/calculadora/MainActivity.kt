package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var shouldResetDisplay by remember { mutableStateOf(false) }

    fun parseDisplayValue(): Double {
        return display.replace(",", ".").toDoubleOrNull() ?: 0.0
    }

    fun formatResult(result: Double): String {
        return if (result % 1 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString().replace(".", ",")
        }
    }

    fun onNumberClick(number: String) {
        if (display == "0" || shouldResetDisplay) {
            display = number
            shouldResetDisplay = false
        } else {
            display += number
        }
    }

    fun onOperatorClick(op: String) {
        operand1 = parseDisplayValue()
        operator = op
        shouldResetDisplay = true
    }

    fun onCalculate() {
        val operand2 = parseDisplayValue()
        if (operand1 != null && operator != null) {
            val result = when (operator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                else -> 0.0
            }
            display = if (result.isNaN()) "Erro" else formatResult(result)
            operand1 = null
            operator = null
            shouldResetDisplay = true
        }
    }

    fun onClear() {
        display = "0"
        operand1 = null
        operator = null
        shouldResetDisplay = false
    }

    fun onBackspace() {
        if (display.length > 1) {
            display = display.dropLast(1)
        } else {
            display = "0"
        }
    }

    fun onDecimalClick() {
        if (!display.contains(",")) {
            display += ","
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Display Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 24.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                if (operator != null && operand1 != null) {
                    Text(
                        text = "${formatResult(operand1!!)} $operator",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = display,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (display.length > 7) 48.sp else 64.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    maxLines = 1
                )
            }
        }

        // Buttons Area
        val buttons = listOf(
            listOf("C", "⌫", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ",", "=")
        )

        Column(
            modifier = Modifier.weight(2f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { symbol ->
                        CalculatorButton(
                            symbol = symbol,
                            modifier = Modifier
                                .weight(if (symbol == "0") 2f else 1f)
                                .fillMaxHeight(),
                            onClick = {
                                when {
                                    symbol.all { it.isDigit() } -> onNumberClick(symbol)
                                    symbol == "C" -> onClear()
                                    symbol == "⌫" -> onBackspace()
                                    symbol == "," -> onDecimalClick()
                                    symbol == "=" -> onCalculate()
                                    symbol == "+" || symbol == "-" || symbol == "*" || symbol == "/" -> onOperatorClick(symbol)
                                    symbol == "%" -> {
                                        val value = parseDisplayValue() / 100
                                        display = formatResult(value)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = symbol in listOf("/", "*", "-", "+", "=")
    val isSpecial = symbol in listOf("C", "⌫", "%")
    
    val containerColor = when {
        symbol == "=" -> MaterialTheme.colorScheme.primary
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isSpecial -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }

    val contentColor = when {
        symbol == "=" -> MaterialTheme.colorScheme.onPrimary
        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
        isSpecial -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = symbol,
                fontSize = 28.sp,
                fontWeight = if (isOperator || isSpecial) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CalculatorPreview() {
    CalculadoraTheme {
        CalculatorScreen()
    }
}
