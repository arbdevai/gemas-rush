package com.arbdevai.gemasrush.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.data.Progress

@Composable
fun ExtraPanels(
    progress: Progress,
    lastScore: Int?,
    lastXpGain: Int,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onImportProgress: (Progress) -> Unit
) {
    if (lastScore != null) {
        CuteCard(containerColor = GemasSoftPink) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ronde terakhir", fontWeight = FontWeight.Black, fontSize = 19.sp, color = GemasInk)
                Text(
                    "Skor ${formatScore(lastScore)}, dapat $lastXpGain XP. Rekor ${formatScore(progress.bestScore)}.",
                    fontWeight = FontWeight.Bold, color = GemasInk
                )
            }
        }
    }
    CuteCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Pengaturan", fontWeight = FontWeight.Black, fontSize = 19.sp, color = GemasInk)
            SettingRow("Suara", progress.soundOn, onToggleSound)
            SettingRow("Getar", progress.vibrateOn, onToggleVibrate)
            SettingRow("Kurangi gerakan", progress.reducedMotion, onToggleReducedMotion)
        }
    }
    TransferPanel(progress, onImportProgress)
    UpdatePanel()
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, fontWeight = FontWeight.Bold, color = GemasInk)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
