package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.Category
import com.islammicapp.islamicquizz.data.PlayerState
import com.islammicapp.islamicquizz.domain.Dates
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.BodyText
import com.islammicapp.islamicquizz.ui.components.DailyRewardDialog
import com.islammicapp.islamicquizz.ui.components.GlassCard
import com.islammicapp.islamicquizz.ui.components.GoldButton
import com.islammicapp.islamicquizz.ui.components.InfoDialog
import com.islammicapp.islamicquizz.ui.components.Moon
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.components.RingProgress
import com.islammicapp.islamicquizz.ui.components.SectionTitle
import com.islammicapp.islamicquizz.ui.components.ShopDialog
import com.islammicapp.islamicquizz.ui.components.StatChip
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.Amiri
import com.islammicapp.islamicquizz.ui.theme.AppTheme

/** Prochaine étape conseillée : première étape ouverte sans étoile dans un thème ouvert. */
private fun suggestedStep(p: PlayerState): Pair<Category, Int>? {
    val level = Progression.levelOf(p.xp).level
    val open = Categories.all.filter { it.unlockLevel <= level }
    for (c in open) for (s in 1..Categories.STAGES) {
        if (p.isStageUnlocked(c.id, s) && p.starsOf(c.id, s) == 0) return c to s
    }
    for (c in open) for (s in 1..Categories.STAGES) {
        if (p.starsOf(c.id, s) < 3) return c to s
    }
    return null
}

@Composable
fun HomeScreen(onStart: (QuizSpec) -> Unit, onOpenCategory: (String) -> Unit, onOpenThemes: () -> Unit) {
    val pal = AppTheme.palette
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val today = Dates.today()
    val info = Progression.levelOf(player.xp)
    val rank = Progression.rankOf(info.level)
    val streak = player.effectiveStreak(today)
    val hijri = remember { Dates.hijri() }
    val season = remember { Dates.season(hijri) }

    var showShop by remember { mutableStateOf(false) }
    var rewardOpen by remember { mutableStateOf(Graph.store.canClaimDailyReward()) }
    var legacyOpen by remember { mutableStateOf(player.legacyBonus > 0) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 10.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // ---- en-tête : rang, niveau, série, pièces
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                RingProgress(info.progress, Modifier.size(78.dp), stroke = 5.dp) {
                    Moon(rank.moon, 54.dp)
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).size(26.dp).clip(CircleShape).background(pal.goldBrush),
                    contentAlignment = Alignment.Center,
                ) { Text(info.level.ar(), color = pal.onGold, fontSize = 12.sp, style = MaterialTheme.typography.labelLarge) }
            }
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text("السلام عليكم", color = pal.textMuted, style = MaterialTheme.typography.bodySmall)
                Text(rank.name, color = pal.gold, style = MaterialTheme.typography.headlineSmall)
                Text("${info.xpIntoLevel.ar()} / ${info.xpForNext.ar()} نقطة خبرة", color = pal.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatChip("🔥", streak.ar())
                StatChip("🪙", player.coins.ar(), onClick = { showShop = true })
            }
        }

        // ---- date hégirienne / saison
        if (season != Dates.Season.NONE) {
            SeasonBanner(season, hijri.toString())
        } else {
            Text("📅  ${hijri}", color = pal.textMuted, style = MaterialTheme.typography.labelMedium)
        }

        // ---- continuer le parcours
        val step = suggestedStep(player)
        if (step != null) {
            val (cat, stage) = step
            ContinueCard(cat, stage, player) { onStart(QuizSpec(QuizKind.STAGE, cat.id, stage)) }
        }

        // ---- défi quotidien
        DailyCard(player, today) { onStart(QuizSpec(QuizKind.DAILY)) }

        // ---- modes de jeu
        SectionTitle("تحدّيات سريعة")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModeCard(
                "⚡", "تحدّي الزمن", if (player.bestTime > 0) "رقمك: ${player.bestTime.ar()}" else "سباق مع الثواني · ٣ فرص",
                listOf(Color(0xFFEF6C4D), Color(0xFFB8321F)), Modifier.weight(1f),
            ) { onStart(QuizSpec(QuizKind.TIME)) }
            ModeCard(
                "⚖️", "صحيح أم خطأ", if (player.bestTf > 0) "رقمك: ${player.bestTf.ar()}" else "عبارات خاطفة · ٣ فرص",
                listOf(Color(0xFF4A8CE8), Color(0xFF2A4FA6)), Modifier.weight(1f),
            ) { onStart(QuizSpec(QuizKind.TRUEFALSE)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val mistakes = player.wrong.size
            ModeCard(
                "🛠️", "راجع أخطاءك", if (mistakes > 0) "${mistakes.ar()} سؤالًا للتصحيح" else "لا أخطاء بعد 👌",
                listOf(Color(0xFF55B87E), Color(0xFF2C7A52)), Modifier.weight(1f), enabled = mistakes > 0,
            ) { onStart(QuizSpec(QuizKind.REVIEW)) }
            val featured = Categories.get(Dates.featuredCategory())
            ModeCard(
                featured.emoji, "موضوع الأسبوع", "${featured.title} · ×٢ خبرة",
                listOf(featured.light, featured.dark), Modifier.weight(1f),
            ) { onOpenCategory(featured.id) }
        }

        // ---- aperçu des thèmes
        SectionTitle("المواضيع", action = "عرض الكل", onAction = onOpenThemes)
        val level = info.level
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 2.dp),
        ) {
            items(Categories.all.size) { i ->
                val c = Categories.all[i]
                val locked = c.unlockLevel > level
                Column(
                    Modifier
                        .size(width = 92.dp, height = 104.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(c.light.copy(alpha = if (locked) 0.25f else 0.9f), c.dark.copy(alpha = if (locked) 0.25f else 0.95f))))
                        .bounceClick { if (!locked) onOpenCategory(c.id) else onOpenThemes() }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(if (locked) "🔒" else c.emoji, fontSize = 30.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(c.title, color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
                }
            }
        }
    }

    if (rewardOpen) {
        val amount = Graph.store.dailyRewardAmount()
        DailyRewardDialog(amount, streak) {
            Graph.store.claimDailyReward()
            rewardOpen = false
        }
    } else if (legacyOpen) {
        InfoDialog(
            "🌙", "مرحبًا بعودتك!",
            "حافظنا على تقدّمك السابق، وأهديناك ${player.legacyBonus.ar()} نقطة خبرة. هذه نسخة جديدة بالكامل: مواضيع أكثر، ومراحل، وتحديات يومية.",
            "هيّا نبدأ",
        ) {
            Graph.store.consumeLegacyBonus()
            legacyOpen = false
        }
    }
    if (showShop) ShopDialog { showShop = false }
}

