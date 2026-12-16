package io.github.hammer1900.shabgah.reader

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.hammer1900.shabgah.data.PageAsset
import io.github.hammer1900.shabgah.data.PageRepository
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.ReadingEngine
import io.github.hammer1900.shabgah.domain.TextSize
import io.github.hammer1900.shabgah.ui.BackArrowIcon
import io.github.hammer1900.shabgah.ui.CardShape
import io.github.hammer1900.shabgah.ui.CheckIcon
import io.github.hammer1900.shabgah.ui.IconLabelButton
import io.github.hammer1900.shabgah.ui.KfgqpcNastaleeqFamily
import io.github.hammer1900.shabgah.ui.MushafFamilies
import io.github.hammer1900.shabgah.ui.PrimaryButton
import io.github.hammer1900.shabgah.ui.SerifFontFamily
import io.github.hammer1900.shabgah.ui.SunIcon
import io.github.hammer1900.shabgah.ui.Tokens
import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

enum class ReaderTrack { MAIN, AL_KAHF }

private const val UTHMANI_LINE_HEIGHT_MULTIPLIER = 1.7f
private const val INDOPAK_LINE_HEIGHT_MULTIPLIER = 2.05f
private const val BRIGHTNESS_MIN_FRACTION = 0.1f

private fun lineHeightMultiplier(script: QuranScript): Float =
    if (script == QuranScript.INDOPAK) INDOPAK_LINE_HEIGHT_MULTIPLIER else UTHMANI_LINE_HEIGHT_MULTIPLIER

private fun quranFontFamily(script: QuranScript, uthmaniFont: MushafFont) =
    if (script == QuranScript.INDOPAK) {
        KfgqpcNastaleeqFamily
    } else {
        MushafFamilies[uthmaniFont] ?: MushafFamilies.getValue(MushafFont.DEFAULT)
    }

