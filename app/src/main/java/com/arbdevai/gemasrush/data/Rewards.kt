package com.arbdevai.gemasrush.data

data class DailyMissionDef(
    val id: String,
    val title: String,
    val target: Int,
    val rewardXp: Int,
    val rewardCoins: Int
)

data class StickerDef(
    val id: String,
    val name: String,
    val unlockLevel: Int,
    val rewardXp: Int,
    val worldIndex: Int,
    val rewardCoins: Int = 40
)

object Rewards {
    const val DAILY_GIFT_XP = 40
    const val DAILY_GIFT_COINS = 75

    val dailyMissions = listOf(
        DailyMissionDef("daily_stars50", "Ambil 50 bintang", 50, 30, 40),
        DailyMissionDef("daily_kills30", "Hancurkan 30 musuh", 30, 30, 40),
        DailyMissionDef("daily_worlds3", "Main 3 dunia", 3, 50, 60)
    )

    val stickers = listOf(
        StickerDef("sticker_candy", "Kucing Permen", 1, 25, 0),
        StickerDef("sticker_forest", "Husky Jamur", 2, 25, 1),
        StickerDef("sticker_sea", "Axolotl Gelembung", 3, 25, 2),
        StickerDef("sticker_galaxy", "Bintang Galaksi", 7, 60, 0, 80)
    )

    /** Reset penghitung harian bila tanggal berganti, tanpa menyentuh progres lain. */
    fun normalizedForToday(progress: Progress, today: String): Progress {
        if (progress.dailyDate == today) return progress
        return progress.copy(
            dailyDate = today,
            dailyDone = false,
            dailyRounds = 0,
            dailyStars = 0,
            dailyKills = 0,
            dailyWorldsMask = 0,
            claimedDailyMissions = emptySet()
        )
    }

    fun dailyMissionValue(progress: Progress, id: String): Int = when (id) {
        "daily_stars50" -> progress.dailyStars
        "daily_kills30" -> progress.dailyKills
        "daily_worlds3" -> Integer.bitCount(progress.dailyWorldsMask)
        else -> 0
    }

    fun dailyGiftReady(progress: Progress, today: String): Boolean {
        val current = normalizedForToday(progress, today)
        return current.dailyRounds >= 1 && current.dailyGiftClaimedDate != today
    }

    fun claimDailyGift(progress: Progress, today: String): Pair<Progress, Int>? {
        val current = normalizedForToday(progress, today)
        if (!dailyGiftReady(current, today)) return null
        val claimed = current.copy(dailyGiftClaimedDate = today)
        return Economy.applyXp(claimed, DAILY_GIFT_XP, DAILY_GIFT_COINS).progress to DAILY_GIFT_XP
    }

    fun claimDailyMission(progress: Progress, today: String, id: String): Pair<Progress, Int>? {
        val current = normalizedForToday(progress, today)
        val mission = dailyMissions.firstOrNull { it.id == id } ?: return null
        if (id in current.claimedDailyMissions) return null
        if (dailyMissionValue(current, id) < mission.target) return null
        val claimed = current.copy(claimedDailyMissions = current.claimedDailyMissions + id)
        return Economy.applyXp(claimed, mission.rewardXp, mission.rewardCoins).progress to mission.rewardXp
    }

    fun claimLifetimeMission(progress: Progress, id: String): Pair<Progress, Int>? {
        val mission = Missions.all.firstOrNull { it.id == id } ?: return null
        if (id in progress.claimedMissions) return null
        if (progress.missionValue(id) < mission.target) return null
        val claimed = progress.copy(claimedMissions = progress.claimedMissions + id)
        return Economy.applyXp(claimed, mission.rewardXp, mission.rewardCoins).progress to mission.rewardXp
    }

    fun claimSticker(progress: Progress, id: String): Pair<Progress, Int>? {
        val sticker = stickers.firstOrNull { it.id == id } ?: return null
        if (id in progress.claimedStickers) return null
        if (progress.level < sticker.unlockLevel) return null
        val claimed = progress.copy(claimedStickers = progress.claimedStickers + id)
        return Economy.applyXp(claimed, sticker.rewardXp, sticker.rewardCoins).progress to sticker.rewardXp
    }
}
