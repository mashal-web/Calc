package com.cwengineering.calculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF10172A)
val Panel = Color(0xFF19233A)
val PanelRaised = Color(0xFF24314B)
val Cyan = Color(0xFF46D7F5)
val Violet = Color(0xFF9B8CFF)
val Amber = Color(0xFFFFC66D)
val Teal = Color(0xFF55D6BE)
val TextPrimary = Color(0xFFF4F7FF)
val TextMuted = Color(0xFF9EABC3)
val Danger = Color(0xFFFF7185)

@Composable
fun CalcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan, secondary = Violet, tertiary = Amber,
            background = Ink, surface = Panel, onPrimary = Ink,
            onSecondary = Ink, onBackground = TextPrimary, onSurface = TextPrimary,
            error = Danger
        ),
        content = content
    )
}
