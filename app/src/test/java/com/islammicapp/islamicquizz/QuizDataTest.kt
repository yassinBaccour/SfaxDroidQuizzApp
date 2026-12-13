package com.islammicapp.islamicquizz

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.PlayerState
import com.islammicapp.islamicquizz.domain.Achievements
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.QuizPicker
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
    fun everyThemeCanFillTheWholeJourneyWithoutRepeating() {
        val needed = Categories.STAGES * Categories.QUESTIONS_PER_STAGE
        for (cat in Categories.all) {
            val n = readArray(cat.id).length()
            assertTrue("${cat.id} : $n questions pour $needed places dans le parcours", n >= needed)
        }
    }

    @Test
    fun everyQuestionIsExplainedAndWellFormed() {
        for (name in Categories.all.map { it.id } + "truefalse") {
            val arr = readArray(name)
            for (i in 0 until arr.length()) {
                val q = arr.getJSONObject(i)
                val text = q.getString("q")
                val e = q.optString("e").trim()
                assertTrue("$name[$i] sans explication", e.length >= 8)
                assertTrue("$name[$i] énoncé trop long (${text.length})", text.length <= 220)
                assertTrue("$name[$i] explication trop longue (${e.length})", e.length <= 300)
                assertTrue("$name[$i] : point d'interrogation latin", !text.trimEnd().endsWith("?"))
                for (t in listOf(text, e) + (if (q.has("o")) (0 until 4).map { q.getJSONArray("o").getString(it) } else emptyList())) {
                    assertTrue("$name[$i] : espaces en trop dans « $t »", t == t.trim() && !t.contains("  "))
                    // signes coraniques que la police de l'interface ne sait pas dessiner
                    assertTrue("$name[$i] : signe non pris en charge dans « $t »", t.none { it == '\u0671' || it == '\u06DE' || it in '\u06D6'..'\u06ED' })
                }
            }
        }
    }

    @Test
    fun difficultiesAreAllRepresentedInEveryTheme() {
        for (cat in Categories.all) {
            val arr = readArray(cat.id)
            val count = IntArray(4)
            for (i in 0 until arr.length()) count[arr.getJSONObject(i).getInt("d")]++
            for (d in 1..3) {
                assertTrue("${cat.id} : seulement ${count[d]} questions de difficulté $d sur ${arr.length()}", count[d] >= 12 && count[d] * 10 >= arr.length())
            }
        }
    }

    @Test
    fun noQuestionIsAskedTwiceAcrossThemes() {
        val owner = HashMap<String, String>()
        for (cat in Categories.all) {
            val arr = readArray(cat.id)
            for (i in 0 until arr.length()) {
                val text = arr.getJSONObject(i).getString("q").trim()
                val previous = owner.put(text, "${cat.id}[$i]")
                assertTrue("« $text » est posée deux fois : $previous et ${cat.id}[$i]", previous == null)
            }
        }
    }

    @Test
    fun trueFalseBankIsBalanced() {
        val arr = readArray("truefalse")
        assertTrue("seulement ${arr.length()} affirmations", arr.length() >= 300)
        var yes = 0
        val texts = HashSet<String>()
        val d = IntArray(4)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.getBoolean("a")) yes++
            d[o.getInt("d")]++
            assertTrue("truefalse[$i] difficulté invalide", o.getInt("d") in 1..3)
            assertTrue("truefalse[$i] dupliquée", texts.add(o.getString("q").trim()))
        }
        assertTrue("trop déséquilibré : $yes vrais sur ${arr.length()}", yes * 100 in arr.length() * 40..arr.length() * 60)
        for (k in 1..3) assertTrue("trop peu d'affirmations de difficulté $k : ${d[k]}", d[k] * 10 >= arr.length())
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
    fun difficultyRisesAlongTheJourney() {
        var previousHard = -1f
        var previousEasy = 2f
        for (stage in 1..Categories.STAGES) {
            val w = QuizPicker.weightsFor(stage)
            assertEquals("étape $stage : les poids doivent totaliser 1", 1f, w.sum(), 0.001f)
            assertTrue("étape $stage : le difficile ne recule jamais", w[2] >= previousHard)
            assertTrue("étape $stage : le facile n'augmente jamais", w[0] <= previousEasy)
            previousHard = w[2]
            previousEasy = w[0]
        }
        assertEquals("pas de question difficile à la première étape", 0f, QuizPicker.weightsFor(1)[2], 0f)
        assertEquals("pas de question facile à la dernière étape", 0f, QuizPicker.weightsFor(Categories.STAGES)[0], 0f)
    }

    @Test
    fun arabicDigits() {
        assertEquals("١٢٠", 120.ar())
    }
}
