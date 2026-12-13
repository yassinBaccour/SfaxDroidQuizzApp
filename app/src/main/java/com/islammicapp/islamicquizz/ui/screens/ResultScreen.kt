package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.islammicapp.islamicquizz.domain.AnswerRecord
import com.islammicapp.islamicquizz.domain.CHOSEN_TIMEOUT
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.Rewards
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.domain.toArabicDigits
import com.islammicapp.islamicquizz.ui.components.AnimatedStars
import com.islammicapp.islamicquizz.ui.components.BodyText
import com.islammicapp.islamicquizz.ui.components.Confetti
import com.islammicapp.islamicquizz.ui.components.GhostButton
import com.islammicapp.islamicquizz.ui.components.GlassCard
import com.islammicapp.islamicquizz.ui.components.GoldButton
import com.islammicapp.islamicquizz.ui.components.Moon
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.AppTheme

@Composable
fun ResultScreen(
    rewards: Rewards,
    onRetry: () -> Unit,
    onNext: (QuizSpec) -> Unit,
    onHome: () -> Unit,
    onThemes: () -> Unit,
) {
    val pal = AppTheme.palette
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val spec = rewards.spec
    val endless = spec.kind == QuizKind.TIME || spec.kind == QuizKind.TRUEFALSE
    val good = if (endless) rewards.correct >= 5 else rewards.total > 0 && rewards.correct * 2 >= rewards.total
    val celebrate = rewards.stars >= 2 || rewards.isRecord || rewards.leveledUp || (!endless && spec.kind != QuizKind.STAGE && good)

    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { show = true }
    val xpShown by animateIntAsState(if (show) rewards.xp else 0, tween(1300), label = "xp")

    val title = when {
        spec.kind == QuizKind.STAGE -> when (rewards.stars) { 3 -> "ممتاز! علامة كاملة"; 2 -> "أحسنت!"; 1 -> "نجحت!"; else -> "حاول مرة أخرى" }
        endless -> if (rewards.isRecord) "رقم قياسي جديد! 🏆" else "انتهى التحدّي"
        else -> if (good) "أحسنت!" else "لا بأس، تابع التعلّم"
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp).padding(top = 18.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, color = pal.gold, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)

            if (spec.kind == QuizKind.STAGE) {
                AnimatedStars(rewards.stars)
            } else {
                Moon(if (good) 1f else 0.3f, 90.dp)
            }
            Text(
                if (endless) "${rewards.correct.ar()} إجابة صحيحة · ${rewards.score.ar()} نقطة"
                else "${rewards.correct.ar()} من ${rewards.total.ar()} إجابات صحيحة",
                color = pal.text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
            )
            // ---- rapidité : temps moyen des réponses données (hors questions passées ou perdues au temps)
            val timed = rewards.records.filter { it.chosen >= 0 && it.timeMs > 0 }
            if (timed.size >= 3) {
                val avg = timed.sumOf { it.timeMs } / timed.size
                Text(
                    "⏱️ متوسط زمن الإجابة: " + "${avg / 1000}٫${avg % 1000 / 100}".toArabicDigits() + " ث",
                    color = pal.textMuted, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                )
            }

            // ---- récompenses
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RewardTile("✨", "+${xpShown.ar()}", "نقطة خبرة" + if (rewards.multiplier > 1) " ×٢" else "", Modifier.weight(1f))
                RewardTile("🪙", "+${rewards.coins.ar()}", "عملات", Modifier.weight(1f))
                RewardTile("🔥", rewards.streak.ar(), "أيام متتالية", Modifier.weight(1f))
            }

            // ---- niveau
            val info = Progression.levelOf(player.xp)
            GlassCard(Modifier.fillMaxWidth(), strong = true) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Moon(Progression.rankOf(info.level).moon, 46.dp)
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(Progression.rankOf(info.level).name, color = pal.gold, style = MaterialTheme.typography.titleMedium)
                            Text("المستوى ${info.level.ar()}", color = pal.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${info.xpIntoLevel.ar()} / ${info.xpForNext.ar()}", color = pal.textMuted, style = MaterialTheme.typography.labelMedium)
                    }
                    ProgressBar(info.progress, Modifier.fillMaxWidth())
                    if (rewards.leveledUp) {
                        Text(
                            if (rewards.rankUp) "🎉 رتبة جديدة: ${Progression.rankOf(rewards.levelAfter).name}!" else "🎉 ارتقيت إلى المستوى ${rewards.levelAfter.ar()} (+٢٠ 🪙)",
                            color = pal.gold, style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }

            if (rewards.stageUnlocked) {
                Banner("🔓", "فُتحت المرحلة ${(spec.stage + 1).ar()}!")
            }
            rewards.newAchievements.forEach {
                Banner(it.emoji, "إنجاز جديد: ${it.title} (+٢٥ 🪙)")
            }

            // ---- révision des erreurs
            val wrong = rewards.records.filter { !it.skipped && !it.isCorrect }
            if (wrong.isNotEmpty()) MistakesList(wrong)

            Spacer(Modifier.height(4.dp))
            // ---- actions
            val canGoNext = spec.kind == QuizKind.STAGE && rewards.stars >= 1 && spec.stage < Categories.STAGES
            if (canGoNext) {
                GoldButton("المرحلة التالية", { onNext(QuizSpec(QuizKind.STAGE, spec.category, spec.stage + 1)) }, Modifier.fillMaxWidth(), icon = Icons.Rounded.PlayArrow)
            }
            if (spec.kind != QuizKind.DAILY) {
                if (canGoNext) GhostButton("أعد المحاولة", onRetry, Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh)
                else GoldButton("أعد المحاولة", onRetry, Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton("الرئيسية", onHome, Modifier.weight(1f), icon = Icons.Rounded.Home)
                if (spec.kind == QuizKind.STAGE) GhostButton("المواضيع", onThemes, Modifier.weight(1f))
            }
        }
        if (celebrate) Confetti(Modifier.fillMaxSize())
    }
}

