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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.R
import com.arbdevai.gemasrush.data.Daily
import com.arbdevai.gemasrush.data.Economy
import com.arbdevai.gemasrush.data.Missions
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.data.Rewards
import com.arbdevai.gemasrush.data.Skins
import com.arbdevai.gemasrush.game.Worlds

@Composable
private fun PageColumn(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(GemasCream)
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) { content() }
}

@Composable
private fun PageTitle(iconRes: Int, title: String) {
    Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
        Image(painterResource(iconRes), null, Modifier.size(52.dp))
        Spacer(Modifier.size(8.dp))
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.Black, color = GemasInk)
        Spacer(Modifier.size(8.dp))
        Image(painterResource(R.drawable.ui_star), null, Modifier.size(42.dp))
    }
}

@Composable
fun MissionsScreen(
    progress: Progress,
    onClaimDailyGift: () -> Boolean,
    onClaimDailyMission: (String) -> Boolean,
    onClaimLifetimeMission: (String) -> Boolean,
    onClaimSticker: (String) -> Boolean
) {
    val today = Daily.today()
    val current = Rewards.normalizedForToday(progress, today)
    var message by remember { mutableStateOf("") }
    var celebrate by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        PageColumn {
            PageTitle(R.drawable.ui_target, "Misi Hari Ini")
            CoinBalanceRow(progress)
            DailyGiftCard(current, today) {
                if (onClaimDailyGift()) {
                    message = "Hadiah harian terbuka. +${Rewards.DAILY_GIFT_XP} XP, +${Rewards.DAILY_GIFT_COINS} SC"
                    celebrate = true
                }
            }
            Rewards.dailyMissions.forEach { mission ->
                val value = Rewards.dailyMissionValue(current, mission.id)
                val claimed = mission.id in current.claimedDailyMissions
                val ready = value >= mission.target && !claimed
                val icon = when (mission.id) {
                    "daily_stars50" -> R.drawable.ui_star
                    "daily_kills30" -> Worlds.all[0].enemyRes[0]
                    else -> R.drawable.ui_home
                }
                CuteCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(icon), null, Modifier.size(66.dp))
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(mission.title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = GemasInk)
                            CuteProgress(value.toFloat() / mission.target, Modifier.fillMaxWidth(), 13.dp)
                            Text(
                                "${minOf(value, mission.target)}/${mission.target}",
                                fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(Modifier.size(10.dp))
                        if (ready) {
                            ChunkyButton("Ambil", {
                                if (onClaimDailyMission(mission.id)) {
                                    message = "Misi selesai. +${mission.rewardXp} XP, +${mission.rewardCoins} SC"
                                    celebrate = true
                                }
                            })
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) { IconChip(R.drawable.ui_star, "${mission.rewardXp} XP"); Spacer(Modifier.size(4.dp)); CoinChip(mission.rewardCoins) }
                        }
                    }
                }
            }
            if (message.isNotEmpty()) {
                Text(message, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.Black, color = GemasPinkDark)
            }
            StickerCollection(progress, onClaimSticker) {
                message = it
                celebrate = true
            }
            Text("Misi besar", fontSize = 22.sp, fontWeight = FontWeight.Black, color = GemasInk)
            Missions.all.forEach { mission ->
                val value = progress.missionValue(mission.id)
                val claimed = mission.id in progress.claimedMissions
                val ready = value >= mission.target && !claimed
                CuteCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ui_trophy), null, Modifier.size(54.dp))
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(mission.title, fontWeight = FontWeight.Black, color = GemasInk)
                            CuteProgress(value.toFloat() / mission.target, Modifier.fillMaxWidth(), 11.dp)
                            Text(
                                "${formatScore(minOf(value, mission.target))}/${formatScore(mission.target)}",
                                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(Modifier.size(8.dp))
                        ChunkyButton(
                            text = if (claimed) "Sudah" else "Ambil",
                            onClick = {
                                if (onClaimLifetimeMission(mission.id)) {
                                    message = "Misi besar selesai. +${mission.rewardXp} XP, +${mission.rewardCoins} SC"
                                    celebrate = true
                                }
                            },
                            enabled = ready
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        if (celebrate) ConfettiOverlay(Modifier.fillMaxSize(), progress.reducedMotion)
    }
}

