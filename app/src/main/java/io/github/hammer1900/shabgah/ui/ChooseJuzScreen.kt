package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPages

@Composable
fun ChooseJuzScreen(
    state: AppState,
    onHome: () -> Unit,
    onSelectJuz: (Int) -> Unit,
) {
    val currentJuz = JuzPages.forPage(state.place.page).juz
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = "Choose Juz", backLabel = "Home", onBack = onHome)
            ScreenTitle("Choose Juz")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                JuzPages.ranges.forEach { range ->
                    val current = range.juz == currentJuz
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .background(if (current) Tokens.AccentSoft else Tokens.Ground)
                                .clickable(role = Role.Button) { onSelectJuz(range.juz) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (current) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .width(3.dp)
                                        .height(24.dp)
                                        .background(Tokens.Accent),
                                )
                            }
                            Text(
                                text = "Juz ${range.juz}",
                                color = Tokens.TextPrimary,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (current) {
                                Text(
                                    text = "Current",
                                    color = Tokens.Accent,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(end = 12.dp),
                                )
                            }
                            Text(
                                text = "Pages ${range.firstPage}\u2013${range.lastPage}",
                                color = Tokens.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            )
                        }
                        DividerLine()
                    }
                }
                Spacer(Modifier.padding(bottom = 16.dp))
            }
        }
    }
}
