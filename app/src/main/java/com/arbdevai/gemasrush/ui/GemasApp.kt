package com.arbdevai.gemasrush.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.BuildConfig

@Composable
fun GemasApp() {
    Scaffold { inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("GEMAS RUSH", fontSize = 40.sp, fontWeight = FontWeight.Black)
            Text(
                "Tiga dunia bergantian. Emas ambil, merah berduri hindari.",
                style = MaterialTheme.typography.bodyLarge
            )
            Text("Versi ${BuildConfig.VERSION_NAME}")
        }
    }
}