@Composable
fun ReaderRoute(
    state: AppState,
    track: ReaderTrack,
    initialPage: Int,
    initialOffset: Int,
    pageRepository: PageRepository,
    onPersist: (AppState) -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val window = remember(context) { context.findActivity()?.window }
    val scope = rememberCoroutineScope()

    val firstPage = if (track == ReaderTrack.MAIN) 1 else AlKahfEngine.FIRST_PAGE
    val lastPage = if (track == ReaderTrack.MAIN) JuzPages.PAGE_COUNT else AlKahfEngine.LAST_PAGE
    val pageCount = lastPage - firstPage + 1
    val startPage = initialPage.coerceIn(firstPage, lastPage)

    val stateRef = remember { mutableStateOf(state) }
    LaunchedEffect(state) { stateRef.value = state }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = startPage - firstPage,
        initialFirstVisibleItemScrollOffset = 0,
    )
    val layoutMap = remember { mutableMapOf<Int, TextLayoutResult>() }
    val scriptGeneration = remember { mutableIntStateOf(0) }
    var initialLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var restored by remember { mutableStateOf(false) }
    var trackingActive by remember { mutableStateOf(false) }
    var baselinePage by remember { mutableIntStateOf(startPage) }
    var visiblePage by remember { mutableIntStateOf(startPage) }

    var panelOpen by remember { mutableStateOf(false) }
    var dimmer by remember { mutableFloatStateOf(1f) }
    var pendingTextSize by remember { mutableIntStateOf(state.textSizeSp) }
    var pendingAnchor by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var systemBrightness by remember { mutableFloatStateOf(readSystemBrightness(context)) }

    val topPadPx = with(density) { 12.dp.toPx() }
    val originalWindowBrightness = remember(window) {
        window?.attributes?.screenBrightness ?: -1f
    }

    fun persist(next: AppState) {
        if (next != stateRef.value) {
            stateRef.value = next
            onPersist(next)
        }
    }

    fun currentTopAnchor(): Pair<Int, Int> {
        val index = listState.firstVisibleItemIndex
        val page = if (index in 0 until pageCount) firstPage + index else lastPage
        val offset = if (index in 0 until pageCount) {
            offsetForScroll(layoutMap[page], listState.firstVisibleItemScrollOffset, topPadPx)
        } else {
            val layout = layoutMap[page]
            if (layout != null && layout.lineCount > 0) layout.getLineStart(layout.lineCount - 1) else 0
        }
        return page to offset
    }

    fun closePanel(commitSize: Boolean = true) {
        if (commitSize && pendingTextSize != stateRef.value.textSizeSp) {
            val clamped = TextSize.clamp(pendingTextSize)
            pendingTextSize = clamped
            pendingAnchor = currentTopAnchor()
            persist(ReadingEngine.setTextSize(stateRef.value, clamped))
        }
        panelOpen = false
    }

    fun flushPosition() {
        val index = listState.firstVisibleItemIndex
        val page = if (index in 0 until pageCount) firstPage + index else lastPage
        val offset = if (index in 0 until pageCount) {
            offsetForScroll(layoutMap[page], listState.firstVisibleItemScrollOffset, topPadPx)
        } else {
            val layout = layoutMap[page]
            if (layout != null && layout.lineCount > 0) layout.getLineStart(layout.lineCount - 1) else 0
        }
        val next = if (track == ReaderTrack.MAIN) {
            ReadingEngine.savePosition(stateRef.value, page, offset)
        } else {
            ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
        }
        persist(next)
    }

    fun exitReader() {
        flushPosition()
        panelOpen = false
        onExit()
    }

    // Immersive, screen-awake session; restore brightness and bars on leaving.
    DisposableEffect(view, window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (window != null) {
                val attrs = window.attributes
                attrs.screenBrightness = originalWindowBrightness
                window.attributes = attrs
            }
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(panelOpen) {
        if (panelOpen) systemBrightness = readSystemBrightness(context)
    }

    // Brightness is relative to the phone's current brightness: 100% = system.
    LaunchedEffect(dimmer, systemBrightness, window) {
        if (window != null) {
            val attrs = window.attributes
            attrs.screenBrightness = if (dimmer >= 0.999f) {
                originalWindowBrightness
            } else {
                (systemBrightness * dimmer).coerceIn(0.02f, systemBrightness)
            }
            window.attributes = attrs
        }
    }

    LaunchedEffect(state.textSizeSp) {
        pendingTextSize = state.textSizeSp
    }

    // Restore the saved character offset once the initial page is laid out.
    LaunchedEffect(initialLayout, restored) {
        val layout = initialLayout ?: return@LaunchedEffect
        if (!restored) {
            val index = startPage - firstPage
            val target = if (initialOffset > 0) {
                lineTopForOffset(layout, initialOffset) + topPadPx.roundToInt()
            } else {
                0
            }
            listState.scrollToItem(index, target.coerceAtLeast(0))
            restored = true
            baselinePage = startPage
            visiblePage = startPage
            trackingActive = true
        }
    }

    // Page boundaries: forward scroll past a page end completes it (main track).
    LaunchedEffect(track, trackingActive, restored, state.script) {
        if (!trackingActive) return@LaunchedEffect
        val activeScript = state.script
        val activeGeneration = scriptGeneration.intValue
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (stateRef.value.script != activeScript || scriptGeneration.intValue != activeGeneration) {
                    return@collect
                }
                val atFooter = index >= pageCount
                val page = (firstPage + index.coerceIn(0, pageCount - 1)).coerceIn(firstPage, lastPage)
                visiblePage = page
                val topPage = if (atFooter) lastPage + 1 else firstPage + index
                if (topPage <= baselinePage) {
                    if (topPage < baselinePage) {
                        baselinePage = topPage
                        val offset = offsetForScroll(layoutMap[page], listState.firstVisibleItemScrollOffset, topPadPx)
                        val next = if (track == ReaderTrack.MAIN) {
                            ReadingEngine.savePosition(stateRef.value, page, offset)
                        } else {
                            ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                        }
                        persist(next)
                    }
                    return@collect
                }
                val offset = offsetForScroll(layoutMap[page], listState.firstVisibleItemScrollOffset, topPadPx)
                if (track == ReaderTrack.MAIN) {
                    val completed = ArrayList<Pair<Int, Int>>()
                    val lastCompleted = minOf(topPage - 1, lastPage)
                    for (p in baselinePage..lastCompleted) {
                        val asset = pageRepository.peek(activeScript, p) ?: pageRepository.load(activeScript, p)
                        if (asset != null) completed.add(p to asset.ayahCount)
                    }
                    if (stateRef.value.script != activeScript) return@collect
                    val next = ReadingEngine.advanceReading(
                        app = stateRef.value,
                        completed = completed,
                        newPage = page,
                        newOffset = offset,
                        now = Instant.now(),
                        zone = ZoneId.systemDefault(),
                    )
                    persist(next)
                    baselinePage = topPage
                } else {
                    val next = ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                    persist(next)
                    baselinePage = topPage
                }
            }
    }

    // Within-page reading position is saved when scrolling settles.
    LaunchedEffect(track, trackingActive, restored, state.script) {
        if (!trackingActive) return@LaunchedEffect
        val activeScript = state.script
        val activeGeneration = scriptGeneration.intValue
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collectLatest { (index, scrollOffset) ->
                delay(200)
                if (stateRef.value.script != activeScript || scriptGeneration.intValue != activeGeneration) {
                    return@collectLatest
                }
                val atFooter = index >= pageCount
                val page = (firstPage + index.coerceIn(0, pageCount - 1)).coerceIn(firstPage, lastPage)
                val offset = if (atFooter) {
                    val layout = layoutMap[page]
                    if (layout != null && layout.lineCount > 0) layout.getLineStart(layout.lineCount - 1) else 0
                } else {
                    offsetForScroll(layoutMap[page], scrollOffset, topPadPx)
                }
                val next = if (track == ReaderTrack.MAIN) {
                    ReadingEngine.savePosition(stateRef.value, page, offset)
                } else {
                    ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                }
                persist(next)
            }
    }

    fun startNewCycle() {
        trackingActive = false
        scriptGeneration.intValue += 1
        pendingAnchor = null
        val next = ReadingEngine.startNewCycle(stateRef.value)
        persist(next)
        baselinePage = 1
        visiblePage = 1
        layoutMap.clear()
        scope.launch {
            listState.scrollToItem(0, 0)
            trackingActive = true
        }
    }

    fun applyTextSize(sp: Int) {
        val clamped = TextSize.clamp(sp)
        pendingTextSize = clamped
        if (clamped != stateRef.value.textSizeSp) {
            pendingAnchor = currentTopAnchor()
        }
        persist(ReadingEngine.setTextSize(stateRef.value, clamped))
    }

    fun applyFont(font: MushafFont) {
        if (font != stateRef.value.font) {
            pendingAnchor = currentTopAnchor()
        }
        persist(ReadingEngine.setFont(stateRef.value, font))
    }

    fun applyScript(newScript: QuranScript) {
        if (newScript == stateRef.value.script) return
        val index = listState.firstVisibleItemIndex
        val atFooter = index >= pageCount
        val pageNow = if (atFooter) lastPage else firstPage + index.coerceIn(0, pageCount - 1)
        scope.launch {
            val asset = pageRepository.peek(newScript, pageNow)
                ?: pageRepository.load(newScript, pageNow)
            if (asset == null) return@launch
            if (stateRef.value.script == newScript) return@launch
            val latestIndex = listState.firstVisibleItemIndex
            val latestAtFooter = latestIndex >= pageCount
            val targetPage = if (latestAtFooter) lastPage else firstPage + latestIndex.coerceIn(0, pageCount - 1)
            if (pageRepository.peek(newScript, targetPage) == null &&
                pageRepository.load(newScript, targetPage) == null
            ) {
                return@launch
            }
            // Invalidate old-page layout callbacks and position saves before writing.
            scriptGeneration.intValue += 1
            layoutMap.clear()
            pendingAnchor = targetPage to 0
            baselinePage = targetPage
            visiblePage = targetPage
            persist(ReadingEngine.setScript(stateRef.value, newScript))
        }
    }

    BackHandler {
        when {
            panelOpen -> closePanel()
            else -> exitReader()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground),
    ) {
        Column(Modifier.fillMaxSize()) {
            ReaderTopBar(
                track = track,
                onHome = ::exitReader,
                onDisplay = { panelOpen = true },
            )

            val showKhatm = track == ReaderTrack.MAIN && state.khatmLatched
            if (showKhatm) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    KhatmComplete(onStartNewCycle = ::startNewCycle)
                }
            } else {
                val activeScript = state.script
                val activeGeneration = scriptGeneration.intValue
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    items(pageCount, key = { it }) { index ->
                        val page = firstPage + index
                        val asset by produceState<PageAsset?>(
                            initialValue = pageRepository.peek(activeScript, page),
                            activeScript,
                            page,
                        ) {
                            value = pageRepository.peek(activeScript, page)
                                ?: pageRepository.load(activeScript, page)
                        }
                        PageTextItem(
                            page = page,
                            asset = asset,
                            textSizeSp = state.textSizeSp,
                            script = activeScript,
                            font = state.font,
                            generation = activeGeneration,
                            onLayout = onLayout@{ p, gen, layout ->
                                if (gen != scriptGeneration.intValue ||
                                    stateRef.value.script != activeScript
                                ) {
                                    return@onLayout
                                }
                                layoutMap[p] = layout
                                if (p == startPage && initialLayout == null) {
                                    initialLayout = layout
                                }
                                val anchor = pendingAnchor
                                if (anchor != null && anchor.first == p) {
                                    pendingAnchor = null
                                    val target = lineTopForOffset(layout, anchor.second) +
                                        topPadPx.roundToInt()
                                    scope.launch {
                                        listState.scrollToItem(
                                            (p - firstPage).coerceAtLeast(0),
                                            target.coerceAtLeast(0),
                                        )
                                    }
                                }
                            },
                        )
                    }
                    item(key = "footer") {
                        if (track == ReaderTrack.MAIN) {
                            EndOfQuranFooter()
                        } else {
                            EndOfKahfFooter()
                        }
                    }
                }
            }

            if (!showKhatm) {
                ReaderFooter(track = track, visiblePage = visiblePage)
            }
        }

        if (panelOpen) {
            DisplaySheet(
                dimmer = dimmer,
                onDimmerChange = { dimmer = it },
                textSizeSp = pendingTextSize,
                onTextSizeChange = { pendingTextSize = TextSize.clamp(it) },
                onTextSizeCommit = ::applyTextSize,
                script = state.script,
                onScriptChange = ::applyScript,
                font = state.font,
                onFontChange = ::applyFont,
                onDone = { closePanel() },
                onScrimClick = { closePanel() },
            )
        }
    }
}

