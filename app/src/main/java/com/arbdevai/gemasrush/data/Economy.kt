package com.arbdevai.gemasrush.data

data class UpgradeDef(
    val id: String,
    val name: String,
    val description: String,
    val prices: List<Int>,
    val requiredLevels: List<Int>
)

data class CharacterDef(
    val id: String,
    val name: String,
    val worldIndex: Int,
    val price: Int,
    val requiredLevel: Int
)

data class XpResult(
    val progress: Progress,
    val levelBefore: Int,
    val levelAfter: Int,
    val levelCoinReward: Int
)

object Economy {
    const val MAX_UPGRADE_LEVEL = 5

    val upgrades = listOf(
        UpgradeDef(
            "power", "Kekuatan Peluru",
            "Peluru lebih sakit, musuh besar lebih cepat hancur.",
            listOf(100, 180, 300, 480, 750), listOf(1, 2, 3, 4, 5)
        ),
        UpgradeDef(
            "fire_rate", "Kecepatan Tembak",
            "Tembakan otomatis makin rapat.",
            listOf(100, 170, 280, 450, 700), listOf(1, 2, 3, 4, 5)
        ),
        UpgradeDef(
            "branch", "Peluru Cabang",
            "Tambah jalur peluru menyamping permanen.",
            listOf(150, 260, 420, 650, 950), listOf(2, 3, 4, 5, 6)
        ),
        UpgradeDef(
            "magnet", "Magnet Koleksi",
            "Bintang emas tertarik dari jarak lebih jauh.",
            listOf(100, 160, 260, 420, 650), listOf(1, 2, 3, 4, 5)
        )
    )

    val premiumCharacters = listOf(
        CharacterDef("candy_royal", "Putri Permen", 0, 450, 2),
        CharacterDef("forest_knight", "Ksatria Jamur", 1, 600, 3),
        CharacterDef("sea_queen", "Ratu Gelembung", 2, 900, 4)
    )

    fun upgradeLevel(progress: Progress, id: String): Int = when (id) {
        "power" -> progress.upgradePower
        "fire_rate" -> progress.upgradeFireRate
        "branch" -> progress.upgradeBranch
        "magnet" -> progress.upgradeMagnet
        else -> 0
    }

    fun runCoins(result: RunResult): Int =
        (result.stars / 2 + result.kills / 4 + result.score / 250 + result.fever * 5)
            .coerceIn(10, 150)

    /** Tambah XP + coin, beri hadiah 100 x level untuk tiap level baru. */
    fun applyXp(progress: Progress, xpGain: Int, coinGain: Int = 0): XpResult {
        val before = progress.level
        val withXp = progress.copy(xp = progress.xp + xpGain)
        val after = withXp.level
        var levelReward = 0
        for (level in (before + 1)..after) levelReward += 100 * level
        return XpResult(
            progress = withXp.copy(coins = withXp.coins + coinGain + levelReward),
            levelBefore = before,
            levelAfter = after,
            levelCoinReward = levelReward
        )
    }

    fun buyUpgrade(progress: Progress, id: String): Pair<Progress, Int>? {
        val def = upgrades.firstOrNull { it.id == id } ?: return null
        val current = upgradeLevel(progress, id)
        if (current >= MAX_UPGRADE_LEVEL) return null
        if (progress.level < def.requiredLevels[current]) return null
        val price = def.prices[current]
        if (progress.coins < price) return null
        val paid = progress.copy(coins = progress.coins - price)
        val upgraded = when (id) {
            "power" -> paid.copy(upgradePower = current + 1)
            "fire_rate" -> paid.copy(upgradeFireRate = current + 1)
            "branch" -> paid.copy(upgradeBranch = current + 1)
            "magnet" -> paid.copy(upgradeMagnet = current + 1)
            else -> return null
        }
        return upgraded to price
    }

    fun buyCharacter(progress: Progress, id: String): Pair<Progress, Int>? {
        val def = premiumCharacters.firstOrNull { it.id == id } ?: return null
        if (id in progress.ownedCharacters) return null
        if (progress.level < def.requiredLevel) return null
        if (progress.coins < def.price) return null
        return progress.copy(
            coins = progress.coins - def.price,
            ownedCharacters = progress.ownedCharacters + id,
            selectedCharacter = id,
            selectedWorld = def.worldIndex,
            nextWorld = def.worldIndex
        ) to def.price
    }
}
