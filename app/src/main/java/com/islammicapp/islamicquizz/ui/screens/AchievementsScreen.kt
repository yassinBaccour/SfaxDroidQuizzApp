package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.domain.Achievements
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.components.ProgressBar
import com.islammicapp.islamicquizz.ui.theme.AppTheme

@Composable
fun AchievementsScreen() {
    val pal = AppTheme.palette
    val player by Graph.store.state.collectAsStateWithLifecycle()
    val done = Achievements.all.count { it.id in player.achievements }
    // Les succès débloqués d'abord.
    val sorted = Achievements.all.sortedByDescending { it.id in player.achievements }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الإنجازات", color = pal.gold, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${done.ar()} من ${Achievements.all.size.ar()} إنجازًا · كل إنجاز يمنحك ٢٥ 🪙",
                    color = pal.textMuted, style = MaterialTheme.typography.bodySmall,
                )
                ProgressBar(done / Achievements.all.size.toFloat(), Modifier.fillMaxWidth())
            }
        }
        items(sorted, key = { it.id }) { a ->
            val unlocked = a.id in player.achievements
            val shape = RoundedCornerShape(20.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape)
                    .background(if (unlocked) pal.gold.copy(alpha = 0.16f) else pal.card)
                    .border(1.dp, if (unlocked) pal.gold.copy(alpha = 0.6f) else pal.border, shape)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(if (unlocked) pal.gold.copy(alpha = 0.3f) else pal.border),
                    contentAlignment = Alignment.Center,
                ) { Text(if (unlocked) a.emoji else "🔒", fontSize = 26.sp, modifier = Modifier.alpha(if (unlocked) 1f else 0.7f)) }
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(a.title, color = if (unlocked) pal.gold else pal.text, style = MaterialTheme.typography.titleMedium)
                    Text(a.description, color = pal.textMuted, style = MaterialTheme.typography.bodySmall)
                    if (!unlocked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressBar(a.current(player) / a.target.toFloat(), Modifier.weight(1f), height = 6.dp)
                            Spacer(Modifier.size(8.dp))
                            Text("${a.current(player).ar()}/${a.target.ar()}", color = pal.textMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (unlocked) Text("✓", color = pal.gold, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
