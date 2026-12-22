package io.github.hammer1900.shabgah.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.R
import io.github.hammer1900.shabgah.data.PageAsset
import io.github.hammer1900.shabgah.data.PageRepository
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.Place
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.ReadingTrack
import io.github.hammer1900.shabgah.domain.SurahPages
import io.github.hammer1900.shabgah.domain.composePagePresentation
import io.github.hammer1900.shabgah.domain.pageNeedsBasmalah
import io.github.hammer1900.shabgah.domain.surahNumberAtOffset
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun HomeScreen(
    state: AppState,
    pageRepository: PageRepository,
    onOpenReader: () -> Unit,
    onChooseJuz: () -> Unit,
    onAlKahf: () -> Unit,
    onProgress: () -> Unit,
    onWitr: () -> Unit,
    onAbout: () -> Unit,
) {
    val firstRun = state.endMark?.track != ReadingTrack.MAIN &&
        state.place == Place(1, 0) &&
        state.completedPages.isEmpty() &&
        state.nights.isEmpty() &&
        !state.khatmLatched
    val mainMark = state.endMark?.takeIf { it.track == ReadingTrack.MAIN }
    val targetPage = mainMark?.page ?: state.place.page
    val targetOffset = if (mainMark != null) 0 else state.place.offset
    val range = JuzPages.forPage(targetPage)
    val pageInJuz = targetPage - range.firstPage + 1
    val juzFraction = pageInJuz.toFloat() / range.pageCount.toFloat()
    val pageNumbers = remember(targetPage) { SurahPages.numbersForPage(targetPage) }
    val fallbackSurah = pageNumbers.firstOrNull() ?: 1
    val isFriday = LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY
    val alKahfIndex = AlKahfEngine.pageIndex(AlKahfEngine.clampPage(state.alKahfPlace.page))

    // The basmalah is read verbatim from the verified page-1 asset for the active script.
    var basmalah by remember(state.script) {
        mutableStateOf(pageRepository.peek(state.script, 1)?.basmalah())
    }
    LaunchedEffect(state.script, pageRepository) {
        basmalah = pageRepository.peek(state.script, 1)?.basmalah()
            ?: pageRepository.load(state.script, 1)?.basmalah()
    }

    // Continue card names the same target Continue opens, resolved at its logical anchor.
    var resolvedSurah by remember(
        state.script,
        targetPage,
        targetOffset,
        mainMark?.surah,
        basmalah,
    ) {
        mutableStateOf(
            if (mainMark != null) {
                mainMark.surah
            } else {
                resolveSurahAtOffset(
                    pageRepository.peek(state.script, targetPage),
                    targetPage,
                    targetOffset,
                    basmalah,
                )
            },
        )
    }
    LaunchedEffect(state.script, targetPage, targetOffset, mainMark?.surah, basmalah) {
        if (mainMark != null) {
            resolvedSurah = mainMark.surah
            return@LaunchedEffect
        }
        if (resolvedSurah != null) return@LaunchedEffect
        val asset = pageRepository.peek(state.script, targetPage)
            ?: pageRepository.load(state.script, targetPage)
        val resolved = resolveSurahAtOffset(asset, targetPage, targetOffset, basmalah)
        if (resolved != null) resolvedSurah = resolved
    }
    val displaySurah = resolvedSurah ?: fallbackSurah
    val surahName = SurahPages.name(displaySurah)
    val arabicSurahName = when {
        resolvedSurah != null -> SurahPages.arabicName(displaySurah)
        pageNumbers.size == 1 -> SurahPages.arabicName(displaySurah)
        else -> null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        // Spacious rhythm only on a tall, normal-font, non-Friday portrait screen.
        val spacious = !isFriday && maxHeight >= 700.dp && fontScale <= 1.15f
        // Five-row rhythm: 46 + header 176 + 24 + hero 160 + 20 + index 280 + 46 = 752dp,
        // fitting the 360x820dp viewport after ~36/32dp safe insets; larger content scrolls.
        val topGap = if (spacious) 46.dp else 24.dp
        val headerToHero = 24.dp
        val heroToIndex = 20.dp
        val indexToFriday = 16.dp
        val bottomGap = if (spacious) 46.dp else 24.dp

        // One fixed-rhythm column; short/landscape/large-font/Friday screens scroll.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = topGap, bottom = bottomGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HomeHeader(
                basmalah = basmalah,
                script = state.script,
                font = state.font,
            )
            Spacer(Modifier.height(headerToHero))
            ContinueCard(
                firstRun = firstRun,
                surahName = surahName,
                arabicSurahName = arabicSurahName,
                script = state.script,
                font = state.font,
                fraction = juzFraction,
                onClick = onOpenReader,
            )
            Spacer(Modifier.height(heroToIndex))
            HomeIndexGroup(
                rows = listOf(
                    HomeIndexRow("Choose Juz", onChooseJuz) { OpenBookIcon(tint = it) },
                    HomeIndexRow("Al-Kahf", onAlKahf) { BookmarkIcon(tint = it) },
                    HomeIndexRow("Progress", onProgress) { ProgressBarsIcon(tint = it) },
                    HomeIndexRow("Witr", onWitr) { PageIcon(tint = it) },
                    HomeIndexRow("About", onAbout) { InfoIcon(tint = it) },
                ),
            )
            if (isFriday) {
                Spacer(Modifier.height(indexToFriday))
                FridayCard(
                    alKahfIndex = alKahfIndex,
                    script = state.script,
                    font = state.font,
                    onClick = onAlKahf,
                )
            }
        }
    }
}

private data class HomeIndexRow(
    val label: String,
    val onClick: () -> Unit,
    val icon: @Composable (Color) -> Unit,
)

