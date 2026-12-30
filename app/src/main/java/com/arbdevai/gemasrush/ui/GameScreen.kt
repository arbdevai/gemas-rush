package com.arbdevai.gemasrush.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.R
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.data.RunResult
import com.arbdevai.gemasrush.data.RunReward
import com.arbdevai.gemasrush.data.Skins
import com.arbdevai.gemasrush.game.Assets
import com.arbdevai.gemasrush.game.BannerKind
import com.arbdevai.gemasrush.game.Engine
import com.arbdevai.gemasrush.game.EngineUpgrades
import com.arbdevai.gemasrush.game.HudPublisher
import com.arbdevai.gemasrush.game.HudState
import com.arbdevai.gemasrush.game.Renderer
import com.arbdevai.gemasrush.game.SoundFx
import com.arbdevai.gemasrush.game.Worlds
import kotlin.math.sin

@Composable
fun GameScreen(
    progress: Progress,
    previewRun: (RunResult) -> RunReward,
    startWorld: Int,
    skinId: String,
    soundOn: Boolean,
    vibrateOn: Boolean,
    reducedMotion: Boolean,
    bestScore: Int,
    onFinish: (RunResult, Boolean) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var round by remember { mutableIntStateOf(0) }
    var roundStartWorld by remember { mutableIntStateOf(startWorld) }
    val engine = remember(round) {
        Engine(
            roundStartWorld,
            upgrades = EngineUpgrades(
                power = progress.upgradePower,
                fireRate = progress.upgradeFireRate,
                branch = progress.upgradeBranch,
                magnet = progress.upgradeMagnet
            )
        )
    }
    val renderer = remember { Renderer(Assets(context.applicationContext)) }
    val sound = remember(soundOn, vibrateOn) { SoundFx(context, soundOn, vibrateOn) }
    DisposableEffect(sound) { onDispose { sound.release() } }

    var paused by remember(round) { mutableStateOf(false) }
    var finished by remember(round) { mutableStateOf(false) }
    var frame by remember(round) { mutableIntStateOf(0) }
    var target by remember(round) { mutableStateOf<Offset?>(null) }
    var touched by remember(round) { mutableStateOf(false) }
    var viewW by remember { mutableFloatStateOf(1f) }
    var lastLives by remember(round) { mutableIntStateOf(engine.lives) }
    var lastFever by remember(round) { mutableIntStateOf(engine.feverCount) }
    var lastWorld by remember(round) { mutableIntStateOf(engine.worldIndex) }
    var lastStars by remember(round) { mutableIntStateOf(0) }
    val hudPublisher = remember(round) { HudPublisher(engine) }
    val hud by hudPublisher.state.collectAsState()

    BackHandler { if (!finished) paused = !paused else onExit() }

    LaunchedEffect(round) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L && !paused && !finished) {
                    val dt = (now - last) / 1_000_000_000f
                    val scale = viewW / engine.width
                    val currentTarget = target
                    engine.update(
                        dt,
                        currentTarget?.let { pos -> pos.x / scale },
                        currentTarget?.let { pos -> pos.y / scale - 15f }
                    )
                    if (engine.lives < lastLives) { lastLives = engine.lives; sound.hurt() }
                    if (engine.feverCount > lastFever) { lastFever = engine.feverCount; sound.fever() }
                    if (engine.worldIndex != lastWorld) { lastWorld = engine.worldIndex; sound.world() }
                    if (engine.stars > lastStars) { lastStars = engine.stars; sound.pickup() }
                    if (engine.gameOver) finished = true
                    hudPublisher.publish(engine)
                    frame++
                }
                last = now
            }
        }
    }

    Box(Modifier.fillMaxSize().background(GemasCream)) {
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(round) {
                    detectDragGestures(
                        onDragStart = { target = it; touched = true },
                        onDrag = { change, _ -> target = change.position; touched = true; change.consume() },
                        onDragEnd = {},
                        onDragCancel = {}
                    )
                }
                .pointerInput(round) {
                    detectTapGestures(onPress = { target = it; touched = true; tryAwaitRelease() })
                }
        ) {
            viewW = size.width
            engine.height = engine.width * size.height / size.width
            @Suppress("UNUSED_EXPRESSION") frame
            renderer.draw(
                drawContext.canvas.nativeCanvas, engine,
                Skins.byId(skinId).color, size.width, size.height,
                premiumCharacterRes(progress.selectedCharacter)
            )
        }

        GameHud(
            hud = hud,
            paused = paused,
            reducedMotion = reducedMotion,
            onPause = { if (!finished) paused = !paused }
        )

        if (!touched && hud.timeTenths < 40 && !paused && !finished) {
            DragHint(reducedMotion, Modifier.align(Alignment.BottomCenter).padding(bottom = 92.dp))
        }

        if (paused && !finished) {
            PauseOverlay(Worlds.all[hud.worldIndex].name, hud.wave, { paused = false }, onExit)
        }
        if (finished) {
            RewardOverlay(
                engine = engine,
                progress = progress,
                reward = previewRun(engine.toRunResult()),
                bestScore = bestScore,
                reducedMotion = reducedMotion,
                onMenu = {
                    onFinish(engine.toRunResult(), false)
                },
                onReplay = {
                    val result = engine.toRunResult()
                    roundStartWorld = engine.nextWorld
                    onFinish(result, true)
                    round++
                }
            )
        }
    }
}

