package com.arbdevai.gemasrush.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SkinDef(val id: String, val name: String, val unlockLevel: Int, val color: Long)

object Skins {
    val all = listOf(
        SkinDef("lime", "Jejak Segar", 1, 0xFF8BD450),
        SkinDef("cyan", "Jejak Laut", 2, 0xFF19B8C9),
        SkinDef("pink", "Jejak Permen", 3, 0xFFFF6FA5),
        SkinDef("gold", "Jejak Emas", 5, 0xFFFFC53D),
        SkinDef("violet", "Jejak Galaksi", 7, 0xFF8B5CF6)
    )
    fun byId(id: String): SkinDef = all.firstOrNull { it.id == id } ?: all[0]
}

data class MissionDef(val id: String, val title: String, val target: Int, val rewardXp: Int, val rewardCoins: Int = 50)

object Missions {
    val all = listOf(
        MissionDef("stars50", "Kumpulkan 50 koleksi", 50, 30, 50),
        MissionDef("kills30", "Hancurkan 30 musuh", 30, 30, 50),
        MissionDef("nearmiss15", "Bonus NYARIS 15 kali", 15, 40, 60),
        MissionDef("fever5", "Masuk FEVER 5 kali", 5, 40, 70),
        MissionDef("score5000", "Skor satu ronde 5.000", 5000, 60, 100),
        MissionDef("rounds10", "Main 10 ronde", 10, 50, 80)
    )
}