@Composable
private fun ReaderTopBar(
    track: ReaderTrack,
    onHome: () -> Unit,
    onDisplay: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconLabelButton(
            label = "Home",
            onClick = onHome,
            icon = { BackArrowIcon(tint = it) },
            tint = Tokens.TextPrimary,
        )
        Spacer(Modifier.weight(1f))
        if (track == ReaderTrack.AL_KAHF) {
            Text(
                text = "Al-Kahf",
                color = Tokens.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        IconLabelButton(
            label = "Display",
            onClick = onDisplay,
            icon = { SunIcon(tint = it) },
            tint = Tokens.TextPrimary,
        )
    }
}

@Composable
private fun PageTextItem(
    page: Int,
    asset: PageAsset?,
    textSizeSp: Int,
    script: QuranScript,
    font: MushafFont,
    generation: Int,
    onLayout: (Int, Int, TextLayoutResult) -> Unit,
) {
    val text = remember(asset) { asset?.compose()?.text }
    val style = TextStyle(
        fontFamily = quranFontFamily(script, font),
        fontSize = textSizeSp.sp,
        lineHeight = (textSizeSp * lineHeightMultiplier(script)).sp,
        color = Tokens.ReaderInk,
        textAlign = TextAlign.Start,
        textDirection = TextDirection.Rtl,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 24.dp),
    ) {
        if (text == null) {
            Spacer(Modifier.fillMaxWidth().height(120.dp))
        } else {
            Text(
                text = text,
                style = style,
                softWrap = true,
                modifier = Modifier.fillMaxWidth(),
                onTextLayout = { result -> onLayout(page, generation, result) },
            )
        }
    }
}

