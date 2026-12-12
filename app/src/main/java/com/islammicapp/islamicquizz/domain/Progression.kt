package com.islammicapp.islamicquizz.domain

data class Rank(val name: String, val moon: Float)

data class LevelInfo(val level: Int, val xpIntoLevel: Long, val xpForNext: Long) {
    val progress: Float get() = if (xpForNext <= 0) 1f else (xpIntoLevel.toFloat() / xpForNext).coerceIn(0f, 1f)
}

/**
 * Progression du joueur : XP → niveau → rang.
 * Les rangs suivent les phases de la lune : du premier croissant jusqu'à la pleine lune (بدر).
 */
object Progression {

    val ranks = listOf(
        Rank("مبتدئ", 0.10f),
        Rank("طالب علم", 0.22f),
        Rank("متعلّم", 0.34f),
        Rank("مجتهد", 0.46f),
        Rank("باحث", 0.58f),
        Rank("متقن", 0.70f),
        Rank("نابغة", 0.80f),
        Rank("حكيم", 0.89f),
        Rank("مرجع", 0.95f),
        Rank("بدر المعرفة", 1.00f),
    )

    const val LEVELS_PER_RANK = 5

    /** XP nécessaire pour passer du niveau [level] au suivant. */
    fun costOf(level: Int): Long = 100L + 40L * (level - 1)

    fun levelOf(xp: Long): LevelInfo {
        var level = 1
        var remaining = xp.coerceAtLeast(0)
        while (remaining >= costOf(level)) {
            remaining -= costOf(level)
            level++
        }
        return LevelInfo(level, remaining, costOf(level))
    }

    fun rankIndex(level: Int): Int = ((level - 1) / LEVELS_PER_RANK).coerceIn(0, ranks.lastIndex)
    fun rankOf(level: Int): Rank = ranks[rankIndex(level)]

    /** Niveau à atteindre pour le prochain rang, ou null si déjà au sommet. */
    fun nextRankLevel(level: Int): Int? {
        val idx = rankIndex(level)
        return if (idx >= ranks.lastIndex) null else (idx + 1) * LEVELS_PER_RANK + 1
    }
}
