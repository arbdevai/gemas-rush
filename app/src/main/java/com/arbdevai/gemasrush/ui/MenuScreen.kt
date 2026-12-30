package com.arbdevai.gemasrush.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.BuildConfig
import com.arbdevai.gemasrush.data.Daily
import com.arbdevai.gemasrush.data.Missions
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.data.Skins
import com.arbdevai.gemasrush.game.Worlds
import kotlinx.coroutines.delay

@Composable
fun MenuScreen(
    progress: Progress,
    onPlay: () -> Unit,
    onSelectSkin: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onClaimMission: (String) -> Unit,
    extraPanels: @Composable () -> Unit
) {
    var worldIndex by remember { mutableIntStateOf(progress.nextWorld.mod(Worlds.all.size)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2600)
            worldIndex = (worldIndex + 1) % Worlds.all.size
        }
    }
    val world = Worlds.all[worldIndex]
    val startWorld = Worlds.all[progress.nextWorld.mod(Worlds.all.size)]
    val dailyTarget = Daily.targetFor(Daily.today())
    val dailyDone = progress.dailyDate == Daily.today() && progress.dailyDone

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text("GEMAS RUSH", fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("Tiga dunia bergantian tiap 25 detik", style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Level ${progress.level}", fontWeight = FontWeight.Bold)
                Text("Rekor ${progress.bestScore}", style = MaterialTheme.typography.bodyMedium)
                Text("Streak ${progress.streakDays} hari", style = MaterialTheme.typography.bodyMedium)
            }
        }
        LinearProgressIndicator(
            progress = { if (progress.xpToNext == 0) 0f else progress.xpInLevel.toFloat() / progress.xpToNext },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
        )

        Box(
            Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(24.dp))
        ) {
            Image(
                painterResource(world.bgRes), contentDescription = world.name,
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
            Image(
                painterResource(world.playerRes), contentDescription = "Karakter ${world.name}",
                modifier = Modifier.size(190.dp).align(Alignment.BottomCenter).padding(bottom = 18.dp)
            )
            Image(
                painterResource(world.enemyRes[0]), contentDescription = "Musuh",
                modifier = Modifier.size(86.dp).align(Alignment.TopStart).padding(14.dp)
            )
            Image(
                painterResource(world.collectGoldRes), contentDescription = "Koleksi emas",
                modifier = Modifier.size(72.dp).align(Alignment.TopEnd).padding(14.dp)
            )
            Text(
                world.name,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                    .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.88f))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                fontWeight = FontWeight.Black, fontSize = 18.sp
            )
        }
        Text(world.tagline, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

        Button(
            onClick = onPlay,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6FA5))
        ) {
            Text("MULAI MAIN", fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
        Text(
            "Ronde ini mulai di ${startWorld.name}. Geser satu jari, tembak otomatis.",
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )

        LegendCard()
        DailyCard(dailyTarget, dailyDone)
        MissionsCard(progress, onClaimMission)
        SkinsCard(progress, onSelectSkin)
        SettingsCard(progress, onToggleSound, onToggleVibrate)
        extraPanels()
        Text(
            "Versi ${BuildConfig.VERSION_NAME}",
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LegendCard() {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Cara bedainnya", fontWeight = FontWeight.Black, fontSize = 17.sp)
            LegendRow(Worlds.all[0].collectGoldRes, "Emas berkilau: ambil")
            LegendRow(Worlds.all[0].enemyRes[0], "Merah berduri galak: hindari atau tembak")
            LegendRow(com.arbdevai.gemasrush.R.drawable.power_shield, "Kapsul biru: power-up, ambil")
        }
    }
}

@Composable
private fun LegendRow(res: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(res), contentDescription = null, modifier = Modifier.size(44.dp))
        Spacer(Modifier.size(10.dp))
        Text(text)
    }
}

@Composable
private fun DailyCard(target: Int, done: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text("Tantangan hari ini", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Text(if (done) "Selesai. Bonus XP sudah masuk." else "Capai skor $target dalam satu ronde, bonus 30 XP.")
        }
    }
}

@Composable
private fun MissionsCard(progress: Progress, onClaim: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Misi", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Missions.all.forEach { m ->
                val value = progress.missionValue(m.id)
                val claimed = m.id in progress.claimedMissions
                val ready = value >= m.target && !claimed
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${minOf(value, m.target)}/${m.target} - hadiah ${m.rewardXp} XP",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(onClick = { onClaim(m.id) }, enabled = ready) {
                        Text(if (claimed) "Diambil" else "Ambil")
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinsCard(progress: Progress, onSelect: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Jejak dan aura", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Skins.all.forEach { skin ->
                    val unlocked = progress.level >= skin.unlockLevel
                    val selected = progress.selectedSkin == skin.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp))
                            .border(
                                if (selected) 3.dp else 1.dp,
                                if (selected) Color(0xFFFF6FA5) else Color.LightGray,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = unlocked) { onSelect(skin.id) }
                            .padding(8.dp)
                    ) {
                        Box(
                            Modifier.size(34.dp).clip(RoundedCornerShape(50))
                                .background(Color(skin.color).copy(alpha = if (unlocked) 1f else 0.25f))
                        )
                        Text(skin.name.removePrefix("Jejak "), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(if (unlocked) "Lv ${skin.unlockLevel}" else "Kunci Lv ${skin.unlockLevel}", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(progress: Progress, onSound: (Boolean) -> Unit, onVibrate: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Pengaturan", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Suara")
                Switch(checked = progress.soundOn, onCheckedChange = onSound)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Getar")
                Switch(checked = progress.vibrateOn, onCheckedChange = onVibrate)
            }
            if (progress.topScores.isNotEmpty()) {
                Text("Skor terbaik: " + progress.topScores.joinToString(", "))
            }
        }
    }
}
