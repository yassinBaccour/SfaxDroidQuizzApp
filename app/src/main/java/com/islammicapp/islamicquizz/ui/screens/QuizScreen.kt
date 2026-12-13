package com.islammicapp.islamicquizz.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.Lifeline
import com.islammicapp.islamicquizz.data.QuizItem
import com.islammicapp.islamicquizz.domain.CHOSEN_TIMEOUT
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.Rewards
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.ConfirmDialog
import com.islammicapp.islamicquizz.ui.components.GoldButton
import com.islammicapp.islamicquizz.ui.components.InfoDialog
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.components.RingProgress
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.Amiri
import com.islammicapp.islamicquizz.ui.theme.AppTheme
import kotlin.math.ceil

private enum class OptionState { IDLE, CORRECT, WRONG, DIM, HIDDEN }

@Composable
fun QuizScreen(spec: QuizSpec, instanceId: Int, onExit: () -> Unit, onFinished: (Rewards) -> Unit) {
    val pal = AppTheme.palette
    val vm: QuizViewModel = viewModel(key = "quiz$instanceId", factory = viewModelFactory { initializer { QuizViewModel(spec) } })
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val view = LocalView.current
    var confirmExit by remember { mutableStateOf(false) }

    BackHandler { confirmExit = true }

    // Le chrono s'arrête quand l'application passe en arrière-plan ou qu'on demande à quitter.
    var inForeground by remember { mutableStateOf(true) }
    LifecycleResumeEffect(vm) {
        inForeground = true
        onPauseOrDispose { inForeground = false }
    }
    LaunchedEffect(inForeground, confirmExit) { vm.paused = !inForeground || confirmExit }

    // Temps écoulé : même retour sonore et haptique qu'une mauvaise réponse.
    val heardTimeouts = remember { mutableIntStateOf(vm.timeouts) }
    LaunchedEffect(vm.timeouts) {
        if (vm.timeouts > heardTimeouts.intValue) {
            heardTimeouts.intValue = vm.timeouts
            Graph.sfx.wrong(view)
        }
    }

    LaunchedEffect(vm.phase, vm.rewards) {
        val r = vm.rewards
        if (vm.phase == Phase.FINISHED && r != null) onFinished(r)
    }

    if (vm.isEmpty) {
        InfoDialog("🎉", "لا شيء للمراجعة", "ليست لديك أخطاء مسجّلة حاليًا. أحسنت!", onDismiss = onExit)
        return
    }

    val item = vm.current
    val cat = Categories.find(spec.category ?: item?.category)
    val accent = cat?.light ?: pal.gold

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 10.dp),
    ) {
        // ---- barre du haut
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(pal.card).bounceClick { confirmExit = true },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Close, "خروج", tint = pal.text) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titleOf(spec, cat?.title), color = pal.text, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                if (vm.endless) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            buildString { repeat(3) { append(if (it < vm.lives) "❤️" else "🖤") } },
                            fontSize = 14.sp,
                        )
                        if (vm.phase == Phase.REVEALED && vm.selected == CHOSEN_TIMEOUT) {
                            Text("⏰ انتهى الوقت", color = pal.wrong, style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text("${vm.score.ar()} نقطة", color = pal.gold, style = MaterialTheme.typography.labelLarge)
                            if (vm.combo >= 3) Text("🔥 ${vm.combo.ar()}", color = pal.gold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Text(
                        "السؤال ${(vm.index + 1).coerceAtMost(vm.total).ar()} من ${vm.total.ar()}",
                        color = pal.textMuted, style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            TimerRing(vm, accent)
        }
        Spacer(Modifier.height(10.dp))
        if (!vm.endless) {
            ProgressBar(
                (vm.index + if (vm.phase == Phase.PLAYING) 0 else 1) / vm.total.toFloat(),
                Modifier.fillMaxWidth(), height = 8.dp, brush = Brush.horizontalGradient(listOf(accent, pal.gold)),
            )
            Spacer(Modifier.height(12.dp))
        }

        // ---- question + réponses
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimatedContent(
                targetState = item,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(tween(300)) { -it / 4 }) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { it / 4 })
                },
                label = "question",
            ) { q ->
                if (q != null) QuestionBody(q, vm, accent) { choice ->
                    when (vm.answer(choice)) {
                        true -> Graph.sfx.correct(view)
                        false -> Graph.sfx.wrong(view)
                        null -> {}
                    }
                }
            }

            AnimatedVisibility(
                visible = vm.phase == Phase.REVEALED && !vm.endless && item?.explanation != null,
                enter = fadeIn() + slideInVertically { it / 3 },
            ) {
                ExplanationPanel(item, vm.selected, isLast = vm.index + 1 >= vm.total, accent = accent) { vm.next() }
            }
        }

        // ---- jokers
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            val trueFalse = item?.isTrueFalse == true
            LifelineButton(Lifeline.FIFTY, player.fifty, enabled = !trueFalse && vm.phase == Phase.PLAYING && vm.hidden.isEmpty()) { if (vm.useFifty()) Graph.sfx.tap(view) }
            LifelineButton(Lifeline.TIME, player.extraTime, enabled = vm.phase == Phase.PLAYING) { if (vm.useExtraTime()) Graph.sfx.tap(view) }
            LifelineButton(Lifeline.SKIP, player.skip, enabled = vm.phase == Phase.PLAYING) { if (vm.useSkip()) Graph.sfx.tap(view) }
        }
    }

    if (confirmExit) {
        ConfirmDialog(
            "مغادرة الاختبار؟", "إذا غادرت الآن فلن تُحتسب هذه المحاولة.",
            confirm = "غادر", dismiss = "تابع اللعب",
            onConfirm = { confirmExit = false; onExit() }, onDismiss = { confirmExit = false },
        )
    }
}

