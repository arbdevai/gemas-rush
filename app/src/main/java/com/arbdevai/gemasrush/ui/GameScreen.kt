package com.arbdevai.gemasrush.ui

import androidx.activity.compose.BackHandler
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
import com.arbdevai.gemasrush.data.RunResult
import com.arbdevai.gemasrush.data.Skins
import com.arbdevai.gemasrush.game.Assets
import com.arbdevai.gemasrush.game.Engine
import com.arbdevai.gemasrush.game.Renderer
import com.arbdevai.gemasrush.game.SoundFx
import com.arbdevai.gemasrush.game.Worlds
import kotlin.math.sin

@Composable
fun GameScreen(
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
    val engine = remember(round) { Engine(roundStartWorld) }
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
                Skins.byId(skinId).color, size.width, size.height
            )
        }

        GameHud(
            engine = engine,
            paused = paused,
            reducedMotion = reducedMotion,
            onPause = { if (!finished) paused = !paused }
        )

        if (!touched && engine.time < 4f && !paused && !finished) {
            DragHint(reducedMotion, Modifier.align(Alignment.BottomCenter).padding(bottom = 92.dp))
        }

        if (engine.bannerTimer > 0 && !finished) {
            Text(
                engine.banner,
                modifier = Modifier.align(Alignment.Center)
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.94f))
                    .padding(horizontal = 22.dp, vertical = 11.dp),
                fontSize = 24.sp, fontWeight = FontWeight.Black, color = GemasInk,
                textAlign = TextAlign.Center
            )
        }

        if (paused && !finished) {
            PauseOverlay(engine.world.name, engine.wave, { paused = false }, onExit)
        }
        if (finished) {
            RewardOverlay(
                engine = engine,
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
private fun GameHud(engine: Engine, paused: Boolean, reducedMotion: Boolean, onPause: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "comboPulse")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Restart),
        label = "comboPhase"
    )
    val comboScale = if (reducedMotion || engine.combo == 0) 1f else 1f + sin(phase) * 0.045f

    Column(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Row(
                Modifier.shadow(3.dp, RoundedCornerShape(50)).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.92f)).padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                repeat(5) { index ->
                    if (index < maxOf(engine.lives, 3)) {
                        Image(
                            painterResource(R.drawable.ui_heart),
                            contentDescription = if (index < engine.lives) "Nyawa" else "Nyawa habis",
                            modifier = Modifier.size(27.dp).alpha(if (index < engine.lives) 1f else 0.22f),
                            colorFilter = if (index < engine.lives) null else ColorFilter.tint(Color.Gray)
                        )
                    }
                }
            }
            IconChip(R.drawable.ui_star, formatScore(engine.score.toInt()))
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
        Row(
            Modifier.fillMaxWidth().graphicsLayer { scaleX = comboScale; scaleY = comboScale },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.ui_flame), null, Modifier.size(38.dp))
            Text(
                if (engine.fever) "FEVER x2" else "x${engine.combo}",
                fontWeight = FontWeight.Black, fontSize = 17.sp, color = GemasInk,
                modifier = Modifier.clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.9f)).padding(horizontal = 9.dp, vertical = 4.dp)
            )
            Spacer(Modifier.size(8.dp))
            Box(
                Modifier.weight(1f).height(15.dp).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.72f))
            ) {
                val progress = if (engine.fever) {
                    (engine.feverTimer / 6f).coerceIn(0f, 1f)
                } else {
                    (engine.comboTimer / 3.2f).coerceIn(0f, 1f)
                }
                Box(
                    Modifier.fillMaxWidth(progress).height(15.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (engine.fever) GemasGold else GemasPink)
                )
            }
            Spacer(Modifier.size(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Worlds.all.indices.forEach { index ->
                    val active = index == engine.worldIndex
                    Box(
                        Modifier.size(if (active) 15.dp else 11.dp).clip(CircleShape)
                            .background(if (active) Color(Worlds.all[index].accent) else Color.White.copy(alpha = 0.75f))
                    )
                }
            }
        }
        val activePowers = buildList {
            if (engine.shieldTimer > 0) add("Perisai")
            if (engine.magnetTimer > 0) add("Magnet")
            if (engine.slowTimer > 0) add("Lambat")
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
