package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPageRange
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
            ScreenHeader(backLabel = "Home", onBack = onHome)
            ScreenTitle("Choose Juz")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                JuzPages.ranges.forEach { range ->
                    JuzRow(
                        range = range,
                        current = range.juz == currentJuz,
                        onClick = { onSelectJuz(range.juz) },
                    )
                    DividerLine()
                }
                Spacer(Modifier.padding(bottom = 16.dp))
            }
        }
    }
}

@Composable
private fun JuzRow(
    range: JuzPageRange,
    current: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .background(
                when {
                    pressed -> Tokens.Pressed
                    current -> Tokens.AccentSoft
                    else -> Tokens.Ground
                },
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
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
            fontSize = 16.sp,
            lineHeight = 24.sp,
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
}
