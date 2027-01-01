package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.WitrText

/**
 * One dua detail screen (Witr Qunoot, Laylatul Qadr, Surah Al-Qadr):
 * title + Arabic + back only. Active mushaf font/script at the persisted
 * global text size, RTL, top-anchored scroll, stays awake (activity-owned
 * keep-awake). No Display sheet, Dimmer or Reading-mode guard, and never
 * any translation, transliteration or source line. [openerText] is the
 * separate centred basmalah line for Surah Al-Qadr only.
 */
@Composable
fun DuaDetailScreen(
    state: AppState,
    title: String,
    bodyText: String,
    backLabel: String,
    onBack: () -> Unit,
    openerText: String? = null,
    referenceLabel: String? = null,
    onReferenceClick: (() -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        scrollState.scrollTo(0)
    }
    val style = TextStyle(
        color = Tokens.ReaderInk,
        fontSize = state.textSizeSp.sp,
        lineHeight = (state.textSizeSp * mushafLineHeightMultiplier(state.script)).sp,
        fontFamily = mushafFontFamily(state.script, state.font),
        textAlign = TextAlign.Start,
        textDirection = TextDirection.Rtl,
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(backLabel = backLabel, onBack = onBack)
            ScreenTitle(title)
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 40.dp),
            ) {
                if (openerText != null) {
                    Text(
                        text = openerText,
                        style = style.copy(textAlign = TextAlign.Center),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = bodyText,
                    style = style,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (referenceLabel != null && onReferenceClick != null) {
                    Spacer(Modifier.height(28.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Pressable(
                            onClick = onReferenceClick,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics {
                                    contentDescription = "Hadith source: $referenceLabel"
                                },
                            restingColor = Color.Transparent,
                            borderColor = Color.Transparent,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = referenceLabel,
                                    color = Tokens.TextSecondary,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                ThinArrowIcon(tint = Tokens.ArrowTint)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WitrScreen(
    state: AppState,
    onHome: () -> Unit,
    backLabel: String = "Home",
    referenceLabel: String? = null,
    onOpenHadith: (() -> Unit)? = null,
) {
    DuaDetailScreen(
        state = state,
        title = "Witr Qunoot",
        bodyText = WitrText.QUNOOT,
        backLabel = backLabel,
        onBack = onHome,
        referenceLabel = referenceLabel,
        onReferenceClick = onOpenHadith,
    )
}
