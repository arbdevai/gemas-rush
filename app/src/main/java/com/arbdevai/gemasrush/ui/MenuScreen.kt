package com.arbdevai.gemasrush.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.BuildConfig
import com.arbdevai.gemasrush.R
import com.arbdevai.gemasrush.data.Daily
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.data.Rewards
import com.arbdevai.gemasrush.game.Worlds
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun MenuScreen(
    progress: Progress,
    onPlay: () -> Unit,
    onSelectWorld: (Int) -> Unit,
    onOpenTab: (GemasTab) -> Unit,
    extraPanels: @Composable () -> Unit
) {
    val selectedWorld = progress.selectedWorld.mod(Worlds.all.size)
    val pagerState = rememberPagerState(initialPage = selectedWorld, pageCount = { Worlds.all.size })
    val currentSelectedWorld by rememberUpdatedState(selectedWorld)
    val currentOnSelectWorld by rememberUpdatedState(onSelectWorld)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.distinctUntilChanged()
            .collect { page -> if (page != currentSelectedWorld) currentOnSelectWorld(page) }
    }
    LaunchedEffect(selectedWorld) {
        if (pagerState.currentPage != selectedWorld && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(selectedWorld)
        }
    }
    val giftReady = Rewards.dailyGiftReady(progress, Daily.today())

    Column(
        modifier = Modifier.fillMaxSize().background(GemasCream)
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            IconChip(R.drawable.ui_star, "Lv ${progress.level}")
            CoinChip(progress.coins)
            IconChip(R.drawable.ui_trophy, formatScore(progress.bestScore))
            IconChip(R.drawable.ui_flame, "${progress.streakDays}")
        }
        Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("GEMAS", fontSize = 42.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, color = GemasInk)
                Text("RUSH", fontSize = 42.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, color = GemasPinkDark)
            }
            BobbingImage(R.drawable.ui_star, null, Modifier.size(72.dp), progress.reducedMotion)
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Level ${progress.level}", fontWeight = FontWeight.Black, color = GemasInk)
                Text(
                    "${progress.xpInLevel}/${progress.xpToNext} XP",
                    fontWeight = FontWeight.Black, color = GemasPinkDark
                )
            }
            CuteProgress(
                if (progress.xpToNext == 0) 0f else progress.xpInLevel.toFloat() / progress.xpToNext,
                Modifier.fillMaxWidth(), 14.dp
            )
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 26.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth().height(300.dp)
        ) { page ->
            val world = Worlds.all[page]
            Box(
                Modifier.fillMaxSize().shadow(6.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp)).clickable(role = Role.Button) { onSelectWorld(page) }
            ) {
                Image(painterResource(world.bgRes), world.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Image(painterResource(world.enemyRes[0]), null, Modifier.size(76.dp).align(Alignment.TopStart).padding(12.dp))
                Image(painterResource(world.collectGoldRes), null, Modifier.size(70.dp).align(Alignment.TopEnd).padding(12.dp))
                BobbingImage(
                    premiumCharacterRes(progress.selectedCharacter)
                        ?.takeIf {
                            com.arbdevai.gemasrush.data.Economy.premiumCharacters
                                .firstOrNull { def -> def.id == progress.selectedCharacter }
                                ?.worldIndex == page
                        } ?: world.playerRes,
                    "Karakter ${world.name}",
                    Modifier.size(190.dp).align(Alignment.BottomCenter).padding(bottom = 42.dp),
                    progress.reducedMotion
                )
                Column(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.94f))
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(world.name, fontSize = 19.sp, fontWeight = FontWeight.Black, color = GemasInk)
                    Text(
                        if (page == selectedWorld) "Mulai dari sini" else "Geser untuk pilih",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GemasPinkDark
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.Center) {
            Worlds.all.indices.forEach { index ->
                Box(
                    Modifier.padding(horizontal = 4.dp)
                        .size(if (index == pagerState.currentPage) 12.dp else 9.dp)
                        .clip(CircleShape)
                        .background(if (index == pagerState.currentPage) GemasPink else Color(0xFFD8CBD2))
                        .clickable(role = Role.Button) { onSelectWorld(index) }
                )
            }
        }

        Box(
            Modifier.fillMaxWidth().height(76.dp).shadow(9.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50)).background(GemasPink)
                .clickable(role = Role.Button, onClick = onPlay),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Color.White), Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, null, tint = GemasPinkDark, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.size(12.dp))
                Text("MAIN", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
        }
        Text(
            "Mulai di ${Worlds.all[selectedWorld].name}. Geser satu jari, tembak otomatis.",
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold, color = GemasInk
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HomeTile(R.drawable.ui_gift, "Hadiah", giftReady, progress.reducedMotion, Modifier.weight(1f)) {
                onOpenTab(GemasTab.REWARDS)
            }
            HomeTile(R.drawable.ui_target, "Misi", false, progress.reducedMotion, Modifier.weight(1f)) {
                onOpenTab(GemasTab.MISSIONS)
            }
            HomeTile(R.drawable.ui_cat, "Karakter", false, progress.reducedMotion, Modifier.weight(1f)) {
                onOpenTab(GemasTab.CHARACTERS)
            }
        }
        LegendCard()
        extraPanels()
        Text(
            "Versi ${BuildConfig.VERSION_NAME}", Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center, fontSize = 13.sp, color = GemasInk.copy(alpha = 0.65f)
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun HomeTile(
    iconRes: Int, label: String, badge: Boolean, reducedMotion: Boolean,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier.height(112.dp).shadow(4.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp)).background(Color.White)
            .clickable(role = Role.Button, onClick = onClick).padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BobbingImage(iconRes, label, Modifier.size(64.dp), reducedMotion, wiggle = badge)
            Text(label, fontWeight = FontWeight.Black, fontSize = 16.sp, color = GemasInk)
        }
        if (badge) {
            Box(Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Color(0xFFE53935)))
        }
    }
}

@Composable
private fun LegendCard() {
    CuteCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Cara bedainnya", fontWeight = FontWeight.Black, fontSize = 19.sp, color = GemasInk)
            LegendRow(Worlds.all[0].collectGoldRes, "Emas berkilau: ambil")
            LegendRow(Worlds.all[0].enemyRes[0], "Merah berduri galak: hindari atau tembak")
            LegendRow(R.drawable.power_shield, "Kapsul biru: power-up, ambil")
        }
    }
}

@Composable
private fun LegendRow(res: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(res), null, Modifier.size(46.dp))
        Spacer(Modifier.size(10.dp))
        Text(text, fontWeight = FontWeight.Bold, color = GemasInk)
    }
}
