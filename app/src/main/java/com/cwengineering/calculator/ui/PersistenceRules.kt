package com.cwengineering.calculator.ui

/**
 * Validation rules for values restored from local preferences.
 * Keeps malformed or stale data from corrupting the live calculator state.
 */
internal object PersistenceRules {
    const val MAX_HISTORY_ENTRIES = 100

    fun finiteDouble(value: String?, fallback: Double): Double =
        value?.toDoubleOrNull()?.takeIf { it.isFinite() } ?: fallback

    fun clampCursor(cursor: Int, expression: String): Int =
        cursor.coerceIn(0, expression.length)

    fun sanitizeHistory(entries: List<Pair<String, String>>): List<Pair<String, String>> =
        entries.asSequence()
            .filter { (expression, result) -> expression.isNotBlank() && result.isNotBlank() }
            .take(MAX_HISTORY_ENTRIES)
            .toList()
}