@Composable
private fun ReaderFooter(
    track: ReaderTrack,
    visiblePage: Int,
) {
    val page = if (track == ReaderTrack.MAIN) {
        visiblePage.coerceIn(1, JuzPages.PAGE_COUNT)
    } else {
        visiblePage.coerceIn(AlKahfEngine.FIRST_PAGE, AlKahfEngine.LAST_PAGE)
    }
    val fraction: Float
    val items: @Composable () -> Unit
    if (track == ReaderTrack.MAIN) {
        val range = JuzPages.forPage(page)
        val pageInJuz = page - range.firstPage + 1
        val left = range.lastPage - page
        fraction = pageInJuz.toFloat() / range.pageCount.toFloat()
        items = {
            FooterText("Juz ${range.juz}")
            FooterText("Page $pageInJuz of ${range.pageCount}")
            FooterText(if (left == 1) "1 page left" else "$left pages left")
        }
    } else {
        val index = AlKahfEngine.pageIndex(page)
        val left = AlKahfEngine.pagesLeft(page)
        fraction = index.toFloat() / AlKahfEngine.PAGE_COUNT.toFloat()
        items = {
            FooterText("Page $index of ${AlKahfEngine.PAGE_COUNT}")
            FooterText(if (left == 1) "1 page left" else "$left pages left")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Tokens.BorderSubtle),
        ) {
            if (track == ReaderTrack.MAIN) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(Tokens.Accent),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            items()
        }
    }
}

