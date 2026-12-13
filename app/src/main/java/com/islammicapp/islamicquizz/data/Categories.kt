package com.islammicapp.islamicquizz.data

import androidx.compose.ui.graphics.Color

data class Category(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val light: Color,
    val dark: Color,
    /** Niveau du joueur requis pour ouvrir le thème (déblocage progressif). */
    val unlockLevel: Int,
    /** Affiche le badge « جديد » (thème ajouté dans la dernière version). */
    val isNew: Boolean = false,
)

object Categories {
    /** Étapes du parcours de chaque thème (la banque compte de quoi les remplir sans se répéter). */
    const val STAGES = 10
    const val QUESTIONS_PER_STAGE = 10

    val all: List<Category> = listOf(
        Category("quran", "القرآن الكريم", "سور وآيات وعلوم القرآن", "📖", Color(0xFF2FC794), Color(0xFF0E6B52), 1),
        Category("seerah", "السيرة النبوية", "حياة خير البشر ﷺ", "🕌", Color(0xFFF0B93B), Color(0xFFB87A12), 1),
        Category("worship", "العبادات والفقه", "الصلاة والصيام والزكاة والحج", "🤲", Color(0xFF9B7BE8), Color(0xFF5A3FA3), 1),
        Category("prophets", "قصص الأنبياء", "من آدم إلى عيسى عليهم السلام", "🌿", Color(0xFF3AA9E6), Color(0xFF1B5E9B), 2),
        Category("general", "ثقافة إسلامية", "أسئلة متنوعة في الدين", "💡", Color(0xFF7F9DBB), Color(0xFF44607D), 2),
        Category("names", "أسماء الله الحسنى", "معاني الأسماء وأسرارها", "✨", Color(0xFF6A7DEB), Color(0xFF2E3C9A), 3, true),
        Category("companions", "الصحابة والصحابيات", "رجال ونساء صنعوا التاريخ", "🛡️", Color(0xFFF08A4B), Color(0xFFB2481A), 4, true),
        Category("hadith", "الحديث الشريف", "الأربعون النووية وكتب السنة", "📜", Color(0xFFE5688A), Color(0xFF9C2D52), 5),
        Category("manners", "الأخلاق والأذكار", "آداب وأدعية من الهدي النبوي", "🌹", Color(0xFF55C777), Color(0xFF2A8248), 6, true),
        Category("places", "الأماكن والمعالم", "مكة والمدينة والقدس والمساجد", "🕋", Color(0xFF35CDC1), Color(0xFF168079), 7, true),
        Category("history", "التاريخ والحضارة", "فتوحات وعلماء وحضارة", "🏛️", Color(0xFFC49A66), Color(0xFF7A5530), 8),
        Category("occasions", "رمضان والأعياد", "المواسم والتقويم الهجري", "🌙", Color(0xFFEB5E6E), Color(0xFFA5283A), 9, true),
    )

    private val index = all.associateBy { it.id }
    fun get(id: String): Category = index.getValue(id)
    fun find(id: String?): Category? = id?.let { index[it] }
}
