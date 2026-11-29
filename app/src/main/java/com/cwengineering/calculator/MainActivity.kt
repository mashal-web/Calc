package com.cwengineering.calculator

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
            var darkTheme by rememberSaveable { mutableStateOf(true) }
            val systemBarColor = if (darkTheme) android.graphics.Color.rgb(9, 10, 12) else android.graphics.Color.rgb(242, 243, 244)
            window.statusBarColor = systemBarColor
            window.navigationBarColor = systemBarColor
            window.decorView.systemUiVisibility = if (darkTheme) 0 else
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

            CalcTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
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
