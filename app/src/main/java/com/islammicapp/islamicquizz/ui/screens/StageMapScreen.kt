package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.domain.Dates
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.GlassCard
import com.islammicapp.islamicquizz.ui.components.StarsRow
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.AppTheme

private val stageNames = listOf("البداية", "الانطلاق", "التقدّم", "الارتقاء", "التحدّي", "التمكّن", "الإتقان", "التميّز", "النخبة", "القمّة")
private val stageLevel = listOf("سهل", "سهل", "سهل ومتوسط", "متوسط", "متوسط", "متوسط وصعب", "متوسط وصعب", "صعب", "صعب", "الأصعب")

/** Le chemin serpente de droite à gauche ; la dernière étape (la couronne) revient au centre. */
private val zigzag = listOf(60, -10, -70, -10)
private fun offsetOf(stage: Int): Int = if (stage == Categories.STAGES) 0 else zigzag[(stage - 1) % zigzag.size]

@Composable
fun StageMapScreen(categoryId: String, onBack: () -> Unit, onPlay: (Int) -> Unit) {
    val pal = AppTheme.palette
    val cat = Categories.get(categoryId)
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val boosted = Dates.xpMultiplier(categoryId) > 1
    val available = Graph.repository.count(categoryId)
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        1f, 1.08f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p",
    )
    val scroll = rememberScrollState()
    // À l'ouverture, on amène à l'écran l'étape à jouer (la première ouverte sans étoile).
    val currentStage = (1..Categories.STAGES).firstOrNull { player.isStageUnlocked(categoryId, it) && player.starsOf(categoryId, it) == 0 }
    var currentY by remember { mutableIntStateOf(-1) }
    val lead = with(LocalDensity.current) { 150.dp.roundToPx() }
    LaunchedEffect(currentY) {
        if (currentY > lead) scroll.animateScrollTo(currentY - lead, tween(700))
    }

    Column(Modifier.fillMaxSize()) {
        // ---- en-tête coloré
        Box(
            Modifier.fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Brush.linearGradient(listOf(cat.light, cat.dark))),
        ) {
            Text(cat.emoji, fontSize = 130.sp, color = Color.White.copy(alpha = 0.16f), modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp))
            Column(Modifier.statusBarsPadding().padding(16.dp)) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)).bounceClick(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", tint = Color.White) }
                Spacer(Modifier.height(10.dp))
                Text(cat.title, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                Text(cat.subtitle, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("${player.starsIn(categoryId).ar()} / ${(Categories.STAGES * 3).ar()} ⭐")
                    Pill("${available.ar()} سؤالًا")
                    if (boosted) Pill("×٢ خبرة")
                }
            }
        }

        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).navigationBarsPadding().padding(top = 22.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (stage in 1..Categories.STAGES) {
                val unlocked = player.isStageUnlocked(categoryId, stage)
                val stars = player.starsOf(categoryId, stage)
                val isCurrent = unlocked && stars == 0
                if (stage > 1) Connector(offsetOf(stage - 1), offsetOf(stage), pal.border, if (unlocked) cat.light else pal.border)
                Column(
                    Modifier
                        .absoluteOffset(x = offsetOf(stage).dp)
                        .onGloballyPositioned { if (stage == currentStage && currentY < 0) currentY = it.positionInParent().y.toInt() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .scale(if (isCurrent) pulse else 1f)
                            .size(if (stage == Categories.STAGES) 92.dp else 80.dp)
                            .clip(CircleShape)
                            .background(
                                if (unlocked) Brush.linearGradient(listOf(cat.light, cat.dark))
                                else Brush.linearGradient(listOf(pal.cardStrong, pal.card)),
                            )
                            .border(3.dp, if (stars == 3) pal.gold else if (unlocked) Color.White.copy(alpha = 0.7f) else pal.border, CircleShape)
                            .bounceClick(unlocked) { onPlay(stage) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (unlocked) {
                            Text(if (stage == Categories.STAGES) "👑" else stage.ar(), color = Color.White, fontSize = if (stage == Categories.STAGES) 38.sp else 30.sp, style = MaterialTheme.typography.headlineMedium)
                        } else {
                            Icon(Icons.Rounded.Lock, null, tint = pal.textMuted, modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    StarsRow(stars, size = 18.dp)
                    Text(stageNames.getOrElse(stage - 1) { "المرحلة ${stage.ar()}" }, color = if (unlocked) pal.text else pal.textMuted, style = MaterialTheme.typography.labelLarge)
                    Text(stageLevel.getOrElse(stage - 1) { "" }, color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(20.dp))
            GlassCard(Modifier.padding(horizontal = 24.dp).fillMaxWidth()) {
                Text(
                    "نصيحة: نجمة واحدة (٦/١٠) تفتح المرحلة التالية، وثلاث نجوم تحتاج إجابات صحيحة كاملة. كل مرة تعيد المرحلة ستظهر أسئلة جديدة.",
                    color = pal.textMuted, style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun Pill(text: String) {
    Box(Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.22f)).padding(horizontal = 12.dp, vertical = 4.dp)) {
        Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

/** Ligne pointillée entre deux étapes. */
@Composable
private fun Connector(fromX: Int, toX: Int, track: Color, lit: Color) {
    Canvas(Modifier.fillMaxWidth().height(34.dp)) {
        val cx = size.width / 2
        val a = Offset(cx + fromX.dp.toPx(), 0f)
        val b = Offset(cx + toX.dp.toPx(), size.height)
        drawLine(
            lit.copy(alpha = if (lit == track) 0.5f else 0.9f), a, b, strokeWidth = 4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 9.dp.toPx())),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}
