package com.arbdevai.gemasrush.data

data class DailyMissionDef(
    val id: String,
    val title: String,
    val target: Int,
    val rewardXp: Int
)

data class StickerDef(
    val id: String,
    val name: String,
    val unlockLevel: Int,
    val rewardXp: Int,
    val worldIndex: Int
)

object Rewards {
    const val DAILY_GIFT_XP = 40

    val dailyMissions = listOf(
        DailyMissionDef("daily_stars50", "Ambil 50 bintang", 50, 30),
        DailyMissionDef("daily_kills30", "Hancurkan 30 musuh", 30, 30),
        DailyMissionDef("daily_worlds3", "Main 3 dunia", 3, 50)
    )

    val stickers = listOf(
        StickerDef("sticker_candy", "Kucing Permen", 1, 25, 0),
        StickerDef("sticker_forest", "Husky Jamur", 2, 25, 1),
        StickerDef("sticker_sea", "Axolotl Gelembung", 3, 25, 2),
        StickerDef("sticker_galaxy", "Bintang Galaksi", 7, 60, 0)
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
        return current.copy(
            xp = current.xp + DAILY_GIFT_XP,
            dailyGiftClaimedDate = today
        ) to DAILY_GIFT_XP
    }

    fun claimDailyMission(progress: Progress, today: String, id: String): Pair<Progress, Int>? {
        val current = normalizedForToday(progress, today)
        val mission = dailyMissions.firstOrNull { it.id == id } ?: return null
        if (id in current.claimedDailyMissions) return null
        if (dailyMissionValue(current, id) < mission.target) return null
        return current.copy(
            xp = current.xp + mission.rewardXp,
            claimedDailyMissions = current.claimedDailyMissions + id
        ) to mission.rewardXp
    }

    fun claimLifetimeMission(progress: Progress, id: String): Pair<Progress, Int>? {
        val mission = Missions.all.firstOrNull { it.id == id } ?: return null
        if (id in progress.claimedMissions) return null
        if (progress.missionValue(id) < mission.target) return null
        return progress.copy(
            xp = progress.xp + mission.rewardXp,
            claimedMissions = progress.claimedMissions + id
        ) to mission.rewardXp
    }

    fun claimSticker(progress: Progress, id: String): Pair<Progress, Int>? {
        val sticker = stickers.firstOrNull { it.id == id } ?: return null
        if (id in progress.claimedStickers) return null
        if (progress.level < sticker.unlockLevel) return null
        return progress.copy(
            xp = progress.xp + sticker.rewardXp,
            claimedStickers = progress.claimedStickers + id
        ) to sticker.rewardXp
    }
}
