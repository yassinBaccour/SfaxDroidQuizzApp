package com.islammicapp.islamicquizz.domain

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import com.islammicapp.islamicquizz.data.Categories
import java.util.TimeZone

/** Dates, calendrier hégirien et événements qui font « évoluer » le jeu avec le temps. */
object Dates {

    /** Numéro du jour (fuseau local) — sert de graine pour le défi quotidien. */
    fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    data class Hijri(val day: Int, val month: Int, val year: Int) {
        val monthName: String get() = MONTHS[month]
        override fun toString(): String = "${day.ar()} $monthName ${year.ar()} هـ"
    }

    private val MONTHS = listOf(
        "محرّم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوّال", "ذو القعدة", "ذو الحجة",
    )

    fun hijri(): Hijri = try {
        val c = IslamicCalendar()
        Hijri(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH), c.get(Calendar.YEAR))
    } catch (_: Throwable) {
        Hijri(1, 0, 1447)
    }

    enum class Season { NONE, RAMADAN, HAJJ, MUHARRAM }

    fun season(h: Hijri = hijri()): Season = when {
        h.month == 8 -> Season.RAMADAN
        h.month == 11 && h.day <= 13 -> Season.HAJJ
        h.month == 0 && h.day <= 10 -> Season.MUHARRAM
        else -> Season.NONE
    }

    /** Thème de la semaine : tourne chaque semaine, l'XP y est doublée. */
    fun featuredCategory(day: Long = today()): String {
        val list = Categories.all
        return list[((day / 7) % list.size).toInt()].id
    }

    /** Multiplicateur d'XP : ×2 pendant le ramadan ou sur le thème de la semaine. */
    fun xpMultiplier(categoryId: String?): Int =
        if (season() == Season.RAMADAN || (categoryId != null && categoryId == featuredCategory())) 2 else 1
}

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

/** Chiffres arabes-indiens (٠١٢٣…), cohérents avec le texte arabe de l'interface. */
fun Int.ar(): String = toString().toArabicDigits()
fun Long.ar(): String = toString().toArabicDigits()
fun String.toArabicDigits(): String = buildString(length) {
    for (ch in this@toArabicDigits) append(if (ch in '0'..'9') ARABIC_DIGITS[ch - '0'] else ch)
}
