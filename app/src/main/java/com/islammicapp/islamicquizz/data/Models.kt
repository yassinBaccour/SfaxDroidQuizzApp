package com.islammicapp.islamicquizz.data

import kotlin.random.Random

/** Question à 4 choix, telle que stockée dans assets/questions/<thème>.json. */
data class Question(
    val id: String,
    val category: String,
    val text: String,
    val options: List<String>,
    val answer: Int,
    val difficulty: Int,
    val explanation: String?,
)

/** Affirmation « صحيح أم خطأ ». */
data class TfStatement(
    val id: String,
    val text: String,
    val answer: Boolean,
    val difficulty: Int,
    val explanation: String?,
)

/** Question prête à être affichée (QCM ou vrai/faux) : les options sont déjà mélangées. */
data class QuizItem(
    val id: String,
    val category: String?,
    val text: String,
    val options: List<String>,
    val correct: Int,
    val difficulty: Int,
    val explanation: String?,
    val isTrueFalse: Boolean = false,
)

fun Question.toItem(rng: Random): QuizItem {
    val order = options.indices.shuffled(rng)
    return QuizItem(
        id = id, category = category, text = text,
        options = order.map { options[it] },
        correct = order.indexOf(answer),
        difficulty = difficulty, explanation = explanation,
    )
}

fun TfStatement.toItem(): QuizItem = QuizItem(
    id = id, category = null, text = text,
    options = listOf("صحيح", "خطأ"),
    correct = if (answer) 0 else 1,
    difficulty = difficulty, explanation = explanation, isTrueFalse = true,
)
