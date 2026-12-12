package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Lifeline
import com.islammicapp.islamicquizz.data.Question
import com.islammicapp.islamicquizz.data.QuizItem
import com.islammicapp.islamicquizz.domain.AnswerRecord
import com.islammicapp.islamicquizz.domain.CHOSEN_SKIPPED
import com.islammicapp.islamicquizz.domain.CHOSEN_TIMEOUT
import com.islammicapp.islamicquizz.domain.Dates
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.Rewards
import com.islammicapp.islamicquizz.domain.SessionSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Phase { PLAYING, REVEALED, FINISHED }

/**
 * Moteur d'une partie, commun à tous les modes.
 *  - STAGE / DAILY / REVIEW : 10 questions, chrono par question, explication après chaque réponse.
 *  - TIME / TRUEFALSE : mode sans fin, chrono global, 3 vies, la difficulté monte.
 */
class QuizViewModel(val spec: QuizSpec) : ViewModel() {

    private val store = Graph.store
    private val picker = Graph.picker
    private val rng = Random.Default

    val endless = spec.kind == QuizKind.TIME || spec.kind == QuizKind.TRUEFALSE

    // --- configuration par mode
    val questionMs: Long = 20_000L
    private val totalMs: Long = if (spec.kind == QuizKind.TRUEFALSE) 45_000L else 60_000L
    private val bonusMs: Long = if (spec.kind == QuizKind.TRUEFALSE) 1_500L else 2_000L
    private val maxLives = 3

    private val fixedItems: List<QuizItem> = when (spec.kind) {
        QuizKind.STAGE -> picker.stage(spec.category!!, spec.stage, store.current)
        QuizKind.DAILY -> picker.daily(Dates.today(), store.current)
        QuizKind.REVIEW -> picker.review(store.current)
        else -> emptyList()
    }
    private val pool: List<Question> = if (spec.kind == QuizKind.TIME) picker.endlessPool(store.current) else emptyList()
    private val usedIds = HashSet<String>()

    // --- état observable
    var phase by mutableStateOf(Phase.PLAYING); private set
    var current by mutableStateOf<QuizItem?>(null); private set
    var index by mutableIntStateOf(0); private set
    var selected by mutableIntStateOf(-1); private set
    var hidden by mutableStateOf<Set<Int>>(emptySet()); private set
    var timeLeftMs by mutableLongStateOf(if (endless) totalMs else questionMs); private set
    var timeCapMs by mutableLongStateOf(if (endless) totalMs else questionMs); private set
    var lives by mutableIntStateOf(maxLives); private set
    var combo by mutableIntStateOf(0); private set
    var score by mutableIntStateOf(0); private set
    var correctCount by mutableIntStateOf(0); private set
    var rewards by mutableStateOf<Rewards?>(null); private set
    /** +x s ou -x s, affiché brièvement près du chrono. */
    var timeBonusFlash by mutableIntStateOf(0); private set

    val total: Int get() = if (endless) 0 else fixedItems.size
    val isEmpty: Boolean get() = !endless && fixedItems.isEmpty()
    val lastItemWasWrong: Boolean get() = selected != current?.correct

    private val records = ArrayList<AnswerRecord>()
    private var maxCombo = 0
    private var questionStart = System.currentTimeMillis()
    private var ticker: Job? = null
    private var advance: Job? = null

    init {
        if (!isEmpty) {
            loadNext()
            startTicker()
        } else {
            phase = Phase.FINISHED
        }
    }

    private fun loadNext() {
        val item = if (endless) {
            if (spec.kind == QuizKind.TIME) picker.nextEndless(pool, usedIds, correctCount, store.current, rng)
            else picker.nextTrueFalse(usedIds, correctCount, store.current, rng)
        } else fixedItems.getOrNull(index)
        if (item == null) {
            finish(); return
        }
        usedIds += item.id
        current = item
        selected = -1
        hidden = emptySet()
        phase = Phase.PLAYING
        questionStart = System.currentTimeMillis()
        if (!endless) {
            timeCapMs = questionMs
            timeLeftMs = questionMs
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            var last = System.currentTimeMillis()
            while (isActive && phase != Phase.FINISHED) {
                delay(50)
                val now = System.currentTimeMillis()
                val dt = now - last
                last = now
                if (phase == Phase.PLAYING) {
                    timeLeftMs = (timeLeftMs - dt).coerceAtLeast(0)
                    if (timeLeftMs == 0L) onTimeout()
                }
            }
        }
    }

