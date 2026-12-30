package com.arbdevai.gemasrush

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arbdevai.gemasrush.ui.GemasApp
import com.arbdevai.gemasrush.ui.theme.GemasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GemasTheme {
                GemasApp()
            }
        }
    }
}
