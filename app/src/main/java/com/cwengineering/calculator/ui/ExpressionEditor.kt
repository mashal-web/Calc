package com.cwengineering.calculator.ui

/**
 * Moves the editing cursor through a textbook fraction without forcing the user
 * to cross the fraction's closing bracket, slash and opening bracket manually.
 */
internal fun moveExpressionCursor(source: String, cursor: Int, direction: Int): Int {
    val position = cursor.coerceIn(0, source.length)
    if (direction == 0) return position

    for (open in source.indices) {
        if (source[open] != '(') continue
        val numeratorClose = matchingClose(source, open) ?: continue
        val denominatorOpen = numeratorClose + 2
        if (numeratorClose + 1 >= source.length ||
            source[numeratorClose + 1] != '/' ||
            denominatorOpen >= source.length ||
            source[denominatorOpen] != '('
        ) continue
        val denominatorClose = matchingClose(source, denominatorOpen) ?: continue
        val numeratorStart = open + 1
        val denominatorStart = denominatorOpen + 1

        if (direction > 0 && position == numeratorClose + 1) return denominatorStart
        if (direction < 0 && position == denominatorStart) return numeratorClose + 1
        // Skip the structural characters when navigating from outside the fraction.
        if (direction > 0 && position == open) return numeratorStart
        if (direction < 0 && position == denominatorClose + 1) return denominatorClose
    }
    return (position + if (direction > 0) 1 else -1).coerceIn(0, source.length)
}

/**
 * Removes a whole untouched fraction template when Backspace is pressed at
 * either empty numerator/denominator boundary; otherwise removes one character.
 */
internal fun deleteExpressionBefore(source: String, cursor: Int): Pair<String, Int>? {
    val position = cursor.coerceIn(0, source.length)
    if (position == 0) return null

    for (open in source.indices) {
        if (source[open] != '(') continue
        val numeratorClose = matchingClose(source, open) ?: continue
        val denominatorOpen = numeratorClose + 2
        if (numeratorClose + 1 >= source.length ||
            source[numeratorClose + 1] != '/' ||
            denominatorOpen >= source.length ||
            source[denominatorOpen] != '('
        ) continue
        val denominatorClose = matchingClose(source, denominatorOpen) ?: continue
        val numeratorEmpty = numeratorClose == open + 1
        val denominatorEmpty = denominatorClose == denominatorOpen + 1
        val atEmptyNumerator = numeratorEmpty && position == numeratorClose + 1
        val atEmptyDenominator = denominatorEmpty && position == denominatorClose + 1
        if (atEmptyNumerator || atEmptyDenominator) {
            val updated = source.removeRange(open, denominatorClose + 1)
            return updated to open
        }
    }

    return source.removeRange(position - 1, position) to position - 1
}

private fun matchingClose(source: String, open: Int): Int? {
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
