package com.arbdevai.gemasrush.game

import com.arbdevai.gemasrush.R

enum class PowerKind { SHIELD, MAGNET, SLOW, BOMB, HEART }

data class WorldDef(
    val id: String,
    val name: String,
    val tagline: String,
    val playerRes: Int,
    val enemyRes: List<Int>,
    val homingRes: Int,
    val collectRes: Int,
    val collectGoldRes: Int,
    val bulletRes: Int,
    val bgRes: Int,
    val accent: Long,
    val particleColor: Long
)

object Worlds {
    val all = listOf(
        WorldDef(
            "candy", "Permen Antariksa", "Kucing astronaut rebut bintang permen",
            R.drawable.player_candy,
            listOf(R.drawable.enemy_candy1, R.drawable.enemy_candy2),
            R.drawable.enemy_candy_homing,
            R.drawable.collect_candy, R.drawable.collect_candy_gold,
            R.drawable.bullet_candy, R.drawable.bg_candy,
            0xFFFF6FA5, 0xFFFFB3D1
        ),
        WorldDef(
            "forest", "Hutan Jamur", "Husky pilot rebut kunang-kunang",
            R.drawable.player_forest,
            listOf(R.drawable.enemy_forest1, R.drawable.enemy_forest2),
            R.drawable.enemy_forest_homing,
            R.drawable.collect_forest, R.drawable.collect_forest_gold,
            R.drawable.bullet_forest, R.drawable.bg_forest,
            0xFF58A05C, 0xFFFFE08A
        ),
        WorldDef(
            "sea", "Laut Gelembung", "Axolotl rebut mutiara dan kerang emas",
            R.drawable.player_sea,
            listOf(R.drawable.enemy_sea1, R.drawable.enemy_sea2),
            R.drawable.enemy_sea_homing,
            R.drawable.collect_sea, R.drawable.collect_sea_gold,
            R.drawable.bullet_sea, R.drawable.bg_sea,
            0xFF19B8C9, 0xFFBFF3FA
        )
    )

    fun powerRes(kind: PowerKind): Int = when (kind) {
        PowerKind.SHIELD -> R.drawable.power_shield
        PowerKind.MAGNET -> R.drawable.power_magnet
        PowerKind.SLOW -> R.drawable.power_slow
        PowerKind.BOMB -> R.drawable.power_bomb
        PowerKind.HEART -> R.drawable.power_heart
    }

    fun powerName(kind: PowerKind): String = when (kind) {
        PowerKind.SHIELD -> "Perisai"
        PowerKind.MAGNET -> "Magnet"
        PowerKind.SLOW -> "Lambat"
        PowerKind.BOMB -> "Bom"
        PowerKind.HEART -> "Nyawa"
    }
}
