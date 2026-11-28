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
    listOf(CalcKey("ON", "ON", KeyTone.WARNING), CalcKey("HOME", "HOME", KeyTone.SYSTEM), CalcKey("SETTINGS", "SETTINGS", KeyTone.SYSTEM)),
    listOf(CalcKey("▲", "UP", KeyTone.SYSTEM), CalcKey("◀", "LEFT", KeyTone.SYSTEM), CalcKey("OK", "OK", KeyTone.ACCENT), CalcKey("▶", "RIGHT", KeyTone.SYSTEM), CalcKey("▼", "DOWN", KeyTone.SYSTEM)),
    listOf(CalcKey("SHIFT", "SHIFT", KeyTone.WARNING), CalcKey("VARIABLE", "VARIABLE", KeyTone.SYSTEM), CalcKey("f(x)", "FUNCTION", KeyTone.FUNCTION), CalcKey("CATALOG", "CATALOG", KeyTone.FUNCTION), CalcKey("TOOLS", "TOOLS", KeyTone.SYSTEM)),
    listOf(CalcKey("x", "X", KeyTone.FUNCTION), CalcKey("□/□", "FRACTION", KeyTone.FUNCTION), CalcKey("√", "SQRT", KeyTone.FUNCTION), CalcKey("xʸ", "POWER", KeyTone.FUNCTION), CalcKey("DEL", "DEL", KeyTone.WARNING)),
    listOf(CalcKey("log", "LOG", KeyTone.FUNCTION), CalcKey("Ans", "ANS", KeyTone.SYSTEM), CalcKey("sin", "SIN", KeyTone.FUNCTION), CalcKey("cos", "COS", KeyTone.FUNCTION), CalcKey("tan", "TAN", KeyTone.FUNCTION)),
    listOf(CalcKey("(", "OPEN", KeyTone.SYSTEM), CalcKey(")", "CLOSE", KeyTone.SYSTEM), CalcKey("π", "PI", KeyTone.FUNCTION), CalcKey("e", "E", KeyTone.FUNCTION), CalcKey("AC", "CLEAR", KeyTone.WARNING)),
    listOf(CalcKey("7", "7", KeyTone.NUMBER), CalcKey("8", "8", KeyTone.NUMBER), CalcKey("9", "9", KeyTone.NUMBER), CalcKey("×", "MULTIPLY", KeyTone.OPERATOR), CalcKey("÷", "DIVIDE", KeyTone.OPERATOR)),
    listOf(CalcKey("4", "4", KeyTone.NUMBER), CalcKey("5", "5", KeyTone.NUMBER), CalcKey("6", "6", KeyTone.NUMBER), CalcKey("+", "PLUS", KeyTone.OPERATOR), CalcKey("−", "MINUS", KeyTone.OPERATOR)),
    listOf(CalcKey("1", "1", KeyTone.NUMBER), CalcKey("2", "2", KeyTone.NUMBER), CalcKey("3", "3", KeyTone.NUMBER), CalcKey("0", "0", KeyTone.NUMBER), CalcKey(".", "DOT", KeyTone.NUMBER), CalcKey("EXE", "EQUALS", KeyTone.ACCENT))
)

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var answer by remember { mutableStateOf(0.0) }
    var degrees by remember { mutableStateOf(true) }
    var shifted by remember { mutableStateOf(false) }
    var cursor by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("Calculate") }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogText by remember { mutableStateOf("") }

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
    fun insertFractionTemplate() {
        insert("()/()")
        cursor = (cursor - 4).coerceAtLeast(0)
    }

    fun evaluate() {
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            answer = CalculatorEngine.evaluate(normalized, degrees)
            result = CalculatorEngine.format(answer)
            message = "Calculation complete"
        } catch (error: Exception) {
            result = "Math error"
            message = error.message ?: "Invalid expression"
        }
    }
    fun showInfo(title: String, text: String) {
        dialogTitle = title
        dialogText = text
    }

    if (dialogTitle.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { dialogTitle = "" },
            title = { Text(dialogTitle) },
            text = { Text(dialogText) },
            confirmButton = { TextButton(onClick = { dialogTitle = "" }) { Text("Close") } },
            containerColor = Panel, titleContentColor = TextPrimary, textContentColor = TextMuted
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CALC", color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("SCIENTIFIC • CLASSWIZ-INSPIRED", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.sp)
            }
            Text(if (degrees) "DEG" else "RAD", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(message, color = TextMuted, fontSize = 10.sp, modifier = Modifier.weight(1f), maxLines = 1)
                if (shifted) Text("SHIFT", color = Amber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(if (expression.isEmpty()) "0" else expression, color = TextPrimary, fontSize = 22.sp,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            Spacer(Modifier.height(1.dp))
            Text(result, color = Cyan, fontSize = 30.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth(), maxLines = 1)
        }

        keypad.forEachIndexed { rowIndex, row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { key ->
                    val color = when (key.tone) {
                        KeyTone.NUMBER -> PanelRaised
                        KeyTone.FUNCTION -> Violet.copy(alpha = 0.22f)
                        KeyTone.OPERATOR -> Cyan.copy(alpha = 0.20f)
                        KeyTone.SYSTEM -> Panel.copy(alpha = 0.95f)
                        KeyTone.ACCENT -> Cyan
                        KeyTone.WARNING -> Amber.copy(alpha = 0.20f)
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
                                "ON" -> { expression = ""; cursor = 0; result = "0"; message = "Ready" }
                                "HOME" -> showInfo("HOME", "Calculate is the active app. Equation, inequality, spreadsheet, table, complex and Base-N modes are planned.")
                                "SETTINGS" -> { degrees = !degrees; message = if (degrees) "Degree mode" else "Radian mode" }
                                "UP", "DOWN", "OK" -> message = when (key.action) { "UP" -> "Previous item"; "DOWN" -> "Next item"; else -> "Selected" }
                                "LEFT" -> cursor = (cursor - 1).coerceAtLeast(0)
                                "RIGHT" -> cursor = (cursor + 1).coerceAtMost(expression.length)
                                "SHIFT" -> shifted = !shifted
                                "VARIABLE" -> showInfo("Variables", "Variable storage and recall are planned for the next calculation-engine phase.")
                                "FUNCTION" -> showInfo("Function", "Function memory and graphing will be added in a later phase.")
                                "CATALOG" -> showInfo("Math Catalog", "Available now: sin, cos, tan, log, ln, √, π, e, factorial and powers.")
                                "TOOLS" -> showInfo("Tools", "Angle unit: ${if (degrees) "Degree" else "Radian"}. Settings and calculation history will be expanded.")
                                "X" -> showInfo("Variable x", "Variable entry and assignment are planned for the next calculation-engine phase.")
                                "FRACTION" -> insertFractionTemplate()
                                "SQRT" -> insert("sqrt(")
                                "POWER" -> insert("^")
                                "SQUARE" -> insert(if (shifted) "sqrt(" else "^2")
                                "LOG" -> insert(if (shifted) "ln(" else "log(")
                                "ANS" -> insert(CalculatorEngine.format(answer))
                                "SIN", "COS", "TAN" -> {
                                    val function = if (shifted) "a${key.action.lowercase()}" else key.action.lowercase()
                                    insert("$function(")
                                }
                                "OPEN" -> insert("(")
                                "CLOSE" -> insert(")")
                                "PI" -> insert("π")
                                "E" -> insert("e")
                                "CLEAR" -> { expression = ""; cursor = 0; result = "0"; message = "Cleared" }\n                                "DEL" -> removeBeforeCursor()
                                "MULTIPLY" -> insert("×")
                                "DIVIDE" -> insert("÷")
                                "PLUS" -> insert("+")
                                "MINUS" -> insert("−")
                                "DOT" -> insert(".")
                                "EQUALS" -> evaluate()
                                else -> if (key.action.length == 1 && key.action[0].isDigit()) insert(key.action)
                            }
                            if (key.action !in listOf("SHIFT", "HOME", "SETTINGS", "UP", "DOWN", "LEFT", "RIGHT", "OK", "FUNCTION", "CATALOG", "TOOLS", "EQUALS", "CLEAR", "DEL", "VARIABLE", "X")) {
                                shifted = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(if (rowIndex < 3) 43.dp else 47.dp),
                        shape = RoundedCornerShape(if (key.tone == KeyTone.NUMBER) 17.dp else 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 1.dp, vertical = 2.dp)
                    ) {
                        Text(key.label, fontSize = if (key.label.length > 6) 8.sp else if (key.label.length > 4) 9.sp else 13.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
        Text("44-key layout • independent calculation engine", color = TextMuted, fontSize = 10.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp))
    }
}
