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
import com.islammicapp.islamicquizz.domain.Pace
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.QuizTimer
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
 *  - STAGE / DAILY / REVIEW : 10 questions, explication après chaque réponse.
 *  - TIME / TRUEFALSE : mode sans fin, 3 vies, la difficulté monte et le temps se resserre.
 * Dans tous les modes, chaque question a son propre compte à rebours, calculé par [QuizTimer]
 * d'après sa longueur et sa difficulté ; le laisser s'écouler compte comme une erreur.
 */
class QuizViewModel(val spec: QuizSpec) : ViewModel() {

    private val store = Graph.store
    private val picker = Graph.picker
    private val rng = Random.Default

    val endless = spec.kind == QuizKind.TIME || spec.kind == QuizKind.TRUEFALSE

    // --- configuration par mode
    private val maxLives = 3
    private val pace = Pace.of(store.current.pace)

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
    var timeLeftMs by mutableLongStateOf(0L); private set
    /** Valeur pleine de l'anneau du chrono : le temps accordé, relevé si un joker en ajoute. */
    var timeCapMs by mutableLongStateOf(1L); private set
    var lives by mutableIntStateOf(maxLives); private set
    var combo by mutableIntStateOf(0); private set
    var score by mutableIntStateOf(0); private set
    var correctCount by mutableIntStateOf(0); private set
    var rewards by mutableStateOf<Rewards?>(null); private set
    /** +x s, affiché brièvement près du chrono (joker « وقت إضافي »). */
    var timeBonusFlash by mutableIntStateOf(0); private set
    /** Questions perdues au temps depuis le début ; l'écran s'en sert pour le retour sonore. */
    var timeouts by mutableIntStateOf(0); private set
    /** Chrono suspendu : application en arrière-plan ou fenêtre de confirmation ouverte. */
    var paused by mutableStateOf(false)

    val total: Int get() = if (endless) 0 else fixedItems.size
    val isEmpty: Boolean get() = !endless && fixedItems.isEmpty()
    val lastItemWasWrong: Boolean get() = selected != current?.correct

    private val records = ArrayList<AnswerRecord>()
    private var maxCombo = 0
    /** Temps accordé à la question en cours, et temps déjà passé dessus (hors pauses). */
    private var allowedMs = 1L
    private var spentMs = 0L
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
        spentMs = 0L
        allowedMs = QuizTimer.allowedMs(item, spec.kind, spec.stage, correctCount, pace) +
            if (records.isEmpty()) QuizTimer.FIRST_QUESTION_GRACE_MS else 0L
        timeCapMs = allowedMs
        timeLeftMs = allowedMs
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
                if (phase == Phase.PLAYING && !paused) {
                    spentMs += dt
                    timeLeftMs = (timeLeftMs - dt).coerceAtLeast(0)
                    if (timeLeftMs == 0L) answer(CHOSEN_TIMEOUT) // temps écoulé : une erreur (et une vie dans les défis)
                }
            }
        }
    }

    /** Appelé par l'écran ; renvoie vrai/faux pour déclencher le son adéquat. */
    fun answer(choice: Int): Boolean? {
        val item = current ?: return null
        if (phase != Phase.PLAYING) return null
        val ok = choice == item.correct
        selected = choice
        records += AnswerRecord(item, choice, spentMs, allowedMs)

        if (ok) {
            correctCount++
            combo++
            maxCombo = maxOf(maxCombo, combo)
            // points : difficulté + série en cours, et dans les défis une prime de rapidité
            val speed = if (endless) (SPEED_BONUS * timeLeftMs / allowedMs).toInt().coerceIn(0, SPEED_BONUS) else 0
            score += 10 * item.difficulty + (combo - 1).coerceAtMost(10) * 2 + speed
        } else {
            combo = 0
            if (endless) lives--
            if (choice == CHOSEN_TIMEOUT) timeouts++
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
        records += AnswerRecord(item, CHOSEN_SKIPPED, spentMs, allowedMs)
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

    private companion object {
        /** Points offerts au plus pour une réponse éclair dans les défis sans fin. */
        const val SPEED_BONUS = 5
    }
}
