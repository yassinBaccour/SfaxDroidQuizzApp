package com.islammicapp.islamicquizz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.islammicapp.islamicquizz.ui.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Étoile à huit branches (« rub el hizb » / khatim) : deux carrés superposés, tournés de 45°. */
fun starPath(cx: Float, cy: Float, r: Float): Path {
    val p = Path()
    for (i in 0 until 16) {
        val radius = if (i % 2 == 0) r else r * 0.62f
        val a = -PI / 2 + i * PI / 8
        val x = cx + (radius * cos(a)).toFloat()
        val y = cy + (radius * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

/** Fond de l'application : dégradé + motif géométrique islamique très discret + halo lumineux. */
@Composable
fun IslamicBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val pal = AppTheme.palette
    Box(
        modifier
            .fillMaxSize()
            .background(pal.background)
            .drawWithCache {
                val tile = 76.dp.toPx()
                val tilePath = Path().apply {
                    addPath(starPath(tile / 2, tile / 2, tile * 0.34f))
                    addOval(androidx.compose.ui.geometry.Rect(Offset(tile / 2, tile / 2), tile * 0.07f))
                }
                val glow = Brush.radialGradient(
                    listOf(pal.gold.copy(alpha = if (pal.dark) 0.20f else 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f), radius = size.width * 0.95f,
                )
                val stroke = Stroke(width = 1.2.dp.toPx())
                onDrawBehind {
                    drawRect(glow)
                    val cols = (size.width / tile).toInt() + 2
                    val rows = (size.height / tile).toInt() + 2
                    for (r in 0 until rows) for (c in 0 until cols) {
                        val dx = c * tile + if (r % 2 == 0) 0f else tile / 2
                        translate(dx - tile / 2, r * tile * 0.5f) {
                            drawPath(tilePath, pal.pattern, style = stroke)
                        }
                    }
                }
            },
        content = content,
    )
}

/** Arche de mihrab : sommet en ogive, base droite. */
object MihrabShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val spring = h * 0.38f
        val p = Path().apply {
            moveTo(0f, h)
            lineTo(0f, spring)
            cubicTo(0f, spring * 0.45f, w * 0.38f, spring * 0.30f, w / 2, 0f)
            cubicTo(w * 0.62f, spring * 0.30f, w, spring * 0.45f, w, spring)
            lineTo(w, h)
            close()
        }
        return Outline.Generic(p)
    }
}

/**
 * Lune dessinée en vectoriel. [phase] va de 0,05 (fin croissant) à 1 (pleine lune) :
 * c'est l'emblème de la progression du joueur.
 */
@Composable
fun Moon(phase: Float, size: Dp, modifier: Modifier = Modifier, tint: Color = AppTheme.palette.gold) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f * 0.78f
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val full = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
        val p = phase.coerceIn(0.04f, 1f)
        if (p >= 0.995f) {
            drawCircle(Brush.radialGradient(listOf(tint.copy(alpha = 0.45f), Color.Transparent), c, r * 1.6f), r * 1.6f, c)
            drawCircle(tint, r, c)
            drawCircle(Color.Black.copy(alpha = 0.10f), r * 0.22f, c + Offset(-r * 0.30f, -r * 0.25f))
            drawCircle(Color.Black.copy(alpha = 0.08f), r * 0.14f, c + Offset(r * 0.32f, r * 0.20f))
        } else {
            // Cercle « découpé » décalé : plus la phase est grande, plus il s'éloigne et plus la lune est pleine.
            val shift = 2f * r * p * 0.95f
            val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c + Offset(shift, -shift * 0.10f), r)) }
            val crescent = Path.combine(PathOperation.Difference, full, cut)
            drawCircle(Brush.radialGradient(listOf(tint.copy(alpha = 0.25f), Color.Transparent), c, r * 1.5f), r * 1.5f, c)
            drawPath(crescent, tint)
        }
    }
}
