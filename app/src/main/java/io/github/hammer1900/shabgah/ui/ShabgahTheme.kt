@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package io.github.hammer1900.shabgah.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import io.github.hammer1900.shabgah.R
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.QuranScript

object Tokens {
    val Ground = Color(0xFF000000)
    val Surface = Color(0xFF141719)
    val SurfaceRaised = Color(0xFF1E2224)
    val BorderSubtle = Color(0xFF2C3134)
    val BorderStrong = Color(0xFF5F6B70)
    val TextPrimary = Color(0xFFF1EDE5)
    val TextSecondary = Color(0xFFB0ACA4)
    val TextMuted = Color(0xFF8F8D87)
    val ReaderInk = Color(0xFFECE5D9)
    val Accent = Color(0xFF8FBFAE)
    val AccentSoft = Color(0xFF263631)
    val OnAccent = Color(0xFF0B1210)
    val Scrim = Color(0xCC000000)
    val Pressed = Color(0xFF232A2C)

    // Approved Home 01 Quiet Index refined action + tinted-night extension.
    val ActionSurface = Color(0xFF3E6558)
    val ActionSurfacePressed = Color(0xFF325248)
    val OnActionSecondary = Color(0xFFD9EDE6)
    val ActionTrack = Color(0xFF2A4A40)
    val BorderStrongTint = Color(0xFF55746A)
    val BorderSubtleTint = Color(0xFF24332F)
    val IconTint = Color(0xFF8AA79D)
    val ArrowTint = Color(0xFF7F9E94)
}

val MushafFamilies: Map<MushafFont, FontFamily> = mapOf(
    MushafFont.NOTO_NASKH to FontFamily(Font(R.font.noto_naskh_arabic)),
    MushafFont.AMIRI_QURAN to FontFamily(Font(R.font.amiri_quran)),
    MushafFont.SCHEHERAZADE to FontFamily(Font(R.font.scheherazade_new)),
)

val KfgqpcNastaleeqFamily: FontFamily = FontFamily(Font(R.font.kfgqpc_nastaleeq))

/** Active mushaf face for the chosen script: KFGQPC for Indo-Pak, the picked OFL face for Uthmani. */
fun mushafFontFamily(script: QuranScript, uthmaniFont: MushafFont): FontFamily =
    if (script == QuranScript.INDOPAK) {
        KfgqpcNastaleeqFamily
    } else {
        MushafFamilies[uthmaniFont] ?: MushafFamilies.getValue(MushafFont.DEFAULT)
    }

/** Indo-Pak Nastaliq needs more vertical room than the Uthmani faces. */
fun mushafLineHeightMultiplier(script: QuranScript): Float =
    if (script == QuranScript.INDOPAK) 2.05f else 1.7f

val SansFontFamily: FontFamily = FontFamily(
    Font(
        R.font.source_sans_3,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.source_sans_3,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.source_sans_3,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

val SerifFontFamily: FontFamily = FontFamily(
    Font(
        R.font.literata,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.literata,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.literata,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

@Composable
fun ShabgahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Tokens.Accent,
            background = Tokens.Ground,
            surface = Tokens.Surface,
            onPrimary = Tokens.OnAccent,
            onBackground = Tokens.TextPrimary,
            onSurface = Tokens.TextPrimary,
        ),
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides TextStyle(
                fontFamily = SansFontFamily,
                color = Tokens.TextPrimary,
            ),
            content = content,
        )
    }
}