    private fun onTimeout() {
        if (endless) {
            finish()
        } else {
            answer(CHOSEN_TIMEOUT)
        }
    }

    /** Appelé par l'écran ; renvoie vrai/faux pour déclencher le son adéquat. */
    fun answer(choice: Int): Boolean? {
        val item = current ?: return null
        if (phase != Phase.PLAYING) return null
        val ok = choice == item.correct
        selected = choice
        records += AnswerRecord(item, choice, System.currentTimeMillis() - questionStart)

        if (ok) {
            correctCount++
            combo++
            maxCombo = maxOf(maxCombo, combo)
            score += 10 * item.difficulty + (combo - 1).coerceAtMost(10) * 2
            if (endless) {
                timeLeftMs = (timeLeftMs + bonusMs).coerceAtMost(totalMs + 30_000L)
                timeCapMs = maxOf(timeCapMs, timeLeftMs)
                flash(+(bonusMs / 1000).toInt())
            }
        } else {
            combo = 0
            if (endless) lives--
        }

        phase = Phase.REVEALED
        scheduleAdvance(ok, item)
        return ok
    }

    private fun flash(v: Int) {
        timeBonusFlash = v
        viewModelScope.launch {
            delay(900)
            if (timeBonusFlash == v) timeBonusFlash = 0
        }
    }

    private fun scheduleAdvance(ok: Boolean, item: QuizItem) {
        advance?.cancel()
        val manual = !endless && item.explanation != null
        if (manual) return // le joueur lit l'explication puis touche « التالي »
        advance = viewModelScope.launch {
            delay(if (endless) (if (ok) 450 else 900) else (if (ok) 900 else 1500))
            next()
        }
    }

    /** Question suivante (ou fin de partie). */
    fun next() {
        if (phase != Phase.REVEALED) return
        advance?.cancel()
        if (endless) {
            if (lives <= 0) finish() else loadNext()
        } else {
            index++
            if (index >= fixedItems.size) finish() else loadNext()
        }
    }

    // ---------------------------------------------------------------- jokers

    fun useFifty(): Boolean {
        val item = current ?: return false
        if (phase != Phase.PLAYING || item.isTrueFalse || hidden.isNotEmpty()) return false
        if (!store.use(Lifeline.FIFTY)) return false
        hidden = item.options.indices.filter { it != item.correct }.shuffled(rng).take(2).toSet()
        return true
    }

    fun useSkip(): Boolean {
        val item = current ?: return false
        if (phase != Phase.PLAYING) return false
        if (!store.use(Lifeline.SKIP)) return false
        records += AnswerRecord(item, CHOSEN_SKIPPED, System.currentTimeMillis() - questionStart)
        phase = Phase.REVEALED
        selected = -1
        if (endless) loadNext() else {
            index++
            if (index >= fixedItems.size) finish() else loadNext()
        }
        return true
    }

    fun useExtraTime(): Boolean {
        if (phase != Phase.PLAYING) return false
        if (!store.use(Lifeline.TIME)) return false
        timeLeftMs += 10_000L
        timeCapMs = maxOf(timeCapMs, timeLeftMs)
        flash(10)
        return true
    }

    // ---------------------------------------------------------------- fin

    private fun finish() {
        if (phase == Phase.FINISHED) return
        ticker?.cancel()
        advance?.cancel()
        phase = Phase.FINISHED
        rewards = store.commit(SessionSummary(spec, records.toList(), score, maxCombo))
    }

    override fun onCleared() {
        ticker?.cancel()
        advance?.cancel()
    }
}
