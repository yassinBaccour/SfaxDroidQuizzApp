package com.islammicapp.islamicquizz.domain

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.PlayerState
import com.islammicapp.islamicquizz.data.Question
import com.islammicapp.islamicquizz.data.QuestionRepository
import com.islammicapp.islamicquizz.data.QuizItem
import com.islammicapp.islamicquizz.data.toItem
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Choisit les questions de chaque partie. Deux principes font « vivre » le jeu :
 * la difficulté monte d'étape en étape, et les questions jamais vues sont favorisées,
 * si bien qu'une même étape rejouée propose de nouvelles questions.
 */
class QuizPicker(private val repo: QuestionRepository) {

    companion object {
        /**
         * Poids de tirage par difficulté (1, 2, 3), du début à la fin du parcours d'un thème.
         * La table est lue en proportion du nombre d'étapes : elle reste valable si [Categories.STAGES] change.
         */
        private val stageWeights = listOf(
            floatArrayOf(0.80f, 0.20f, 0.00f),
            floatArrayOf(0.65f, 0.35f, 0.00f),
            floatArrayOf(0.50f, 0.40f, 0.10f),
            floatArrayOf(0.35f, 0.50f, 0.15f),
            floatArrayOf(0.25f, 0.50f, 0.25f),
            floatArrayOf(0.15f, 0.50f, 0.35f),
            floatArrayOf(0.10f, 0.45f, 0.45f),
            floatArrayOf(0.05f, 0.40f, 0.55f),
            floatArrayOf(0.00f, 0.35f, 0.65f),
            floatArrayOf(0.00f, 0.20f, 0.80f),
        )

        /** Poids des difficultés 1, 2, 3 pour l'étape [stage] (1..[Categories.STAGES]). */
        fun weightsFor(stage: Int): FloatArray {
            val last = (Categories.STAGES - 1).coerceAtLeast(1)
            val t = (stage.coerceIn(1, Categories.STAGES) - 1) / last.toFloat()
            return stageWeights[(t * stageWeights.lastIndex).roundToInt()]
        }
    }

    fun stage(cat: String, stage: Int, state: PlayerState, rng: Random = Random.Default): List<QuizItem> {
        val w = weightsFor(stage)
        val picked = weightedSample(
            repo.questions(cat), Categories.QUESTIONS_PER_STAGE, rng,
        ) { q -> w[q.difficulty - 1] * (if (q.id in state.seen) 1f else 4f) + 0.02f }
        return picked.map { it.toItem(rng) }.shuffled(rng)
    }

    /** Défi du jour : 10 questions identiques pour tous les joueurs d'un même jour. */
    fun daily(day: Long, state: PlayerState): List<QuizItem> {
        val rng = Random(day * 7919L + 13)
        val level = Progression.levelOf(state.xp).level
        val pool = Categories.all.filter { it.unlockLevel <= level }.flatMap { repo.questions(it.id) }
            .sortedBy { it.id } // ordre stable avant tirage seedé
        val picked = weightedSample(pool, 10, rng) { q ->
            when (q.difficulty) { 1 -> 0.8f; 2 -> 1.0f; else -> 0.6f }
        }
        return picked.map { it.toItem(rng) }
    }

    /** Révision : les questions où le joueur s'est trompé. */
    fun review(state: PlayerState, rng: Random = Random.Default): List<QuizItem> =
        state.wrong.shuffled(rng).mapNotNull { repo.itemById(it, rng) }.take(10)

    /** Réservoir des modes sans fin : tous les thèmes ouverts. */
    fun endlessPool(state: PlayerState): List<Question> {
        val level = Progression.levelOf(state.xp).level
        return Categories.all.filter { it.unlockLevel <= level }.flatMap { repo.questions(it.id) }
    }

    /**
     * Prochaine question d'un mode sans fin ; la difficulté augmente avec le nombre de bonnes réponses [n].
     * [used] évite de reposer une question déjà posée dans la partie.
     */
    fun nextEndless(pool: List<Question>, used: Set<String>, n: Int, state: PlayerState, rng: Random): QuizItem? {
        val d3 = (0.05f + n * 0.025f).coerceAtMost(0.55f)
        val d1 = (0.70f - n * 0.03f).coerceAtLeast(0.10f)
        val d2 = 1f - d1 - d3
        val w = floatArrayOf(d1, d2, d3)
        val candidates = pool.filter { it.id !in used }
        return weightedSample(candidates, 1, rng) { q ->
            w[q.difficulty - 1] * (if (q.id in state.seen) 1f else 3f) + 0.01f
        }.firstOrNull()?.toItem(rng)
    }

    fun nextTrueFalse(used: Set<String>, n: Int, state: PlayerState, rng: Random): QuizItem? {
        val d3 = (0.05f + n * 0.02f).coerceAtMost(0.45f)
        val d1 = (0.65f - n * 0.025f).coerceAtLeast(0.15f)
        val w = floatArrayOf(d1, 1f - d1 - d3, d3)
        val candidates = repo.trueFalse().filter { it.id !in used }
        return weightedSample(candidates, 1, rng) { s ->
            w[s.difficulty - 1] * (if (s.id in state.seen) 1f else 3f) + 0.01f
        }.firstOrNull()?.toItem()
    }

    private fun <T> weightedSample(items: List<T>, n: Int, rng: Random, weight: (T) -> Float): List<T> {
        val pool = items.toMutableList()
        val weights = pool.map { weight(it).coerceAtLeast(0.001f) }.toMutableList()
        val out = ArrayList<T>(n)
        while (out.size < n && pool.isNotEmpty()) {
            var r = rng.nextFloat() * weights.sum()
            var idx = 0
            while (idx < pool.lastIndex && r >= weights[idx]) {
                r -= weights[idx]
                idx++
            }
            out += pool.removeAt(idx)
            weights.removeAt(idx)
        }
        return out
    }
}