/**
 * Chrono de la question en cours. Isolé dans son propre composable : lui seul se redessine
 * à chaque tic, pas l'écran entier.
 */
@Composable
private fun TimerRing(vm: QuizViewModel, accent: Color) {
    val pal = AppTheme.palette
    val view = LocalView.current
    val secs = ceil(vm.timeLeftMs / 1000f).toInt()
    // L'alerte s'allume sur le dernier tiers du temps accordé, et au plus à 5 s de la fin.
    val urgent = vm.timeLeftMs <= minOf(5_000L, vm.timeCapMs * 3 / 10)
    val playing = vm.phase == Phase.PLAYING
    LaunchedEffect(secs, urgent, playing) {
        if (playing && urgent && secs in 1..3) Graph.sfx.tick(view)
    }
    Box(contentAlignment = Alignment.Center) {
        RingProgress(
            vm.timeLeftMs / vm.timeCapMs.toFloat(), Modifier.size(56.dp), stroke = 5.dp,
            color = if (urgent) pal.wrong else accent,
        ) {
            Text(secs.ar(), color = if (urgent) pal.wrong else pal.text, style = MaterialTheme.typography.titleMedium)
        }
        if (vm.timeBonusFlash != 0) {
            Text(
                "+" + vm.timeBonusFlash.ar() + "ث",
                color = pal.correct, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = 20.dp),
            )
        }
    }
}

private fun titleOf(spec: QuizSpec, catTitle: String?): String = when (spec.kind) {
    QuizKind.STAGE -> "$catTitle · المرحلة ${spec.stage.ar()}"
    QuizKind.DAILY -> "التحدّي اليومي"
    QuizKind.TIME -> "تحدّي الزمن"
    QuizKind.TRUEFALSE -> "صحيح أم خطأ"
    QuizKind.REVIEW -> "مراجعة الأخطاء"
}

@Composable
private fun QuestionBody(q: QuizItem, vm: QuizViewModel, accent: Color, onPick: (Int) -> Unit) {
    val pal = AppTheme.palette
    val cat = Categories.find(q.category)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // carte de la question
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(pal.cardStrong, pal.card)))
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (cat != null) Text("${cat.emoji} ${cat.title}", color = accent, style = MaterialTheme.typography.labelMedium)
                if (q.isTrueFalse) Text("⚖️ صحيح أم خطأ؟", color = accent, style = MaterialTheme.typography.labelMedium)
                Text(
                    "●".repeat(q.difficulty) + "○".repeat(3 - q.difficulty),
                    color = pal.gold, style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                q.text, color = pal.text, textAlign = TextAlign.Center,
                fontFamily = Amiri, fontSize = if (q.text.length > 90) 22.sp else 26.sp,
                lineHeight = if (q.text.length > 90) 34.sp else 40.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            )
        }

        fun stateOf(i: Int): OptionState = when {
            vm.phase == Phase.PLAYING -> if (i in vm.hidden) OptionState.HIDDEN else OptionState.IDLE
            i == q.correct -> OptionState.CORRECT
            i == vm.selected -> OptionState.WRONG
            else -> OptionState.DIM
        }

        if (q.isTrueFalse) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TrueFalseButton(true, stateOf(0), Modifier.weight(1f)) { onPick(0) }
                TrueFalseButton(false, stateOf(1), Modifier.weight(1f)) { onPick(1) }
            }
        } else {
            val letters = listOf("أ", "ب", "ج", "د")
            q.options.forEachIndexed { i, text ->
                OptionButton(letters[i], text, stateOf(i), accent) { onPick(i) }
            }
        }
    }
}

