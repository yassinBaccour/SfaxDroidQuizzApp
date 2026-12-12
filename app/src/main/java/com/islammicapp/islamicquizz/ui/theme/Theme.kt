package com.islammicapp.islamicquizz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.islammicapp.islamicquizz.R

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_extrabold, FontWeight.ExtraBold),
)

/** Police calligraphique pour les titres solennels et les versets. */
val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

@Immutable
data class Palette(
    val dark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val card: Color,
    val cardStrong: Color,
    val border: Color,
    val text: Color,
    val textMuted: Color,
    val gold: Color,
    val goldDeep: Color,
    val emerald: Color,
    val emeraldDeep: Color,
    val correct: Color,
    val wrong: Color,
    val pattern: Color,
    val onGold: Color,
) {
    val background: Brush get() = Brush.verticalGradient(listOf(bgTop, bgBottom))
    val goldBrush: Brush get() = Brush.horizontalGradient(listOf(gold, goldDeep))
    val emeraldBrush: Brush get() = Brush.horizontalGradient(listOf(emerald, emeraldDeep))
}

val NightPalette = Palette(
    dark = true,
    bgTop = Color(0xFF0E3B3A),
    bgBottom = Color(0xFF061719),
    card = Color(0x29FFFFFF),
    cardStrong = Color(0xFF14504B),
    border = Color(0x33FFFFFF),
    text = Color(0xFFF6F1E3),
    textMuted = Color(0xFFB4C9C4),
    gold = Color(0xFFF2CB6E),
    goldDeep = Color(0xFFD9A441),
    emerald = Color(0xFF34D3A0),
    emeraldDeep = Color(0xFF16977A),
    correct = Color(0xFF3DD68C),
    wrong = Color(0xFFFF6B63),
    pattern = Color(0x14F2CB6E),
    onGold = Color(0xFF3A2A05),
)

val DayPalette = Palette(
    dark = false,
    bgTop = Color(0xFFFFF8E8),
    bgBottom = Color(0xFFEFE2C0),
    card = Color(0xB3FFFFFF),
    cardStrong = Color(0xFFFFFFFF),
    border = Color(0x26000000),
    text = Color(0xFF173B36),
    textMuted = Color(0xFF557069),
    gold = Color(0xFFC8962D),
    goldDeep = Color(0xFF9E7016),
    emerald = Color(0xFF14906F),
    emeraldDeep = Color(0xFF0B6350),
    correct = Color(0xFF1E9E5E),
    wrong = Color(0xFFD94A42),
    pattern = Color(0x1A9E7016),
    onGold = Color(0xFFFFFFFF),
)

val LocalPalette = staticCompositionLocalOf { NightPalette }

object AppTheme {
    val palette: Palette
        @Composable @ReadOnlyComposable get() = LocalPalette.current
}

private fun style(size: Int, weight: FontWeight, line: Int = (size * 1.45).toInt(), family: FontFamily = Tajawal) =
    TextStyle(fontFamily = family, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private val AppTypography = Typography(
    displayLarge = style(44, FontWeight.ExtraBold),
    displayMedium = style(34, FontWeight.ExtraBold),
    headlineLarge = style(28, FontWeight.ExtraBold),
    headlineMedium = style(24, FontWeight.Bold),
    headlineSmall = style(21, FontWeight.Bold),
    titleLarge = style(20, FontWeight.Bold),
    titleMedium = style(17, FontWeight.Bold),
    titleSmall = style(15, FontWeight.Medium),
    bodyLarge = style(17, FontWeight.Medium, 28),
    bodyMedium = style(15, FontWeight.Normal, 24),
    bodySmall = style(13, FontWeight.Normal, 20),
    labelLarge = style(15, FontWeight.Bold),
    labelMedium = style(13, FontWeight.Medium),
    labelSmall = style(11, FontWeight.Medium),
)

/** @param mode 0 = suivre le système, 1 = sombre, 2 = clair. */
@Composable
fun IslamicQuizzTheme(mode: Int, content: @Composable () -> Unit) {
    val dark = when (mode) {
        1 -> true
        2 -> false
        else -> isSystemInDarkTheme()
    }
    val p = if (dark) NightPalette else DayPalette
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.gold, onPrimary = p.onGold, secondary = p.emerald, background = p.bgBottom,
            surface = p.cardStrong, onSurface = p.text, onBackground = p.text, error = p.wrong,
        )
    } else {
        lightColorScheme(
            primary = p.emeraldDeep, onPrimary = Color.White, secondary = p.gold, background = p.bgBottom,
            surface = p.cardStrong, onSurface = p.text, onBackground = p.text, error = p.wrong,
        )
    }
    // L'application est entièrement en arabe : on force le sens de lecture droite → gauche.
    CompositionLocalProvider(
        LocalPalette provides p,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}
