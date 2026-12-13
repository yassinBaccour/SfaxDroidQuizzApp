package com.islammicapp.islamicquizz.domain

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.QuizItem
import kotlin.math.roundToLong

/**
 * Rythme du minuteur, au choix du joueur (réglages). Il ne s'applique pas aux défis sans fin,
 * pour que les records restent comparables d'un joueur à l'autre.
 */
enum class Pace(val factor: Float, val label: String) {
    RELAXED(1.4f, "هادئ"),
    NORMAL(1f, "عادي"),
    FAST(0.8f, "سريع");

    companion object {
        fun of(index: Int): Pace = entries.getOrElse(index) { NORMAL }
    }
}

/**
 * Temps accordé pour répondre, calculé question par question au lieu d'une durée fixe :
 * le temps de lire l'énoncé et les réponses, plus un temps de réflexion qui croît avec la difficulté.
 * Une question courte et facile laisse ainsi 8 à 10 s, une question longue et difficile jusqu'à 25 s.
 */
object QuizTimer {

    /** Lecture posée de l'arabe : une douzaine de lettres par seconde pour l'énoncé. */
    private const val READ_QUESTION_MS = 85L

    /** Les réponses se parcourent plus vite qu'elles ne se lisent. */
    private const val READ_OPTION_MS = 60L

    /** Réflexion et geste, par difficulté (1, 2, 3). */
    private val THINK_MCQ = longArrayOf(5_000, 6_000, 7_500)
    private val THINK_TF = longArrayOf(3_000, 3_800, 4_600)

    /** Marge offerte sur la première question d'une partie, le temps de s'installer. */
    const val FIRST_QUESTION_GRACE_MS = 1_500L

    /** Ce qu'il faut pour lire la question et y réfléchir, indépendamment du mode de jeu. */
    fun baseMs(item: QuizItem): Long {
        val d = item.difficulty.coerceIn(1, 3) - 1
        val question = letters(item.text) * READ_QUESTION_MS
        return if (item.isTrueFalse) THINK_TF[d] + question
        else THINK_MCQ[d] + question + item.options.sumOf { letters(it) } * READ_OPTION_MS
    }

    /**
     * @param stage étape du parcours (1..[Categories.STAGES]) : le rythme se resserre d'étape en étape.
     * @param solved bonnes réponses déjà données dans un défi sans fin : le rythme s'accélère.
     * @return une durée en millisecondes, arrondie à la seconde.
     */
    fun allowedMs(item: QuizItem, kind: QuizKind, stage: Int = 1, solved: Int = 0, pace: Pace = Pace.NORMAL): Long {
        val endless = kind == QuizKind.TIME || kind == QuizKind.TRUEFALSE
        val mode = when (kind) {
            QuizKind.STAGE -> {
                val last = (Categories.STAGES - 1).coerceAtLeast(1)
                1.10f - 0.20f * (stage.coerceIn(1, Categories.STAGES) - 1) / last
            }
            QuizKind.DAILY -> 1f
            QuizKind.REVIEW -> 1.25f
            QuizKind.TIME, QuizKind.TRUEFALSE -> (1f - 0.0125f * solved.coerceAtLeast(0)).coerceAtLeast(0.6f)
        }
        val bounds = when {
            item.isTrueFalse -> if (endless) 3_000L..10_000L else 4_000L..14_000L
            else -> if (endless) 5_000L..20_000L else 7_000L..25_000L
        }
        val ms = (baseMs(item) * mode).toLong().coerceIn(bounds.first, bounds.last)
        val player = if (endless) 1f else pace.factor
        return (ms * player / 1000f).roundToLong() * 1000L
    }

    /** Lettres et chiffres réellement lus : ni espaces, ni ponctuation, ni signes de vocalisation. */
    private fun letters(s: String): Int = s.count { it.isLetterOrDigit() }
}
