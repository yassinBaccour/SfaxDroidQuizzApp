package com.islammicapp.islamicquizz.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.islammicapp.islamicquizz.ui.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Clic avec léger effet de rebond. */
@Composable
fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "bounce",
    )
    return this
        .scale(scale)
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    strong: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val pal = AppTheme.palette
    val base = modifier
        .clip(shape)
        .background(if (strong) pal.cardStrong else pal.card)
        .border(BorderStroke(1.dp, pal.border), shape)
    Box(
        (if (onClick != null) base.bounceClick(onClick = onClick) else base).padding(contentPadding),
    ) { content() }
}

@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val pal = AppTheme.palette
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .clip(shape)
            .background(if (enabled) pal.goldBrush else Brush.horizontalGradient(listOf(pal.border, pal.border)))
            .bounceClick(enabled, onClick)
            .height(54.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = pal.onGold, modifier = Modifier.size(22.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text, color = if (enabled) pal.onGold else pal.textMuted, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val pal = AppTheme.palette
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .clip(shape)
            .border(BorderStroke(1.5.dp, pal.gold.copy(alpha = 0.7f)), shape)
            .bounceClick(onClick = onClick)
            .height(54.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = pal.gold, modifier = Modifier.size(22.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text, color = pal.gold, style = MaterialTheme.typography.titleMedium)
    }
}

/** Petite pastille d'information (série, pièces…). */
@Composable
fun StatChip(emoji: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val pal = AppTheme.palette
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .clip(shape)
            .background(pal.card)
            .border(BorderStroke(1.dp, pal.border), shape)
            .let { if (onClick != null) it.bounceClick(onClick = onClick) else it }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(emoji, fontSize = 16.sp)
        Text(value, color = pal.text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StarsRow(stars: Int, modifier: Modifier = Modifier, size: Dp = 22.dp, max: Int = 3) {
    val pal = AppTheme.palette
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(max) { i ->
            Icon(
                Icons.Rounded.Star, null, modifier = Modifier.size(size),
                tint = if (i < stars) pal.gold else pal.border,
            )
        }
    }
}

/** Étoiles qui apparaissent l'une après l'autre (écran de résultat). */
@Composable
fun AnimatedStars(stars: Int, size: Dp = 56.dp) {
    val pal = AppTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { i ->
            val scale = remember { Animatable(0f) }
            LaunchedEffect(stars) {
                if (i < stars) {
                    kotlinx.coroutines.delay(350L + i * 380L)
                    scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
                } else scale.snapTo(1f)
            }
            val lit = i < stars
            Icon(
                Icons.Rounded.Star, null,
                tint = if (lit) pal.gold else pal.border,
                modifier = Modifier
                    .size(if (i == 1) size * 1.25f else size)
                    .graphicsLayer {
                        val s = if (lit) scale.value else 1f
                        scaleX = s; scaleY = s
                        rotationZ = if (lit) (1f - s) * -40f else 0f
                        alpha = if (lit) s.coerceIn(0f, 1f) else 0.6f
                    },
            )
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    brush: Brush = AppTheme.palette.goldBrush,
    track: Color = AppTheme.palette.border,
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700, easing = FastOutSlowInEasing), label = "bar")
    Box(modifier.height(height).clip(CircleShape).background(track)) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f) // RTL : la barre se remplit de droite à gauche
            scaleX = p
        }.background(brush, CircleShape))
    }
}

/** Anneau de progression (minuteur, maîtrise d'un thème…). */
@Composable
fun RingProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    stroke: Dp = 6.dp,
    color: Color = AppTheme.palette.gold,
    track: Color = AppTheme.palette.border,
    content: @Composable () -> Unit = {},
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w / 2
            val arcSize = Size(size.width - w, size.height - w)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(w))
            drawArc(color, -90f, -360f * progress.coerceIn(0f, 1f), false, Offset(inset, inset), arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    val pal = AppTheme.palette
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 4.dp, height = 20.dp).clip(CircleShape).background(pal.gold))
            Box(Modifier.size(8.dp))
            Text(text, color = pal.text, style = MaterialTheme.typography.titleLarge)
        }
        if (action != null && onAction != null) {
            Text(action, color = pal.gold, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.bounceClick(onClick = onAction).padding(4.dp))
        }
    }
}

/** Fenêtre modale stylée. */
@Composable
fun AppDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val pal = AppTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(pal.cardStrong)
                .border(BorderStroke(1.dp, pal.gold.copy(alpha = 0.5f)), RoundedCornerShape(28.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { content() }
    }
}

@Composable
fun BodyText(text: String, modifier: Modifier = Modifier, muted: Boolean = false, center: Boolean = false) {
    val pal = AppTheme.palette
    Text(
        text, modifier,
        color = if (muted) pal.textMuted else pal.text,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
    )
}

/** Confettis (victoire). */
@Composable
fun Confetti(modifier: Modifier = Modifier, count: Int = 70) {
    val colors = listOf(Color(0xFFF2CB6E), Color(0xFF34D3A0), Color(0xFFFF6B63), Color(0xFF6A7DEB), Color(0xFFFFFFFF))
    val parts = remember {
        List(count) {
            floatArrayOf(
                Random.nextFloat(), // x
                Random.nextFloat() * -0.6f, // y de départ
                0.12f + Random.nextFloat() * 0.25f, // vitesse
                Random.nextFloat() * 6.28f, // phase
                4f + Random.nextFloat() * 6f, // taille
                Random.nextInt(colors.size).toFloat(),
            )
        }
    }
    var time by remember { mutableLongStateOf(0L) }
    var start by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            androidx.compose.runtime.withFrameNanos { n ->
                if (start == 0L) start = n
                time = n - start
            }
        }
    }
    Canvas(modifier.fillMaxSize()) {
        val t = time / 1_000_000_000f
        parts.forEach { p ->
            val y = p[1] + p[2] * t
            if (y > 1.1f) return@forEach
            val x = p[0] + sin(p[3] + t * 3f) * 0.03f
            val px = x * size.width
            val py = y * size.height
            val rot = (p[3] + t * 4f) * 57.3f
            rotate(rot, Offset(px, py)) {
                drawRect(colors[p[5].toInt()], Offset(px, py), Size(p[4] * 1.6f, p[4]))
            }
        }
    }
}
