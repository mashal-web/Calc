package com.cwengineering.calculator.ui

/**
 * Moves the editing cursor through textbook fractions while treating their
 * parentheses, slash and denominator opening bracket as structural syntax.
 */
internal fun moveExpressionCursor(source: String, cursor: Int, direction: Int): Int {
    val position = cursor.coerceIn(0, source.length)
    if (direction == 0) return position

    for (open in source.indices) {
        if (source[open] != '(') continue
        val numeratorClose = matchingClose(source, open) ?: continue
        val slash = numeratorClose + 1
        val denominatorOpen = slash + 1
        if (slash >= source.length || source[slash] != '/' ||
            denominatorOpen >= source.length || source[denominatorOpen] != '('
        ) continue
        val denominatorClose = matchingClose(source, denominatorOpen) ?: continue
        val numeratorStart = open + 1
        val denominatorStart = denominatorOpen + 1
        val numeratorEmpty = numeratorClose == numeratorStart
        val denominatorEmpty = denominatorClose == denominatorStart

        if (direction > 0 && position == open) return numeratorStart
        if (direction > 0 && position == numeratorClose + 1) return denominatorStart
        if (direction > 0 && numeratorEmpty && position == numeratorStart) return denominatorStart

        if (direction < 0 && position == denominatorStart) {
            return if (numeratorEmpty) numeratorStart else numeratorClose + 1
        }
        if (direction < 0 && position == denominatorClose + 1) return denominatorClose
    }

    return (position + if (direction > 0) 1 else -1).coerceIn(0, source.length)
}

/**
 * Deletes an untouched fraction template or an empty parenthesis pair as a
 * unit. Otherwise Backspace removes exactly the character before the cursor.
 */
internal fun deleteExpressionBefore(source: String, cursor: Int): Pair<String, Int>? {
    val position = cursor.coerceIn(0, source.length)
    if (position == 0) return null

    for (open in source.indices) {
        if (source[open] != '(') continue
        val numeratorClose = matchingClose(source, open) ?: continue
        val slash = numeratorClose + 1
        val denominatorOpen = slash + 1
        if (slash >= source.length || source[slash] != '/' ||
            denominatorOpen >= source.length || source[denominatorOpen] != '('
        ) continue
        val denominatorClose = matchingClose(source, denominatorOpen) ?: continue
        val numeratorEmpty = numeratorClose == open + 1
        val denominatorEmpty = denominatorClose == denominatorOpen + 1
        val atEmptyNumerator = numeratorEmpty && position == numeratorClose + 1
        val atEmptyDenominator = denominatorEmpty && position == denominatorClose + 1
        if (atEmptyNumerator || atEmptyDenominator) {
            return source.removeRange(open, denominatorClose + 1) to open
        }
    }

    // A caret between an automatically paired '(' and ')' removes both.
    if (position < source.length && source[position - 1] == '(' && source[position] == ')') {
        return source.removeRange(position - 1, position + 1) to position - 1
    }

    return source.removeRange(position - 1, position) to position - 1
}

/** An editing action dismisses a stale calculation error without touching the expression. */
internal fun resultAfterExpressionEdit(currentResult: String): String =
    if (currentResult == "Error") "0" else currentResult

private fun matchingClose(source: String, open: Int): Int? {
    if (open !in source.indices || source[open] != '(') return null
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
    return null
}
