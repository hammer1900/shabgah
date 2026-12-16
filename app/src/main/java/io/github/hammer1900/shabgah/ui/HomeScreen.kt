package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.Place
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun HomeScreen(
    state: AppState,
    onOpenReader: () -> Unit,
    onChooseJuz: () -> Unit,
    onAlKahf: () -> Unit,
    onProgress: () -> Unit,
) {
    val firstRun = state.place == Place(1, 0) &&
        state.completedPages.isEmpty() &&
        state.nights.isEmpty() &&
        !state.khatmLatched
    val range = JuzPages.forPage(state.place.page)
    val pageInJuz = state.place.page - range.firstPage + 1
    val pagesLeft = range.lastPage - state.place.page
    val isFriday = LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY
    val alKahfIndex = AlKahfEngine.pageIndex(AlKahfEngine.clampPage(state.alKahfPlace.page))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            Text(
                text = "Shabgah",
                color = Tokens.TextPrimary,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontFamily = SerifFontFamily,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(28.dp))

            ContinueCard(
                firstRun = firstRun,
                rangeJuz = range.juz,
                pageInJuz = pageInJuz,
                pageCount = range.pageCount,
                pagesLeft = pagesLeft,
                onClick = onOpenReader,
            )

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RowAction(label = "Choose Juz", onClick = onChooseJuz)
                RowAction(label = "Al-Kahf", onClick = onAlKahf)
                RowAction(label = "Progress", onClick = onProgress)
            }

            if (isFriday) {
                Spacer(Modifier.height(16.dp))
                FridayCard(alKahfIndex = alKahfIndex, onClick = onAlKahf)
            }
        }
    }
}

@Composable
private fun ContinueCard(
    firstRun: Boolean,
    rangeJuz: Int,
    pageInJuz: Int,
    pageCount: Int,
    pagesLeft: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .background(Tokens.Surface, CardShape)
            .border(1.dp, Tokens.BorderStrong, CardShape)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(148.dp)
                .background(Tokens.Accent),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            if (firstRun) {
                Text(
                    text = "Begin",
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Juz 1",
                    color = Tokens.TextPrimary,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontFamily = SerifFontFamily,
                )
            } else {
                Text(
                    text = "Continue",
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Juz $rangeJuz, page $pageInJuz of $pageCount",
                    color = Tokens.TextPrimary,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontFamily = SerifFontFamily,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (pagesLeft == 1) "1 page left in this Juz" else "$pagesLeft pages left in this Juz",
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }
        Box(modifier = Modifier.padding(end = 16.dp)) {
            ChevronRightIcon(tint = Tokens.TextSecondary)
        }
    }
}

@Composable
private fun FridayCard(
    alKahfIndex: Int,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Tokens.Surface, CardShape)
            .border(1.dp, Tokens.BorderStrong, CardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Surah Al-Kahf",
                    color = Tokens.TextPrimary,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontFamily = SerifFontFamily,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Page $alKahfIndex of ${AlKahfEngine.PAGE_COUNT}",
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
            ChevronRightIcon(tint = Tokens.TextSecondary)
        }
    }
}