data class Progress(
    val bestScore: Int = 0,
    val topScores: List<Int> = emptyList(),
    val xp: Int = 0,
    val totalStars: Int = 0,
    val totalKills: Int = 0,
    val totalNearMiss: Int = 0,
    val totalFever: Int = 0,
    val totalRounds: Int = 0,
    val streakDays: Int = 0,
    val lastPlayDate: String = "",
    val dailyDate: String = "",
    val dailyDone: Boolean = false,
    val claimedMissions: Set<String> = emptySet(),
    val selectedSkin: String = "lime",
    val nextWorld: Int = 0,
    val selectedWorld: Int = 0,
    val dailyRounds: Int = 0,
    val dailyStars: Int = 0,
    val dailyKills: Int = 0,
    val dailyWorldsMask: Int = 0,
    val claimedDailyMissions: Set<String> = emptySet(),
    val dailyGiftClaimedDate: String = "",
    val claimedStickers: Set<String> = emptySet(),
    val coins: Int = 0,
    val coinMigrated: Boolean = true,
    val ownedCharacters: Set<String> = emptySet(),
    val selectedCharacter: String = "basic",
    val upgradePower: Int = 0,
    val upgradeFireRate: Int = 0,
    val upgradeBranch: Int = 0,
    val upgradeMagnet: Int = 0,
    val soundOn: Boolean = true,
    val vibrateOn: Boolean = true,
    val reducedMotion: Boolean = false
) {
    val level: Int get() = levelForXp(xp)
    val xpInLevel: Int get() = xp - xpForLevel(level)
    val xpToNext: Int get() = xpForLevel(level + 1) - xpForLevel(level)

    fun missionValue(id: String): Int = when (id) {
        "stars50" -> totalStars
        "kills30" -> totalKills
        "nearmiss15" -> totalNearMiss
        "fever5" -> totalFever
        "score5000" -> bestScore
        "rounds10" -> totalRounds
        else -> 0
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("bestScore", bestScore)
        put("topScores", JSONArray(topScores))
        put("xp", xp)
        put("totalStars", totalStars)
        put("totalKills", totalKills)
        put("totalNearMiss", totalNearMiss)
        put("totalFever", totalFever)
        put("totalRounds", totalRounds)
        put("streakDays", streakDays)
        put("lastPlayDate", lastPlayDate)
        put("dailyDate", dailyDate)
        put("dailyDone", dailyDone)
        put("claimedMissions", JSONArray(claimedMissions.toList()))
        put("selectedSkin", selectedSkin)
        put("nextWorld", nextWorld)
        put("selectedWorld", selectedWorld)
        put("dailyRounds", dailyRounds)
        put("dailyStars", dailyStars)
        put("dailyKills", dailyKills)
        put("dailyWorldsMask", dailyWorldsMask)
        put("claimedDailyMissions", JSONArray(claimedDailyMissions.toList()))
        put("dailyGiftClaimedDate", dailyGiftClaimedDate)
        put("claimedStickers", JSONArray(claimedStickers.toList()))
        put("coins", coins)
        put("coinMigrated", coinMigrated)
        put("ownedCharacters", JSONArray(ownedCharacters.toList()))
        put("selectedCharacter", selectedCharacter)
        put("upgradePower", upgradePower)
        put("upgradeFireRate", upgradeFireRate)
        put("upgradeBranch", upgradeBranch)
        put("upgradeMagnet", upgradeMagnet)
        put("soundOn", soundOn)
        put("vibrateOn", vibrateOn)
        put("reducedMotion", reducedMotion)
    }

    companion object {
        fun xpForLevel(level: Int): Int = (level - 1) * (level - 1) * 60 + (level - 1) * 40
        fun levelForXp(xp: Int): Int {
            var level = 1
            while (xpForLevel(level + 1) <= xp) level++
            return level
        }
        fun fromJson(o: JSONObject): Progress {
            val tops = o.optJSONArray("topScores")
            val claimed = o.optJSONArray("claimedMissions")
            val claimedDaily = o.optJSONArray("claimedDailyMissions")
            val claimedStickers = o.optJSONArray("claimedStickers")
            val ownedCharacters = o.optJSONArray("ownedCharacters")
            val nextWorld = o.optInt("nextWorld")
            val xp = o.optInt("xp")
            val totalStars = o.optInt("totalStars")
            val totalKills = o.optInt("totalKills")
            val migrated = o.optBoolean("coinMigrated", false)
            // Saldo awal satu kali untuk pemain lama, flag mencegah dobel.
            val coins = if (migrated) o.optInt("coins")
                else totalStars + totalKills / 10 + levelForXp(xp) * 50
            return Progress(
                bestScore = o.optInt("bestScore"),
                topScores = if (tops == null) emptyList()
                    else List(tops.length()) { tops.optInt(it) },
                xp = xp,
                totalStars = totalStars,
                totalKills = totalKills,
                totalNearMiss = o.optInt("totalNearMiss"),
                totalFever = o.optInt("totalFever"),
                totalRounds = o.optInt("totalRounds"),
                streakDays = o.optInt("streakDays"),
                lastPlayDate = o.optString("lastPlayDate"),
                dailyDate = o.optString("dailyDate"),
                dailyDone = o.optBoolean("dailyDone"),
                claimedMissions = if (claimed == null) emptySet()
                    else List(claimed.length()) { claimed.optString(it) }.toSet(),
                selectedSkin = o.optString("selectedSkin", "lime"),
                nextWorld = nextWorld,
                // Migrasi v0.1.0: dunia terpilih mengikuti dunia awal lama.
                selectedWorld = if (o.has("selectedWorld")) o.optInt("selectedWorld") else nextWorld,
                dailyRounds = o.optInt("dailyRounds"),
                dailyStars = o.optInt("dailyStars"),
                dailyKills = o.optInt("dailyKills"),
                dailyWorldsMask = o.optInt("dailyWorldsMask"),
                claimedDailyMissions = if (claimedDaily == null) emptySet()
                    else List(claimedDaily.length()) { claimedDaily.optString(it) }.toSet(),
                dailyGiftClaimedDate = o.optString("dailyGiftClaimedDate"),
                claimedStickers = if (claimedStickers == null) emptySet()
                    else List(claimedStickers.length()) { claimedStickers.optString(it) }.toSet(),
                soundOn = o.optBoolean("soundOn", true),
                vibrateOn = o.optBoolean("vibrateOn", true),
                coins = coins,
                coinMigrated = true,
                ownedCharacters = if (ownedCharacters == null) emptySet()
                    else List(ownedCharacters.length()) { ownedCharacters.optString(it) }.toSet(),
                selectedCharacter = o.optString("selectedCharacter", "basic"),
                upgradePower = o.optInt("upgradePower").coerceIn(0, 5),
                upgradeFireRate = o.optInt("upgradeFireRate").coerceIn(0, 5),
                upgradeBranch = o.optInt("upgradeBranch").coerceIn(0, 5),
                upgradeMagnet = o.optInt("upgradeMagnet").coerceIn(0, 5),
                reducedMotion = o.optBoolean("reducedMotion", false)
            )
        }
    }
}

