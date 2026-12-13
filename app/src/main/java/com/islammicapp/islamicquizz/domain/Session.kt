package com.islammicapp.islamicquizz.domain

import com.islammicapp.islamicquizz.data.QuizItem

enum class QuizKind { STAGE, DAILY, TIME, TRUEFALSE, REVIEW }

/** Description d'une partie (ce que l'on lance depuis l'accueil / la carte des étapes). */
data class QuizSpec(val kind: QuizKind, val category: String? = null, val stage: Int = 0)

const val CHOSEN_TIMEOUT = -1
const val CHOSEN_SKIPPED = -2

/**
 * @param timeMs temps mis à répondre.
 * @param allowedMs temps qui était accordé pour cette question (0 si inconnu).
 */
data class AnswerRecord(val item: QuizItem, val chosen: Int, val timeMs: Long, val allowedMs: Long = 0) {
    val skipped: Boolean get() = chosen == CHOSEN_SKIPPED
    val timedOut: Boolean get() = chosen == CHOSEN_TIMEOUT
    val isCorrect: Boolean get() = chosen == item.correct
}

data class SessionSummary(
    val spec: QuizSpec,
    val records: List<AnswerRecord>,
    /** Score des modes sans fin (défi du temps / vrai-faux). */
    val score: Int = 0,
    val maxCombo: Int = 0,
)

/** Ce que la partie a rapporté, affiché sur l'écran de résultat. */
data class Rewards(
    val spec: QuizSpec,
    val records: List<AnswerRecord>,
    val correct: Int,
    val total: Int,
    val score: Int,
    val stars: Int,
    val previousStars: Int,
    val xp: Int,
    val coins: Int,
    val multiplier: Int,
    val levelBefore: Int,
    val levelAfter: Int,
    val rankUp: Boolean,
    val streak: Int,
    val isRecord: Boolean,
    val newAchievements: List<Achievement>,
    val stageUnlocked: Boolean,
) {
    val leveledUp: Boolean get() = levelAfter > levelBefore
}
