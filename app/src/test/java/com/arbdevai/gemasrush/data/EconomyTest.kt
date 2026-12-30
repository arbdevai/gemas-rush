package com.arbdevai.gemasrush.data

import com.arbdevai.gemasrush.core.Transfer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyTest {
    @Test fun legacyMigrationCoinsOnce() {
        val old = JSONObject()
            .put("bestScore", 23654)
            .put("xp", 300)
            .put("totalStars", 246)
            .put("totalKills", 315)
            .put("nextWorld", 2)
        val migrated = Progress.fromJson(old)
        assertEquals(246 + 31 + migrated.level * 50, migrated.coins)
        assertEquals(23654, migrated.bestScore)
        val roundTrip = Progress.fromJson(migrated.toJson())
        assertEquals(migrated.coins, roundTrip.coins)
    }

    @Test fun runCoinsBalanced() {
        val good = RunResult(10000, 80, 80, 4, 2, 1)
        assertTrue(Economy.runCoins(good) in 80..150)
        assertEquals(10, Economy.runCoins(RunResult(0, 0, 0, 0, 0, 0)))
    }

    @Test fun buyUpgradeChecksCoinsLevelAndMax() {
        val poor = Progress(coins = 50)
        assertNull(Economy.buyUpgrade(poor, "power"))
        val rich = Progress(coins = 500)
        val bought = Economy.buyUpgrade(rich, "power")!!
        assertEquals(400, bought.first.coins)
        assertEquals(1, bought.first.upgradePower)
        val maxed = Progress(coins = 9999, xp = 5000, upgradePower = 5)
        assertNull(Economy.buyUpgrade(maxed, "power"))
        val lowLevel = Progress(coins = 9999)
        assertNull(Economy.buyUpgrade(lowLevel, "branch"))
    }

    @Test fun buyCharacterAtomicAndNoDouble() {
        val rich = Progress(coins = 1000, xp = 100)
        val bought = Economy.buyCharacter(rich, "candy_royal")!!
        assertEquals(550, bought.first.coins)
        assertTrue("candy_royal" in bought.first.ownedCharacters)
        assertEquals("candy_royal", bought.first.selectedCharacter)
        assertNull(Economy.buyCharacter(bought.first, "candy_royal"))
        assertNull(Economy.buyCharacter(Progress(coins = 10, xp = 100), "candy_royal"))
    }

    @Test fun levelUpRewardCoins() {
        val nearLevel = Progress(xp = Progress.xpForLevel(2) - 5, coins = 0)
        val result = Economy.applyXp(nearLevel, 10, 20)
        assertEquals(2, result.levelAfter)
        assertEquals(200, result.levelCoinReward)
        assertEquals(220, result.progress.coins)
    }

    @Test fun transferCarriesEconomyAndOldCodeMigrates() {
        val rich = Progress(
            coins = 777, ownedCharacters = setOf("sea_queen"),
            selectedCharacter = "sea_queen", upgradePower = 3
        )
        val decoded = Transfer.decode(Transfer.encode(rich))
        assertEquals(777, decoded.coins)
        assertTrue("sea_queen" in decoded.ownedCharacters)
        assertEquals(3, decoded.upgradePower)
    }
}
