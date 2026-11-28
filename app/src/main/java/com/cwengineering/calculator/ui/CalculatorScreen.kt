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
private data class CalcKey(
    val label: String,
    val action: String,
    val style: KeyStyle,
    val secondary: String? = null,
    val secondaryAction: String? = null
)

private val keyRows = listOf(
    listOf(
        CalcKey("ON", "ON", KeyStyle.Danger),
        CalcKey("HOME", "HOME", KeyStyle.Utility),
        CalcKey("", "EMPTY", KeyStyle.Utility),
        CalcKey("↑", "UP", KeyStyle.Utility),
        CalcKey("", "EMPTY", KeyStyle.Utility),
        CalcKey("PAGE UP", "PAGE_UP", KeyStyle.Utility)
    ),
    listOf(
        CalcKey("SETTINGS", "SETTINGS", KeyStyle.Utility),
        CalcKey("BACK", "BACK", KeyStyle.Utility),
        CalcKey("←", "LEFT", KeyStyle.Utility),
        CalcKey("OK", "OK", KeyStyle.Accent),
        CalcKey("→", "RIGHT", KeyStyle.Utility),
        CalcKey("PAGE DOWN", "PAGE_DOWN", KeyStyle.Utility)
    ),
    listOf(
        CalcKey("SHIFT", "SHIFT", KeyStyle.Utility),
        CalcKey("VAR", "VAR", KeyStyle.Utility),
        CalcKey("FUN", "FUN", KeyStyle.Utility),
        CalcKey("↓", "DOWN", KeyStyle.Utility),
        CalcKey("CATALOG", "CATALOG", KeyStyle.Utility),
        CalcKey("TOOLS", "TOOLS", KeyStyle.Utility)
    ),
    listOf(
        CalcKey("x", "X", KeyStyle.Function, "QR", "QR"),
        CalcKey("□/□", "FRACTION", KeyStyle.Function),
        CalcKey("√", "SQRT", KeyStyle.Function, "∛", "CBRT"),
        CalcKey("x^□", "POWER", KeyStyle.Function, "x⁻¹", "RECIPROCAL"),
        CalcKey("x²", "SQUARE", KeyStyle.Function, "log", "LOG"),
        CalcKey("log□", "LOG_BASE", KeyStyle.Function, "ln", "LN")
    ),
    listOf(
        CalcKey("Ans", "ANS", KeyStyle.Utility),
        CalcKey("sin", "SIN", KeyStyle.Function, "sin⁻¹", "ASIN"),
        CalcKey("cos", "COS", KeyStyle.Function, "cos⁻¹", "ACOS"),
        CalcKey("tan", "TAN", KeyStyle.Function, "tan⁻¹", "ATAN"),
        CalcKey("(", "OPEN", KeyStyle.Utility, "=", "EQUALS"),
        CalcKey(")", "CLOSE", KeyStyle.Utility, ",", "COMMA")
    ),
    listOf(
        CalcKey("7", "7", KeyStyle.Number, "π", "PI"),
        CalcKey("8", "8", KeyStyle.Number, "e", "E"),
        CalcKey("9", "9", KeyStyle.Number, "i", "I"),
        CalcKey("C", "CLEAR", KeyStyle.Danger, "INS", "INSERT"),
        CalcKey("AC", "ALL_CLEAR", KeyStyle.Danger, "OFF", "OFF")
    ),
    listOf(
        CalcKey("4", "4", KeyStyle.Number, "A", "ALPHA_A"),
        CalcKey("5", "5", KeyStyle.Number, "B", "ALPHA_B"),
        CalcKey("6", "6", KeyStyle.Number, "C", "ALPHA_C"),
        CalcKey("×", "MULTIPLY", KeyStyle.Operator),
        CalcKey("÷", "DIVIDE", KeyStyle.Operator)
    ),
    listOf(
        CalcKey("1", "1", KeyStyle.Number, "D", "ALPHA_D"),
        CalcKey("2", "2", KeyStyle.Number, "E", "ALPHA_E"),
        CalcKey("3", "3", KeyStyle.Number, "F", "ALPHA_F"),
        CalcKey("+", "PLUS", KeyStyle.Operator, "°′″", "DMS"),
        CalcKey("−", "MINUS", KeyStyle.Operator, "(−)", "NEGATE")
    ),
    listOf(
        CalcKey("0", "0", KeyStyle.Number, "X", "X"),
        CalcKey(".", "DOT", KeyStyle.Number, "Y", "ALPHA_Y"),
        CalcKey("×10", "SCI_NOTATION", KeyStyle.Number, "Z", "ALPHA_Z"),
        CalcKey("FORMAT", "FORMAT", KeyStyle.Utility),
        CalcKey("EX", "EQUALS", KeyStyle.Accent, "≈", "APPROX")
    )
)


