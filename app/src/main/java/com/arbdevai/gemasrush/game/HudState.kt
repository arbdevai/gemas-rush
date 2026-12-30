package com.arbdevai.gemasrush.game

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

enum class BannerKind { WORLD, WAVE, EVENT, FEVER, NONE }

/**
 * Snapshot HUD yang immutable. Engine mutable tidak pernah dibaca langsung
 * oleh composition; semua angka HUD berasal dari snapshot ini agar skor,
 * combo, nyawa, banner, dan power selalu real-time dari sumber yang sama
 * dengan hasil akhir ronde.
 */
data class HudState(
    val score: Int = 0,
    val lives: Int = 3,
    val combo: Int = 0,
    val fever: Boolean = false,
    val comboProgress: Float = 0f,
    val weaponLevel: Int = 1,
    val worldIndex: Int = 0,
    val wave: Int = 1,
    val banner: String = "",
    val bannerKind: BannerKind = BannerKind.NONE,
    val shield: Boolean = false,
    val magnet: Boolean = false,
    val slow: Boolean = false,
    val timeTenths: Int = 0
)

fun Engine.hudSnapshot(): HudState {
    val rawProgress = when {
        fever -> feverTimer / 6f
        combo > 0 -> comboTimer / 3.2f
        else -> 0f
    }.coerceIn(0f, 1f)
    return HudState(
        score = score.toInt(),
        lives = lives,
        combo = combo,
        fever = fever,
        // Kuantisasi 1/40 agar HUD tidak recompose tiap frame hanya
        // karena progress bar bergerak sangat halus.
        comboProgress = (rawProgress * 40f).roundToInt() / 40f,
        weaponLevel = weaponLevel,
        worldIndex = worldIndex,
        wave = wave,
        banner = if (bannerTimer > 0f) banner else "",
        bannerKind = if (bannerTimer > 0f) bannerKind else BannerKind.NONE,
        shield = shieldTimer > 0f,
        magnet = magnetTimer > 0f,
        slow = slowTimer > 0f,
        timeTenths = (time * 10f).toInt()
    )
}

class HudPublisher(engine: Engine) {
    private val mutableState = MutableStateFlow(engine.hudSnapshot())
    val state: StateFlow<HudState> = mutableState

    fun publish(engine: Engine) {
        mutableState.value = engine.hudSnapshot()
    }
}