@Composable
private fun FooterText(text: String) {
    Text(
        text = text,
        color = Tokens.TextSecondary,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
}

@Composable
private fun EndOfQuranFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "End of Quran",
            color = Tokens.TextMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
private fun EndOfKahfFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "End of Al-Kahf",
                color = Tokens.TextPrimary,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                fontFamily = SerifFontFamily,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Page 12 of 12",
                color = Tokens.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun KhatmComplete(
    onStartNewCycle: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Khatm complete",
            color = Tokens.TextPrimary,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontFamily = SerifFontFamily,
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            label = "Start a new cycle",
            onClick = onStartNewCycle,
        )
    }
}

@Composable
private fun DisplaySheet(
    dimmer: Float,
    onDimmerChange: (Float) -> Unit,
    textSizeSp: Int,
    onTextSizeChange: (Int) -> Unit,
    onTextSizeCommit: (Int) -> Unit,
    script: QuranScript,
    onScriptChange: (QuranScript) -> Unit,
    font: MushafFont,
    onFontChange: (MushafFont) -> Unit,
    onDone: () -> Unit,
    onScrimClick: () -> Unit,
) {
    val sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val sliderColors = SliderDefaults.colors(
        thumbColor = Tokens.Accent,
        activeTrackColor = Tokens.Accent,
        inactiveTrackColor = Tokens.BorderSubtle,
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )
    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Tokens.Scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onScrimClick,
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Tokens.SurfaceRaised, sheetShape)
                .border(1.dp, Tokens.BorderSubtle, sheetShape)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { contentDescription = "Display settings" },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Display",
                    color = Tokens.TextPrimary,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onDone)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Done",
                        color = Tokens.Accent,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 14.dp),
            ) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Dimmer",
                        color = Tokens.TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Text(
                        text = "${(dimmer * 100).roundToInt()}%",
                        color = Tokens.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SunIcon(tint = Tokens.TextSecondary)
                    Slider(
                        value = dimmer,
                        onValueChange = { onDimmerChange(it.coerceIn(BRIGHTNESS_MIN_FRACTION, 1f)) },
                        valueRange = BRIGHTNESS_MIN_FRACTION..1f,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Dimmer brightness" },
                        colors = sliderColors,
                    )
                    SunIcon(tint = Tokens.TextPrimary)
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Text size",
                        color = Tokens.TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Text(
                        text = "${textSizeSp}sp",
                        color = Tokens.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StepButton(
                        label = "\u2212",
                        description = "Decrease text size",
                        enabled = textSizeSp > TextSize.MIN_SP,
                        onClick = {
                            val next = TextSize.clamp(textSizeSp - TextSize.STEP_SP)
                            onTextSizeChange(next)
                            onTextSizeCommit(next)
                        },
                    )
                    Slider(
                        value = textSizeSp.toFloat(),
                        onValueChange = { onTextSizeChange(TextSize.clamp(it.roundToInt())) },
                        onValueChangeFinished = { onTextSizeCommit(textSizeSp) },
                        valueRange = TextSize.MIN_SP.toFloat()..TextSize.MAX_SP.toFloat(),
                        steps = ((TextSize.MAX_SP - TextSize.MIN_SP) / TextSize.STEP_SP) - 1,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Text size" },
                        colors = sliderColors,
                    )
                    StepButton(
                        label = "+",
                        description = "Increase text size",
                        enabled = textSizeSp < TextSize.MAX_SP,
                        onClick = {
                            val next = TextSize.clamp(textSizeSp + TextSize.STEP_SP)
                            onTextSizeChange(next)
                            onTextSizeCommit(next)
                        },
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Script",
                    color = Tokens.TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuranScript.entries.forEach { option ->
                        val selected = option == script
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .background(if (selected) Tokens.AccentSoft else Tokens.Surface, CardShape)
                                .border(
                                    1.dp,
                                    if (selected) Tokens.Accent else Tokens.BorderStrong,
                                    CardShape,
                                )
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { onScriptChange(option) },
                                )
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = option.label,
                                color = Tokens.TextPrimary,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                            )
                            if (selected) {
                                CheckIcon(tint = Tokens.Accent)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Arabic font",
                    color = Tokens.TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(8.dp))
                if (script == QuranScript.INDOPAK) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(Tokens.AccentSoft, CardShape)
                            .border(1.dp, Tokens.Accent, CardShape)
                            .padding(horizontal = 14.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "KFGQPC Nastaleeq, selected, only Indo-Pak font"
                                selected = true
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "KFGQPC Nastaleeq",
                            color = Tokens.TextPrimary,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        )
                        CheckIcon(tint = Tokens.Accent)
                    }
                } else {
                    Column(
                        modifier = Modifier.selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MushafFont.entries.forEach { option ->
                            val selected = option == font
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .background(if (selected) Tokens.AccentSoft else Tokens.Surface, CardShape)
                                    .border(
                                        1.dp,
                                        if (selected) Tokens.Accent else Tokens.BorderStrong,
                                        CardShape,
                                    )
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                        onClick = { onFontChange(option) },
                                    )
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = option.label,
                                    color = Tokens.TextPrimary,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                )
                                if (selected) {
                                    CheckIcon(tint = Tokens.Accent)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StepButton(
    label: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .width(48.dp)
            .background(if (enabled) Tokens.Surface else Tokens.Ground, CardShape)
            .border(1.dp, if (enabled) Tokens.BorderStrong else Tokens.BorderSubtle, CardShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) Tokens.TextPrimary else Tokens.TextMuted,
            fontSize = 22.sp,
            lineHeight = 26.sp,
        )
    }
}

private fun offsetForScroll(layout: TextLayoutResult?, scrollOffset: Int, topPadPx: Float): Int {
    if (layout == null) return 0
    val y = (scrollOffset - topPadPx).coerceAtLeast(0f)
    var line = 0
    val last = layout.lineCount - 1
    while (line < last && layout.getLineBottom(line) <= y) line++
    return layout.getLineStart(line)
}

private fun lineTopForOffset(layout: TextLayoutResult, offset: Int): Int {
    val maxOffset = (layout.layoutInput.text.length - 1).coerceAtLeast(0)
    val safe = offset.coerceIn(0, maxOffset)
    val line = layout.getLineForOffset(safe)
    return layout.getLineTop(line).roundToInt()
}

private fun readSystemBrightness(context: Context): Float {
    return runCatching {
        val raw = Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            128,
        )
        (raw / 255f).coerceIn(0.05f, 1f)
    }.getOrDefault(0.5f)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    else -> (this as? ContextWrapper)?.baseContext?.findActivity()
}
