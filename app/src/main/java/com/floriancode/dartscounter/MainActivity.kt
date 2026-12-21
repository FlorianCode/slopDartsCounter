package com.floriancode.dartscounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.floriancode.dartscounter.ui.DartsApp
import com.floriancode.dartscounter.ui.DartsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DartsTheme {
                DartsApp()
            }
        }
    }
}
