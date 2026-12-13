package com.islammicapp.islamicquizz.domain

import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.PlayerState

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val progress: (PlayerState) -> Int,
) {
    fun current(s: PlayerState): Int = progress(s).coerceAtMost(target)
    fun isDone(s: PlayerState): Boolean = progress(s) >= target
}

object Achievements {

    private fun level(s: PlayerState) = Progression.levelOf(s.xp).level

    val all: List<Achievement> = listOf(
        Achievement("first_steps", "الخطوة الأولى", "أكمل أول اختبار لك", "🌱", 1) { it.sessions },
        Achievement("correct_50", "بداية موفّقة", "أجب عن ٥٠ سؤالًا إجابة صحيحة", "🎯", 50) { it.correct },
        Achievement("correct_250", "طالب مجتهد", "أجب عن ٢٥٠ سؤالًا إجابة صحيحة", "📚", 250) { it.correct },
        Achievement("correct_1000", "موسوعة متحرّكة", "أجب عن ١٠٠٠ سؤال إجابة صحيحة", "🧠", 1000) { it.correct },
        Achievement("streak_3", "على العهد", "العب ٣ أيام متتالية", "🔥", 3) { it.bestStreak },
        Achievement("streak_7", "أسبوع من النور", "العب ٧ أيام متتالية", "🌟", 7) { it.bestStreak },
        Achievement("streak_30", "ثابت على الطريق", "العب ٣٠ يومًا متتاليًا", "🏅", 30) { it.bestStreak },
        Achievement("stars_10", "جامع النجوم", "اجمع ١٠ نجوم في المسار", "⭐", 10) { it.totalStars() },
        Achievement("stars_50", "سماء مرصّعة", "اجمع ٥٠ نجمة في المسار", "🌠", 50) { it.totalStars() },
        Achievement("stars_120", "ملك النجوم", "اجمع ١٢٠ نجمة في المسار", "👑", 120) { it.totalStars() },
        Achievement("stars_250", "مجرّة المعرفة", "اجمع ٢٥٠ نجمة في المسار", "🌌", 250) { it.totalStars() },
        Achievement("perfect_1", "علامة كاملة", "أنهِ مرحلة بلا أي خطأ", "💯", 1) { it.perfectSessions },
        Achievement("perfect_10", "لا يخطئ", "أنهِ ١٠ اختبارات بلا خطأ", "💎", 10) { it.perfectSessions },
        Achievement("daily_7", "ضيف يومي", "أكمل ٧ تحديات يومية", "📅", 7) { it.dailyCount },
        Achievement("daily_30", "مواظب", "أكمل ٣٠ تحديًا يوميًا", "🗓️", 30) { it.dailyCount },
        Achievement("time_15", "سريع البديهة", "أجب عن ١٥ سؤالًا في تحدي الزمن", "⚡", 15) { it.bestTime },
        Achievement("time_30", "برق خاطف", "أجب عن ٣٠ سؤالًا في تحدي الزمن", "🚀", 30) { it.bestTime },
        Achievement("tf_20", "حكم عادل", "أجب عن ٢٠ عبارة في صحيح أم خطأ", "⚖️", 20) { it.bestTf },
        Achievement("combo_10", "سلسلة ذهبية", "أجب عن ١٠ أسئلة متتالية بلا خطأ", "🔗", 10) { it.bestCombo },
        Achievement("fix_20", "يتعلّم من أخطائه", "صحّح ٢٠ سؤالًا من أخطائك", "🛠️", 20) { it.fixedMistakes },
        Achievement("explorer", "مستكشف", "العب في ٦ مواضيع مختلفة", "🧭", 6) { s -> s.catAnswered.count { it.value > 0 } },
        Achievement("all_themes", "رحّالة المعرفة", "العب في جميع المواضيع", "🗺️", Categories.all.size) { s -> s.catAnswered.count { it.value > 0 } },
        Achievement("level_5", "ترقّي", "ابلغ المستوى ٥", "🌙", 5) { level(it) },
        Achievement("level_15", "قمر منير", "ابلغ المستوى ١٥", "🌕", 15) { level(it) },
        Achievement("level_30", "نجم ساطع", "ابلغ المستوى ٣٠", "💫", 30) { level(it) },
    )

    fun byId(id: String): Achievement? = all.firstOrNull { it.id == id }

    /** Succès réalisés dans [s] mais pas encore enregistrés. */
    fun newlyUnlocked(s: PlayerState): List<Achievement> =
        all.filter { it.id !in s.achievements && it.isDone(s) }
}