private fun Engine.toRunResult(): RunResult = RunResult(
    score = score.toInt(),
    stars = stars,
    kills = kills,
    nearMiss = nearMiss,
    fever = feverCount,
    nextWorld = nextWorld,
    worldsMask = visitedWorldsMask
)

@Composable
private fun GameHud(hud: HudState, paused: Boolean, reducedMotion: Boolean, onPause: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "comboPulse")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Restart),
        label = "comboPhase"
    )
    val comboActive = hud.combo > 0 || hud.fever
    val comboScale = if (reducedMotion || !comboActive) 1f else 1f + sin(phase) * 0.04f

    Column(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Row(
                Modifier.shadow(3.dp, RoundedCornerShape(50)).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.92f)).padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repeat(5) { index ->
                    if (index < maxOf(hud.lives, 3)) {
                        Image(
                            painterResource(R.drawable.ui_heart),
                            contentDescription = if (index < hud.lives) "Nyawa" else "Nyawa habis",
                            modifier = Modifier.size(27.dp).alpha(if (index < hud.lives) 1f else 0.22f),
                            colorFilter = if (index < hud.lives) null else ColorFilter.tint(Color.Gray)
                        )
                    }
                }
            }
            IconChip(R.drawable.ui_star, formatScore(hud.score))
            Box(
                Modifier.size(50.dp).shadow(4.dp, CircleShape).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f))
                    .clickable(role = Role.Button, onClick = onPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (paused) "Lanjut" else "Jeda",
                    tint = GemasInk,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            if (comboActive) {
                Row(
                    Modifier.graphicsLayer { scaleX = comboScale; scaleY = comboScale },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(R.drawable.ui_flame), null, Modifier.size(34.dp))
                    Text(
                        if (hud.fever) "FEVER x2" else "x${hud.combo}",
                        fontWeight = FontWeight.Black, fontSize = 16.sp, color = GemasInk,
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.9f)).padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.size(7.dp))
                    Box(
                        Modifier.width(118.dp).height(9.dp).clip(RoundedCornerShape(50))
                            .background(Color(0xFF3A2430).copy(alpha = 0.42f))
                    ) {
                        Box(
                            Modifier.fillMaxWidth(hud.comboProgress).height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (hud.fever) GemasGold else GemasPink)
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Worlds.all.indices.forEach { index ->
                    val active = index == hud.worldIndex
                    Box(
                        Modifier.size(if (active) 15.dp else 11.dp).clip(CircleShape)
                            .background(if (active) Color(Worlds.all[index].accent) else Color.White.copy(alpha = 0.75f))
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = hud.bannerKind != BannerKind.NONE && hud.banner.isNotEmpty(),
            enter = fadeIn(tween(160)) + slideInVertically(tween(160)) { -it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 2 }
        ) {
            val isWorld = hud.bannerKind == BannerKind.WORLD
            Row(
                Modifier.align(Alignment.CenterHorizontally)
                    .shadow(3.dp, RoundedCornerShape(50)).clip(RoundedCornerShape(50))
                    .background(if (isWorld) GemasPink else Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(
                        when (hud.bannerKind) {
                            BannerKind.FEVER -> R.drawable.ui_flame
                            BannerKind.EVENT -> R.drawable.ui_star
                            BannerKind.WAVE -> R.drawable.ui_target
                            else -> R.drawable.ui_cat
                        }
                    ),
                    null, Modifier.size(24.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    hud.banner,
                    fontSize = if (isWorld) 17.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isWorld) Color.White else GemasInk,
                    textAlign = TextAlign.Center
                )
            }
        }
        val activePowers = buildList {
            if (hud.shield) add("Perisai")
            if (hud.magnet) add("Magnet")
            if (hud.slow) add("Lambat")
        }
        if (activePowers.isNotEmpty()) {
            Text(
                activePowers.joinToString(" + "),
                modifier = Modifier.clip(RoundedCornerShape(50))
                    .background(GemasCyan.copy(alpha = 0.92f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun DragHint(reducedMotion: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "dragHint")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "dragPhase"
    )
    Row(
        modifier = modifier
            .graphicsLayer { translationX = if (reducedMotion) 0f else sin(phase) * 34f }
            .shadow(5.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.94f))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Geser", fontSize = 19.sp, fontWeight = FontWeight.Black, color = GemasInk)
        Spacer(Modifier.size(8.dp))
        Image(painterResource(R.drawable.ui_cat), null, Modifier.size(34.dp))
    }
}

@Composable
private fun PauseOverlay(worldName: String, wave: Int, onResume: () -> Unit, onExit: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)), Alignment.Center) {
        Column(
            Modifier.padding(24.dp).shadow(10.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp)).background(Color.White).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(R.drawable.ui_cat), null, Modifier.size(86.dp))
            Text("Jeda", fontSize = 34.sp, fontWeight = FontWeight.Black, color = GemasInk)
            Text("$worldName, gelombang $wave", fontWeight = FontWeight.Bold, color = GemasInk)
            ChunkyButton("Lanjut main", onResume, Modifier.fillMaxWidth(), bounce = true)
            ChunkyButton("Keluar ke menu", onExit, Modifier.fillMaxWidth(), primary = false)
        }
    }
}