data class RunResult(
    val score: Int, val stars: Int, val kills: Int,
    val nearMiss: Int, val fever: Int, val nextWorld: Int,
    val worldsMask: Int = 0
)

object Daily {
    private val fmt: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    fun today(): String = LocalDate.now().format(fmt)
    /** Target skor tantangan harian, tetap untuk tanggal yang sama. */
    fun targetFor(date: String): Int {
        val seed = date.hashCode().toLong() and 0xFFFF
        return 800 + (seed % 17).toInt() * 100
    }
}

data class RunReward(
    val progress: Progress,
    val xpGain: Int,
    val coinGain: Int,
    val levelBefore: Int,
    val levelAfter: Int,
    val levelCoinReward: Int
)

class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("gemas_progress", Context.MODE_PRIVATE)

    fun load(): Progress {
        val raw = prefs.getString("progress", null) ?: return Progress()
        return try { Progress.fromJson(JSONObject(raw)) } catch (e: Exception) { Progress() }
    }

    fun save(p: Progress) {
        prefs.edit().putString("progress", p.toJson().toString()).apply()
    }

    /** Hitung hadiah ronde tanpa menyimpan, untuk layar selesai ronde. */
    fun previewRun(p: Progress, r: RunResult): RunReward {
        val today = Daily.today()
        val yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val streak = when (p.lastPlayDate) {
            today -> maxOf(p.streakDays, 1)
            yesterday -> p.streakDays + 1
            else -> 1
        }
        var xpGain = 10 + r.stars / 2 + r.kills / 3 + r.nearMiss * 2 + r.fever * 5
        if (p.lastPlayDate != today) xpGain += 25
        val sameDay = p.dailyDate == today
        val dailyTarget = Daily.targetFor(today)
        val dailyDone = (sameDay && p.dailyDone) || r.score >= dailyTarget
        if (dailyDone && !(sameDay && p.dailyDone)) xpGain += 30
        val coinGain = Economy.runCoins(r)
        val tops = (p.topScores + r.score).sortedDescending().take(5)
        val base = p.copy(
            bestScore = maxOf(p.bestScore, r.score),
            topScores = tops,
            totalStars = p.totalStars + r.stars,
            totalKills = p.totalKills + r.kills,
            totalNearMiss = p.totalNearMiss + r.nearMiss,
            totalFever = p.totalFever + r.fever,
            totalRounds = p.totalRounds + 1,
            streakDays = streak,
            lastPlayDate = today,
            dailyDate = today,
            dailyDone = dailyDone,
            nextWorld = r.nextWorld,
            selectedWorld = r.nextWorld,
            dailyRounds = (if (sameDay) p.dailyRounds else 0) + 1,
            dailyStars = (if (sameDay) p.dailyStars else 0) + r.stars,
            dailyKills = (if (sameDay) p.dailyKills else 0) + r.kills,
            dailyWorldsMask = (if (sameDay) p.dailyWorldsMask else 0) or r.worldsMask,
            claimedDailyMissions = if (sameDay) p.claimedDailyMissions else emptySet()
        )
        val xpResult = Economy.applyXp(base, xpGain, coinGain)
        return RunReward(
            progress = xpResult.progress,
            xpGain = xpGain,
            coinGain = coinGain,
            levelBefore = xpResult.levelBefore,
            levelAfter = xpResult.levelAfter,
            levelCoinReward = xpResult.levelCoinReward
        )
    }

    /** Catat hasil ronde sekali, kembalikan progres + XP + SoCute Coin. */
    fun recordRun(p: Progress, r: RunResult): RunReward {
        val reward = previewRun(p, r)
        save(reward.progress)
        return reward
    }
}
