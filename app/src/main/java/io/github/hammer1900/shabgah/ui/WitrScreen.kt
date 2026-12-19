package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.WitrText

@Composable
fun WitrScreen(
    state: AppState,
    onHome: () -> Unit,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        scrollState.scrollTo(0)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(backLabel = "Home", onBack = onHome)
            ScreenTitle("Witr Qunoot")
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 40.dp),
            ) {
                Text(
                    text = WitrText.QUNOOT,
                    style = TextStyle(
                        color = Tokens.ReaderInk,
                        fontSize = state.textSizeSp.sp,
                        lineHeight = (state.textSizeSp * mushafLineHeightMultiplier(state.script)).sp,
                        fontFamily = mushafFontFamily(state.script, state.font),
                        textAlign = TextAlign.Start,
                        textDirection = TextDirection.Rtl,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
