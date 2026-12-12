package com.islammicapp.islamicquizz

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.PlayerState
import com.islammicapp.islamicquizz.domain.Achievements
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.ar
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuizDataTest {

    private val questionsDir = File("src/main/assets/questions")

    private fun readArray(name: String) = JSONArray(File(questionsDir, "$name.json").readText(Charsets.UTF_8))

    @Test
    fun everyCategoryHasEnoughValidQuestions() {
        for (cat in Categories.all) {
            val arr = readArray(cat.id)
            // 6 étapes × 10 questions : il faut de quoi varier les parties
            assertTrue("${cat.id} n'a que ${arr.length()} questions", arr.length() >= 40)
            val texts = HashSet<String>()
            for (i in 0 until arr.length()) {
                val q = arr.getJSONObject(i)
                val opts = q.getJSONArray("o")
                assertEquals("${cat.id}[$i] doit avoir 4 options", 4, opts.length())
                val options = (0 until 4).map { opts.getString(it).trim() }
                assertEquals("${cat.id}[$i] options en double", 4, options.toSet().size)
                assertTrue("${cat.id}[$i] options vides", options.none { it.isEmpty() })
                assertTrue("${cat.id}[$i] index de réponse invalide", q.getInt("a") in 0..3)
                assertTrue("${cat.id}[$i] difficulté invalide", q.getInt("d") in 1..3)
                assertTrue("${cat.id}[$i] question dupliquée", texts.add(q.getString("q").trim()))
            }
        }
    }

    @Test
    fun trueFalseBankIsBalanced() {
        val arr = readArray("truefalse")
        assertTrue(arr.length() >= 100)
        var yes = 0
        for (i in 0 until arr.length()) if (arr.getJSONObject(i).getBoolean("a")) yes++
        assertTrue("trop déséquilibré : $yes vrais sur ${arr.length()}", yes in arr.length() / 3..arr.length() * 2 / 3)
    }

    @Test
    fun levelsGrowAndRanksAreCapped() {
        assertEquals(1, Progression.levelOf(0).level)
        assertEquals(2, Progression.levelOf(Progression.costOf(1)).level)
        assertEquals(1, Progression.levelOf(Progression.costOf(1) - 1).level)
        assertEquals(Progression.ranks.lastIndex, Progression.rankIndex(10_000))
        assertEquals(0, Progression.rankIndex(1))
        assertEquals(1, Progression.rankIndex(6))
    }

    @Test
    fun playerStateSurvivesSerialization() {
        val s = PlayerState(
            xp = 1234, coins = 77, streak = 4, stars = mapOf("quran:1" to 3, "seerah:2" to 1),
            seen = setOf("a", "b"), wrong = setOf("c"), achievements = setOf("first_steps"), theme = 2,
        )
        assertEquals(s, PlayerState.fromJson(s.toJson()))
        assertEquals(PlayerState(), PlayerState.fromJson("not json"))
    }

    @Test
    fun achievementIdsAreUniqueAndFreshPlayerHasNone() {
        assertEquals(Achievements.all.size, Achievements.all.map { it.id }.toSet().size)
        assertTrue(Achievements.newlyUnlocked(PlayerState()).isEmpty())
    }

    @Test
    fun arabicDigits() {
        assertEquals("١٢٠", 120.ar())
    }
}
