package com.islammicapp.islamicquizz

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.QuizItem
import com.islammicapp.islamicquizz.domain.Pace
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizTimer
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuizTimerTest {

    private val questionsDir = File("src/main/assets/questions")

    private fun mcq(text: String, options: List<String>, d: Int) =
        QuizItem("x", "quran", text, options, 0, d, null)

    private fun tf(text: String, d: Int) =
        QuizItem("y", null, text, listOf("صحيح", "خطأ"), 0, d, null, isTrueFalse = true)

    private val short = mcq("كم عدد سور القرآن الكريم؟", listOf("114", "110", "120", "100"), 1)
    private val long = mcq(
        "من الصحابي الذي أشار على النبي ﷺ بحفر الخندق حول المدينة المنورة في غزوة الأحزاب في السنة الخامسة للهجرة؟",
        listOf("سلمان الفارسي رضي الله عنه", "سعد بن معاذ رضي الله عنه", "الحباب بن المنذر رضي الله عنه", "عبد الله بن رواحة رضي الله عنه"), 3,
    )

    /** Toutes les questions de la banque, prêtes à être chronométrées. */
    private fun bank(): List<QuizItem> {
        val out = ArrayList<QuizItem>()
        for (cat in Categories.all) {
            val arr = JSONArray(File(questionsDir, "${cat.id}.json").readText(Charsets.UTF_8))
            for (i in 0 until arr.length()) {
                val q = arr.getJSONObject(i)
                val o = q.getJSONArray("o")
                out += mcq(q.getString("q"), (0 until o.length()).map { o.getString(it) }, q.getInt("d"))
            }
        }
        val arr = JSONArray(File(questionsDir, "truefalse.json").readText(Charsets.UTF_8))
        for (i in 0 until arr.length()) arr.getJSONObject(i).let { out += tf(it.getString("q"), it.getInt("d")) }
        return out
    }

    @Test
    fun aLongHardQuestionGetsMoreTimeThanAShortEasyOne() {
        val a = QuizTimer.allowedMs(short, QuizKind.DAILY)
        val b = QuizTimer.allowedMs(long, QuizKind.DAILY)
        assertTrue("courte=$a longue=$b", b >= a + 5_000)
        assertTrue("une question courte et facile doit rester rapide : $a", a <= 9_000)
    }

    @Test
    fun difficultyAloneAddsThinkingTime() {
        val easy = QuizTimer.baseMs(short.copy(difficulty = 1))
        val medium = QuizTimer.baseMs(short.copy(difficulty = 2))
        val hard = QuizTimer.baseMs(short.copy(difficulty = 3))
        assertTrue(easy < medium && medium < hard)
    }

    @Test
    fun noQuestionOfTheBankIsLeftAMinute() {
        val items = bank()
        assertTrue(items.size > 500)
        for (item in items) {
            for (kind in QuizKind.entries) {
                val ms = QuizTimer.allowedMs(item, kind, stage = 1)
                val max = if (kind == QuizKind.REVIEW || kind == QuizKind.STAGE || kind == QuizKind.DAILY) 25_000L else 20_000L
                assertTrue("${item.text} ($kind) : $ms ms", ms in 3_000L..max)
                assertEquals("durée arrondie à la seconde", 0L, ms % 1000L)
            }
            if (item.isTrueFalse) assertTrue(QuizTimer.allowedMs(item, QuizKind.TRUEFALSE) <= 10_000L)
        }
        // en moyenne, une question à choix multiples laisse nettement moins que les 20 s d'avant
        val mcqAvg = items.filter { !it.isTrueFalse }.map { QuizTimer.allowedMs(it, QuizKind.DAILY) }.average()
        assertTrue("moyenne QCM = $mcqAvg ms", mcqAvg in 9_000.0..15_000.0)
    }

    @Test
    fun stagesGetTighterAndReviewIsRelaxed() {
        val first = QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 1)
        val last = QuizTimer.allowedMs(long, QuizKind.STAGE, stage = Categories.STAGES)
        assertTrue("étape 1 = $first, dernière = $last", first > last)
        assertTrue(QuizTimer.allowedMs(long, QuizKind.REVIEW) > QuizTimer.allowedMs(long, QuizKind.DAILY))
        // une étape hors bornes ne casse rien
        assertEquals(first, QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 0))
        assertEquals(last, QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 99))
    }

    @Test
    fun endlessChallengesSpeedUpThenStopShrinking() {
        val start = QuizTimer.allowedMs(long, QuizKind.TIME, solved = 0)
        val later = QuizTimer.allowedMs(long, QuizKind.TIME, solved = 20)
        val expert = QuizTimer.allowedMs(long, QuizKind.TIME, solved = 40)
        assertTrue("$start > $later > $expert", start > later && later > expert)
        assertEquals(expert, QuizTimer.allowedMs(long, QuizKind.TIME, solved = 500))
        assertTrue(expert >= 5_000L)
        val statement = tf("أول الخلفاء الراشدين هو أبو بكر الصديق رضي الله عنه.", 1)
        assertTrue(QuizTimer.allowedMs(statement, QuizKind.TRUEFALSE, solved = 500) >= 3_000L)
    }

    @Test
    fun playerPaceScalesTheJourneyButNotTheChallenges() {
        val normal = QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 3, pace = Pace.NORMAL)
        assertTrue(QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 3, pace = Pace.RELAXED) > normal)
        assertTrue(QuizTimer.allowedMs(long, QuizKind.STAGE, stage = 3, pace = Pace.FAST) < normal)
        assertEquals(
            QuizTimer.allowedMs(long, QuizKind.TIME, pace = Pace.NORMAL),
            QuizTimer.allowedMs(long, QuizKind.TIME, pace = Pace.RELAXED),
        )
        assertEquals(Pace.NORMAL, Pace.of(1))
        assertEquals(Pace.NORMAL, Pace.of(42))
    }

    @Test
    fun vowelMarksAndPunctuationDoNotBuyTime() {
        val plain = mcq("ما معنى الصمد", listOf("أ", "ب", "ج", "د"), 2)
        val marked = mcq("مَا مَعْنَى الصَّمَدِ؟!", listOf("أ", "ب", "ج", "د"), 2)
        assertEquals(QuizTimer.baseMs(plain), QuizTimer.baseMs(marked))
    }
}
