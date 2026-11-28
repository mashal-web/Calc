package com.cwengineering.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cwengineering.calculator.engine.CalculatorEngine

private enum class KeyTone { NUMBER, FUNCTION, OPERATOR, SYSTEM, ACCENT, WARNING }
private data class CalcKey(val label: String, val action: String, val tone: KeyTone)

private val keypad = listOf(
    listOf(CalcKey("SHIFT", "SHIFT", KeyTone.WARNING), CalcKey("ALPHA", "ALPHA", KeyTone.FUNCTION), CalcKey("◀", "LEFT", KeyTone.SYSTEM), CalcKey("▶", "RIGHT", KeyTone.SYSTEM), CalcKey("MENU", "MENU", KeyTone.ACCENT)),
    listOf(CalcKey("SETUP", "SETUP", KeyTone.SYSTEM), CalcKey("x²", "SQUARE", KeyTone.FUNCTION), CalcKey("xʸ", "POWER", KeyTone.FUNCTION), CalcKey("√", "SQRT", KeyTone.FUNCTION), CalcKey("x⁻¹", "RECIPROCAL", KeyTone.FUNCTION)),
    listOf(CalcKey("sin", "SIN", KeyTone.FUNCTION), CalcKey("cos", "COS", KeyTone.FUNCTION), CalcKey("tan", "TAN", KeyTone.FUNCTION), CalcKey("log", "LOG", KeyTone.FUNCTION), CalcKey("ln", "LN", KeyTone.FUNCTION)),
    listOf(CalcKey("(", "OPEN", KeyTone.SYSTEM), CalcKey(")", "CLOSE", KeyTone.SYSTEM), CalcKey("!", "FACT", KeyTone.FUNCTION), CalcKey("÷", "DIVIDE", KeyTone.OPERATOR), CalcKey("×", "MULTIPLY", KeyTone.OPERATOR)),
    listOf(CalcKey("7", "7", KeyTone.NUMBER), CalcKey("8", "8", KeyTone.NUMBER), CalcKey("9", "9", KeyTone.NUMBER), CalcKey("−", "MINUS", KeyTone.OPERATOR), CalcKey("+", "PLUS", KeyTone.OPERATOR)),
    listOf(CalcKey("4", "4", KeyTone.NUMBER), CalcKey("5", "5", KeyTone.NUMBER), CalcKey("6", "6", KeyTone.NUMBER), CalcKey("Ans", "ANS", KeyTone.SYSTEM), CalcKey("DEL", "DEL", KeyTone.WARNING)),
    listOf(CalcKey("1", "1", KeyTone.NUMBER), CalcKey("2", "2", KeyTone.NUMBER), CalcKey("3", "3", KeyTone.NUMBER), CalcKey("π", "PI", KeyTone.FUNCTION), CalcKey("e", "E", KeyTone.FUNCTION)),
    listOf(CalcKey("0", "0", KeyTone.NUMBER), CalcKey(".", "DOT", KeyTone.NUMBER), CalcKey("EXP", "EXP", KeyTone.FUNCTION), CalcKey("DEG/RAD", "ANGLE", KeyTone.SYSTEM), CalcKey("=", "EQUALS", KeyTone.ACCENT)),
    listOf(CalcKey("AC", "CLEAR", KeyTone.WARNING), CalcKey("%", "MOD", KeyTone.FUNCTION), CalcKey("±", "SIGN", KeyTone.SYSTEM), CalcKey("×10ˣ", "TENPOWER", KeyTone.FUNCTION), CalcKey("⌫", "DEL", KeyTone.WARNING))
)

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var answer by remember { mutableStateOf(0.0) }
    var degrees by remember { mutableStateOf(true) }
    var shifted by remember { mutableStateOf(false) }
    var alpha by remember { mutableStateOf(false) }
    var cursor by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("Scientific") }
    var showMenu by remember { mutableStateOf(false) }

    fun insert(value: String) {
        expression = expression.substring(0, cursor) + value + expression.substring(cursor)
        cursor += value.length
    }
    fun removeBeforeCursor() {
        if (cursor > 0) {
            expression = expression.removeRange(cursor - 1, cursor)
            cursor--
        }
    }
    fun evaluate() {
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            answer = CalculatorEngine.evaluate(normalized, degrees)
            result = CalculatorEngine.format(answer)
            message = "Calculated"
        } catch (error: Exception) {
            result = "Math error"
            message = error.message ?: "Invalid expression"
        }
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text("Calculation modes") },
            text = { Text("Scientific mode is active. Equation, matrix, vector, statistics and table modes will be added in later phases.") },
            confirmButton = { TextButton(onClick = { showMenu = false }) { Text("Continue") } },
            containerColor = Panel, titleContentColor = TextPrimary, textContentColor = TextMuted
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CALC", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("CLASSWIZ-INSPIRED SCIENTIFIC", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
            Text(if (degrees) "DEG" else "RAD", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(message, color = TextMuted, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
                Text(if (shifted) "SHIFT " else "", color = Amber, fontSize = 10.sp)
                Text(if (alpha) "ALPHA" else "", color = Teal, fontSize = 10.sp)
            }
            Text(if (expression.isEmpty()) "0" else expression, color = TextPrimary, fontSize = 23.sp,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            Spacer(Modifier.height(2.dp))
            Text(result, color = Cyan, fontSize = 32.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), maxLines = 1)
        }

        keypad.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    val color = when (key.tone) {
                        KeyTone.NUMBER -> PanelRaised
                        KeyTone.FUNCTION -> Violet.copy(alpha = 0.22f)
                        KeyTone.OPERATOR -> Cyan.copy(alpha = 0.22f)
                        KeyTone.SYSTEM -> Panel.copy(alpha = 0.9f)
                        KeyTone.ACCENT -> Cyan
                        KeyTone.WARNING -> Amber.copy(alpha = 0.22f)
                    }
                    val contentColor = when (key.tone) {
                        KeyTone.ACCENT -> Ink
                        KeyTone.FUNCTION -> Violet
                        KeyTone.OPERATOR -> Cyan
                        KeyTone.WARNING -> Amber
                        KeyTone.SYSTEM -> Teal
                        else -> TextPrimary
                    }
                    Button(
                        onClick = {
                            when (key.action) {
                                "SHIFT" -> shifted = !shifted
                                "ALPHA" -> alpha = !alpha
                                "LEFT" -> cursor = (cursor - 1).coerceAtLeast(0)
                                "RIGHT" -> cursor = (cursor + 1).coerceAtMost(expression.length)
                                "MENU" -> showMenu = true
                                "SETUP", "ANGLE" -> degrees = !degrees
                                "CLEAR" -> { expression = ""; cursor = 0; result = "0"; message = "Cleared" }
                                "DEL" -> removeBeforeCursor()
                                "EQUALS" -> evaluate()
                                "ANS" -> insert(CalculatorEngine.format(answer))
                                "OPEN" -> insert("(")
                                "CLOSE" -> insert(")")
                                "SQUARE" -> insert(if (shifted) "sqrt(" else "^2")
                                "POWER" -> insert("^")
                                "SQRT" -> insert("sqrt(")
                                "RECIPROCAL" -> insert("^(-1)")
                                "SIN", "COS", "TAN", "LOG", "LN" -> {
                                    val function = if (shifted && key.action in listOf("SIN", "COS", "TAN")) "a${key.action.lowercase()}" else key.action.lowercase()
                                    insert("$function(")
                                }
                                "FACT" -> insert("!")
                                "DIVIDE" -> insert("÷")
                                "MULTIPLY" -> insert("×")
                                "MINUS" -> insert("−")
                                "PLUS" -> insert("+")
                                "PI" -> insert("π")
                                "E" -> insert("e")
                                "DOT" -> insert(".")
                                "EXP" -> insert("E")
                                "MOD" -> insert("%")
                                "SIGN" -> insert("-")
                                "TENPOWER" -> insert("×10^")
                                else -> if (key.action.length == 1 && key.action[0].isDigit()) insert(key.action)
                            }
                            if (key.action !in listOf("SHIFT", "ALPHA", "MENU", "LEFT", "RIGHT", "SETUP", "ANGLE", "EQUALS", "CLEAR")) {
                                shifted = false
                                alpha = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(49.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(2.dp)
                    ) {
                        Text(key.label, fontSize = if (key.label.length > 5) 9.sp else 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
        Text("Independent calculator engine • More ClassWiz modes coming", color = TextMuted, fontSize = 10.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
    }
}