@Composable
private fun RewardOverlay(
    engine: Engine,
    progress: Progress,
    reward: RunReward,
    bestScore: Int,
    reducedMotion: Boolean,
    onMenu: () -> Unit,
    onReplay: () -> Unit
) {
    val isRecord = engine.score.toInt() > bestScore
    val nextWorld = Worlds.all[engine.nextWorld]
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.34f)), Alignment.Center) {
        ConfettiOverlay(Modifier.fillMaxSize(), reducedMotion)
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 22.dp)
                .verticalScroll(rememberScrollState())
                .shadow(12.dp, RoundedCornerShape(34.dp))
                .clip(RoundedCornerShape(34.dp)).background(GemasCream)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                Image(painterResource(R.drawable.ui_star), null, Modifier.size(54.dp))
                Image(painterResource(R.drawable.ui_star), null, Modifier.size(78.dp))
                Image(painterResource(R.drawable.ui_star), null, Modifier.size(54.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                BobbingImage(
                    Worlds.all[engine.worldIndex].playerRes, null,
                    Modifier.size(82.dp), reducedMotion
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("HEBAT!", fontSize = 38.sp, fontWeight = FontWeight.Black, color = GemasInk)
                    if (isRecord) {
                        Text(
                            "REKOR BARU",
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(GemasPink)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            color = Color.White, fontWeight = FontWeight.Black
                        )
                    }
                }
                BobbingImage(nextWorld.playerRes, null, Modifier.size(82.dp), reducedMotion)
            }
            Text(
                formatScore(engine.score.toInt()),
                fontSize = 46.sp, fontWeight = FontWeight.Black, color = GemasInk
            )
            if (reward.levelAfter > reward.levelBefore) {
                Text(
                    "NAIK LEVEL ${reward.levelAfter}!",
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(GemasGold)
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    fontSize = 20.sp, fontWeight = FontWeight.Black, color = GemasInk
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatChip(R.drawable.ui_star, "+${reward.xpGain} XP", Modifier.weight(1f))
                StatChip(
                    R.drawable.ui_socute_coin,
                    "+${reward.coinGain + reward.levelCoinReward} SC",
                    Modifier.weight(1f)
                )
                StatChip(R.drawable.ui_socute_coin, "${formatScore(reward.progress.coins)} SC", Modifier.weight(1f))
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(
                        "Level ${reward.progress.level}",
                        fontWeight = FontWeight.Black, color = GemasInk
                    )
                    Text(
                        "${reward.progress.xpInLevel}/${reward.progress.xpToNext} XP",
                        fontWeight = FontWeight.Black, color = GemasPinkDark
                    )
                }
                val xpTarget = if (reward.progress.xpToNext == 0) 0f
                    else reward.progress.xpInLevel.toFloat() / reward.progress.xpToNext
                val xpAnimated by animateFloatAsState(
                    targetValue = xpTarget,
                    animationSpec = tween(if (reducedMotion) 0 else 900),
                    label = "xpGain"
                )
                CuteProgress(xpAnimated, Modifier.fillMaxWidth(), 15.dp)
                if (reward.levelCoinReward > 0) {
                    Text(
                        "Hadiah naik level +${reward.levelCoinReward} SC",
                        fontWeight = FontWeight.Bold, color = GemasInk.copy(alpha = 0.75f)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatChip(R.drawable.ui_star, "${engine.stars}", Modifier.weight(1f))
                StatChip(engine.world.enemyRes[0], "${engine.kills}", Modifier.weight(1f))
                StatChip(R.drawable.ui_flame, "FEVER ${engine.feverCount}", Modifier.weight(1f))
            }
            Box(
                Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painterResource(nextWorld.bgRes), nextWorld.name,
                    Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                )
                BobbingImage(
                    nextWorld.playerRes, null,
                    Modifier.size(104.dp).align(Alignment.CenterEnd).padding(end = 12.dp),
                    reducedMotion
                )
                Text(
                    "Berikutnya: ${nextWorld.name}",
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                        .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.94f))
                        .padding(horizontal = 13.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Black, color = GemasInk
                )
            }
            ChunkyButton(
                "SEKALI LAGI", onReplay, Modifier.fillMaxWidth().height(68.dp),
                reducedMotion = reducedMotion, bounce = true
            )
            ChunkyButton("Menu", onMenu, Modifier.fillMaxWidth(), primary = false)
        }
    }
}

@Composable
private fun StatChip(iconRes: Int, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.shadow(3.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
            .background(Color.White).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(painterResource(iconRes), null, Modifier.size(34.dp))
        Spacer(Modifier.size(5.dp))
        Text(text, fontWeight = FontWeight.Black, color = GemasInk)
    }
}
