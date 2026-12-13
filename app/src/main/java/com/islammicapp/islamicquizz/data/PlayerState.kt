package com.islammicapp.islamicquizz.data

import org.json.JSONArray
import org.json.JSONObject

/** Tout ce qui persiste entre deux parties. */
data class PlayerState(
    val xp: Long = 0,
    val coins: Int = 50,
    val fifty: Int = 3,
    val skip: Int = 3,
    val extraTime: Int = 3,

    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDay: Long = -1,
    val dailyDoneDay: Long = -1,
    val rewardDay: Long = -1,

    /** "<thème>:<étape>" → 0..3 étoiles. */
    val stars: Map<String, Int> = emptyMap(),
    val seen: Set<String> = emptySet(),
    val wrong: Set<String> = emptySet(),

    val answered: Int = 0,
    val correct: Int = 0,
    val sessions: Int = 0,
    val perfectSessions: Int = 0,
    val dailyCount: Int = 0,
    val fixedMistakes: Int = 0,
    val bestTime: Int = 0,
    val bestTf: Int = 0,
    val bestCombo: Int = 0,
    val catAnswered: Map<String, Int> = emptyMap(),
    val catCorrect: Map<String, Int> = emptyMap(),

    val achievements: Set<String> = emptySet(),

    val sound: Boolean = true,
    val haptics: Boolean = true,
    /** 0 = automatique, 1 = sombre, 2 = clair. */
    val theme: Int = 1,
    /** Rythme du minuteur : 0 = posé, 1 = normal, 2 = rapide (voir domain.Pace). */
    val pace: Int = 1,

    val legacyImported: Boolean = false,
    /** XP offerte en reprise de l'ancienne version, à annoncer une fois. */
    val legacyBonus: Int = 0,
) {
    fun starsOf(cat: String, stage: Int): Int = stars["$cat:$stage"] ?: 0
    fun totalStars(): Int = stars.values.sum()
    fun starsIn(cat: String): Int = (1..Categories.STAGES).sumOf { starsOf(cat, it) }

    fun isStageUnlocked(cat: String, stage: Int): Boolean = stage <= 1 || starsOf(cat, stage - 1) >= 1

    /** Série effective : une série non entretenue hier ou aujourd'hui est cassée. */
    fun effectiveStreak(today: Long): Int = if (lastActiveDay >= today - 1) streak else 0

    fun toJson(): String {
        val o = JSONObject()
        o.put("xp", xp).put("coins", coins).put("fifty", fifty).put("skip", skip).put("extraTime", extraTime)
        o.put("streak", streak).put("bestStreak", bestStreak).put("lastActiveDay", lastActiveDay)
        o.put("dailyDoneDay", dailyDoneDay).put("rewardDay", rewardDay)
        o.put("stars", mapToJson(stars)).put("seen", JSONArray(seen.toList())).put("wrong", JSONArray(wrong.toList()))
        o.put("answered", answered).put("correct", correct).put("sessions", sessions)
        o.put("perfectSessions", perfectSessions).put("dailyCount", dailyCount).put("fixedMistakes", fixedMistakes)
        o.put("bestTime", bestTime).put("bestTf", bestTf).put("bestCombo", bestCombo)
        o.put("catAnswered", mapToJson(catAnswered)).put("catCorrect", mapToJson(catCorrect))
        o.put("achievements", JSONArray(achievements.toList()))
        o.put("sound", sound).put("haptics", haptics).put("theme", theme).put("pace", pace)
        o.put("legacyImported", legacyImported).put("legacyBonus", legacyBonus)
        return o.toString()
    }

    companion object {
        fun fromJson(json: String?): PlayerState {
            if (json.isNullOrBlank()) return PlayerState()
            return try {
                val o = JSONObject(json)
                val d = PlayerState()
                PlayerState(
                    xp = o.optLong("xp", d.xp), coins = o.optInt("coins", d.coins),
                    fifty = o.optInt("fifty", d.fifty), skip = o.optInt("skip", d.skip),
                    extraTime = o.optInt("extraTime", d.extraTime),
                    streak = o.optInt("streak"), bestStreak = o.optInt("bestStreak"),
                    lastActiveDay = o.optLong("lastActiveDay", -1),
                    dailyDoneDay = o.optLong("dailyDoneDay", -1), rewardDay = o.optLong("rewardDay", -1),
                    stars = jsonToMap(o.optJSONObject("stars")),
                    seen = jsonToSet(o.optJSONArray("seen")), wrong = jsonToSet(o.optJSONArray("wrong")),
                    answered = o.optInt("answered"), correct = o.optInt("correct"), sessions = o.optInt("sessions"),
                    perfectSessions = o.optInt("perfectSessions"), dailyCount = o.optInt("dailyCount"),
                    fixedMistakes = o.optInt("fixedMistakes"),
                    bestTime = o.optInt("bestTime"), bestTf = o.optInt("bestTf"), bestCombo = o.optInt("bestCombo"),
                    catAnswered = jsonToMap(o.optJSONObject("catAnswered")),
                    catCorrect = jsonToMap(o.optJSONObject("catCorrect")),
                    achievements = jsonToSet(o.optJSONArray("achievements")),
                    sound = o.optBoolean("sound", true), haptics = o.optBoolean("haptics", true),
                    theme = o.optInt("theme", d.theme),
                    pace = o.optInt("pace", d.pace).coerceIn(0, 2),
                    legacyImported = o.optBoolean("legacyImported"), legacyBonus = o.optInt("legacyBonus"),
                )
            } catch (_: Exception) {
                PlayerState()
            }
        }

        private fun mapToJson(m: Map<String, Int>) = JSONObject().also { j -> m.forEach { (k, v) -> j.put(k, v) } }

        private fun jsonToMap(o: JSONObject?): Map<String, Int> {
            if (o == null) return emptyMap()
            val out = HashMap<String, Int>()
            for (k in o.keys()) out[k] = o.optInt(k)
            return out
        }

        private fun jsonToSet(a: JSONArray?): Set<String> {
            if (a == null) return emptySet()
            val out = HashSet<String>(a.length())
            for (i in 0 until a.length()) out += a.optString(i)
            return out
        }
    }
}
