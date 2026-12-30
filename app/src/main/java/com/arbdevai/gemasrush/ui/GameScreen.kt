package com.arbdevai.gemasrush.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arbdevai.gemasrush.data.RunResult
import com.arbdevai.gemasrush.data.Skins
import com.arbdevai.gemasrush.game.Assets
import com.arbdevai.gemasrush.game.Engine
import com.arbdevai.gemasrush.game.Renderer
import com.arbdevai.gemasrush.game.SoundFx

@Composable
fun GameScreen(
    startWorld: Int,
    skinId: String,
    soundOn: Boolean,
    vibrateOn: Boolean,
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
    var viewW by remember { mutableFloatStateOf(1f) }
    var viewH by remember { mutableFloatStateOf(1f) }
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
                    val t = target
                    engine.update(
                        dt,
                        t?.let { pos -> pos.x / scale },
                        t?.let { pos -> pos.y / scale - 15f }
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

    Box(Modifier.fillMaxSize().background(Color(0xFFFFF7E8))) {
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(round) {
                    detectDragGestures(
                        onDragStart = { target = it },
                        onDrag = { change, _ -> target = change.position; change.consume() },
                        onDragEnd = { },
                        onDragCancel = { }
                    )
                }
                .pointerInput(round) {
                    detectTapGestures(onPress = { target = it; tryAwaitRelease() })
                }
        ) {
            viewW = size.width
            viewH = size.height
            engine.height = engine.width * size.height / size.width
            @Suppress("UNUSED_EXPRESSION") frame
            renderer.draw(
                drawContext.canvas.nativeCanvas, engine,
                Skins.byId(skinId).color, size.width, size.height
            )
        }

        // HUD
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                HudPill("Skor ${engine.score.toInt()}")
                HudPill(engine.world.name)
                Button(onClick = { if (!finished) paused = !paused }, shape = RoundedCornerShape(50)) {
                    Text(if (paused) "Lanjut" else "Jeda")
                }
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                HudPill("Nyawa ${engine.lives}  Rekor $bestScore")
                HudPill(
                    when {
                        engine.fever -> "FEVER x2  Senjata GANDA"
                        else -> "Combo x${engine.combo}  Senjata Lv${engine.weaponLevel}"
                    }
                )
            }
            LinearProgressIndicator(
                progress = { (engine.worldTimer / 25f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
            )
            if (engine.combo > 0 && !engine.fever) {
                LinearProgressIndicator(
                    progress = { (engine.comboTimer / 3.2f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFFF6FA5)
                )
            }
            val active = buildList {
                if (engine.shieldTimer > 0) add("Perisai")
                if (engine.magnetTimer > 0) add("Magnet")
                if (engine.slowTimer > 0) add("Lambat")
            }
            if (active.isNotEmpty()) HudPill(active.joinToString(" + "))
        }

        if (engine.bannerTimer > 0 && !finished) {
            Text(
                engine.banner,
                modifier = Modifier.align(Alignment.Center)
                    .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF3A2430)
            )
        }

        if (paused && !finished) {
            OverlayCard("Jeda", "Dunia ${engine.world.name}, gelombang ${engine.wave}") {
                Button(onClick = { paused = false }, Modifier.fillMaxWidth()) { Text("Lanjut main") }
                Button(onClick = onExit, Modifier.fillMaxWidth()) { Text("Keluar ke menu") }
            }
        }
        if (finished) {
            val isRecord = engine.score.toInt() > bestScore
            OverlayCard(
                if (isRecord) "REKOR BARU" else "Ronde selesai",
                "Skor ${engine.score.toInt()} - koleksi ${engine.stars} - musuh hancur ${engine.kills}\n" +
                    "NYARIS ${engine.nearMiss} - FEVER ${engine.feverCount}\n" +
                    "Ronde berikut mulai di ${com.arbdevai.gemasrush.game.Worlds.all[engine.nextWorld].name}"
            ) {
                Button(
                    onClick = {
                        onFinish(
                            RunResult(
                                engine.score.toInt(), engine.stars, engine.kills,
                                engine.nearMiss, engine.feverCount, engine.nextWorld
                            ), false
                        )
                    },
                    Modifier.fillMaxWidth()
                ) { Text("Simpan dan ke menu") }
                Button(
                    onClick = {
                        val result = RunResult(
                            engine.score.toInt(), engine.stars, engine.kills,
                            engine.nearMiss, engine.feverCount, engine.nextWorld
                        )
                        roundStartWorld = engine.nextWorld
                        onFinish(result, true)
                        round++
                    },
                    Modifier.fillMaxWidth()
                ) { Text("SEKALI LAGI") }
            }
        }
    }
}

@Composable
private fun HudPill(text: String) {
    Text(
        text,
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF3A2430)
    )
}

@Composable
private fun OverlayCard(title: String, body: String, actions: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)), Alignment.Center) {
        Column(
            Modifier.padding(24.dp).clip(RoundedCornerShape(24.dp)).background(Color.White)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text(body)
            actions()
        }
    }
}