@Composable
fun CalculatorScreen(darkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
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
    var showSettings by remember { mutableStateOf(false) }
    var historyIndex by remember { mutableStateOf(-1) }
    val history = remember { mutableStateListOf<Pair<String, String>>() }

    val deep = if (darkTheme) Color(0xFF090E1C) else Color(0xFFF1F3F7)
    val glass = if (darkTheme) Color(0xFF171F38) else Color(0xFFFFFFFF)
    val glassEdge = if (darkTheme) Color(0xFF344365) else Color(0xFFD7DDE7)
    val aqua = if (darkTheme) Color(0xFF55E6D1) else Color(0xFF087F78)
    val pink = if (darkTheme) Color(0xFFFF78B7) else Color(0xFFB52D68)
    val gold = if (darkTheme) Color(0xFFFFC86B) else Color(0xFF986000)
    val lilac = if (darkTheme) Color(0xFFB6A2FF) else Color(0xFF6546B5)
    val white = if (darkTheme) Color(0xFFF5F7FF) else Color(0xFF172033)
    val muted = if (darkTheme) Color(0xFF9BA8C5) else Color(0xFF68748A)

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
            historyIndex = -1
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
            "HOME", "VAR", "FUN", "CATALOG", "TOOLS", "QR" -> showMenu = true
            "SETTINGS" -> showSettings = true
            "ON", "ALL_CLEAR" -> clear()
            "CLEAR" -> {
                if (cursor > 0) {
                    val start = expression.substring(0, cursor).indexOfLast { it in "+-×÷()," }.let { it + 1 }
                    expression = expression.removeRange(start, cursor)
                    cursor = start
                    result = "0"
                    message = "Current entry cleared"
                }
            }
            "BACK", "DEL" -> deleteBefore()
            "LEFT" -> cursor = (cursor - 1).coerceAtLeast(0)
            "RIGHT" -> cursor = (cursor + 1).coerceAtMost(expression.length)
            "UP", "PAGE_UP" -> {
                if (history.isNotEmpty()) {
                    historyIndex = (historyIndex + 1).coerceAtMost(history.lastIndex)
                    expression = history[historyIndex].first
                    cursor = expression.length
                    message = "History: older calculation"
                }
            }
            "DOWN", "PAGE_DOWN" -> {
                if (historyIndex > 0) {
                    historyIndex--
                    expression = history[historyIndex].first
                    cursor = expression.length
                    message = "History: newer calculation"
                } else if (historyIndex == 0) {
                    historyIndex = -1
                    expression = ""
                    cursor = 0
                    message = "Current entry"
                }
            }
            "OK", "EQUALS", "APPROX" -> evaluate()
            "X" -> if (alpha) { variableX = answer; message = "Stored Ans in X" } else insert("x")
            "PI" -> insert("π")
            "E" -> insert("e")
            "I" -> { insert("i"); message = "Complex numbers are not supported yet" }
            "INSERT" -> message = "Insert mode"
            "OFF" -> message = "Power off is unavailable in the app"
            "ALPHA_A", "ALPHA_B", "ALPHA_C", "ALPHA_D", "ALPHA_E", "ALPHA_F", "ALPHA_Y", "ALPHA_Z" -> {
                val variable = action.removePrefix("ALPHA_").lowercase()
                insert(variable)
                message = "Variable $variable inserted; storage is not configured"
            }
            "DMS" -> message = "Degree-minute-second conversion selected"
            "NEGATE" -> insert("(-")
            "FRACTION" -> {
                insert("()/()")
                cursor = (cursor - 4).coerceAtLeast(0)
            }
            "SQRT" -> insert("sqrt(")
            "CBRT" -> insert("cbrt(")
            "SQUARE" -> insert("^2")
            "POWER" -> insert("^")
            "RECIPROCAL" -> insert("^(-1)")
            "SIN" -> insert("sin(")
            "COS" -> insert("cos(")
            "TAN" -> insert("tan(")
            "ASIN" -> insert("asin(")
            "ACOS" -> insert("acos(")
            "ATAN" -> insert("atan(")
            "LOG" -> insert("log(")
            "LOG_BASE" -> insert("log(,)")
            "LN" -> insert("ln(")
            "COMMA" -> insert(",")
            "SCI_NOTATION" -> insert("×10^")
            "FORMAT" -> message = "Standard result format"
            "OPEN" -> insert("(")
            "CLOSE" -> insert(")")
            "FACT" -> insert("!")
            "PERCENT" -> insert("%")
            "ANS" -> insert(CalculatorEngine.format(answer))
            "MULTIPLY" -> insert("×")
            "DIVIDE" -> insert("÷")
            "PLUS" -> insert("+")
            "MINUS" -> insert("−")
            "DOT" -> insert(".")
            else -> if (action.length == 1 && action[0].isDigit()) insert(action)
        }
        if (action != "SHIFT") shifted = false
        alpha = false
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = glass,
            title = { Text("SETTINGS", color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance", color = muted, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onThemeChange(true) }) { Text(if (darkTheme) "✓ Dark" else "Dark", color = aqua) }
                        TextButton(onClick = { onThemeChange(false) }) { Text(if (!darkTheme) "✓ Light" else "Light", color = aqua) }
                    }
                    Text("Angle unit", color = muted, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { degrees = true }) { Text(if (degrees) "✓ DEG" else "DEG", color = aqua) }
                        TextButton(onClick = { degrees = false }) { Text(if (!degrees) "✓ RAD" else "RAD", color = aqua) }
                    }
                    Text("Natural textbook display is enabled.", color = muted, fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done", color = aqua) } }
        )
    }
    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            containerColor = Glass,
            title = { Text("CALC MENU", color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SCIENTIFIC  •  DEG/RAD  •  MEMORY X  •  HISTORY", color = muted)
                    Text("X = ${CalculatorEngine.format(variableX)}", color = aqua)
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
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(deep).clickable {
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
                    TextButton(onClick = { history.clear() }) { Text("Clear", color = pink) }
                    TextButton(onClick = { showHistory = false }) { Text("Close", color = Aqua) }
                }
            }
        )
    }

    Column(
        Modifier.fillMaxSize().background(if (darkTheme) Brush.verticalGradient(listOf(Color(0xFF111A34), deep, Color(0xFF10172C))) else Brush.verticalGradient(listOf(Color(0xFFF7F8FB), deep, Color(0xFFE8ECF3))))
            .verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("CALC", color = white, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("SCIENTIFIC  /  CLASSWIZ", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
            Box(Modifier.clip(RoundedCornerShape(50)).background(glass).clickable { showHistory = true }.padding(horizontal = 10.dp, vertical = 9.dp)) { Text("HISTORY", color = aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            Box(Modifier.clip(RoundedCornerShape(50)).background(glass).clickable { showSettings = true }.padding(horizontal = 10.dp, vertical = 9.dp)) { Text(if (darkTheme) "DARK" else "LIGHT", color = aqua, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        }

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(if (darkTheme) Brush.linearGradient(listOf(Color(0xFF202D4B), Color(0xFF131B31))) else Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6EBF2))))
                .border(1.dp, glassEdge, RoundedCornerShape(24.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(message, Modifier.weight(1f), color = Muted, fontSize = 11.sp, maxLines = 1)
                Text(if (degrees) "DEG" else "RAD", Modifier.clip(RoundedCornerShape(8.dp)).background(Aqua.copy(alpha = .14f)).clickable { degrees = !degrees }.padding(horizontal = 10.dp, vertical = 5.dp), color = Aqua, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                if (shifted) Text("  SHIFT", color = gold, fontSize = 10.sp)
                if (alpha) Text("  ALPHA", color = Pink, fontSize = 10.sp)
            }
            Text(
                naturalize(if (expression.isEmpty()) "0" else expression).let {
                    if (expression.isEmpty()) it else it.substring(0, cursor.coerceIn(0, it.length)) + "│" + it.substring(cursor.coerceIn(0, it.length))
                },
                Modifier.fillMaxWidth().padding(top = 10.dp),
                color = white, fontSize = 25.sp, textAlign = TextAlign.End, maxLines = 3,
                fontWeight = FontWeight.Medium
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("▏", color = Aqua, fontSize = 13.sp)
                Text(result, color = Aqua, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, maxLines = 1)
            }
        }

        keyRows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { key ->
                    val bg = when (key.style) {
                        KeyStyle.Number -> if (darkTheme) Color(0xFF283653) else Color(0xFFE1E6EF)
                        KeyStyle.Function -> lilac.copy(alpha = if (darkTheme) .18f else .12f)
                        KeyStyle.Operator -> aqua.copy(alpha = if (darkTheme) .18f else .12f)
                        KeyStyle.Utility -> Glass
                        KeyStyle.Accent -> Aqua
                        KeyStyle.Danger -> pink.copy(alpha = if (darkTheme) .17f else .12f)
                    }
                    val fg = when (key.style) {
                        KeyStyle.Number -> White
                        KeyStyle.Function -> Lilac
                        KeyStyle.Operator, KeyStyle.Accent -> Aqua
                        KeyStyle.Utility -> Muted
                        KeyStyle.Danger -> Pink
                    }
                    Box(
                        Modifier.weight(1f).height(if (rowIndex < 3) 38.dp else 48.dp)
                            .clip(RoundedCornerShape(if (key.style == KeyStyle.Number) 13.dp else 10.dp))
                            .background(if (key.action == "EMPTY") Color.Transparent else bg)
                            .then(if (key.action == "EMPTY") Modifier else Modifier.border(1.dp, (if (darkTheme) Color.White else Color.Black).copy(alpha = if (key.style == KeyStyle.Number) .07f else .035f), RoundedCornerShape(10.dp)))
                            .clickable(enabled = key.action != "EMPTY") {
                                val selected = if (shifted && key.secondaryAction != null) key.secondaryAction else key.action
                                handle(selected)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (key.label.isNotEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(key.label, color = fg, fontSize = if (key.label.length > 5) 8.sp else if (rowIndex < 3) 10.sp else 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1)
                                if (key.secondary != null) {
                                    Text(key.secondary, color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("X = ${CalculatorEngine.format(variableX)}", color = Muted, fontSize = 10.sp)
            Text("SHIFT reveals each key’s secondary function", color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
    }
}


private fun naturalize(source: String): String = source
    .replace("sqrt(", "√(")
    .replace("cbrt(", "∛(")
    .replace("pi", "π")
    .replace("^2", "²")
    .replace("^3", "³")
    .replace("^(-1)", "⁻¹")
    .replace("*", "×")
    .replace("/", "÷")
