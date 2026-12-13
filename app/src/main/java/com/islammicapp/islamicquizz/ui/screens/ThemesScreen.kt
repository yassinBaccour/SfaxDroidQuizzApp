package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Categories
import com.islammicapp.islamicquizz.data.Category
import com.islammicapp.islamicquizz.data.PlayerState
import com.islammicapp.islamicquizz.domain.Dates
import com.islammicapp.islamicquizz.domain.Progression
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.AppTheme

@Composable
fun ThemesScreen(onOpen: (String) -> Unit) {
    val pal = AppTheme.palette
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val level = Progression.levelOf(player.xp).level
    val featured = Dates.featuredCategory()
    val ramadan = Dates.season() == Dates.Season.RAMADAN

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(Modifier.padding(bottom = 6.dp)) {
                Text("مواضيع المعرفة", color = pal.gold, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "في كل موضوع ${Categories.STAGES.ar()} مراحل تزداد صعوبة. ارتقِ في المستويات لتفتح مواضيع جديدة.",
                    color = pal.textMuted, style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        items(Categories.all, key = { it.id }) { c ->
            val locked = c.unlockLevel > level
            ThemeCard(c, player, locked, boosted = ramadan || c.id == featured) { if (!locked) onOpen(c.id) }
        }
    }
}

@Composable
private fun ThemeCard(c: Category, p: PlayerState, locked: Boolean, boosted: Boolean, onClick: () -> Unit) {
    val pal = AppTheme.palette
    val stars = p.starsIn(c.id)
    val maxStars = Categories.STAGES * 3
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.86f)
            .clip(shape)
            .background(
                if (locked) Brush.verticalGradient(listOf(pal.cardStrong, pal.card))
                else Brush.linearGradient(listOf(c.light, c.dark)),
            )
            .bounceClick(onClick = onClick),
    ) {
        Text(
            c.emoji, fontSize = 92.sp, color = Color.White.copy(alpha = if (locked) 0.06f else 0.20f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 4.dp, top = 4.dp),
        )
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(if (locked) "🔒" else c.emoji, fontSize = 38.sp)
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (c.isNew && !locked) Badge("جديد", pal.gold, pal.onGold)
                    if (boosted && !locked) Badge("×٢ خبرة", Color.White, c.dark)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    c.title, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                    color = if (locked) pal.textMuted else Color.White,
                )
                if (locked) {
                    Text("يُفتح عند المستوى ${c.unlockLevel.ar()}", color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
                } else {
                    Text(c.subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, maxLines = 2)
                    Spacer(Modifier.height(4.dp))
                    ProgressBar(
                        stars / maxStars.toFloat(), Modifier.fillMaxWidth(), height = 6.dp,
                        brush = Brush.horizontalGradient(listOf(Color.White, Color.White)),
                        track = Color.White.copy(alpha = 0.25f),
                    )
                    Text("${stars.ar()} / ${maxStars.ar()} ⭐", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Text(text, color = fg, style = MaterialTheme.typography.labelSmall)
    }
}