@Composable
private fun DailyGiftCard(progress: Progress, today: String, onClaim: () -> Unit) {
    val claimed = progress.dailyGiftClaimedDate == today
    val ready = Rewards.dailyGiftReady(progress, today)
    CuteCard(containerColor = GemasSoftPink) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BobbingImage(
                R.drawable.ui_gift, "Hadiah harian", Modifier.size(82.dp),
                progress.reducedMotion, wiggle = ready
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Hadiah Harian", fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk)
                Text(
                    when {
                        claimed -> "Sudah dibuka hari ini."
                        ready -> "Main hari ini selesai. Buka hadiahnya."
                        else -> "Main satu ronde untuk membuka."
                    },
                    fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.75f)
                )
                CuteProgress(if (progress.dailyRounds >= 1) 1f else 0f, Modifier.fillMaxWidth(), 12.dp)
            }
            Spacer(Modifier.size(10.dp))
            ChunkyButton(
                text = if (claimed) "Sudah" else "Buka",
                onClick = onClaim,
                enabled = ready,
                reducedMotion = progress.reducedMotion,
                bounce = ready
            )
        }
    }
}

@Composable
fun StickerCollection(
    progress: Progress,
    onClaimSticker: (String) -> Boolean,
    onMessage: (String) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Koleksi Stiker", fontSize = 22.sp, fontWeight = FontWeight.Black, color = GemasInk)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Rewards.stickers.forEach { sticker ->
                val unlocked = progress.level >= sticker.unlockLevel
                val claimed = sticker.id in progress.claimedStickers
                Column(
                    Modifier.weight(1f).shadow(3.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp)).background(Color.White)
                        .clickable(enabled = unlocked && !claimed, role = Role.Button) {
                            if (onClaimSticker(sticker.id)) {
                                onMessage("Stiker ${sticker.name} terkumpul. +${sticker.rewardXp} XP, +${sticker.rewardCoins} SC")
                            }
                        }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painterResource(Worlds.all[sticker.worldIndex].playerRes),
                            sticker.name,
                            Modifier.size(68.dp),
                            colorFilter = if (unlocked) null else ColorFilter.tint(Color(0xFF4A3542))
                        )
                        if (!unlocked) {
                            Image(painterResource(R.drawable.ui_lock), null, Modifier.size(34.dp).align(Alignment.BottomEnd))
                        }
                    }
                    Text(
                        if (unlocked) sticker.name else "Lv ${sticker.unlockLevel}",
                        fontSize = 12.sp, fontWeight = FontWeight.Black,
                        color = GemasInk, textAlign = TextAlign.Center
                    )
                    Text(
                        when {
                            claimed -> "Terkumpul"
                            unlocked -> "Ketuk ambil"
                            else -> "Terkunci"
                        },
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GemasPinkDark
                    )
                }
            }
        }
    }
}

@Composable
fun RewardsScreen(
    progress: Progress,
    onClaimDailyGift: () -> Boolean,
    onClaimSticker: (String) -> Boolean
) {
    val today = Daily.today()
    val current = Rewards.normalizedForToday(progress, today)
    var message by remember { mutableStateOf("") }
    var celebrate by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        PageColumn {
            PageTitle(R.drawable.ui_gift, "Hadiah")
            CoinBalanceRow(progress)
            DailyGiftCard(current, today) {
                if (onClaimDailyGift()) {
                    message = "Hadiah harian terbuka. +${Rewards.DAILY_GIFT_XP} XP, +${Rewards.DAILY_GIFT_COINS} SC"
                    celebrate = true
                }
            }
            CuteCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ui_flame), null, Modifier.size(58.dp))
                        Spacer(Modifier.size(10.dp))
                        Column {
                            Text("Streak ${progress.streakDays} hari", fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk)
                            Text("Main lagi besok biar apinya tetap menyala.", fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.72f))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        repeat(7) { index ->
                            val active = index < minOf(progress.streakDays, 7)
                            Box(
                                Modifier.size(38.dp).clip(CircleShape)
                                    .background(if (active) GemasSoftPink else Color(0xFFF1E7EC)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painterResource(if (active) R.drawable.ui_flame else R.drawable.ui_star),
                                    null, Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
            CuteCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Level ${progress.level}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk)
                        IconChip(R.drawable.ui_trophy, formatScore(progress.bestScore))
                    }
                    CuteProgress(
                        if (progress.xpToNext == 0) 0f else progress.xpInLevel.toFloat() / progress.xpToNext,
                        Modifier.fillMaxWidth(), 15.dp
                    )
                    Text(
                        "${progress.xpInLevel}/${progress.xpToNext} XP ke level berikutnya",
                        fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.72f)
                    )
                    if (progress.topScores.isNotEmpty()) {
                        Text(
                            "Skor terbaik: " + progress.topScores.joinToString(", ") { formatScore(it) },
                            fontWeight = FontWeight.Bold, color = GemasInk
                        )
                    }
                }
            }
            if (message.isNotEmpty()) {
                Text(message, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.Black, color = GemasPinkDark)
            }
            StickerCollection(progress, onClaimSticker) {
                message = it
                celebrate = true
            }
            Spacer(Modifier.height(4.dp))
        }
        if (celebrate) ConfettiOverlay(Modifier.fillMaxSize(), progress.reducedMotion)
    }
}