@Composable
private fun OptionButton(letter: String, text: String, state: OptionState, accent: Color, onClick: () -> Unit) {
    val pal = AppTheme.palette
    val bg by animateColorAsState(
        when (state) {
            OptionState.CORRECT -> pal.correct
            OptionState.WRONG -> pal.wrong
            else -> pal.card
        }, tween(220), label = "optBg",
    )
    val fg = if (state == OptionState.CORRECT || state == OptionState.WRONG) Color.White else pal.text
    val shake = remember { Animatable(0f) }
    val pop by animateFloatAsState(if (state == OptionState.CORRECT) 1.03f else 1f, tween(250), label = "pop")
    LaunchedEffect(state) {
        if (state == OptionState.WRONG) {
            shake.animateTo(0f, keyframes {
                durationMillis = 380
                -14f at 50; 14f at 120; -10f at 190; 10f at 260; -4f at 320; 0f at 380
            })
        }
    }
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .alpha(if (state == OptionState.HIDDEN) 0f else if (state == OptionState.DIM) 0.45f else 1f)
            .offset(x = shake.value.dp)
            .scale(pop)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (state == OptionState.IDLE) pal.border else Color.Transparent, shape)
            .bounceClick(enabled = state == OptionState.IDLE, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(if (state == OptionState.IDLE) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                when (state) { OptionState.CORRECT -> "✓"; OptionState.WRONG -> "✗"; else -> letter },
                color = fg, style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(Modifier.size(12.dp))
        Text(text, color = fg, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TrueFalseButton(isTrue: Boolean, state: OptionState, modifier: Modifier, onClick: () -> Unit) {
    val pal = AppTheme.palette
    val base = if (isTrue) pal.correct else pal.wrong
    val bg by animateColorAsState(
        when (state) {
            OptionState.CORRECT -> pal.correct
            OptionState.WRONG -> pal.wrong
            else -> base.copy(alpha = 0.18f)
        }, tween(220), label = "tfBg",
    )
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state) {
        if (state == OptionState.WRONG) {
            shake.animateTo(0f, keyframes { durationMillis = 380; -14f at 50; 14f at 120; -10f at 190; 10f at 260; 0f at 380 })
        }
    }
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .height(150.dp)
            .alpha(if (state == OptionState.DIM) 0.45f else 1f)
            .offset(x = shake.value.dp)
            .clip(shape)
            .background(bg)
            .border(2.dp, base.copy(alpha = 0.8f), shape)
            .bounceClick(enabled = state == OptionState.IDLE, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val solid = state == OptionState.CORRECT || state == OptionState.WRONG
        Text(if (isTrue) "✔" else "✘", fontSize = 48.sp, color = if (solid) Color.White else base)
        Text(if (isTrue) "صحيح" else "خطأ", color = if (solid) Color.White else base, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun ExplanationPanel(item: QuizItem?, selected: Int, isLast: Boolean, accent: Color, onNext: () -> Unit) {
    val pal = AppTheme.palette
    if (item == null) return
    val right = selected == item.correct
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.card)
            .border(1.dp, (if (right) pal.correct else pal.wrong).copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            if (right) "✅ أحسنت!" else if (selected < 0) "⏰ انتهى الوقت" else "❌ إجابة خاطئة",
            color = if (right) pal.correct else pal.wrong, style = MaterialTheme.typography.titleMedium,
        )
        Text("💡 ${item.explanation}", color = pal.text, style = MaterialTheme.typography.bodyMedium)
        GoldButton(if (isLast) "النتيجة" else "التالي", onNext, Modifier.fillMaxWidth())
    }
}

@Composable
private fun LifelineButton(l: Lifeline, count: Int, enabled: Boolean, onClick: () -> Unit) {
    val pal = AppTheme.palette
    val active = enabled && count > 0
    Box(contentAlignment = Alignment.TopEnd) {
        Column(
            Modifier
                .alpha(if (active) 1f else 0.4f)
                .clip(RoundedCornerShape(18.dp))
                .background(pal.card)
                .border(1.dp, pal.border, RoundedCornerShape(18.dp))
                .bounceClick(active, onClick)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(l.emoji, fontSize = 22.sp)
            Text(l.label, color = pal.text, style = MaterialTheme.typography.labelSmall)
        }
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(if (count > 0) pal.gold else pal.border),
            contentAlignment = Alignment.Center,
        ) { Text(count.ar(), color = pal.onGold, fontSize = 11.sp, style = MaterialTheme.typography.labelLarge) }
    }
}
