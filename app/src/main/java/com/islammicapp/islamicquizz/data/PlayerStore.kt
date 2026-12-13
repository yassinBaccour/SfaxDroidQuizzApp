package com.islammicapp.islamicquizz.data

import android.content.Context
import com.islammicapp.islamicquizz.domain.Achievements
import com.islammicapp.islamicquizz.domain.Dates
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.Rewards
import com.islammicapp.islamicquizz.domain.SessionSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Lifeline(val price: Int, val label: String, val emoji: String) {
    FIFTY(25, "٥٠/٥٠", "✂️"),
    SKIP(20, "تخطّي", "⏭️"),
    TIME(15, "وقت إضافي", "⏱️"),
}

class PlayerStore(context: Context) {

    private val prefs = context.getSharedPreferences("player_v2", Context.MODE_PRIVATE)
    private val legacy = context.getSharedPreferences("preferences", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(PlayerState.fromJson(prefs.getString(KEY, null)))
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    init {
        importLegacy()
    }

    val current: PlayerState get() = _state.value

    @Synchronized
    fun update(block: (PlayerState) -> PlayerState) {
        val next = block(_state.value)
        _state.value = next
        prefs.edit().putString(KEY, next.toJson()).apply()
    }

    /** Reprise de l'ancienne version : on transforme l'ancien score en XP de départ. */
    private fun importLegacy() {
        if (_state.value.legacyImported) return
        val old = legacy.getInt("total_score", 0) +
            legacy.getInt("CorrectVsTimeGenerale", 0) * 5 +
            legacy.getInt("NbCorrectQAllGQuran", 0) * 5 +
            legacy.getInt("count_right_answare_questions", 0) * 5
        val bonus = old.coerceIn(0, 1500)
        update { it.copy(legacyImported = true, legacyBonus = bonus, xp = it.xp + bonus) }
    }

    fun consumeLegacyBonus() = update { it.copy(legacyBonus = 0) }

    // ---------------------------------------------------------------- récompense quotidienne

    fun canClaimDailyReward(): Boolean = current.rewardDay != Dates.today()

    fun dailyRewardAmount(): Int = 15 + 5 * (current.effectiveStreak(Dates.today()).coerceAtMost(7))

    fun claimDailyReward(): Int {
        if (!canClaimDailyReward()) return 0
        val amount = dailyRewardAmount()
        update { it.copy(coins = it.coins + amount, rewardDay = Dates.today()) }
        return amount
    }

    // ---------------------------------------------------------------- jokers

    fun count(l: Lifeline): Int = when (l) {
        Lifeline.FIFTY -> current.fifty
        Lifeline.SKIP -> current.skip
        Lifeline.TIME -> current.extraTime
    }

    private fun PlayerState.withLifeline(l: Lifeline, delta: Int): PlayerState = when (l) {
        Lifeline.FIFTY -> copy(fifty = (fifty + delta).coerceAtLeast(0))
        Lifeline.SKIP -> copy(skip = (skip + delta).coerceAtLeast(0))
        Lifeline.TIME -> copy(extraTime = (extraTime + delta).coerceAtLeast(0))
    }

    /** Consomme un joker ; false s'il n'en reste plus. */
    @Synchronized
    fun use(l: Lifeline): Boolean {
        if (count(l) <= 0) return false
        update { it.withLifeline(l, -1) }
        return true
    }

    @Synchronized
    fun buy(l: Lifeline): Boolean {
        if (current.coins < l.price) return false
        update { it.withLifeline(l, +1).copy(coins = it.coins - l.price) }
        return true
    }

    // ---------------------------------------------------------------- réglages

    fun setSound(on: Boolean) = update { it.copy(sound = on) }
    fun setHaptics(on: Boolean) = update { it.copy(haptics = on) }
    fun setTheme(mode: Int) = update { it.copy(theme = mode) }
    fun setPace(pace: Int) = update { it.copy(pace = pace.coerceIn(0, 2)) }

    fun resetAll() = update {
        PlayerState(legacyImported = true, sound = it.sound, haptics = it.haptics, theme = it.theme, pace = it.pace)
    }

    /**
     * Oublie les questions qui n'existent plus dans la banque (retirées ou reformulées par une mise à jour),
     * pour que « راجع أخطاءك » n'annonce pas des erreurs devenues introuvables.
     */
    @Synchronized
    fun forgetUnknownQuestions(known: (String) -> Boolean) {
        val s = current
        val seen = s.seen.filterTo(HashSet(), known)
        val wrong = s.wrong.filterTo(HashSet(), known)
        if (seen.size != s.seen.size || wrong.size != s.wrong.size) update { it.copy(seen = seen, wrong = wrong) }
    }

    // ---------------------------------------------------------------- fin de partie

    /** Enregistre une partie terminée et calcule ce qu'elle a rapporté. */
    @Synchronized
    fun commit(sum: SessionSummary): Rewards {
        val s = current
        val today = Dates.today()
        val spec = sum.spec
        val answered = sum.records.filter { !it.skipped }
        val correctRecs = answered.filter { it.isCorrect }
        val total = answered.size
        val correct = correctRecs.size
        val mult = Dates.xpMultiplier(spec.category)

        var base = correctRecs.sumOf { 10 + 5 * (it.item.difficulty - 1) }
        var bonus = 0
        var coins = correct / 2
        var stars = 0
        val previousStars = if (spec.kind == QuizKind.STAGE) s.starsOf(spec.category!!, spec.stage) else 0

        when (spec.kind) {
            QuizKind.STAGE -> {
                stars = when {
                    total > 0 && correct == total -> 3
                    total > 0 && correct * 10 >= total * 8 -> 2
                    total > 0 && correct * 10 >= total * 6 -> 1
                    else -> 0
                }
                bonus = stars * 15
                coins += (stars - previousStars).coerceAtLeast(0) * 10
            }
            QuizKind.DAILY -> if (s.dailyDoneDay != today) {
                bonus = 40 + correct * 3
                coins += 30
            }
            QuizKind.TIME, QuizKind.TRUEFALSE -> {
                base = sum.score / 4
                coins = correct / 3
            }
            QuizKind.REVIEW -> base = correctRecs.size * 6
        }
        val xpGain = (base + bonus) * mult

        val levelBefore = Progression.levelOf(s.xp).level
        val newXp = s.xp + xpGain
        val levelAfter = Progression.levelOf(newXp).level
        coins += (levelAfter - levelBefore) * 20

        val newStreak = when (s.lastActiveDay) {
            today -> maxOf(s.streak, 1)
            today - 1 -> s.streak + 1
            else -> 1
        }

        val wrongIds = answered.filter { !it.isCorrect }.map { it.item.id }
        val rightIds = correctRecs.map { it.item.id }
        val fixed = rightIds.count { it in s.wrong }

        val catAnswered = s.catAnswered.toMutableMap()
        val catCorrect = s.catCorrect.toMutableMap()
        for (r in answered) {
            val c = r.item.category ?: continue
            catAnswered[c] = (catAnswered[c] ?: 0) + 1
            if (r.isCorrect) catCorrect[c] = (catCorrect[c] ?: 0) + 1
        }

        val perfect = spec.kind in setOf(QuizKind.STAGE, QuizKind.DAILY, QuizKind.REVIEW) && total >= 5 && correct == total
        val record = (spec.kind == QuizKind.TIME && correct > s.bestTime && correct > 0) ||
            (spec.kind == QuizKind.TRUEFALSE && correct > s.bestTf && correct > 0)

        val newStars = if (spec.kind == QuizKind.STAGE && stars > previousStars)
            s.stars + ("${spec.category}:${spec.stage}" to stars) else s.stars

        var next = s.copy(
            xp = newXp,
            coins = s.coins + coins,
            streak = newStreak,
            bestStreak = maxOf(s.bestStreak, newStreak),
            lastActiveDay = today,
            dailyDoneDay = if (spec.kind == QuizKind.DAILY) today else s.dailyDoneDay,
            dailyCount = s.dailyCount + if (spec.kind == QuizKind.DAILY && s.dailyDoneDay != today) 1 else 0,
            stars = newStars,
            seen = s.seen + answered.map { it.item.id },
            wrong = (s.wrong - rightIds.toSet()) + wrongIds,
            answered = s.answered + total,
            correct = s.correct + correct,
            sessions = s.sessions + 1,
            perfectSessions = s.perfectSessions + if (perfect) 1 else 0,
            fixedMistakes = s.fixedMistakes + fixed,
            bestTime = if (spec.kind == QuizKind.TIME) maxOf(s.bestTime, correct) else s.bestTime,
            bestTf = if (spec.kind == QuizKind.TRUEFALSE) maxOf(s.bestTf, correct) else s.bestTf,
            bestCombo = maxOf(s.bestCombo, sum.maxCombo),
            catAnswered = catAnswered,
            catCorrect = catCorrect,
        )

        val unlocked = Achievements.newlyUnlocked(next)
        next = next.copy(
            achievements = next.achievements + unlocked.map { it.id },
            coins = next.coins + unlocked.size * 25,
        )
        update { next }

        val stageUnlocked = spec.kind == QuizKind.STAGE && previousStars == 0 && stars >= 1 && spec.stage < Categories.STAGES

        return Rewards(
            spec = spec, records = sum.records, correct = correct, total = total, score = sum.score,
            stars = stars, previousStars = previousStars, xp = xpGain, coins = coins + unlocked.size * 25,
            multiplier = mult, levelBefore = levelBefore, levelAfter = levelAfter,
            rankUp = Progression.rankIndex(levelAfter) > Progression.rankIndex(levelBefore),
            streak = newStreak, isRecord = record, newAchievements = unlocked, stageUnlocked = stageUnlocked,
        )
    }

    private companion object {
        const val KEY = "state"
    }
}