@Composable
private fun CoinBalanceRow(progress: Progress) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        IconChip(R.drawable.ui_star, "Lv ${progress.level}")
        CoinChip(progress.coins)
        Text(
            "${progress.xpInLevel}/${progress.xpToNext} XP",
            fontWeight = FontWeight.Black, color = GemasPinkDark
        )
    }
}

@Composable
fun CharactersScreen(
    progress: Progress,
    onSelectWorld: (Int) -> Unit,
    onSelectSkin: (String) -> Unit,
    onBuyCharacter: (String) -> Boolean,
    onSelectCharacter: (String) -> Unit,
    onBuyUpgrade: (String) -> Boolean,
    onPlay: () -> Unit
) {
    var segment by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("") }
    PageColumn {
        PageTitle(R.drawable.ui_cat, "Karakter")
        CoinBalanceRow(progress)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color.White).padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("Karakter", "Senjata").forEachIndexed { index, label ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(50))
                        .background(if (segment == index) GemasPink else Color.Transparent)
                        .clickable(role = Role.Button) { segment = index }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label, fontWeight = FontWeight.Black, fontSize = 17.sp,
                        color = if (segment == index) Color.White else GemasInk
                    )
                }
            }
        }
        if (message.isNotEmpty()) {
            Text(
                message, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black, color = GemasPinkDark
            )
        }
        if (segment == 0) {
            Text("Karakter dasar gratis", fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk)
            Worlds.all.forEachIndexed { index, world ->
                val selected = progress.selectedCharacter == "basic" &&
                    progress.selectedWorld.mod(Worlds.all.size) == index
                Box(
                    Modifier.fillMaxWidth().height(170.dp)
                        .shadow(5.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
                        .border(if (selected) 4.dp else 0.dp, GemasPink, RoundedCornerShape(28.dp))
                        .clickable(role = Role.Button) { onSelectWorld(index) }
                ) {
                    Image(painterResource(world.bgRes), world.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    BobbingImage(
                        world.playerRes, "Karakter ${world.name}",
                        Modifier.size(136.dp).align(Alignment.CenterEnd).padding(end = 16.dp),
                        progress.reducedMotion
                    )
                    Column(
                        Modifier.align(Alignment.CenterStart).padding(16.dp)
                            .clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.92f))
                            .padding(13.dp)
                    ) {
                        Text(world.name, fontSize = 19.sp, fontWeight = FontWeight.Black, color = GemasInk)
                        Text(world.tagline, fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.72f))
                        Text(
                            if (selected) "Dipakai" else "Gratis, ketuk pakai",
                            fontWeight = FontWeight.Black, color = GemasPinkDark
                        )
                    }
                }
            }
            Text("Karakter premium SoCute", fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk)
            Economy.premiumCharacters.forEach { def ->
                val owned = def.id in progress.ownedCharacters
                val selected = progress.selectedCharacter == def.id
                val levelOk = progress.level >= def.requiredLevel
                val coinOk = progress.coins >= def.price
                val world = Worlds.all[def.worldIndex]
                Box(
                    Modifier.fillMaxWidth().height(196.dp)
                        .shadow(5.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
                        .border(if (selected) 4.dp else 0.dp, GemasGold, RoundedCornerShape(28.dp))
                ) {
                    Image(painterResource(world.bgRes), def.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    BobbingImage(
                        premiumCharacterRes(def.id) ?: world.playerRes, def.name,
                        Modifier.size(168.dp).align(Alignment.CenterEnd).padding(end = 10.dp),
                        progress.reducedMotion
                    )
                    Column(
                        Modifier.align(Alignment.CenterStart).padding(14.dp)
                            .clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.94f))
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(def.name, fontSize = 19.sp, fontWeight = FontWeight.Black, color = GemasInk)
                        Text(world.name, fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.72f))
                        CoinChip(def.price)
                        Text(
                            when {
                                selected -> "Sedang dipakai"
                                owned -> "Sudah punya"
                                !levelOk -> "Butuh Level ${def.requiredLevel}"
                                !coinOk -> "SC kurang ${def.price - progress.coins}"
                                else -> "Siap dibeli"
                            },
                            fontWeight = FontWeight.Black, color = GemasPinkDark
                        )
                        ChunkyButton(
                            text = when {
                                selected -> "Dipakai"
                                owned -> "Pakai"
                                else -> "Beli"
                            },
                            onClick = {
                                if (owned) {
                                    onSelectCharacter(def.id)
                                    message = "${def.name} dipakai."
                                } else if (onBuyCharacter(def.id)) {
                                    message = "${def.name} terbeli dan dipakai."
                                } else {
                                    message = if (!levelOk) "Butuh Level ${def.requiredLevel}."
                                        else "SoCute Coin belum cukup."
                                }
                            },
                            enabled = !selected && (owned || (levelOk && coinOk))
                        )
                    }
                }
            }
            ChunkyButton(
                "MAIN DARI ${Worlds.all[progress.selectedWorld.mod(Worlds.all.size)].name.uppercase()}",
                onPlay,
                Modifier.fillMaxWidth(),
                reducedMotion = progress.reducedMotion,
                bounce = true
            )
            Text("Jejak dan aura", fontSize = 22.sp, fontWeight = FontWeight.Black, color = GemasInk)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Skins.all.forEach { skin ->
                    val unlocked = progress.level >= skin.unlockLevel
                    val selected = progress.selectedSkin == skin.id
                    Column(
                        Modifier.weight(1f).shadow(3.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp)).background(Color.White)
                            .border(if (selected) 3.dp else 1.dp, if (selected) GemasPink else Color(0xFFE8DDE3), RoundedCornerShape(22.dp))
                            .clickable(enabled = unlocked, role = Role.Button) { onSelectSkin(skin.id) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(42.dp).clip(CircleShape)
                                .background(Color(skin.color).copy(alpha = if (unlocked) 1f else 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) Image(painterResource(R.drawable.ui_lock), null, Modifier.size(26.dp))
                        }
                        Text(skin.name.removePrefix("Jejak "), fontSize = 12.sp, fontWeight = FontWeight.Black, color = GemasInk)
                        Text(
                            if (selected) "Dipakai" else "Lv ${skin.unlockLevel}",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GemasPinkDark
                        )
                    }
                }
            }
        } else {
            Text(
                "Upgrade permanen, combo tetap bonus sementara.",
                fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.75f)
            )
            Economy.upgrades.forEach { def ->
                val level = Economy.upgradeLevel(progress, def.id)
                val maxed = level >= Economy.MAX_UPGRADE_LEVEL
                val price = if (maxed) 0 else def.prices[level]
                val required = if (maxed) progress.level else def.requiredLevels[level]
                val levelOk = progress.level >= required
                val coinOk = progress.coins >= price
                val icon = when (def.id) {
                    "power" -> Worlds.all[0].bulletRes
                    "fire_rate" -> R.drawable.ui_flame
                    "branch" -> R.drawable.ui_star
                    else -> R.drawable.power_magnet
                }
                CuteCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(icon), null, Modifier.size(62.dp))
                            Spacer(Modifier.size(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(def.name, fontSize = 18.sp, fontWeight = FontWeight.Black, color = GemasInk)
                                Text(def.description, fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.72f))
                            }
                            Text(
                                if (maxed) "MAX" else "Lv $level/5",
                                fontWeight = FontWeight.Black, color = GemasPinkDark
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(5) { index ->
                                Box(
                                    Modifier.weight(1f).height(11.dp).clip(RoundedCornerShape(50))
                                        .background(if (index < level) GemasPink else Color(0xFFF0E2E9))
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically
                        ) {
                            Column {
                                if (!maxed) CoinChip(price)
                                Text(
                                    when {
                                        maxed -> "Sudah maksimal"
                                        !levelOk -> "Butuh Level $required"
                                        !coinOk -> "SC kurang ${price - progress.coins}"
                                        level == 0 -> "Siap dibeli"
                                        else -> "Siap upgrade"
                                    },
                                    fontWeight = FontWeight.Black, color = GemasInk.copy(alpha = 0.72f)
                                )
                            }
                            ChunkyButton(
                                text = when {
                                    maxed -> "MAX"
                                    level == 0 -> "Beli"
                                    else -> "Upgrade"
                                },
                                onClick = {
                                    if (onBuyUpgrade(def.id)) {
                                        message = "${def.name} naik ke Lv ${level + 1}."
                                    } else {
                                        message = if (!levelOk) "Butuh Level $required."
                                            else "SoCute Coin belum cukup."
                                    }
                                },
                                enabled = !maxed && levelOk && coinOk
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
