package com.cwengineering.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cwengineering.calculator.engine.CalculatorEngine

private enum class KeyStyle { Number, Function, Operator, Utility, Accent, Danger }
private data class CalcKey(val label: String, val action: String, val style: KeyStyle)

private val keyRows = listOf(
    listOf(CalcKey("SHIFT", "SHIFT", KeyStyle.Utility), CalcKey("ALPHA", "ALPHA", KeyStyle.Utility), CalcKey("MENU", "MENU", KeyStyle.Utility), CalcKey("SETUP", "SETUP", KeyStyle.Utility), CalcKey("ON", "ON", KeyStyle.Danger)),
    listOf(CalcKey("▲", "UP", KeyStyle.Utility), CalcKey("◀", "LEFT", KeyStyle.Utility), CalcKey("OK", "OK", KeyStyle.Accent), CalcKey("▶", "RIGHT", KeyStyle.Utility), CalcKey("▼", "DOWN", KeyStyle.Utility)),
    listOf(CalcKey("x", "X", KeyStyle.Function), CalcKey("□/□", "FRACTION", KeyStyle.Function), CalcKey("√", "SQRT", KeyStyle.Function), CalcKey("x²", "SQUARE", KeyStyle.Function), CalcKey("xʸ", "POWER", KeyStyle.Function)),
    listOf(CalcKey("sin", "SIN", KeyStyle.Function), CalcKey("cos", "COS", KeyStyle.Function), CalcKey("tan", "TAN", KeyStyle.Function), CalcKey("log", "LOG", KeyStyle.Function), CalcKey("ln", "LN", KeyStyle.Function)),
    listOf(CalcKey("(", "OPEN", KeyStyle.Utility), CalcKey(")", "CLOSE", KeyStyle.Utility), CalcKey("π", "PI", KeyStyle.Function), CalcKey("e", "E", KeyStyle.Function), CalcKey("!", "FACT", KeyStyle.Function)),
    listOf(CalcKey("7", "7", KeyStyle.Number), CalcKey("8", "8", KeyStyle.Number), CalcKey("9", "9", KeyStyle.Number), CalcKey("DEL", "DEL", KeyStyle.Danger), CalcKey("AC", "CLEAR", KeyStyle.Danger)),
    listOf(CalcKey("4", "4", KeyStyle.Number), CalcKey("5", "5", KeyStyle.Number), CalcKey("6", "6", KeyStyle.Number), CalcKey("×", "MULTIPLY", KeyStyle.Operator), CalcKey("÷", "DIVIDE", KeyStyle.Operator)),
    listOf(CalcKey("1", "1", KeyStyle.Number), CalcKey("2", "2", KeyStyle.Number), CalcKey("3", "3", KeyStyle.Number), CalcKey("+", "PLUS", KeyStyle.Operator), CalcKey("−", "MINUS", KeyStyle.Operator)),
    listOf(CalcKey("0", "0", KeyStyle.Number), CalcKey(".", "DOT", KeyStyle.Number), CalcKey("Ans", "ANS", KeyStyle.Utility), CalcKey("%", "PERCENT", KeyStyle.Function), CalcKey("EXE", "EQUALS", KeyStyle.Accent))
)

