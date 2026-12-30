package com.arbdevai.gemasrush.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RewardsTest {
    @Test fun oldV010JsonMigratesWithoutReset() {
        val old = JSONObject(
            """
            {"bestScore":23654,"topScores":[23654],"xp":420,"totalStars":246,
             "totalKills":315,"totalFever":18,"totalRounds":4,"streakDays":1,
             "lastPlayDate":"2026-12-31","dailyDate":"2026-12-31","dailyDone":true,
             "claimedMissions":[],"selectedSkin":"pink","nextWorld":2,
             "soundOn":true,"vibrateOn":true}
            """.trimIndent()
        )
        val migrated = Progress.fromJson(old)
        assertEquals(23654, migrated.bestScore)
        assertEquals(420, migrated.xp)
        assertEquals(2, migrated.selectedWorld)
        assertEquals("pink", migrated.selectedSkin)
        assertEquals(0, migrated.dailyRounds)
    }

    @Test fun dailyGiftCannotClaimTwice() {
        val played = Progress(dailyDate = "2026-12-31", dailyRounds = 1)
        val claimed = Rewards.claimDailyGift(played, "2026-12-31")
        assertEquals(Rewards.DAILY_GIFT_XP, claimed?.second)
        assertNull(Rewards.claimDailyGift(claimed!!.first, "2026-12-31"))
    }

    @Test fun dailyMissionResetsAndCannotClaimTwice() {
        val ready = Progress(
            dailyDate = "2026-12-31", dailyStars = 80,
            dailyKills = 30, dailyWorldsMask = 0b111
        )
        val claimed = Rewards.claimDailyMission(ready, "2026-12-31", "daily_worlds3")
        assertEquals(50, claimed?.second)
        assertNull(Rewards.claimDailyMission(claimed!!.first, "2026-12-31", "daily_worlds3"))
        val tomorrow = Rewards.normalizedForToday(claimed.first, "2027-01-01")
        assertEquals(0, tomorrow.dailyStars)
        assertEquals(0, tomorrow.dailyWorldsMask)
        assertEquals(emptySet<String>(), tomorrow.claimedDailyMissions)
    }

    @Test fun stickerClaimRespectsLevelAndDoubleClaim() {
        val levelThree = Progress(xp = Progress.xpForLevel(3))
        val claimed = Rewards.claimSticker(levelThree, "sticker_sea")
        assertEquals(25, claimed?.second)
        assertNull(Rewards.claimSticker(claimed!!.first, "sticker_sea"))
        assertNull(Rewards.claimSticker(levelThree, "sticker_galaxy"))
    }
}