@Composable
private fun HomeHeader(
    basmalah: String?,
    script: QuranScript,
    font: MushafFont,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            // The vector has transparent padding; 48dp yields ~32dp visible glyph.
            Image(
                painter = painterResource(R.drawable.ic_brand_mark),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Shabgah",
            color = Tokens.TextPrimary,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontFamily = SerifFontFamily,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (basmalah != null) {
                Text(
                    text = basmalah,
                    color = Tokens.ReaderInk,
                    fontSize = 34.sp,
                    lineHeight = (34 * mushafLineHeightMultiplier(script)).sp,
                    fontFamily = mushafFontFamily(script, font),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun resolveSurahAtOffset(
    asset: PageAsset?,
    page: Int,
    offset: Int,
    basmalah: String?,
): Int? {
    val pageAsset = asset ?: return null
    val composed = pageAsset.compose()
    if (basmalah == null && pageNeedsBasmalah(composed)) return null
    val presentation = composePagePresentation(
        page = page,
        composed = composed,
        basmalah = basmalah,
        alKahfTrack = false,
    )
    return presentation.surahNumberAtOffset(offset)
}

@Composable
private fun ContinueCard(
    firstRun: Boolean,
    surahName: String,
    arabicSurahName: String?,
    script: QuranScript,
    font: MushafFont,
    fraction: Float,
    onClick: () -> Unit,
) {
    val titleText = if (firstRun) "Begin Juz 1" else "Continue"
    val captionText = "Surah $surahName"
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val titleStyle = TextStyle(
        fontFamily = SerifFontFamily,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Normal,
    )
    val captionStyle = TextStyle(
        fontFamily = SansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    )
    val arabicStyle = TextStyle(
        fontFamily = mushafFontFamily(script, font),
        fontSize = 36.sp,
        lineHeight = (36 * mushafLineHeightMultiplier(script)).sp,
        fontWeight = FontWeight.Normal,
    )
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 200),
        label = "homeJuzProgress",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val contentWidthPx = with(density) { (maxWidth - 48.dp).toPx() }
        val stacked = firstRun || (arabicSurahName != null && run {
            val titleWidth = measurer.measure(titleText, titleStyle).size.width.toFloat()
            val arrowWidth = with(density) { 28.dp.toPx() } // 8dp gap + 20dp box
            val captionWidth = measurer.measure(captionText, captionStyle).size.width.toFloat()
            val arabicWidth = measurer.measure(arabicSurahName, arabicStyle).size.width.toFloat()
            val gapPx = with(density) { 8.dp.toPx() }
            maxOf(titleWidth + arrowWidth, captionWidth) + gapPx + arabicWidth > contentWidthPx
        })
        val minHeight = if (stacked) 188.dp else 160.dp

        Pressable(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight),
            restingColor = Tokens.ActionSurface,
            pressedColor = Tokens.ActionSurfacePressed,
            borderColor = Tokens.Accent,
            contentAlignment = Alignment.TopStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 44.dp),
                ) {
                    if (stacked) {
                        if (arabicSurahName != null) {
                            Text(
                                text = arabicSurahName,
                                style = arabicStyle,
                                color = Tokens.ReaderInk,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        ContinueTitleRow(titleText)
                        Spacer(Modifier.height(4.dp))
                        ContinueCaption(captionText, captionStyle)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ContinueTitleRow(titleText)
                                Spacer(Modifier.height(6.dp))
                                ContinueCaption(captionText, captionStyle)
                            }
                            if (arabicSurahName != null) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = arabicSurahName,
                                    style = arabicStyle,
                                    color = Tokens.ReaderInk,
                                    textAlign = TextAlign.End,
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Tokens.ActionTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .height(3.dp)
                            .background(Tokens.OnActionSecondary),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueTitleRow(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            color = Tokens.TextPrimary,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontFamily = SerifFontFamily,
            fontWeight = FontWeight.Normal,
        )
        Spacer(Modifier.width(8.dp))
        ThinArrowIcon(tint = Tokens.OnActionSecondary)
    }
}

@Composable
private fun ContinueCaption(text: String, style: TextStyle) {
    Text(
        text = text,
        style = style,
        color = Tokens.OnActionSecondary,
    )
}

@Composable
private fun HomeIndexGroup(
    rows: List<HomeIndexRow>,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Tokens.Surface)
            .border(1.dp, Tokens.BorderStrongTint, CardShape),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Tokens.BorderSubtleTint),
                )
            }
            Pressable(
                onClick = row.onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RectangleShape,
                restingColor = Color.Transparent,
                pressedColor = Tokens.Pressed,
                borderColor = null,
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.width(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        row.icon(Tokens.IconTint)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = row.label,
                        color = Tokens.TextPrimary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    ThinArrowIcon(tint = Tokens.ArrowTint)
                }
            }
        }
    }
}

@Composable
private fun FridayCard(
    alKahfIndex: Int,
    script: QuranScript,
    font: MushafFont,
    onClick: () -> Unit,
) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp),
        restingColor = Tokens.Surface,
        pressedColor = Tokens.Pressed,
        borderColor = Tokens.BorderStrongTint,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Surah Al-Kahf",
                    color = Tokens.TextPrimary,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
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
            Spacer(Modifier.width(12.dp))
            Text(
                text = SurahPages.arabicName(18),
                color = Tokens.ReaderInk,
                fontSize = 20.sp,
                lineHeight = (20 * mushafLineHeightMultiplier(script)).sp,
                fontFamily = mushafFontFamily(script, font),
                textAlign = TextAlign.End,
            )
            Spacer(Modifier.width(12.dp))
            ThinArrowIcon(tint = Tokens.ArrowTint)
        }
    }
}