private val Deep = Color(0xFF090E1C)
private val Glass = Color(0xFF171F38)
private val GlassEdge = Color(0xFF344365)
private val Aqua = Color(0xFF55E6D1)
private val Pink = Color(0xFFFF78B7)
private val Gold = Color(0xFFFFC86B)
private val Lilac = Color(0xFFB6A2FF)
private val White = Color(0xFFF5F7FF)
private val Muted = Color(0xFF9BA8C5)

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var cursor by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("0") }
    var answer by remember { mutableStateOf(0.0) }
    var degrees by remember { mutableStateOf(true) }
    var shifted by remember { mutableStateOf(false) }
    var alpha by remember { mutableStateOf(false) }
    var variableX by remember { mutableStateOf(0.0) }
    var message by remember { mutableStateOf("Ready") }
    var showHistory by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<Pair<String, String>>() }

    fun insert(value: String) {
        expression = expression.substring(0, cursor) + value + expression.substring(cursor)
        cursor += value.length
        message = "Editing"
    }
    fun deleteBefore() {
        if (cursor > 0) {
            expression = expression.removeRange(cursor - 1, cursor)
            cursor--
        }
    }
    fun evaluate() {
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            answer = CalculatorEngine.evaluate(normalized, degrees, mapOf("x" to variableX))
            result = CalculatorEngine.format(answer)
            history.add(0, expression to result)
            if (history.size > 30) history.removeAt(history.lastIndex)
            message = "Calculated"
        } catch (e: Exception) {
            result = "Error"
            message = e.message?.substringBefore(" (position") ?: "Invalid expression"
        }
    }
    fun clear() {
        expression = ""
        cursor = 0
        result = "0"
        message = "Ready"
    }
    fun handle(action: String) {
        when (action) {
            "SHIFT" -> { shifted = !shifted; message = if (shifted) "Secondary functions enabled" else "Primary functions" }
            "ALPHA" -> { alpha = !alpha; message = if (alpha) "Variable mode" else "Normal mode" }
            "MENU" -> showMenu = true
            "SETUP" -> { degrees = !degrees; message = if (degrees) "Degree mode" else "Radian mode" }
            "ON", "CLEAR" -> clear()
            "LEFT" -> cursor = (cursor - 1).coerceAtLeast(0)
            "RIGHT" -> cursor = (cursor + 1).coerceAtMost(expression.length)
            "UP" -> if (history.isNotEmpty()) { expression = history.first().first; cursor = expression.length; message = "Previous calculation" }
            "DOWN" -> { expression = ""; cursor = 0 }
            "OK", "EQUALS" -> evaluate()
            "X" -> if (alpha) { variableX = answer; message = "Stored Ans in X" } else insert("x")
            "FRACTION" -> {
                insert("()/()")
                cursor = (cursor - 4).coerceAtLeast(0)
            }
            "SQRT" -> insert(if (shifted) "cbrt(" else "sqrt(")
            "SQUARE" -> insert("^2")
            "POWER" -> insert("^")
            "SIN" -> insert(if (shifted) "asin(" else "sin(")
            "COS" -> insert(if (shifted) "acos(" else "cos(")
            "TAN" -> insert(if (shifted) "atan(" else "tan(")
            "LOG" -> insert(if (shifted) "10^(" else "log(")
            "LN" -> insert(if (shifted) "exp(" else "ln(")
            "OPEN" -> insert("(")
            "CLOSE" -> insert(")")
            "PI" -> insert("π")
            "E" -> insert("e")
            "FACT" -> insert("!")
            "PERCENT" -> insert("%")
            "ANS" -> insert(CalculatorEngine.format(answer))
            "DEL" -> deleteBefore()
            "MULTIPLY" -> insert("×")
            "DIVIDE" -> insert("÷")
            "PLUS" -> insert("+")
            "MINUS" -> insert("−")
            "DOT" -> insert(".")
            else -> if (action.length == 1 && action[0].isDigit()) insert(action)
        }
        if (action !in listOf("SHIFT", "ALPHA", "MENU", "SETUP", "UP", "DOWN", "LEFT", "RIGHT")) {
            shifted = false
            alpha = false
        }
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            containerColor = Glass,
            title = { Text("CALC MENU", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SCIENTIFIC  •  DEG/RAD  •  MEMORY X  •  HISTORY", color = Muted)
                    Text("X = ${CalculatorEngine.format(variableX)}", color = Aqua)
                    Text("History entries: ${history.size}", color = Muted)
                    Text("Secondary keys: sin⁻¹, cos⁻¹, tan⁻¹, 10ˣ, eˣ, ∛x", color = Muted)
                }
            },
            confirmButton = { TextButton(onClick = { showMenu = false }) { Text("Close", color = Aqua) } }
        )
    }
    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            containerColor = Glass,
            title = { Text("Calculation history", color = White) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (history.isEmpty()) Text("No calculations yet", color = Muted)
                    history.forEach { item ->
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Deep).clickable {
                            expression = item.first
                            cursor = expression.length
                            result = item.second
                            showHistory = false
                        }.padding(10.dp)) {
                            Text(item.first, color = Muted)
                            Text(item.second, color = Aqua, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { history.clear() }) { Text("Clear", color = Pink) }
                    TextButton(onClick = { showHistory = false }) { Text("Close", color = Aqua) }
                }
            }
        )
    }

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111A34), Deep, Color(0xFF10172C))))
            .verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("CALC", color = White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("SCIENTIFIC  /  V2", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            }
            Box(Modifier.clip(RoundedCornerShape(50)).background(Glass).clickable { showHistory = true }.padding(horizontal = 12.dp, vertical = 9.dp)) { Text("HISTORY", color = Aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        }

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF202D4B), Color(0xFF131B31))))
                .border(1.dp, GlassEdge, RoundedCornerShape(24.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(message, Modifier.weight(1f), color = Muted, fontSize = 11.sp, maxLines = 1)
                Text(if (degrees) "DEG" else "RAD", Modifier.clip(RoundedCornerShape(8.dp)).background(Aqua.copy(alpha = .14f)).clickable { degrees = !degrees }.padding(horizontal = 10.dp, vertical = 5.dp), color = Aqua, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                if (shifted) Text("  SHIFT", color = Gold, fontSize = 10.sp)
                if (alpha) Text("  ALPHA", color = Pink, fontSize = 10.sp)
            }
            Text(if (expression.isEmpty()) "0" else expression, Modifier.fillMaxWidth().padding(top = 10.dp), color = White, fontSize = 25.sp, textAlign = TextAlign.End, maxLines = 2, fontWeight = FontWeight.Medium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("▏", color = Aqua, fontSize = 13.sp)
                Text(result, color = Aqua, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, maxLines = 1)
            }
        }

        keyRows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    val bg = when (key.style) {
                        KeyStyle.Number -> Color(0xFF283653)
                        KeyStyle.Function -> Lilac.copy(alpha = .18f)
                        KeyStyle.Operator -> Aqua.copy(alpha = .18f)
                        KeyStyle.Utility -> Glass
                        KeyStyle.Accent -> Aqua
                        KeyStyle.Danger -> Pink.copy(alpha = .17f)
                    }
                    val fg = when (key.style) {
                        KeyStyle.Number -> White
                        KeyStyle.Function -> Lilac
                        KeyStyle.Operator, KeyStyle.Accent -> Aqua
                        KeyStyle.Utility -> Muted
                        KeyStyle.Danger -> Pink
                    }
                    Box(
                        Modifier.weight(1f).height(if (rowIndex < 2) 42.dp else 48.dp)
                            .clip(RoundedCornerShape(if (key.style == KeyStyle.Number) 15.dp else 12.dp))
                            .background(bg)
                            .border(1.dp, Color.White.copy(alpha = if (key.style == KeyStyle.Number) .07f else .035f), RoundedCornerShape(12.dp))
                            .clickable { handle(key.action) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key.label, color = fg, fontSize = if (key.label.length > 4) 10.sp else 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("X = ${CalculatorEngine.format(variableX)}", color = Muted, fontSize = 10.sp)
            Text("Tap ALPHA then x to store Ans in X", color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
    }
}