@Composable
private fun RewardTile(emoji: String, value: String, label: String, modifier: Modifier) {
    val pal = AppTheme.palette
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(pal.card).border(1.dp, pal.border, RoundedCornerShape(20.dp)).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 26.sp)
        Text(value, color = pal.text, style = MaterialTheme.typography.titleLarge)
        Text(label, color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun Banner(emoji: String, text: String) {
    val pal = AppTheme.palette
    AnimatedVisibility(true, enter = fadeIn(tween(600)) + slideInVertically { it / 2 }) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(pal.gold.copy(alpha = 0.28f), pal.gold.copy(alpha = 0.10f))))
                .border(1.dp, pal.gold.copy(alpha = 0.6f), RoundedCornerShape(18.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.size(10.dp))
            Text(text, color = pal.text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun MistakesList(wrong: List<AnswerRecord>) {
    val pal = AppTheme.palette
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(pal.card).bounceClick { open = !open }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("📖  راجع أخطاءك (${wrong.size.ar()})", color = pal.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(if (open) "▲" else "▼", color = pal.gold)
        }
        AnimatedVisibility(open) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                wrong.forEach { r ->
                    val item = r.item
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.text, color = pal.text, style = MaterialTheme.typography.titleSmall)
                            if (r.chosen >= 0) Text("إجابتك: ${item.options[r.chosen]}", color = pal.wrong, style = MaterialTheme.typography.bodySmall)
                            else if (r.chosen == CHOSEN_TIMEOUT) Text("انتهى الوقت", color = pal.wrong, style = MaterialTheme.typography.bodySmall)
                            Text("الصواب: ${item.options[item.correct]}", color = pal.correct, style = MaterialTheme.typography.bodyMedium)
                            item.explanation?.let { BodyText("💡 $it", muted = true) }
                        }
                    }
                }
            }
        }
    }
}
