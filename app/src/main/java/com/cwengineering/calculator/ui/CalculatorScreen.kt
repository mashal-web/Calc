package com.cwengineering.calculator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.cwengineering.calculator.engine.CalculatorEngine
import com.cwengineering.calculator.engine.ComplexNumber
import com.cwengineering.calculator.engine.EquationSolver
import com.cwengineering.calculator.engine.ExactArithmetic
import com.cwengineering.calculator.engine.MatrixTools
import com.cwengineering.calculator.engine.NumericalCalculus
import com.cwengineering.calculator.engine.PolynomialCalculus
import com.cwengineering.calculator.engine.RegressionTools
import com.cwengineering.calculator.engine.StatisticsTools
import com.cwengineering.calculator.engine.TableTools
import com.cwengineering.calculator.engine.VectorTools
import android.content.Context
import android.app.Activity
import org.json.JSONArray
import org.json.JSONObject
import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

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
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("calvora_preferences", Context.MODE_PRIVATE) }
    var expression by rememberSaveable { mutableStateOf(preferences.getString("draft_expression", "") ?: "") }
    var cursor by rememberSaveable {
        mutableStateOf(PersistenceRules.clampCursor(preferences.getInt("draft_cursor", 0), expression))
    }
    var result by rememberSaveable { mutableStateOf(preferences.getString("draft_result", "0") ?: "0") }
    var exactResult by rememberSaveable { mutableStateOf(preferences.getString("draft_exact_result", "") ?: "") }
    var answer by rememberSaveable {
        mutableStateOf(PersistenceRules.finiteDouble(preferences.getString("draft_answer", "0"), 0.0))
    }
    var degrees by rememberSaveable { mutableStateOf(preferences.getBoolean("degrees", true)) }
    var historyEnabled by rememberSaveable { mutableStateOf(preferences.getBoolean("history_enabled", true)) }
    var overwriteMode by rememberSaveable { mutableStateOf(preferences.getBoolean("draft_overwrite_mode", false)) }
    var resultFormat by rememberSaveable {
        mutableStateOf(preferences.getString("result_format", "NORM")?.takeIf { it in setOf("NORM", "SCI", "FIX") } ?: "NORM")
    }
    var shifted by remember { mutableStateOf(false) }
    var variableX by rememberSaveable {
        mutableStateOf(PersistenceRules.finiteDouble(preferences.getString("variable_x", "0"), 0.0))
    }
    var message by remember { mutableStateOf("Ready") }
    var showHistory by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }
    var qrText by rememberSaveable { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var activeMenu by remember { mutableStateOf("HOME") }
    var modeExpression by rememberSaveable { mutableStateOf("x^2") }
    var modeOutput by rememberSaveable { mutableStateOf("") }
    var statisticsInput by rememberSaveable { mutableStateOf("2, 4, 4, 4, 5, 5, 7, 9") }
    var tableStart by rememberSaveable { mutableStateOf("0") }
    var tableEnd by rememberSaveable { mutableStateOf("5") }
    var tableStep by rememberSaveable { mutableStateOf("1") }
    var equationGuess by rememberSaveable { mutableStateOf("2") }
    var equationLower by rememberSaveable { mutableStateOf("1") }
    var equationUpper by rememberSaveable { mutableStateOf("3") }
    var regressionX by rememberSaveable { mutableStateOf("1,2,3,4,5") }
    var regressionY by rememberSaveable { mutableStateOf("2,4,5,4,5") }
    var complexPower by rememberSaveable { mutableStateOf("2") }
    var calculusPoint by rememberSaveable { mutableStateOf("2") }
    var calculusLower by rememberSaveable { mutableStateOf("0") }
    var calculusUpper by rememberSaveable { mutableStateOf("1") }
    var matrixA by rememberSaveable { mutableStateOf("1,2;3,4") }
    var matrixB by rememberSaveable { mutableStateOf("5,6;7,8") }
    var vectorA by rememberSaveable { mutableStateOf("1,2,3") }
    var vectorB by rememberSaveable { mutableStateOf("4,5,6") }
    var complexAReal by rememberSaveable { mutableStateOf("1") }
    var complexAImaginary by rememberSaveable { mutableStateOf("2") }
    var complexBReal by rememberSaveable { mutableStateOf("3") }
    var complexBImaginary by rememberSaveable { mutableStateOf("-1") }
    val variableMemory = remember(preferences) {
        mutableStateMapOf<String, Double>().apply {
            runCatching { JSONObject(preferences.getString("variables", "{}") ?: "{}") }
                .getOrDefault(JSONObject()).let { saved ->
                    listOf("a", "b", "c", "d", "e", "f", "y", "z").forEach { key ->
                        if (saved.has(key)) {
                            val value = saved.optDouble(key, Double.NaN)
                            if (value.isFinite()) put(key, value)
                        }
                    }
                }
        }
    }
    var historyIndex by remember { mutableStateOf(-1) }
    val history = remember(preferences) {
        mutableStateListOf<Pair<String, String>>().apply {
            if (preferences.getBoolean("history_enabled", true)) {
                runCatching { JSONArray(preferences.getString("history", "[]") ?: "[]") }
                    .getOrDefault(JSONArray()).let { saved ->
                        val restored = buildList {
                            for (index in 0 until saved.length()) {
                                val item = saved.optJSONObject(index) ?: continue
                                add(item.optString("expression") to item.optString("result"))
                            }
                        }
                        addAll(PersistenceRules.sanitizeHistory(restored))
                    }
            }
        }
    }
    LaunchedEffect(expression, cursor, result, exactResult, answer, overwriteMode) {
        preferences.edit()
            .putString("draft_expression", expression)
            .putInt("draft_cursor", PersistenceRules.clampCursor(cursor, expression))
            .putString("draft_result", result)
            .putString("draft_exact_result", exactResult)
            .putString("draft_answer", answer.toString())
            .putBoolean("draft_overwrite_mode", overwriteMode)
            .putInt("persistence_version", 2)
            .apply()
    }
    LaunchedEffect(degrees) { preferences.edit().putBoolean("degrees", degrees).apply() }
    LaunchedEffect(resultFormat) { preferences.edit().putString("result_format", resultFormat).apply() }
    LaunchedEffect(overwriteMode) { preferences.edit().putBoolean("draft_overwrite_mode", overwriteMode).apply() }
    LaunchedEffect(variableX) { preferences.edit().putString("variable_x", variableX.toString()).apply() }
    LaunchedEffect(variableMemory.toMap()) {
        val saved = JSONObject()
        variableMemory.forEach { (key, value) -> saved.put(key, value) }
        preferences.edit().putString("variables", saved.toString()).apply()
    }
    LaunchedEffect(historyEnabled, history.toList()) {
        preferences.edit().putBoolean("history_enabled", historyEnabled).apply()
        if (historyEnabled) {
            val saved = JSONArray()
            history.forEach { (expression, value) ->
                saved.put(JSONObject().put("expression", expression).put("result", value))
            }
            preferences.edit().putString("history", saved.toString()).apply()
        } else {
            preferences.edit().remove("history").apply()
        }
    }

    val deep = if (darkTheme) Color(0xFF090A0C) else Color(0xFFF2F3F4)
    val glass = if (darkTheme) Color(0xFF191B1F) else Color(0xFFFFFFFF)
    val glassEdge = if (darkTheme) Color(0xFF373B42) else Color(0xFFD9DCE0)
    val aqua = if (darkTheme) Color(0xFFE3E5E8) else Color(0xFF25282D)
    val pink = if (darkTheme) Color(0xFF9A9FA7) else Color(0xFF656B73)
    val gold = if (darkTheme) Color(0xFFB8BDC5) else Color(0xFF666C74)
    val lilac = if (darkTheme) Color(0xFFBFC4CB) else Color(0xFF555B63)
    val white = if (darkTheme) Color(0xFFF3F4F5) else Color(0xFF191B1F)
    val muted = if (darkTheme) Color(0xFFA3A8B0) else Color(0xFF70757D)

    fun insert(value: String) {
        exactResult = ""
        result = resultAfterExpressionEdit(result)
        if (overwriteMode && cursor < expression.length) {
            val end = (cursor + value.length).coerceAtMost(expression.length)
            expression = expression.replaceRange(cursor, end, value)
        } else {
            expression = expression.substring(0, cursor) + value + expression.substring(cursor)
        }
        cursor += value.length
        message = if (overwriteMode) "Overwrite mode" else "Editing"
    }
    fun formatResult(value: Double): String = when (resultFormat) {
        "SCI" -> String.format(Locale.US, "%.8e", value)
        "FIX" -> if (value == 0.0) "0" else String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
        else -> CalculatorEngine.format(value)
    }
    fun decimalToDms(value: Double): String {
        val sign = if (value < 0.0) "−" else ""
        val totalSeconds = kotlin.math.abs(value) * 3600.0
        val degreesPart = kotlin.math.floor(totalSeconds / 3600.0).toInt()
        val minutesPart = kotlin.math.floor((totalSeconds - degreesPart * 3600.0) / 60.0).toInt()
        val secondsPart = totalSeconds - degreesPart * 3600.0 - minutesPart * 60.0
        return sign + degreesPart + "° " + minutesPart + "' " + String.format(Locale.US, "%.2f", secondsPart) + '"'
    }
    fun deleteBefore() {
        val edit = deleteExpressionBefore(expression, cursor)
        if (edit != null) {
            exactResult = ""
            result = resultAfterExpressionEdit(result)
            expression = edit.first
            cursor = edit.second
            message = "Editing"
        }
    }
    fun insertTemplate(prefix: String) {
        insert(prefix + ")")
        cursor = (cursor - 1).coerceAtLeast(0)
    }
    fun evaluate() {
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            val exact = ExactArithmetic.evaluateOrNull(normalized)
            answer = CalculatorEngine.evaluate(normalized, degrees, variableMemory.toMap() + ("x" to variableX))
            exactResult = exact?.takeIf { !it.isInteger }?.let { "EXACT  " + it.format() } ?: ""
            result = formatResult(answer)
            if (historyEnabled) {
                history.add(0, expression to result)
                historyIndex = -1
                while (history.size > PersistenceRules.MAX_HISTORY_ENTRIES) history.removeAt(history.lastIndex)
            }
            message = "Calculated"
        } catch (e: Exception) {
            exactResult = ""
            result = "Error"
            message = e.message?.substringBefore(" (position") ?: "Invalid expression"
        }
    }
    fun clear() {
        expression = ""
        cursor = 0
        result = "0"
        exactResult = ""
        message = "Ready"
    }
    fun handle(action: String) {
        when (action) {
            "SHIFT" -> { shifted = !shifted; message = if (shifted) "Secondary functions enabled" else "Primary functions" }
            "HOME", "VAR", "FUN", "CATALOG", "TOOLS" -> {
                activeMenu = action
                showMenu = true
            }
            "QR" -> { qrText = expression.ifBlank { result }; showQr = true }
            "SETTINGS" -> showSettings = true
            "ON", "ALL_CLEAR" -> clear()
            "CLEAR" -> {
                if (cursor > 0) {
                    val start = expression.substring(0, cursor).indexOfLast { it in "+-×÷()," }.let { it + 1 }
                    expression = expression.removeRange(start, cursor)
                    cursor = start
                    exactResult = ""
                    result = "0"
                    message = "Current entry cleared"
                }
            }
            "BACK", "DEL" -> deleteBefore()
            "LEFT" -> cursor = moveExpressionCursor(expression, cursor, -1)
            "RIGHT" -> cursor = moveExpressionCursor(expression, cursor, 1)
            "UP", "PAGE_UP" -> {
                if (history.isNotEmpty()) {
                    historyIndex = (historyIndex + 1).coerceAtMost(history.lastIndex)
                    exactResult = ""
                    expression = history[historyIndex].first
                    cursor = expression.length
                    message = "History: older calculation"
                }
            }
            "DOWN", "PAGE_DOWN" -> {
                if (historyIndex > 0) {
                    historyIndex--
                    exactResult = ""
                    expression = history[historyIndex].first
                    cursor = expression.length
                    message = "History: newer calculation"
                } else if (historyIndex == 0) {
                    historyIndex = -1
                    exactResult = ""
                    expression = ""
                    cursor = 0
                    message = "Current entry"
                }
            }
            "OK", "EQUALS", "APPROX" -> evaluate()
            "X" -> insert("x")
            "PI" -> insert("π")
            "E" -> insert("e")
            "I" -> { activeMenu = "COMPLEX"; showMenu = true; message = "Complex number tools" }
            "INSERT" -> { overwriteMode = !overwriteMode; message = if (overwriteMode) "Overwrite mode" else "Insert mode" }
            "OFF" -> (context as? Activity)?.finish()
            "ALPHA_A", "ALPHA_B", "ALPHA_C", "ALPHA_D", "ALPHA_E", "ALPHA_F", "ALPHA_Y", "ALPHA_Z" -> {
                val variable = action.removePrefix("ALPHA_").lowercase()
                insert(variable)
                message = if (variableMemory.containsKey(variable)) "Variable $variable recalled" else "Variable $variable has no stored value"
            }
            "DMS" -> {
                exactResult = ""
                runCatching { decimalToDms(answer) }
                    .onSuccess { result = it; message = "Answer shown in degree-minute-second format" }
                    .onFailure { result = "Error"; message = it.message ?: "DMS conversion is unavailable" }
            }
            "NEGATE" -> insertTemplate("(-")
            "FRACTION" -> {
                insert("()/()")
                cursor = (cursor - 4).coerceAtLeast(0)
            }
            "SQRT" -> insertTemplate("sqrt(")
            "CBRT" -> insertTemplate("cbrt(")
            "SQUARE" -> insert("^2")
            "POWER" -> insertTemplate("^(")
            "RECIPROCAL" -> insert("^(-1)")
            "SIN" -> insertTemplate("sin(")
            "COS" -> insertTemplate("cos(")
            "TAN" -> insertTemplate("tan(")
            "ASIN" -> insertTemplate("asin(")
            "ACOS" -> insertTemplate("acos(")
            "ATAN" -> insertTemplate("atan(")
            "LOG" -> insertTemplate("log(")
            "LOG_BASE" -> {
                insert("log(,)")
                cursor = (cursor - 2).coerceAtLeast(0)
            }
            "LN" -> insertTemplate("ln(")
            "COMMA" -> insert(",")
            "SCI_NOTATION" -> insert("×10^")
            "FORMAT" -> {
                resultFormat = when (resultFormat) { "NORM" -> "SCI"; "SCI" -> "FIX"; else -> "NORM" }
                result = formatResult(answer)
                message = "Result format: $resultFormat"
            }
            "OPEN" -> insert("(")
            "CLOSE" -> insert(")")
            "FACT" -> insert("!")
            "PERCENT" -> insert("%")
            "ANS" -> insert(formatResult(answer))
            "MULTIPLY" -> insert("×")
            "DIVIDE" -> insert("÷")
            "PLUS" -> insert("+")
            "MINUS" -> insert("−")
            "DOT" -> insert(".")
            else -> if (action.length == 1 && action[0].isDigit()) insert(action)
        }
        if (action != "SHIFT") shifted = false
    }


    if (showQr) {
        val qrBitmap = remember(qrText) { runCatching { createQrBitmap(qrText) }.getOrNull() }
        AlertDialog(
            onDismissRequest = { showQr = false },
            containerColor = glass,
            title = { Text("QR EXPORT", color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (qrBitmap != null) {
                        Image(qrBitmap.asImageBitmap(), contentDescription = "QR code containing the current expression", modifier = Modifier.size(220.dp))
                        Text("Scan to read or copy this expression.", color = muted, fontSize = 12.sp)
                        Text(qrText, color = white, textAlign = TextAlign.Center)
                    } else {
                        Text("Enter a shorter expression to create a QR code.", color = muted)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQr = false }) { Text("Done", color = aqua) } }
        )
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
                    Text("Calculation history", color = muted, fontSize = 12.sp)
                    TextButton(onClick = { historyEnabled = !historyEnabled; if (!historyEnabled) history.clear() }) {
                        Text(if (historyEnabled) "✓ Save history on this device" else "History is off", color = aqua)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done", color = aqua) } }
        )
    }
    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            containerColor = glass,
            title = { Text(activeMenu, color = white, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                    when (activeMenu) {
                        "VAR" -> {
                            Text("Store current Ans or recall a variable", color = muted)
                            listOf("A", "B", "C", "D", "E", "F", "X", "Y", "Z").forEach { label ->
                                val key = label.lowercase()
                                val stored = if (key == "x") variableX else variableMemory[key]
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(label + " = " + (stored?.let { CalculatorEngine.format(it) } ?: "—"), color = white)
                                    TextButton(onClick = {
                                        if (key == "x") variableX = answer else variableMemory[key] = answer
                                        message = "Ans stored in " + label
                                    }) { Text("STORE", color = aqua) }
                                    TextButton(onClick = { insert(key); showMenu = false }) { Text("USE", color = aqua) }
                                }
                            }
                        }
                        "CATALOG" -> {
                            Text("Insert a supported scientific function", color = muted)
                            listOf("sin(", "cos(", "tan(", "asin(", "acos(", "atan(", "sqrt(", "cbrt(", "log(", "ln(", "exp(", "abs(", "sinh(", "cosh(", "tanh(").forEach { fn ->
                                TextButton(onClick = { insert(fn); showMenu = false }) { Text(fn, color = aqua) }
                            }
                        }
                        "FUN" -> {
                            Text("Quick function entry", color = muted)
                            listOf("sin(", "cos(", "tan(", "sqrt(", "log(", "ln(", "abs(", "exp(").forEach { fn ->
                                TextButton(onClick = { insert(fn); showMenu = false }) { Text(fn, color = aqua) }
                            }
                        }
                        "TOOLS" -> {
                            TextButton(onClick = { degrees = !degrees; message = if (degrees) "Degree mode" else "Radian mode" }) { Text(if (degrees) "Switch to RAD" else "Switch to DEG", color = aqua) }
                            TextButton(onClick = { showHistory = true; showMenu = false }) { Text("Open history", color = aqua) }
                            Text("X = " + CalculatorEngine.format(variableX), color = muted)
                            Text("History entries: " + history.size, color = muted)
                        }
                        "HOME" -> {
                            Text("Choose a calculation mode", color = muted)
                            listOf(
                                "Calculate" to "CALCULATE",
                                "Statistics" to "STATISTICS",
                                "Linear regression" to "REGRESSION",
                                "Table" to "TABLE",
                                "Equation solver" to "EQUATION",
                                "Matrix" to "MATRIX",
                                "Vector" to "VECTOR",
                                "Complex numbers" to "COMPLEX",
                                "Numerical calculus" to "CALCULUS"
                            ).forEach { (label, destination) ->
                                TextButton(onClick = {
                                    activeMenu = destination
                                    modeOutput = ""
                                    if (destination == "CALCULATE") showMenu = false
                                }) { Text(label, color = aqua) }
                            }
                        }
                        "STATISTICS" -> {
                            Text("Enter comma-separated real values", color = muted)
                            OutlinedTextField(value = statisticsInput, onValueChange = { statisticsInput = it }, label = { Text("Data") }, modifier = Modifier.fillMaxWidth())
                            TextButton(onClick = {
                                runCatching {
                                    val values = statisticsInput.split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
                                        .map { it.trim().toDoubleOrNull()?.takeIf { value -> value.isFinite() } ?: error("Enter finite numeric values") }
                                    val stats = StatisticsTools.summarize(values)
                                    modeOutput = "n = " + stats.count +
                                        "\nMean = " + CalculatorEngine.format(stats.mean) +
                                        "\nMedian = " + CalculatorEngine.format(stats.median) +
                                        "\nMode = " + (if (stats.modes.isEmpty()) "None" else stats.modes.joinToString { CalculatorEngine.format(it) }) +
                                        "\nPopulation variance = " + CalculatorEngine.format(stats.populationVariance) +
                                        "\nPopulation SD = " + CalculatorEngine.format(stats.populationStandardDeviation) +
                                        "\nSample variance = " + (stats.sampleVariance?.let { CalculatorEngine.format(it) } ?: "n/a") +
                                        "\nSample SD = " + (stats.sampleStandardDeviation?.let { CalculatorEngine.format(it) } ?: "n/a") +
                                        "\nMin = " + CalculatorEngine.format(stats.minimum) +
                                        "\nMax = " + CalculatorEngine.format(stats.maximum)
                                }.onFailure { modeOutput = it.message ?: "Statistics could not be calculated" }
                            }) { Text("Analyze", color = aqua) }
                            Text(modeOutput, color = white)
                        }
                        "REGRESSION" -> {
                            Text("Enter paired x and y values in matching order", color = muted)
                            OutlinedTextField(value = regressionX, onValueChange = { regressionX = it }, label = { Text("X values") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regressionY, onValueChange = { regressionY = it }, label = { Text("Y values") }, modifier = Modifier.fillMaxWidth())
                            TextButton(onClick = {
                                runCatching {
                                    fun parseData(source: String) = source.split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
                                        .map { it.toDoubleOrNull()?.takeIf { value -> value.isFinite() } ?: error("Enter finite numeric data") }
                                    val fit = RegressionTools.linear(parseData(regressionX), parseData(regressionY))
                                    modeOutput = "n = " + fit.count + "\ny = " + CalculatorEngine.format(fit.slope) + "x " +
                                        (if (fit.intercept < 0) "− " else "+ ") + CalculatorEngine.format(kotlin.math.abs(fit.intercept)) +
                                        "\nSlope = " + CalculatorEngine.format(fit.slope) +
                                        "\nIntercept = " + CalculatorEngine.format(fit.intercept) +
                                        "\nCorrelation r = " + (fit.correlation?.let { CalculatorEngine.format(it) } ?: "undefined") +
                                        "\nR² = " + (fit.coefficientOfDetermination?.let { CalculatorEngine.format(it) } ?: "undefined")
                                }.onFailure { modeOutput = it.message ?: "Regression could not be calculated" }
                            }) { Text("Fit line", color = aqua) }
                            Text(modeOutput, color = white)
                        }
                        "TABLE" -> {
                            OutlinedTextField(value = modeExpression, onValueChange = { modeExpression = it }, label = { Text("f(x)") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = tableStart, onValueChange = { tableStart = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = tableEnd, onValueChange = { tableEnd = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = tableStep, onValueChange = { tableStep = it }, label = { Text("Step") }, modifier = Modifier.weight(1f))
                            }
                            TextButton(onClick = {
                                runCatching {
                                    val rows = TableTools.generate(modeExpression, tableStart.toDouble(), tableEnd.toDouble(), tableStep.toDouble(), degrees)
                                    modeOutput = rows.joinToString("\n") { "x = ${CalculatorEngine.format(it.x)}    f(x) = ${CalculatorEngine.format(it.y)}" }
                                }.onFailure { modeOutput = it.message ?: "Table could not be generated" }
                            }) { Text("Generate table", color = aqua) }
                            Text(modeOutput, color = white)
                        }
                        "EQUATION" -> {
                            Text("Find a real root of f(x) = 0", color = muted)
                            OutlinedTextField(value = modeExpression, onValueChange = { modeExpression = it }, label = { Text("f(x)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = equationGuess, onValueChange = { equationGuess = it }, label = { Text("Newton initial guess") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = equationLower, onValueChange = { equationLower = it }, label = { Text("Bisection lower bound") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = equationUpper, onValueChange = { equationUpper = it }, label = { Text("Bisection upper bound") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = {
                                    runCatching {
                                        val root = EquationSolver.solve(modeExpression, equationGuess.toDouble(), degrees)
                                        modeOutput = "Newton root x ≈ " + CalculatorEngine.format(root.value) +
                                            "\nResidual = " + CalculatorEngine.format(root.residual) +
                                            "\nIterations = " + root.iterations + "\nOne root near the initial estimate."
                                    }.onFailure { modeOutput = it.message ?: "Newton solver could not converge" }
                                }) { Text("Newton", color = aqua) }
                                TextButton(onClick = {
                                    runCatching {
                                        val root = EquationSolver.solveBracketed(modeExpression, equationLower.toDouble(), equationUpper.toDouble(), degrees)
                                        modeOutput = "Bracketed root x ≈ " + CalculatorEngine.format(root.value) +
                                            "\nResidual = " + CalculatorEngine.format(root.residual) +
                                            "\nIterations = " + root.iterations + "\nBisection requires a sign-changing interval."
                                    }.onFailure { modeOutput = it.message ?: "Bisection could not converge" }
                                }) { Text("Bisection", color = aqua) }
                            }
                            Text(modeOutput, color = white)
                        }
                        "MATRIX" -> {
                            Text("Matrices: up to 6 × 6. For Ax=b, enter b as a single-column matrix.", color = muted)
                            OutlinedTextField(value = matrixA, onValueChange = { matrixA = it }, label = { Text("Matrix A (rows separated by ;)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = matrixB, onValueChange = { matrixB = it }, label = { Text("Matrix B / vector b") }, modifier = Modifier.fillMaxWidth())
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf("det(A)", "inv(A)", "A+B", "A−B", "A×B", "Aᵀ", "Solve Ax=b").chunked(3).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        row.forEach { operation ->
                                            TextButton(onClick = {
                                                runCatching {
                                                    val a = parseMatrixInput(matrixA)
                                                    val value = when (operation) {
                                                        "det(A)" -> CalculatorEngine.format(MatrixTools.determinant(a))
                                                        "inv(A)" -> MatrixTools.inverse(a).joinToString("\n") { it.joinToString("  ") { n -> CalculatorEngine.format(n) } }
                                                        "A+B" -> MatrixTools.add(a, parseMatrixInput(matrixB)).joinToString("\n") { it.joinToString("  ") { n -> CalculatorEngine.format(n) } }
                                                        "A−B" -> MatrixTools.subtract(a, parseMatrixInput(matrixB)).joinToString("\n") { it.joinToString("  ") { n -> CalculatorEngine.format(n) } }
                                                        "A×B" -> MatrixTools.multiply(a, parseMatrixInput(matrixB)).joinToString("\n") { it.joinToString("  ") { n -> CalculatorEngine.format(n) } }
                                                        "Solve Ax=b" -> MatrixTools.solve(a, parseMatrixInput(matrixB)).joinToString(", ") { CalculatorEngine.format(it) }
                                                        else -> MatrixTools.transpose(a).joinToString("\n") { it.joinToString("  ") { n -> CalculatorEngine.format(n) } }
                                                    }
                                                    modeOutput = value
                                                }.onFailure { modeOutput = it.message ?: "Matrix operation failed" }
                                            }) { Text(operation, color = aqua) }
                                        }
                                    }
                                }
                            }
                            Text(modeOutput, color = white)
                        }
                        "VECTOR" -> {
                            Text("2D or 3D vectors; comma-separated components", color = muted)
                            OutlinedTextField(value = vectorA, onValueChange = { vectorA = it }, label = { Text("Vector A") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = vectorB, onValueChange = { vectorB = it }, label = { Text("Vector B") }, modifier = Modifier.fillMaxWidth())
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf("Magnitude", "Dot", "Cross", "Angle", "Add", "Subtract", "Unit A", "Project A on B").chunked(4).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        row.forEach { operation ->
                                            TextButton(onClick = {
                                                runCatching {
                                                    val a = parseVectorInput(vectorA)
                                                    val b = parseVectorInput(vectorB)
                                                    modeOutput = when (operation) {
                                                        "Magnitude" -> CalculatorEngine.format(VectorTools.magnitude(a))
                                                        "Dot" -> CalculatorEngine.format(VectorTools.dot(a, b))
                                                        "Cross" -> VectorTools.cross(a, b).joinToString(", ")
                                                        "Add" -> VectorTools.add(a, b).joinToString(", ") { CalculatorEngine.format(it) }
                                                        "Subtract" -> VectorTools.subtract(a, b).joinToString(", ") { CalculatorEngine.format(it) }
                                                        "Unit A" -> VectorTools.unit(a).joinToString(", ") { CalculatorEngine.format(it) }
                                                        "Project A on B" -> VectorTools.projection(a, b).joinToString(", ") { CalculatorEngine.format(it) }
                                                        else -> CalculatorEngine.format(VectorTools.angleDegrees(a, b)) + "°"
                                                    }
                                                }.onFailure { modeOutput = it.message ?: "Vector operation failed" }
                                            }) { Text(operation, color = aqua) }
                                        }
                                    }
                                }
                            }
                            Text(modeOutput, color = white)
                        }
                        "COMPLEX" -> {
                            Text("Complex values use a + bi form", color = muted)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = complexAReal, onValueChange = { complexAReal = it }, label = { Text("A real") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = complexAImaginary, onValueChange = { complexAImaginary = it }, label = { Text("A imag") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = complexBReal, onValueChange = { complexBReal = it }, label = { Text("B real") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = complexBImaginary, onValueChange = { complexBImaginary = it }, label = { Text("B imag") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = complexPower, onValueChange = { complexPower = it }, label = { Text("Integer power n (−100 to 100)") }, modifier = Modifier.fillMaxWidth())
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf("A+B", "A−B", "A×B", "A÷B", "|A|", "√A", "Conj(A)", "Arg(A)", "A²", "1/A", "A^n", "Polar A").chunked(4).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        row.forEach { operation ->
                                            TextButton(onClick = {
                                                runCatching {
                                                    val a = ComplexNumber(complexAReal.toDouble(), complexAImaginary.toDouble())
                                                    val b = ComplexNumber(complexBReal.toDouble(), complexBImaginary.toDouble())
                                                    modeOutput = when (operation) {
                                                        "A+B" -> (a + b).format()
                                                        "A−B" -> (a - b).format()
                                                        "A×B" -> (a * b).format()
                                                        "A÷B" -> (a / b).format()
                                                        "|A|" -> CalculatorEngine.format(a.magnitude())
                                                        "√A" -> a.squareRoot().format()
                                                        "Conj(A)" -> a.conjugate().format()
                                                        "Arg(A)" -> CalculatorEngine.format(a.argumentDegrees()) + "°"
                                                        "A²" -> a.square().format()
                                                        "1/A" -> a.reciprocal().format()
                                                        "A^n" -> a.integerPower(complexPower.toInt()).format()
                                                        else -> CalculatorEngine.format(a.magnitude()) + " ∠ " + CalculatorEngine.format(a.argumentDegrees()) + "°"
                                                    }
                                                }.onFailure { modeOutput = it.message ?: "Complex operation failed" }
                                            }) { Text(operation, color = aqua) }
                                        }
                                    }
                                }
                            }
                            Text(modeOutput, color = white)
                        }
                        "CALCULUS" -> {
                            Text("Symbolic polynomial calculus supports real polynomials up to degree 12. Numerical calculus supports the calculator functions.", color = muted)
                            OutlinedTextField(value = modeExpression, onValueChange = { modeExpression = it }, label = { Text("f(x)") }, modifier = Modifier.fillMaxWidth())
                            TextButton(onClick = { runCatching { PolynomialCalculus.derivative(modeExpression) }.onSuccess { modeOutput = "Derivative = " + it }.onFailure { modeOutput = it.message ?: "Symbolic derivative is unsupported" } }) { Text("Symbolic derivative", color = aqua) }
                            TextButton(onClick = { runCatching { PolynomialCalculus.integral(modeExpression) }.onSuccess { modeOutput = "Integral = " + it }.onFailure { modeOutput = it.message ?: "Symbolic integral is unsupported" } }) { Text("Symbolic integral", color = aqua) }
                            Text(modeOutput, color = white)
                            OutlinedTextField(value = calculusPoint, onValueChange = { calculusPoint = it }, label = { Text("Differentiate at x") }, modifier = Modifier.fillMaxWidth())
                            TextButton(onClick = {
                                runCatching {
                                    val x = calculusPoint.toDouble()
                                    val value = NumericalCalculus.derivative(modeExpression, x, degrees)
                                    modeOutput = "f'(x) at x=${CalculatorEngine.format(x)} ≈ ${CalculatorEngine.format(value)}"
                                }.onFailure { modeOutput = it.message ?: "Derivative could not be calculated" }
                            }) { Text("Differentiate", color = aqua) }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = calculusLower, onValueChange = { calculusLower = it }, label = { Text("Lower") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = calculusUpper, onValueChange = { calculusUpper = it }, label = { Text("Upper") }, modifier = Modifier.weight(1f))
                            }
                            TextButton(onClick = {
                                runCatching {
                                    val integral = NumericalCalculus.integrate(modeExpression, calculusLower.toDouble(), calculusUpper.toDouble(), degrees)
                                    modeOutput = "Integral ≈ ${CalculatorEngine.format(integral.value)}\nEstimated error ≈ ${CalculatorEngine.format(integral.estimatedAbsoluteError)}\nIntervals = ${integral.intervals}"
                                }.onFailure { modeOutput = it.message ?: "Integral could not be calculated" }
                            }) { Text("Integrate", color = aqua) }
                            Text(modeOutput, color = white)
                        }
                        else -> Text("QR sharing is not enabled yet.", color = muted)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMenu = false }) { Text("Close", color = aqua) } }
        )
    }
    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            containerColor = glass,
            title = { Text("Calculation history", color = white) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (history.isEmpty()) Text("No calculations yet", color = muted)
                    history.forEach { item ->
                        Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).background(deep).clickable {
                            expression = item.first
                            cursor = expression.length
                            exactResult = ""
                            result = item.second
                            showHistory = false
                        }.semantics {
                            contentDescription = "Restore calculation " + item.first + ", result " + item.second
                            role = Role.Button
                        }.padding(10.dp)) {
                            Text(item.first, color = muted)
                            Text(item.second, color = aqua, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { history.clear() }) { Text("Clear", color = pink) }
                    TextButton(onClick = { showHistory = false }) { Text("Close", color = aqua) }
                }
            }
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 690.dp
        val ultraCompact = maxHeight < 600.dp
        val narrow = maxWidth < 360.dp
        val horizontalInset = if (narrow) 7.dp else if (compact) 10.dp else 14.dp
        val rowGap = if (compact) 3.dp else 5.dp
        Column(
            Modifier.fillMaxSize()
                .background(if (darkTheme) Brush.verticalGradient(listOf(Color(0xFF191B1F), Color(0xFF090A0C))) else Brush.verticalGradient(listOf(Color(0xFFF7F7F8), Color(0xFFE9EAEC))))
                .padding(horizontal = horizontalInset, vertical = if (compact) 3.dp else 9.dp),
            verticalArrangement = Arrangement.spacedBy(rowGap)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(if (ultraCompact) 40.dp else 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.width(if (compact) 34.dp else 38.dp)
                        .height(if (compact) 34.dp else 38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(aqua),
                    contentAlignment = Alignment.Center
                ) {
                    Text("C", color = if (darkTheme) Color(0xFF07151C) else Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.weight(1f).padding(start = 9.dp), verticalArrangement = Arrangement.Center) {
                    Text("CALVORA", color = white, fontSize = if (narrow) 17.sp else 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.2.sp, maxLines = 1)
                    Text("SCIENTIFIC  ·  BY EMIR DURRANI", color = muted, fontSize = 7.sp, letterSpacing = 1.05.sp, maxLines = 1)
                }
                Box(Modifier.heightIn(min = if (ultraCompact) 38.dp else 48.dp).clip(RoundedCornerShape(12.dp)).background(glass).clickable { showHistory = true }.semantics { contentDescription = "Open calculation history"; role = Role.Button }.padding(horizontal = 10.dp, vertical = 9.dp)) {
                    Text("HISTORY", color = aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(Modifier.width(5.dp))
                Box(Modifier.heightIn(min = if (ultraCompact) 38.dp else 48.dp).clip(RoundedCornerShape(12.dp)).background(glass).clickable { showSettings = true }.semantics { contentDescription = "Open appearance and calculator settings"; role = Role.Button }.padding(horizontal = 10.dp, vertical = 9.dp)) {
                    Text(if (darkTheme) "DARK" else "LIGHT", color = aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Column(
                Modifier.fillMaxWidth().weight(if (ultraCompact) 1.0f else 1.55f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (darkTheme) Brush.linearGradient(listOf(Color(0xFF292C32), Color(0xFF17191D))) else Brush.linearGradient(listOf(Color.White, Color(0xFFE4EAF2))))
                    .border(1.dp, glassEdge, RoundedCornerShape(22.dp))
                    .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 9.dp else 13.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(message, Modifier.weight(1f), color = muted, fontSize = 10.sp, maxLines = 1)
                    Text(if (degrees) "DEG" else "RAD", Modifier.heightIn(min = if (ultraCompact) 38.dp else 48.dp).clip(RoundedCornerShape(8.dp)).background(aqua.copy(alpha = .14f)).clickable { degrees = !degrees }.semantics { contentDescription = if (degrees) "Degree mode. Switch to radians" else "Radian mode. Switch to degrees"; role = Role.Button }.padding(horizontal = 10.dp, vertical = 5.dp), color = aqua, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    if (shifted) Text("  SHIFT", color = gold, fontSize = 9.sp)
                    if (overwriteMode) Text("  INS", color = pink, fontSize = 9.sp)
                    Text("  $resultFormat", color = muted, fontSize = 8.sp)
                }
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.CenterEnd) {
                    NaturalExpressionDisplay(
                        expression = expression,
                        cursor = cursor,
                        color = white,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
                    Text("=", color = muted, fontSize = 17.sp, modifier = Modifier.padding(end = 8.dp, bottom = 4.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        if (exactResult.isNotEmpty()) Text(exactResult, color = muted, fontSize = if (compact) 11.sp else 13.sp, maxLines = 1)
                        Text(result, color = aqua, fontSize = if (compact) 31.sp else 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, maxLines = 1)
                    }
                }
            }

            Column(
                Modifier.fillMaxWidth().weight(if (ultraCompact) 5.5f else 5.5f),
                verticalArrangement = Arrangement.spacedBy(rowGap)
            ) {
                keyRows.forEachIndexed { rowIndex, row ->
                    Row(
                        Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(if (narrow) 3.dp else 5.dp)
                    ) {
                        row.forEach { key ->
                            val bg = when (key.style) {
                                KeyStyle.Number -> if (darkTheme) Color(0xFFE1E3E6) else Color(0xFFE0E6EF)
                                KeyStyle.Function -> lilac.copy(alpha = if (darkTheme) .19f else .12f)
                                KeyStyle.Operator -> aqua.copy(alpha = if (darkTheme) .18f else .13f)
                                KeyStyle.Utility -> glass
                                KeyStyle.Accent -> aqua
                                KeyStyle.Danger -> pink.copy(alpha = if (darkTheme) .17f else .12f)
                            }
                            val fg = when (key.style) {
                                KeyStyle.Number -> white
                                KeyStyle.Function -> lilac
                                KeyStyle.Operator, KeyStyle.Accent -> aqua
                                KeyStyle.Utility -> muted
                                KeyStyle.Danger -> pink
                            }
                            Box(
                                Modifier.weight(1f).fillMaxHeight()
                                    .clip(RoundedCornerShape(if (rowIndex < 3) 12.dp else 15.dp))
                                    .background(if (key.action == "EMPTY") Color.Transparent else bg)
                                    .then(if (key.action == "EMPTY") Modifier else Modifier.border(1.dp, (if (darkTheme) Color.White else Color.Black).copy(alpha = if (key.style == KeyStyle.Number) .075f else .04f), RoundedCornerShape(if (rowIndex < 3) 12.dp else 15.dp)))
                                    .clickable(enabled = key.action != "EMPTY") {
                                        val selected = if (shifted && key.secondaryAction != null) key.secondaryAction else key.action
                                        handle(selected)
                                    }
                                    .then(if (key.action == "EMPTY") Modifier else Modifier.semantics {
                                        contentDescription = buildString {
                                            append(key.label)
                                            key.secondary?.let { append(", secondary function $it") }
                                        }
                                        role = Role.Button
                                    }),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key.label.isNotEmpty()) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            key.label,
                                            color = fg,
                                            fontSize = if (key.label.length > 5) { if (narrow) 6.sp else 8.sp } else if (rowIndex < 3) { if (narrow) 7.sp else 9.sp } else { if (narrow) 11.sp else 14.sp },
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        if (key.secondary != null) {
                                            Text(key.secondary, color = gold, fontSize = if (narrow) 6.sp else 8.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}




private fun createQrBitmap(value: String): Bitmap {
    require(value.isNotBlank() && value.length <= 300) { "QR content must contain 1–300 characters" }
    val size = 512
    val matrix = QRCodeWriter().encode(
        value,
        BarcodeFormat.QR_CODE,
        size,
        size,
        mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 2)
    )
    return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { bitmap ->
        for (y in 0 until size) {
            for (x in 0 until size) {
                bitmap.setPixel(x, y, if (matrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
    }
}

private fun parseMatrixInput(source: String): List<List<Double>> {
    val rows = source.split(";").map { row ->
        row.split(",").map { token ->
            token.trim().toDoubleOrNull()?.takeIf { it.isFinite() }
                ?: throw IllegalArgumentException("Matrix entries must be finite numbers")
        }
    }
    require(rows.isNotEmpty() && rows.size <= 6 && rows.all { it.isNotEmpty() && it.size <= 6 }) {
        "Matrix must be between 1×1 and 6×6"
    }
    require(rows.map { it.size }.distinct().size == 1) { "Matrix rows must have equal lengths" }
    return rows
}

private fun parseVectorInput(source: String): List<Double> =
    source.split(",").map { token ->
        token.trim().toDoubleOrNull()?.takeIf { it.isFinite() }
            ?: throw IllegalArgumentException("Vector components must be finite numbers")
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

private data class FractionSpan(
    val open: Int,
    val numeratorClose: Int,
    val denominatorOpen: Int,
    val denominatorClose: Int
)

private fun matchingParenthesis(source: String, open: Int): Int {
    var depth = 0
    for (index in open until source.length) {
        when (source[index]) {
            '(' -> depth++
            ')' -> {
                depth--
                if (depth == 0) return index
            }
        }
    }
    return -1
}

private fun findFraction(source: String): FractionSpan? {
    for (open in source.indices) {
        if (source[open] != '(') continue
        val numeratorClose = matchingParenthesis(source, open)
        if (numeratorClose < 0) continue
        val slash = numeratorClose + 1
        val denominatorOpen = numeratorClose + 2
        if (slash < source.length && source[slash] == '/' &&
            denominatorOpen < source.length && source[denominatorOpen] == '('
        ) {
            val denominatorClose = matchingParenthesis(source, denominatorOpen)
            if (denominatorClose >= 0) {
                return FractionSpan(open, numeratorClose, denominatorOpen, denominatorClose)
            }
        }
    }
    return null
}

@Composable
private fun NaturalExpressionDisplay(
    expression: String,
    cursor: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val horizontalState = rememberScrollState()
    var caretX by remember { mutableStateOf<Float?>(null) }
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier) {
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val source = expression.ifEmpty { "0" }
        val hasFraction = findFraction(source) != null
        LaunchedEffect(expression, cursor, caretX, viewportWidthPx, horizontalState.maxValue) {
            val safeCursor = cursor.coerceIn(0, expression.length)
            val target = if (!hasFraction && caretX != null) {
                val margin = with(density) { 24.dp.toPx() }
                (caretX!! - viewportWidthPx + margin).coerceAtLeast(0f).toInt()
            } else {
                val progress = if (expression.isEmpty()) 0f else safeCursor.toFloat() / expression.length
                (horizontalState.maxValue * progress).toInt()
            }
            horizontalState.animateScrollTo(target.coerceIn(0, horizontalState.maxValue))
        }
        NaturalExpressionContent(
            source = source,
            cursor = cursor,
            showCursor = expression.isNotEmpty(),
            color = color,
            onCursorPosition = { caretX = it },
            modifier = Modifier.horizontalScroll(horizontalState)
        )
    }
}

@Composable
private fun NaturalExpressionContent(
    source: String,
    cursor: Int,
    showCursor: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onCursorPosition: ((Float) -> Unit)? = null
) {
    val fraction = findFraction(source)
    if (fraction == null) {
        val position = cursor.coerceIn(0, source.length)
        Text(
            naturalize(source.substring(0, position)) +
                (if (showCursor) "│" else "") +
                naturalize(source.substring(position)),
            modifier = modifier,
            color = color,
            fontSize = 24.sp,
            textAlign = TextAlign.End,
            maxLines = 1,
            fontWeight = FontWeight.Medium,
            onTextLayout = { layout ->
                if (showCursor && onCursorPosition != null) {
                    val renderedOffset = naturalize(source.substring(0, position)).length
                    onCursorPosition(layout.getCursorRect(renderedOffset).left)
                }
            }
        )
        return
    }

    val before = source.substring(0, fraction.open)
    val numerator = source.substring(fraction.open + 1, fraction.numeratorClose)
    val denominator = source.substring(fraction.denominatorOpen + 1, fraction.denominatorClose)
    val after = source.substring(fraction.denominatorClose + 1)
    val numeratorStart = fraction.open + 1
    val denominatorStart = fraction.denominatorOpen + 1
    val inBefore = cursor <= fraction.open
    val inNumerator = cursor in numeratorStart..fraction.numeratorClose
    val inDenominator = cursor in denominatorStart..fraction.denominatorClose
    val numeratorCursor = if (inNumerator) cursor - numeratorStart else numerator.length
    val denominatorCursor = if (inDenominator) cursor - denominatorStart else denominator.length

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (before.isNotEmpty()) {
            NaturalExpressionContent(
                source = before,
                cursor = if (inBefore) cursor else before.length,
                showCursor = showCursor && inBefore,
                color = color
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NaturalExpressionContent(
                source = numerator.ifEmpty { " " },
                cursor = numeratorCursor.coerceIn(0, numerator.length),
                showCursor = showCursor && inNumerator,
                color = color
            )
            Box(Modifier.width(64.dp).height(1.dp).background(color.copy(alpha = .8f)))
            NaturalExpressionContent(
                source = denominator.ifEmpty { " " },
                cursor = denominatorCursor.coerceIn(0, denominator.length),
                showCursor = showCursor && inDenominator,
                color = color
            )
        }
        if (after.isNotEmpty()) {
            NaturalExpressionContent(
                source = after,
                cursor = (cursor - fraction.denominatorClose - 1).coerceIn(0, after.length),
                showCursor = showCursor && cursor > fraction.denominatorClose,
                color = color
            )
        }
    }
}
