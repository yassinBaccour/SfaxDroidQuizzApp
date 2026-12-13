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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.domain.Achievements
import com.islammicapp.islamicquizz.domain.Pace
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.ConfirmDialog
import com.islammicapp.islamicquizz.ui.components.GlassCard
import com.islammicapp.islamicquizz.ui.components.GhostButton
import com.islammicapp.islamicquizz.ui.components.Moon
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.components.SectionTitle
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.Amiri
import com.islammicapp.islamicquizz.ui.theme.AppTheme

@Composable
fun ProfileScreen() {
    val pal = AppTheme.palette
    val p by Graph.store.state.collectAsStateWithLifecycle()
    val info = Progression.levelOf(p.xp)
    val rankIdx = Progression.rankIndex(info.level)
    val rank = Progression.ranks[rankIdx]
    val nextRankLevel = Progression.nextRankLevel(info.level)
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp).padding(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // ---- carte du rang
        GlassCard(Modifier.fillMaxWidth(), strong = true, shape = RoundedCornerShape(28.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Moon(rank.moon, 120.dp)
                Text(rank.name, color = pal.gold, fontFamily = Amiri, fontSize = 34.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("المستوى ${info.level.ar()} · ${p.xp.ar()} نقطة خبرة", color = pal.text, style = MaterialTheme.typography.titleSmall)
                ProgressBar(info.progress, Modifier.fillMaxWidth().padding(top = 4.dp))
                Text(
                    if (nextRankLevel != null) "الرتبة التالية «${Progression.ranks[rankIdx + 1].name}» عند المستوى ${nextRankLevel.ar()}"
                    else "بلغت أعلى رتبة — بدر المعرفة 🌕",
                    color = pal.textMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                )
            }
        }

        // ---- échelle des rangs
        SectionTitle("مسار الرتب")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Progression.ranks.forEachIndexed { i, r ->
                Column(Modifier.alpha(if (i <= rankIdx) 1f else 0.3f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Moon(r.moon, 30.dp, tint = if (i == rankIdx) pal.gold else pal.textMuted)
                    if (i == rankIdx) Box(Modifier.size(5.dp).clip(androidx.compose.foundation.shape.CircleShape).background(pal.gold))
                }
            }
        }

        // ---- statistiques
        SectionTitle("إحصائياتي")
        val accuracy = if (p.answered > 0) p.correct * 100 / p.answered else 0
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("✅", "${accuracy.ar()}٪", "نسبة الصواب", Modifier.weight(1f))
                Stat("📝", p.answered.ar(), "سؤالًا أجبته", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("🔥", p.bestStreak.ar(), "أفضل سلسلة", Modifier.weight(1f))
                Stat("⭐", p.totalStars().ar(), "نجمة", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("🏆", p.achievements.size.ar() + "/" + Achievements.all.size.ar(), "إنجاز", Modifier.weight(1f))
                Stat("🎮", p.sessions.ar(), "اختبارًا أنهيته", Modifier.weight(1f))
            }
        }

        // ---- maîtrise par thème
        SectionTitle("إتقان المواضيع")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Categories.all.forEach { c ->
                    val answered = p.catAnswered[c.id] ?: 0
                    val ok = p.catCorrect[c.id] ?: 0
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${c.emoji}  ${c.title}", color = pal.text, style = MaterialTheme.typography.labelLarge)
                            Text(
                                if (answered > 0) "${(ok * 100 / answered).ar()}٪" else "—",
                                color = pal.textMuted, style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        ProgressBar(
                            p.starsIn(c.id) / (Categories.STAGES * 3f), Modifier.fillMaxWidth(), height = 7.dp,
                            brush = Brush.horizontalGradient(listOf(c.light, c.dark)),
                        )
                    }
                }
            }
        }

        // ---- réglages
        SectionTitle("الإعدادات")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingSwitch("🔊", "المؤثرات الصوتية", p.sound) { Graph.store.setSound(it) }
                SettingSwitch("📳", "الاهتزاز", p.haptics) { Graph.store.setHaptics(it) }
                Spacer(Modifier.height(4.dp))
                Text("🎨  المظهر", color = pal.text, style = MaterialTheme.typography.titleSmall)
                SettingChoice(listOf("تلقائي", "ليلي", "نهاري"), p.theme) { Graph.store.setTheme(it) }
                Spacer(Modifier.height(4.dp))
                Text("⏱️  سرعة المؤقّت", color = pal.text, style = MaterialTheme.typography.titleSmall)
                SettingChoice(Pace.entries.map { it.label }, p.pace) { Graph.store.setPace(it) }
                Text(
                    "يُحسب وقت كل سؤال بحسب طوله وصعوبته. هذا الخيار لا يغيّر تحدّي الزمن ولا «صحيح أم خطأ».",
                    color = pal.textMuted, style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        GhostButton("إعادة تعيين التقدّم", { confirmReset = true }, Modifier.fillMaxWidth())
        Text(
            "اختبر معرفتك في الإسلام · الإصدار ٢٫١\n${Graph.repository.totalCount.ar()} سؤالًا في ${Categories.all.size.ar()} موضوعًا",
            color = pal.textMuted, style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            "إعادة التعيين", "سيُحذف تقدّمك كله (المستوى والنجوم والإنجازات). لا يمكن التراجع.",
            confirm = "احذف", onConfirm = { Graph.store.resetAll(); confirmReset = false }, onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun Stat(emoji: String, value: String, label: String, modifier: Modifier) {
    val pal = AppTheme.palette
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(pal.card).border(1.dp, pal.border, RoundedCornerShape(20.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 26.sp)
        Spacer(Modifier.size(10.dp))
        Column {
            Text(value, color = pal.text, style = MaterialTheme.typography.titleLarge)
            Text(label, color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Choix exclusif entre quelques libellés (apparence, rythme du minuteur…). */
@Composable
private fun SettingChoice(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val pal = AppTheme.palette
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEachIndexed { i, label ->
            val on = selected == i
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (on) pal.goldBrush else Brush.horizontalGradient(listOf(pal.card, pal.card)))
                    .border(1.dp, if (on) androidx.compose.ui.graphics.Color.Transparent else pal.border, RoundedCornerShape(14.dp))
                    .bounceClick { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, color = if (on) pal.onGold else pal.text, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
private fun SettingSwitch(emoji: String, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pal = AppTheme.palette
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("$emoji  $label", color = pal.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Switch(
            checked, onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = pal.onGold, checkedTrackColor = pal.gold,
                uncheckedThumbColor = pal.textMuted, uncheckedTrackColor = pal.border, uncheckedBorderColor = pal.border,
            ),
        )
    }
}