@Composable
private fun SeasonBanner(season: Dates.Season, hijri: String) {
    val pal = AppTheme.palette
    val (emoji, title, body) = when (season) {
        Dates.Season.RAMADAN -> Triple("🌙", "رمضان كريم", "نقاط الخبرة مضاعفة على كل الاختبارات هذا الشهر")
        Dates.Season.HAJJ -> Triple("🕋", "أيام الحج المباركة", "جرّب موضوع رمضان والأعياد والمواسم")
        else -> Triple("✨", "عام هجري جديد", "جرّب موضوع التاريخ والحضارة")
    }
    GlassCard(Modifier.fillMaxWidth(), strong = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 34.sp)
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = pal.gold, style = MaterialTheme.typography.titleMedium)
                Text(body, color = pal.text, style = MaterialTheme.typography.bodySmall)
            }
            Text(hijri, color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ContinueCard(cat: Category, stage: Int, p: PlayerState, onPlay: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(cat.light, cat.dark)))
            .bounceClick(onClick = onPlay),
    ) {
        Text(
            cat.emoji, fontSize = 120.sp, color = Color.White.copy(alpha = 0.18f),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp),
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("تابع رحلتك", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
            Text(cat.title, color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Text("المرحلة ${stage.ar()} من ${Categories.STAGES.ar()} · ${p.starsIn(cat.id).ar()} ⭐", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 22.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(Icons.Rounded.PlayArrow, null, tint = cat.dark, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(4.dp))
                Text("ابدأ", color = cat.dark, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun DailyCard(p: PlayerState, today: Long, onPlay: () -> Unit) {
    val pal = AppTheme.palette
    val done = p.dailyDoneDay == today
    val shape = RoundedCornerShape(26.dp)
    val streak = p.effectiveStreak(today)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF5B3FA8), Color(0xFF2A1B63))))
            .border(1.dp, pal.gold.copy(alpha = 0.45f), shape)
            .bounceClick(enabled = !done, onClick = onPlay)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🏮", fontSize = 40.sp)
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text("التحدّي اليومي", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(
                    if (done) "أنجزته اليوم ✅ عُد غدًا لتحدٍّ جديد" else "١٠ أسئلة جديدة كل يوم · مكافأة خاصة",
                    color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!done) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(pal.goldBrush).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("العب", color = pal.onGold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        // sept jours de série
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            repeat(7) { i ->
                val lit = i < streak.coerceAtMost(7)
                Box(
                    Modifier.size(30.dp).clip(CircleShape)
                        .background(if (lit) pal.gold else Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) { Text(if (lit) "🔥" else (i + 1).ar(), fontSize = if (lit) 14.sp else 12.sp, color = Color.White.copy(alpha = 0.7f)) }
            }
        }
        Text(
            when {
                streak <= 0 -> "ابدأ سلسلتك اليوم!"
                streak == 1 -> "سلسلتك: يوم واحد"
                streak == 2 -> "سلسلتك: يومان متتاليان"
                streak in 3..10 -> "سلسلتك: ${streak.ar()} أيام متتالية"
                else -> "سلسلتك: ${streak.ar()} يومًا متتاليًا"
            },
            color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun ModeCard(
    emoji: String,
    title: String,
    subtitle: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .height(122.dp)
            .clip(shape)
            .background(Brush.linearGradient(colors.map { it.copy(alpha = if (enabled) 1f else 0.4f) }))
            .bounceClick(enabled, onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(emoji, fontSize = 32.sp)
        Column {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, maxLines = 2)
        }
    }
}
