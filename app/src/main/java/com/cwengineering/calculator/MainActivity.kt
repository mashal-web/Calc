package com.cwengineering.calculator

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.cwengineering.calculator.ui.CalcTheme
import com.cwengineering.calculator.ui.CalculatorScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = remember { getSharedPreferences("calvora_preferences", MODE_PRIVATE) }
            var darkTheme by rememberSaveable { mutableStateOf(preferences.getBoolean("dark_theme", true)) }
            LaunchedEffect(darkTheme) {
                preferences.edit().putBoolean("dark_theme", darkTheme).apply()
                val transparent = AndroidColor.TRANSPARENT
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) SystemBarStyle.dark(transparent)
                        else SystemBarStyle.light(transparent, transparent),
                    navigationBarStyle = if (darkTheme) SystemBarStyle.dark(transparent)
                        else SystemBarStyle.light(transparent, transparent)
                )
            }
            CalcTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    color = if (darkTheme) Color(0xFF090A0C) else Color(0xFFF2F3F4)
                ) {
                    CalculatorScreen(
                        darkTheme = darkTheme,
                        onThemeChange = { darkTheme = it }
                    )
                }
            }
        }
    }
}
