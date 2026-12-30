package com.arbdevai.gemasrush.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.data.Progress

@Composable
fun ExtraPanels(
    progress: Progress,
    lastScore: Int?,
    lastXpGain: Int,
    onImportProgress: (Progress) -> Unit
) {
    if (lastScore != null) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE3EF)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("Ronde terakhir", fontWeight = FontWeight.Black, fontSize = 17.sp)
                Text("Skor $lastScore, dapat $lastXpGain XP. Sedikit lagi rekor ${progress.bestScore}.")
            }
        }
    }
    TransferPanel(progress, onImportProgress)
    UpdatePanel()
}
