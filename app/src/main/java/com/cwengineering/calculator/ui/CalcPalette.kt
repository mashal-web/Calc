package com.cwengineering.calculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
fun CalcTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Cyan, secondary = Violet, tertiary = Amber,
            background = Ink, surface = Panel, onPrimary = Ink,
            onSecondary = Ink, onBackground = TextPrimary, onSurface = TextPrimary,
            error = Danger
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF087F78), secondary = Color(0xFF6546B5),
            tertiary = Color(0xFF986000), background = Color(0xFFF1F3F7),
            surface = Color.White, onPrimary = Color.White,
            onSecondary = Color.White, onBackground = Color(0xFF172033),
            onSurface = Color(0xFF172033), error = Color(0xFFB52D68)
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
