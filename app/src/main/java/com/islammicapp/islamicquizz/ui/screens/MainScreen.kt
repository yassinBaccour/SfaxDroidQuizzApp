package com.islammicapp.islamicquizz.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.islammicapp.islamicquizz.domain.QuizKind
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.ui.NavViewModel
import com.islammicapp.islamicquizz.ui.Screen
import com.islammicapp.islamicquizz.ui.components.bounceClick
import com.islammicapp.islamicquizz.ui.theme.AppTheme

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("الرئيسية", Icons.Rounded.Home),
    Tab("المواضيع", Icons.Rounded.GridView),
    Tab("الإنجازات", Icons.Rounded.EmojiEvents),
    Tab("حسابي", Icons.Rounded.Person),
)

@Composable
fun MainScreen(nav: NavViewModel) {
    Box(Modifier.fillMaxSize()) {
        when (nav.mainTab) {
            0 -> HomeScreen(
                onStart = { nav.startQuiz(it) },
                onOpenCategory = { nav.push(Screen.Stages(it)) },
                onOpenThemes = { nav.mainTab = 1 },
            )
            1 -> ThemesScreen(onOpen = { nav.push(Screen.Stages(it)) })
            2 -> AchievementsScreen()
            else -> ProfileScreen()
        }
        BottomBar(
            selected = nav.mainTab, onSelect = { nav.mainTab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val pal = AppTheme.palette
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(pal.cardStrong)
            .border(1.dp, pal.border, shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        tabs.forEachIndexed { i, tab ->
            val on = i == selected
            val bg by animateColorAsState(if (on) pal.gold else androidx.compose.ui.graphics.Color.Transparent, label = "tabBg")
            val tint by animateColorAsState(if (on) pal.onGold else pal.textMuted, label = "tabTint")
            val grow by animateFloatAsState(if (on) 1f else 0f, spring(), label = "tabGrow")
            Row(
                Modifier
                    .weight(1f + 0.5f * grow)
                    .clip(RoundedCornerShape(24.dp))
                    .background(bg)
                    .bounceClick { onSelect(i) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(tab.icon, tab.label, tint = tint, modifier = Modifier.size(24.dp))
                if (on) {
                    Box(Modifier.size(6.dp))
                    Text(tab.label, color = tint, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}
