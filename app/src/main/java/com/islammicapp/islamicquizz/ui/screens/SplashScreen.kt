package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.ui.components.Moon
import com.islammicapp.islamicquizz.ui.components.starPath
import com.islammicapp.islamicquizz.ui.theme.Amiri
import com.islammicapp.islamicquizz.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val pal = AppTheme.palette
    val phase = remember2 { Animatable(0.06f) }
    val reveal = remember2 { Animatable(0f) }
    val done by rememberUpdatedState(onDone)

    LaunchedEffect(Unit) {
        // La lune grandit pendant que la banque de questions se charge en arrière-plan.
        Graph.repository.load()
        Graph.store.forgetUnknownQuestions(Graph.repository::contains)
        phase.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        reveal.animateTo(1f, tween(600))
        delay(450)
        done()
    }

    val twinkle by rememberInfiniteTransition(label = "twinkle").animateFloat(
        0f, 6.28f, infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart), label = "t",
    )
    val stars = remember2 { List(26) { floatArrayOf(Random.nextFloat(), Random.nextFloat() * 0.7f, 2f + Random.nextFloat() * 4f, Random.nextFloat() * 6.28f) } }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            stars.forEach { s ->
                val a = (0.35f + 0.65f * (0.5f + 0.5f * sin(twinkle + s[3]))).coerceIn(0f, 1f)
                val c = Offset(s[0] * size.width, s[1] * size.height)
                drawPath(starPath(c.x, c.y, s[2].dp.toPx()), pal.gold.copy(alpha = a * 0.8f))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Moon(phase.value, 190.dp, Modifier.graphicsLayer { rotationZ = -18f + 18f * phase.value })
            Spacer(Modifier.height(18.dp))
            Text(
                "اختبر معرفتك",
                modifier = Modifier.alpha(reveal.value).graphicsLayer { translationY = (1f - reveal.value) * 24f },
                color = pal.gold, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 40.sp,
            )
            Text(
                "في الإسلام",
                modifier = Modifier.alpha(reveal.value).graphicsLayer { translationY = (1f - reveal.value) * 24f },
                color = pal.text, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 30.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "تعلّم · العب · ارتقِ",
                modifier = Modifier.alpha(reveal.value),
                color = pal.textMuted, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private inline fun <T> remember2(crossinline calc: () -> T): T = androidx.compose.runtime.remember { calc() }
