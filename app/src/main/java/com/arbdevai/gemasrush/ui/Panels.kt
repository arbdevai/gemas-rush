package com.arbdevai.gemasrush.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.BuildConfig
import com.arbdevai.gemasrush.core.Transfer
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.update.ReleaseInfo
import com.arbdevai.gemasrush.update.Updater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TransferPanel(progress: Progress, onImport: (Progress) -> Unit) {
    val context = LocalContext.current
    var importCode by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Progress?>(null) }
    val myCode = remember(progress) { Transfer.encode(progress) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Pindah progres", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Text("Kode ini berisi rekor, XP, misi, dan skin kamu. Simpan atau tempel di HP lain.")
            OutlinedTextField(
                value = myCode, onValueChange = {}, readOnly = true,
                modifier = Modifier.fillMaxWidth(), maxLines = 3,
                label = { Text("Kode progres saya") }
            )
            Button(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Kode progres GEMAS RUSH", myCode))
                message = "Kode tersalin."
            }) { Text("Salin kode") }
            OutlinedTextField(
                value = importCode, onValueChange = { importCode = it },
                modifier = Modifier.fillMaxWidth(), maxLines = 3,
                label = { Text("Tempel kode dari versi web / HP lain") }
            )
            Button(onClick = {
                try {
                    val imported = Transfer.decode(importCode)
                    if (progress.xp > imported.xp || progress.bestScore > imported.bestScore) {
                        pending = imported
                    } else {
                        onImport(imported)
                        message = "Progres berhasil diimpor."
                    }
                } catch (e: Exception) {
                    message = e.message ?: "Kode tidak valid."
                }
            }) { Text("Impor progres") }
            if (message.isNotEmpty()) Text(message)
        }
    }

    val p = pending
    if (p != null) {
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Timpa progres sekarang?") },
            text = {
                Text(
                    "Progres di HP ini lebih tinggi (Level ${progress.level}, rekor ${progress.bestScore}) " +
                        "daripada kode impor (Level ${p.level}, rekor ${p.bestScore}). Lanjut menimpa?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onImport(p)
                    pending = null
                    message = "Progres berhasil diimpor."
                }) { Text("Timpa") }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun UpdatePanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Versi sekarang ${BuildConfig.VERSION_NAME}") }
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var progressPct by remember { mutableIntStateOf(-1) }
    var busy by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Pembaruan", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Text(status)
            if (progressPct in 0..100) {
                LinearProgressIndicator(
                    progress = { progressPct / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(enabled = !busy, onClick = {
                    busy = true
                    status = "Memeriksa pembaruan..."
                    scope.launch {
                        try {
                            val info = withContext(Dispatchers.IO) { Updater.checkLatest() }
                            release = info
                            status = if (info == null) "Sudah versi terbaru."
                                else "Ada versi ${info.version}. Tekan Unduh dan pasang."
                        } catch (e: Exception) {
                            status = "Gagal memeriksa: ${e.message}"
                        }
                        busy = false
                    }
                }) { Text("Periksa update") }
                val info = release
                if (info != null) {
                    Button(enabled = !busy, onClick = {
                        busy = true
                        progressPct = 0
                        status = "Mengunduh versi ${info.version}..."
                        scope.launch {
                            try {
                                val file = withContext(Dispatchers.IO) {
                                    Updater.download(context, info) { pct ->
                                        progressPct = pct
                                    }
                                }
                                status = "Unduhan valid. Membuka pemasang..."
                                Updater.install(context, file)
                            } catch (e: Exception) {
                                status = "Gagal: ${e.message}"
                            }
                            progressPct = -1
                            busy = false
                        }
                    }) { Text("Unduh dan pasang") }
                }
            }
        }
    }
}
