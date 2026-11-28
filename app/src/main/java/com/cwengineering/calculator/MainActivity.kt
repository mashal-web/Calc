package com.cwengineering.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.cwengineering.calculator.ui.CalcTheme
import com.cwengineering.calculator.ui.CalculatorScreen
import com.cwengineering.calculator.ui.Ink

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 23, 42)
        window.navigationBarColor = android.graphics.Color.rgb(16, 23, 42)
        setContent {
            CalcTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
                    CalculatorScreen()
                }
            }
        }
    }
}
