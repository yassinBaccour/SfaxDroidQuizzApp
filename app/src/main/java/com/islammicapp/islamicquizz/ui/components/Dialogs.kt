package com.islammicapp.islamicquizz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islammicapp.islamicquizz.Graph
import com.islammicapp.islamicquizz.data.Lifeline
import com.islammicapp.islamicquizz.domain.ar
import com.islammicapp.islamicquizz.ui.theme.AppTheme

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirm: String,
    dismiss: String = "إلغاء",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val pal = AppTheme.palette
    AppDialog(onDismiss) {
        Text(title, color = pal.gold, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        BodyText(message, center = true, muted = true)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostButton(dismiss, onDismiss, Modifier.weight(1f))
            GoldButton(confirm, onConfirm, Modifier.weight(1f))
        }
    }
}

@Composable
fun InfoDialog(emoji: String, title: String, message: String, button: String = "حسنًا", onDismiss: () -> Unit) {
    val pal = AppTheme.palette
    AppDialog(onDismiss) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(6.dp))
        Text(title, color = pal.gold, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        BodyText(message, center = true, muted = true)
        Spacer(Modifier.height(18.dp))
        GoldButton(button, onDismiss, Modifier.fillMaxWidth())
    }
}

@Composable
fun DailyRewardDialog(amount: Int, streak: Int, onClaim: () -> Unit) {
    val pal = AppTheme.palette
    AppDialog(onClaim) {
        Text("🎁", fontSize = 64.sp)
        Spacer(Modifier.height(4.dp))
        Text("هديّة اليوم", color = pal.gold, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        BodyText(
            if (streak > 1) "أنت تلعب منذ ${streak.ar()} أيام متتالية، واصِل لتزداد هديّتك!"
            else "مرحبًا بك! عُد كل يوم لتحافظ على سلسلتك وتزداد هديّتك.",
            center = true, muted = true,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(pal.card).padding(horizontal = 22.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🪙", fontSize = 28.sp)
            Spacer(Modifier.size(10.dp))
            Text("+${amount.ar()}", color = pal.text, style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(18.dp))
        GoldButton("استلم الهديّة", onClaim, Modifier.fillMaxWidth())
    }
}

/** Boutique : on y échange les pièces gagnées contre des jokers. */
@Composable
fun ShopDialog(onDismiss: () -> Unit) {
    val pal = AppTheme.palette
    val player by Graph.store.state.collectAsStateWithLifecycle()
    AppDialog(onDismiss) {
        Text("المتجر", color = pal.gold, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🪙", fontSize = 20.sp)
            Spacer(Modifier.size(6.dp))
            Text(player.coins.ar(), color = pal.text, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(14.dp))
        Lifeline.entries.forEach { l ->
            val owned = Graph.store.count(l)
            val canBuy = player.coins >= l.price
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(18.dp)).background(pal.card).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(pal.border), contentAlignment = Alignment.Center) {
                    Text(l.emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(l.label, color = pal.text, style = MaterialTheme.typography.titleMedium)
                    Text("لديك: ${owned.ar()}", color = pal.textMuted, style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (canBuy) pal.goldBrush else androidx.compose.ui.graphics.SolidColor(pal.border))
                        .bounceClick(canBuy) { Graph.store.buy(l) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🪙", fontSize = 14.sp)
                    Spacer(Modifier.size(4.dp))
                    Text(l.price.ar(), color = if (canBuy) pal.onGold else pal.textMuted, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        BodyText("اربح المزيد من الأوسمة بإنهاء المراحل والتحدي اليومي.", muted = true, center = true)
        Spacer(Modifier.height(14.dp))
        GhostButton("إغلاق", onDismiss, Modifier.fillMaxWidth())
    }
}
