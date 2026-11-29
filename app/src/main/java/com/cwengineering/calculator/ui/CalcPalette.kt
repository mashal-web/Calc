package com.cwengineering.calculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF090A0C)
val Panel = Color(0xFF191B1F)
val PanelRaised = Color(0xFF292C32)
val Cyan = Color(0xFFE3E5E8)
val Violet = Color(0xFFBFC4CB)
val Amber = Color(0xFFB8BDC5)
val Teal = Color(0xFFD5D8DC)
val TextPrimary = Color(0xFFF3F4F5)
val TextMuted = Color(0xFFA3A8B0)
val Danger = Color(0xFF9A9FA7)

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
            primary = Color(0xFF25282D), secondary = Color(0xFF555B63),
            tertiary = Color(0xFF666C74), background = Color(0xFFF2F3F4),
            surface = Color.White, onPrimary = Color.White,
            onSecondary = Color.White, onBackground = Color(0xFF191B1F),
            onSurface = Color(0xFF191B1F), error = Color(0xFF656B73)
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
