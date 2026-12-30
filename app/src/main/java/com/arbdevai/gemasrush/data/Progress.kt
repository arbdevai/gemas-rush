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

data class MissionDef(val id: String, val title: String, val target: Int, val rewardXp: Int)

object Missions {
    val all = listOf(
        MissionDef("stars50", "Kumpulkan 50 koleksi", 50, 30),
        MissionDef("kills30", "Hancurkan 30 musuh", 30, 30),
        MissionDef("nearmiss15", "Bonus NYARIS 15 kali", 15, 40),
        MissionDef("fever5", "Masuk FEVER 5 kali", 5, 40),
        MissionDef("score5000", "Skor satu ronde 5.000", 5000, 60),
        MissionDef("rounds10", "Main 10 ronde", 10, 50)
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
    val soundOn: Boolean = true,
    val vibrateOn: Boolean = true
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
        put("soundOn", soundOn)
        put("vibrateOn", vibrateOn)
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
            return Progress(
                bestScore = o.optInt("bestScore"),
                topScores = if (tops == null) emptyList()
                    else List(tops.length()) { tops.optInt(it) },
                xp = o.optInt("xp"),
                totalStars = o.optInt("totalStars"),
                totalKills = o.optInt("totalKills"),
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
                nextWorld = o.optInt("nextWorld"),
                soundOn = o.optBoolean("soundOn", true),
                vibrateOn = o.optBoolean("vibrateOn", true)
            )
        }
    }
}

data class RunResult(
    val score: Int, val stars: Int, val kills: Int,
    val nearMiss: Int, val fever: Int, val nextWorld: Int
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

class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("gemas_progress", Context.MODE_PRIVATE)

    fun load(): Progress {
        val raw = prefs.getString("progress", null) ?: return Progress()
        return try { Progress.fromJson(JSONObject(raw)) } catch (e: Exception) { Progress() }
    }

    fun save(p: Progress) {
        prefs.edit().putString("progress", p.toJson().toString()).apply()
    }

    /** Catat hasil ronde, kembalikan progres baru + XP yang didapat. */
    fun recordRun(p: Progress, r: RunResult): Pair<Progress, Int> {
        val today = Daily.today()
        val yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val streak = when (p.lastPlayDate) {
            today -> maxOf(p.streakDays, 1)
            yesterday -> p.streakDays + 1
            else -> 1
        }
        var xpGain = 10 + r.stars / 2 + r.kills / 3 + r.nearMiss * 2 + r.fever * 5
        if (p.lastPlayDate != today) xpGain += 25 // bonus main pertama hari ini
        val dailyTarget = Daily.targetFor(today)
        val dailyDone = (p.dailyDate == today && p.dailyDone) || r.score >= dailyTarget
        if (dailyDone && !(p.dailyDate == today && p.dailyDone)) xpGain += 30
        val tops = (p.topScores + r.score).sortedDescending().take(5)
        val next = p.copy(
            bestScore = maxOf(p.bestScore, r.score),
            topScores = tops,
            xp = p.xp + xpGain,
            totalStars = p.totalStars + r.stars,
            totalKills = p.totalKills + r.kills,
            totalNearMiss = p.totalNearMiss + r.nearMiss,
            totalFever = p.totalFever + r.fever,
            totalRounds = p.totalRounds + 1,
            streakDays = streak,
            lastPlayDate = today,
            dailyDate = today,
            dailyDone = dailyDone,
            nextWorld = r.nextWorld
        )
        save(next)
        return next to xpGain
    }
}
