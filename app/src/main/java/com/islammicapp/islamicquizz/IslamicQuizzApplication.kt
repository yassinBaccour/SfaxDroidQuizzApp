package com.islammicapp.islamicquizz

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import com.islammicapp.islamicquizz.data.PlayerStore
import com.islammicapp.islamicquizz.data.QuestionRepository
import com.islammicapp.islamicquizz.domain.QuizPicker

/** Singletons de l'application (pas besoin d'un framework d'injection pour cette taille). */
object Graph {
    lateinit var repository: QuestionRepository
        private set
    lateinit var store: PlayerStore
        private set
    lateinit var picker: QuizPicker
        private set
    lateinit var sfx: Sfx
        private set

    fun init(context: Context) {
        if (::repository.isInitialized) return
        val app = context.applicationContext
        repository = QuestionRepository(app)
        store = PlayerStore(app)
        picker = QuizPicker(repository)
        sfx = Sfx(app) { store.current }
    }
}

class IslamicQuizzApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}

/** Effets sonores et retours haptiques, selon les réglages du joueur. */
class Sfx(context: Context, private val settings: () -> com.islammicapp.islamicquizz.data.PlayerState) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val right = pool.load(context, R.raw.right_ans, 1)
    private val wrong = pool.load(context, R.raw.wronge_ans, 1)

    fun correct(view: View) {
        if (settings().sound) pool.play(right, 1f, 1f, 1, 0, 1f)
        haptic(view, ok = true)
    }

    fun wrong(view: View) {
        if (settings().sound) pool.play(wrong, 1f, 1f, 1, 0, 1f)
        haptic(view, ok = false)
    }

    fun tap(view: View) {
        if (settings().haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }

    /** Battement des dernières secondes du chrono. */
    fun tick(view: View) {
        if (settings().haptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    private fun haptic(view: View, ok: Boolean) {
        if (!settings().haptics) return
        val type = if (Build.VERSION.SDK_INT >= 30) {
            if (ok) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT
        } else {
            if (ok) HapticFeedbackConstants.KEYBOARD_TAP else HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(type)
    }
}
