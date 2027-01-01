package io.github.hammer1900.shabgah.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.data.PageAsset
import io.github.hammer1900.shabgah.data.PageRepository
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.DimmerPolicy
import io.github.hammer1900.shabgah.domain.DisplayMarkerSpan
import io.github.hammer1900.shabgah.domain.DisplaySajdaSpan
import io.github.hammer1900.shabgah.domain.EdgeRailMath
import io.github.hammer1900.shabgah.domain.EdgeRailModel
import io.github.hammer1900.shabgah.domain.EndMark
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.PageBlock
import io.github.hammer1900.shabgah.domain.PageGuidePolicy
import io.github.hammer1900.shabgah.domain.PagePresentation
import io.github.hammer1900.shabgah.domain.PresentationAnchor
import io.github.hammer1900.shabgah.domain.PresentationBody
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.ReadingEngine
import io.github.hammer1900.shabgah.domain.ReadingGesturePolicy
import io.github.hammer1900.shabgah.domain.ReadingTrack
import io.github.hammer1900.shabgah.domain.SurahPages
import io.github.hammer1900.shabgah.domain.TextSize
import io.github.hammer1900.shabgah.domain.TourPolicy
import io.github.hammer1900.shabgah.domain.resolveSurahStartFromComposed
import io.github.hammer1900.shabgah.domain.TourStep
import io.github.hammer1900.shabgah.domain.composePagePresentation
import io.github.hammer1900.shabgah.domain.pageNeedsBasmalah
import io.github.hammer1900.shabgah.domain.surahNumberAtOffset
import io.github.hammer1900.shabgah.ui.BackArrowIcon
import io.github.hammer1900.shabgah.ui.CardShape
import io.github.hammer1900.shabgah.ui.ChevronDownIcon
import io.github.hammer1900.shabgah.ui.CheckIcon
import io.github.hammer1900.shabgah.ui.IconLabelButton
import io.github.hammer1900.shabgah.ui.Pressable
import io.github.hammer1900.shabgah.ui.TourOverlay
import io.github.hammer1900.shabgah.ui.PrimaryButton
import io.github.hammer1900.shabgah.ui.SectionLabel
import io.github.hammer1900.shabgah.ui.SerifFontFamily
import io.github.hammer1900.shabgah.ui.SunIcon
import io.github.hammer1900.shabgah.ui.Tokens
import io.github.hammer1900.shabgah.ui.mushafFontFamily
import io.github.hammer1900.shabgah.ui.mushafLineHeightMultiplier
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

enum class ReaderTrack { MAIN, AL_KAHF }

private val JUZ_DIVIDER_HEIGHT = 44.dp
private val READER_VIEWPORT_TOP_INSET = 12.dp
private val READER_STATUS_HEIGHT = 20.dp
private const val STATUS_NOTICE_MS = 2500L

private data class RestoreTarget(
    val page: Int,
    val offset: Int,
    val mark: EndMark?,
)

@Composable
fun ReaderRoute(
    state: AppState,
    track: ReaderTrack,
    initialPage: Int,
    initialOffset: Int,
    pageRepository: PageRepository,
    onPersist: (AppState) -> Unit,
    onExit: () -> Unit,
    preferEndMark: Boolean = false,
    startTourOnOpen: Boolean = false,
    forceReadingModeOn: Boolean = false,
    onForceReadingModeConsumed: () -> Unit = {},
    onTourStarted: () -> Unit = {},
    onTourSeen: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val stateTrack = if (track == ReaderTrack.MAIN) ReadingTrack.MAIN else ReadingTrack.AL_KAHF

    val firstPage = if (track == ReaderTrack.MAIN) 1 else AlKahfEngine.FIRST_PAGE
    val lastPage = if (track == ReaderTrack.MAIN) JuzPages.PAGE_COUNT else AlKahfEngine.LAST_PAGE
    val pageCount = lastPage - firstPage + 1
    val initialMark = if (preferEndMark) {
        state.endMarkFor(stateTrack)
            ?.takeIf { it.track == stateTrack && it.page in firstPage..lastPage }
            ?.let { if (stateTrack == ReadingTrack.AL_KAHF) AlKahfEngine.normalizeEndMark(it) else it }
    } else {
        null
    }
    val startPage = (initialMark?.page ?: initialPage).coerceIn(firstPage, lastPage)
    val startInitialOffset = if (initialMark != null) 0 else initialOffset

    // Regular-life Home Continue (open item 17): open Reading mode On for this
    // entry only. Initialising stateRef here avoids a visible Off frame; the
    // tour path already forces its own practice-only On and never reaches this.
    val entryForceOn = forceReadingModeOn && !startTourOnOpen
    val stateRef = remember {
        mutableStateOf(
            if (entryForceOn) ReadingEngine.setReadingMode(state, true) else state,
        )
    }
    val liveState = stateRef.value
    val tourActiveState = remember { mutableStateOf(false) }
    val tourStepState = remember { mutableStateOf(TourStep.MODE_ON_HINT) }
    val tourSnapshotState = remember { mutableStateOf<AppState?>(null) }
    val restoreTargetState = remember {
        mutableStateOf(RestoreTarget(startPage, startInitialOffset, initialMark))
    }
    val toggleBoundsState = remember { mutableStateOf<Rect?>(null) }
    val displayBoundsState = remember { mutableStateOf<Rect?>(null) }
    val surahBoundsState = remember { mutableStateOf<Rect?>(null) }
    val edgeRailBoundsState = remember { mutableStateOf<Rect?>(null) }
    val contentBoundsState = remember { mutableStateOf<Rect?>(null) }
    LaunchedEffect(state) {
        if (!tourActiveState.value) stateRef.value = state
    }

    // Verified basmalah from page 1 of the active script; used for every surah opener and Al-Kahf clip.
    var scriptBasmalah by remember(liveState.script) {
        mutableStateOf(pageRepository.peek(liveState.script, 1)?.basmalah())
    }
    LaunchedEffect(liveState.script, pageRepository) {
        scriptBasmalah = pageRepository.peek(liveState.script, 1)?.basmalah()
            ?: pageRepository.load(liveState.script, 1)?.basmalah()
    }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = startPage - firstPage,
        initialFirstVisibleItemScrollOffset = 0,
    )
    val pageLayouts = remember { mutableMapOf<Int, MeasuredPageLayout>() }
    val scriptGeneration = remember { mutableIntStateOf(0) }
    var layoutTick by remember { mutableIntStateOf(0) }
    var restored by remember { mutableStateOf(false) }
    var trackingActive by remember { mutableStateOf(false) }
    var baselinePage by remember { mutableIntStateOf(startPage) }
    var visiblePage by remember { mutableIntStateOf(startPage) }
    var footerSurah by remember {
        mutableIntStateOf(
            if (track == ReaderTrack.AL_KAHF) 18
            else SurahPages.numbersForPage(startPage).firstOrNull() ?: 1,
        )
    }

    var panelOpen by remember { mutableStateOf(false) }
    var surahPickerOpen by remember { mutableStateOf(false) }
    val dimmerState = remember { mutableFloatStateOf(1f) }
    var pendingTextSize by remember { mutableIntStateOf(liveState.textSizeSp) }
    var pendingAnchor by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var scrollGestureBlocked by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var noticeNonce by remember { mutableIntStateOf(0) }

    val expectedRenderKey = renderKeyFor(
        liveState.script,
        liveState.font,
        liveState.textSizeSp,
        track == ReaderTrack.AL_KAHF,
    )

    fun persist(next: AppState) {
        if (next != stateRef.value) {
            stateRef.value = next
            if (!tourActiveState.value) onPersist(next)
        }
    }

    // Persist the Continue-entry force-On through the normal save path. This
    // runs after the state sync above, so it wins over the still-Off saved
    // state, and is a no-op when the mode was already on.
    LaunchedEffect(Unit) {
        if (entryForceOn) {
            persist(ReadingEngine.setReadingMode(stateRef.value, true))
            onForceReadingModeConsumed()
        }
    }

    fun showNotice(text: String) {
        statusNotice = text
        noticeNonce += 1
    }

    fun startTour(snapshot: AppState) {
        tourSnapshotState.value = snapshot
        tourActiveState.value = true
        tourStepState.value = TourStep.MODE_ON_HINT
        panelOpen = false
        surahPickerOpen = false
        statusNotice = null
        scrollGestureBlocked = false
        // Practice-only state stays in memory; repository state is untouched
        // until the tour ends and the snapshot is restored.
        // Guides are force-shown in this practice copy only (snapshot path,
        // never the persisted entryForceOn path), so the rail card makes
        // sense even when the user turned both guides off.
        stateRef.value = snapshot.copy(
            readingMode = true,
            endMark = null,
            alKahfEndMark = null,
            showEdgeRail = true,
            showPageEndMark = true,
        )
        onTourSeen()
        onTourStarted()
    }

    fun finishTour() {
        val snap = tourSnapshotState.value ?: return
        tourActiveState.value = false
        tourSnapshotState.value = null
        tourStepState.value = TourStep.MODE_ON_HINT
        surahPickerOpen = false
        statusNotice = null
        scrollGestureBlocked = false
        stateRef.value = snap
        val page = snap.place.page.coerceIn(firstPage, lastPage)
        restoreTargetState.value = RestoreTarget(page, snap.place.offset.coerceAtLeast(0), null)
        baselinePage = page
        visiblePage = page
        footerSurah = if (track == ReaderTrack.AL_KAHF) 18
        else SurahPages.numbersForPage(page).firstOrNull() ?: 1
        trackingActive = false
        restored = false
    }

    LaunchedEffect(noticeNonce) {
        if (noticeNonce > 0) {
            delay(STATUS_NOTICE_MS)
            statusNotice = null
        }
    }

    fun currentTopAnchor(): Pair<Int, Int> {
        val index = listState.firstVisibleItemIndex
        val page = if (index in 0 until pageCount) firstPage + index else lastPage
        val offset = if (index in 0 until pageCount) {
            pageOffsetForScroll(
                state = pageLayouts[page],
                scrollOffset = listState.firstVisibleItemScrollOffset,
            )
        } else {
            pageLastLineStartOffset(pageLayouts[page])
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
        val (page, offset) = currentTopAnchor()
        val next = if (track == ReaderTrack.MAIN) {
            ReadingEngine.savePosition(stateRef.value, page, offset)
        } else {
            ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
        }
        persist(next)
    }

    fun exitReader() {
        if (tourActiveState.value) {
            finishTour()
            return
        }
        flushPosition()
        panelOpen = false
        surahPickerOpen = false
        onExit()
    }

    fun markAyah(page: Int, surah: Int, ayah: Int) {
        if (!stateRef.value.readingMode) return
        val raw = EndMark(track = stateTrack, page = page, surah = surah, ayah = ayah)
        val mark = if (stateTrack == ReadingTrack.AL_KAHF) {
            AlKahfEngine.normalizeEndMark(raw)
        } else {
            raw
        }
        if (stateRef.value.endMarkFor(stateTrack) == mark) {
            persist(ReadingEngine.clearEndMark(stateRef.value, stateTrack))
            return
        }
        persist(ReadingEngine.setEndMark(stateRef.value, mark))
        showNotice("Reading mode off")
        if (tourActiveState.value && tourStepState.value == TourStep.MARK_HINT) {
            tourStepState.value = TourStep.MODE_OFF_HINT
        }
    }

    fun markNearestToTop(): Boolean {
        if (!stateRef.value.readingMode) return false
        val (page, offset) = currentTopAnchor()
        val asset = pageRepository.peek(stateRef.value.script, page) ?: return false
        val marker = asset.compose().markers.minByOrNull { abs(it.start - offset) } ?: return false
        markAyah(page, marker.surah, marker.ayah)
        return true
    }

    LaunchedEffect(liveState.readingMode) {
        if (statusNotice == "Long swipe ignored") statusNotice = null
        scrollGestureBlocked = false
    }

    LaunchedEffect(liveState.textSizeSp) {
        pendingTextSize = liveState.textSizeSp
    }

    // Restore the saved logical offset (or the pending end mark) once the target page is measured.
    LaunchedEffect(layoutTick, restored) {
        if (restored) return@LaunchedEffect
        val restoreTarget = restoreTargetState.value
        val pageLayout = pageLayouts[restoreTarget.page] ?: return@LaunchedEffect
        val asset = pageRepository.peek(liveState.script, restoreTarget.page)
        val composed = asset?.compose()
        val rawOffset = if (restoreTarget.mark != null) {
            composed?.markerFor(restoreTarget.mark.surah, restoreTarget.mark.ayah)?.textStart ?: 0
        } else {
            restoreTarget.offset
        }
        val clipStart = pageLayout.presentation.clipStart
        val target = when {
            rawOffset <= 0 -> 0
            clipStart != null && rawOffset <= clipStart -> 0
            else -> pageLineTopForLogicalOffset(pageLayout, rawOffset)
        }
        listState.scrollToItem(restoreTarget.page - firstPage, target.coerceAtLeast(0))
        restored = true
        baselinePage = restoreTarget.page
        visiblePage = restoreTarget.page
        trackingActive = true
        if (restoreTarget.mark != null) {
            persist(ReadingEngine.resumeAtEndMark(stateRef.value, stateTrack, rawOffset))
        }
    }

    LaunchedEffect(restored, startTourOnOpen) {
        if (restored && startTourOnOpen && !tourActiveState.value) {
            startTour(stateRef.value)
        }
    }

    // Page boundaries: forward scroll past a page end completes it (main track).
    // In reading mode, wait until a gesture is accepted/settled; rejected gestures never count.
    LaunchedEffect(track, trackingActive, restored, liveState.script, liveState.readingMode) {
        if (!trackingActive) return@LaunchedEffect
        val activeScript = liveState.script
        val activeGeneration = scriptGeneration.intValue
        val readingMode = liveState.readingMode
        snapshotFlow { listState.firstVisibleItemIndex to scrollGestureBlocked }
            .distinctUntilChanged()
            .collect { (index, blocked) ->
                if (readingMode && blocked) return@collect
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
                        val offset = pageOffsetForScroll(
                            state = pageLayouts[page],
                            scrollOffset = listState.firstVisibleItemScrollOffset,
                        )
                        val next = if (track == ReaderTrack.MAIN) {
                            ReadingEngine.savePosition(stateRef.value, page, offset)
                        } else {
                            ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                        }
                        persist(next)
                    }
                    return@collect
                }
                val offset = pageOffsetForScroll(
                    state = pageLayouts[page],
                    scrollOffset = listState.firstVisibleItemScrollOffset,
                )
                if (track == ReaderTrack.MAIN) {
                    if (tourActiveState.value) {
                        persist(ReadingEngine.savePosition(stateRef.value, page, offset))
                        baselinePage = topPage
                    } else {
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
                    }
                } else {
                    val next = ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                    persist(next)
                    baselinePage = topPage
                }
            }
    }

    // Within-page reading position is saved when scrolling settles.
    LaunchedEffect(track, trackingActive, restored, liveState.script, liveState.readingMode) {
        if (!trackingActive) return@LaunchedEffect
        val activeScript = liveState.script
        val activeGeneration = scriptGeneration.intValue
        val readingMode = liveState.readingMode
        snapshotFlow {
            Triple(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, scrollGestureBlocked)
        }
            .distinctUntilChanged()
            .collectLatest { (index, scrollOffset, blocked) ->
                if (readingMode && blocked) return@collectLatest
                delay(200)
                if (stateRef.value.script != activeScript || scriptGeneration.intValue != activeGeneration) {
                    return@collectLatest
                }
                val atFooter = index >= pageCount
                val page = (firstPage + index.coerceIn(0, pageCount - 1)).coerceIn(firstPage, lastPage)
                val offset = if (atFooter) {
                    pageLastLineStartOffset(pageLayouts[page])
                } else {
                    pageOffsetForScroll(
                        state = pageLayouts[page],
                        scrollOffset = scrollOffset,
                    )
                }
                val next = if (track == ReaderTrack.MAIN) {
                    ReadingEngine.savePosition(stateRef.value, page, offset)
                } else {
                    ReadingEngine.saveAlKahfPosition(stateRef.value, page, offset)
                }
                persist(next)
            }
    }

    // Footer surah name follows the top reading line's logical anchor; frozen during
    // a Reading-mode drag until the gesture is accepted or rolled back.
    LaunchedEffect(
        track,
        trackingActive,
        restored,
        liveState.script,
        liveState.font,
        liveState.textSizeSp,
        liveState.readingMode,
    ) {
        if (!trackingActive) return@LaunchedEffect
        val readingMode = liveState.readingMode
        snapshotFlow {
            Triple(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, scrollGestureBlocked) to
                layoutTick
        }
            .distinctUntilChanged()
            .collect { (position, _) ->
                val (index, scrollOffset, blocked) = position
                if (readingMode && blocked) return@collect
                val atFooter = index >= pageCount
                if (atFooter) {
                    val layout = pageLayouts[lastPage] ?: return@collect
                    if (layout.renderKey != expectedRenderKey) return@collect
                    val surah = layout.presentation
                        .surahNumberAtOffset(layout.presentation.logicalLength)
                        ?: return@collect
                    if (surah != footerSurah) footerSurah = surah
                    return@collect
                }
                val page = (firstPage + index.coerceIn(0, pageCount - 1))
                    .coerceIn(firstPage, lastPage)
                val layout = pageLayouts[page] ?: return@collect
                if (layout.renderKey != expectedRenderKey) return@collect
                val logicalOffset = pageOffsetForScroll(layout, scrollOffset)
                val surah = layout.presentation.surahNumberAtOffset(logicalOffset)
                    ?: return@collect
                if (surah != footerSurah) footerSurah = surah
            }
    }

    fun startNewCycle() {
        trackingActive = false
        scriptGeneration.intValue += 1
        pendingAnchor = null
        statusNotice = null
        val next = ReadingEngine.startNewCycle(stateRef.value)
        persist(next)
        baselinePage = 1
        visiblePage = 1
        footerSurah = 1
        pageLayouts.clear()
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

    fun applyEdgeRail(enabled: Boolean) {
        persist(ReadingEngine.setShowEdgeRail(stateRef.value, enabled))
    }

    fun applyPageEndMark(enabled: Boolean) {
        persist(ReadingEngine.setShowPageEndMark(stateRef.value, enabled))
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
            pageLayouts.clear()
            pendingAnchor = targetPage to 0
            baselinePage = targetPage
            visiblePage = targetPage
            footerSurah = if (track == ReaderTrack.AL_KAHF) 18
            else SurahPages.numbersForPage(targetPage).firstOrNull() ?: 1
            persist(ReadingEngine.setScript(stateRef.value, newScript))
        }
    }

    /**
     * Open item 20: jump the main reader to a surah's ayah-1 start. Matches
     * Choose Juz accounting (no skipped pages credited) and preserves the
     * persistent resume mark. Main track only: surah 18 opens the main track
     * at 18:1, never the Al-Kahf track.
     */
    fun jumpToSurah(surah: Int) {
        if (track != ReaderTrack.MAIN || tourActiveState.value) return
        if (surah !in 1..114) return
        scope.launch {
            val span = SurahPages.spans[surah - 1]
            val script = stateRef.value.script
            val asset = pageRepository.peek(script, span.firstPage)
                ?: pageRepository.load(script, span.firstPage)
                ?: return@launch
            if (stateRef.value.script != script) return@launch
            val start = resolveSurahStartFromComposed(surah, span.firstPage, asset.compose())
            surahPickerOpen = false
            panelOpen = false
            persist(ReadingEngine.jumpTo(stateRef.value, start.page, start.logicalOffset))
            scriptGeneration.intValue += 1
            pageLayouts.clear()
            trackingActive = false
            restored = false
            restoreTargetState.value = RestoreTarget(start.page, start.logicalOffset, null)
            baselinePage = start.page
            visiblePage = start.page
            footerSurah = surah
            pendingAnchor = null
            statusNotice = null
            scrollGestureBlocked = false
            listState.scrollToItem(start.page - firstPage, 0)
        }
    }

    BackHandler {
        when {
            tourActiveState.value -> finishTour()
            surahPickerOpen -> surahPickerOpen = false
            panelOpen -> closePanel()
            else -> exitReader()
        }
    }

    val readingMode = liveState.readingMode
    val activeEndMark = liveState.endMarkFor(stateTrack)?.takeIf { it.track == stateTrack }
    val readingFlingBehavior: FlingBehavior =
        if (readingMode) NoFlingBehavior else ScrollableDefaults.flingBehavior()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground),
    ) {
        Column(Modifier.fillMaxSize()) {
            ReaderTopBar(
                onHome = ::exitReader,
                onDisplay = {
                    surahPickerOpen = false
                    panelOpen = true
                },
                readingMode = readingMode,
                onReadingModeChange = { enabled ->
                    statusNotice = null
                    scrollGestureBlocked = false
                    persist(ReadingEngine.setReadingMode(stateRef.value, enabled))
                },
                onToggleBounds = { toggleBoundsState.value = it },
                onDisplayBounds = { displayBoundsState.value = it },
            )

            val showKhatm = track == ReaderTrack.MAIN && liveState.khatmLatched && !tourActiveState.value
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
                val activeScript = liveState.script
                val activeGeneration = scriptGeneration.intValue
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    Column(Modifier.fillMaxSize()) {
                        Spacer(Modifier.height(READER_VIEWPORT_TOP_INSET))
                        LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .onGloballyPositioned { contentBoundsState.value = it.boundsInRoot() }
                        .semantics {
                            if (readingMode) {
                                this.customActions = listOf(
                                    CustomAccessibilityAction("Mark resume ayah") {
                                        markNearestToTop()
                                    },
                                )
                            }
                        }
                        .then(
                            if (readingMode) {
                                Modifier.pointerInput(track) {
                                    val densityScale = this.density
                                    try {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            val startIndex = listState.firstVisibleItemIndex
                                            val startOffset = listState.firstVisibleItemScrollOffset
                                            scrollGestureBlocked = true
                                            var rejected = false
                                            var active = true
                                            val viewportHeightPx =
                                                listState.layoutInfo.viewportSize.height.toFloat()
                                                    .takeIf { it > 0f } ?: size.height.toFloat()
                                            val viewportHeightDp = viewportHeightPx / densityScale
                                            while (active) {
                                                val event = awaitPointerEvent(PointerEventPass.Final)
                                                val change = event.changes.firstOrNull { it.id == down.id }
                                                if (change == null) {
                                                    active = false
                                                } else {
                                                    val dragDp =
                                                        (change.position.y - down.position.y) / densityScale
                                                    if (ReadingGesturePolicy.isRejected(dragDp, viewportHeightDp)) {
                                                        rejected = true
                                                    }
                                                    if (!change.pressed) {
                                                        active = false
                                                    }
                                                }
                                            }
                                            if (rejected) {
                                                showNotice("Long swipe ignored")
                                                scope.launch {
                                                    try {
                                                        listState.scrollToItem(startIndex, startOffset)
                                                    } finally {
                                                        scrollGestureBlocked = false
                                                    }
                                                }
                                            } else {
                                                scrollGestureBlocked = false
                                            }
                                        }
                                    } catch (e: CancellationException) {
                                        scrollGestureBlocked = false
                                        throw e
                                    }
                                }
                            } else {
                                Modifier
                            },
                        ),
                    flingBehavior = readingFlingBehavior,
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
                            textSizeSp = liveState.textSizeSp,
                            script = activeScript,
                            font = liveState.font,
                            generation = activeGeneration,
                            activeEndMark = activeEndMark,
                            track = stateTrack,
                            basmalah = scriptBasmalah,
                            markingEnabled = readingMode,
                            showSeamMark = PageGuidePolicy.shouldShowSeamMark(
                                page = page,
                                track = stateTrack,
                                enabled = liveState.showPageEndMark,
                            ),
                            onModel = onModel@{ p, gen, measured ->
                                if (gen != scriptGeneration.intValue ||
                                    stateRef.value.script != activeScript
                                ) {
                                    return@onModel
                                }
                                pageLayouts[p] = measured
                                layoutTick++
                                val anchor = pendingAnchor
                                if (anchor != null && anchor.first == p) {
                                    pendingAnchor = null
                                    val target = if (anchor.second <= 0) {
                                        0
                                    } else {
                                        pageLineTopForLogicalOffset(
                                            measured,
                                            anchor.second,
                                        ).coerceAtLeast(0)
                                    }
                                    scope.launch {
                                        listState.scrollToItem(
                                            (p - firstPage).coerceAtLeast(0),
                                            target,
                                        )
                                    }
                                }
                            },
                            onMarkAyah = { p, surah, ayah -> markAyah(p, surah, ayah) },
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
                    // Passive Juz/track-local page-boundary rail (open item 18):
                    // draw-only, never a touch target, inside the existing gutter.
                    // Toggleable in Display > Page guides (default ON).
                    if (liveState.showEdgeRail) EdgeProgressRail(
                        model = remember(stateTrack, visiblePage) {
                            EdgeRailMath.forTrack(stateTrack, visiblePage)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxHeight()
                            .padding(
                                top = READER_VIEWPORT_TOP_INSET + 10.dp,
                                end = 6.dp,
                                bottom = 10.dp,
                            )
                            .width(12.dp)
                            .onGloballyPositioned {
                                edgeRailBoundsState.value = it.boundsInRoot()
                            },
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(READER_STATUS_HEIGHT)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    statusNotice?.let { notice ->
                        Text(
                            text = notice,
                            color = Tokens.TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = notice
                            },
                        )
                    }
                }
                ReaderFooter(
                    track = track,
                    visiblePage = visiblePage,
                    surahNumber = footerSurah,
                    onSurahBounds = { surahBoundsState.value = it },
                    onSurahClick = if (track == ReaderTrack.MAIN) {
                        {
                            if (!tourActiveState.value) {
                                panelOpen = false
                                surahPickerOpen = true
                            }
                        }
                    } else {
                        null
                    },
                )
            }
        }

        // Draw-only dimmer overlay: covers reader content, leaves the Display sheet legible,
        // never consumes pointers and never touches window/system brightness.
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val alpha = DimmerPolicy.overlayAlpha(dimmerState.floatValue)
                    if (alpha > 0f) {
                        drawRect(color = Color.Black, alpha = alpha)
                    }
                },
        )

        if (panelOpen) {
            DisplaySheet(
                dimmerState = dimmerState,
                textSizeSp = pendingTextSize,
                onTextSizeChange = { pendingTextSize = TextSize.clamp(it) },
                onTextSizeCommit = ::applyTextSize,
                script = liveState.script,
                onScriptChange = ::applyScript,
                font = liveState.font,
                onFontChange = ::applyFont,
                showEdgeRail = liveState.showEdgeRail,
                onEdgeRailChange = ::applyEdgeRail,
                showPageEndMark = liveState.showPageEndMark,
                onPageEndMarkChange = ::applyPageEndMark,
                onDone = { closePanel() },
                onScrimClick = { closePanel() },
            )
        }

        if (surahPickerOpen && track == ReaderTrack.MAIN) {
            SurahPickerSheet(
                currentSurah = footerSurah.coerceIn(1, 114),
                mushafFontFamily = mushafFontFamily(liveState.script, liveState.font),
                onSelectSurah = ::jumpToSurah,
                onDone = { surahPickerOpen = false },
                onScrimClick = { surahPickerOpen = false },
            )
        }

        if (tourActiveState.value) {
            val step = tourStepState.value
            val cutout = when (step) {
                TourStep.MODE_ON_HINT, TourStep.MARK_HINT -> contentBoundsState.value
                TourStep.MODE_OFF_HINT -> toggleBoundsState.value
                TourStep.EDGE_RAIL_HINT -> edgeRailBoundsState.value
                TourStep.SURAH_PICKER_HINT -> surahBoundsState.value
                TourStep.DISPLAY_HINT -> displayBoundsState.value
                TourStep.STATUS_BARS_HINT -> null
                TourStep.FINISH -> null
            }
            TourOverlay(
                step = step,
                cutout = cutout,
                onNext = {
                    val next = TourPolicy.next(step)
                    if (next == null) {
                        finishTour()
                    } else {
                        tourStepState.value = next
                    }
                },
                onSkip = { finishTour() },
            )
        }
    }
}

@Composable
private fun ReaderTopBar(
    onHome: () -> Unit,
    onDisplay: () -> Unit,
    readingMode: Boolean,
    onReadingModeChange: (Boolean) -> Unit,
    onToggleBounds: (Rect) -> Unit,
    onDisplayBounds: (Rect) -> Unit = {},
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(top = 14.dp, start = 10.dp, end = 10.dp),
    ) {
        val stacked = maxWidth < 340.dp || fontScale >= 1.3f
        if (stacked) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconLabelButton(
                        label = "Home",
                        onClick = onHome,
                        icon = { BackArrowIcon(tint = it) },
                        tint = Tokens.TextPrimary,
                    )
                    Spacer(Modifier.weight(1f))
                    IconLabelButton(
                        label = "Display",
                        onClick = onDisplay,
                        icon = { SunIcon(tint = it) },
                        tint = Tokens.TextPrimary,
                        modifier = Modifier.onGloballyPositioned {
                            onDisplayBounds(it.boundsInRoot())
                        },
                    )
                }
                ReadingModeToggle(
                    readingMode = readingMode,
                    onReadingModeChange = onReadingModeChange,
                    onBounds = onToggleBounds,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconLabelButton(
                    label = "Home",
                    onClick = onHome,
                    icon = { BackArrowIcon(tint = it) },
                    tint = Tokens.TextPrimary,
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    ReadingModeToggle(
                        readingMode = readingMode,
                        onReadingModeChange = onReadingModeChange,
                        onBounds = onToggleBounds,
                    )
                }
                IconLabelButton(
                    label = "Display",
                    onClick = onDisplay,
                    icon = { SunIcon(tint = it) },
                    tint = Tokens.TextPrimary,
                    modifier = Modifier.onGloballyPositioned {
                        onDisplayBounds(it.boundsInRoot())
                    },
                )
            }
        }
    }
}

@Composable
private fun ReadingModeToggle(
    readingMode: Boolean,
    onReadingModeChange: (Boolean) -> Unit,
    onBounds: (Rect) -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                if (pressed) Tokens.Pressed else Color.Transparent,
                shape,
            )
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            .toggleable(
                value = readingMode,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onReadingModeChange,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "Reading mode"
                stateDescription = if (readingMode) "On" else "Off"
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Reading mode",
            color = Tokens.TextPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (readingMode) Tokens.Accent else Tokens.BorderStrong),
        )
        Text(
            text = if (readingMode) "On" else "Off",
            color = if (readingMode) Tokens.Accent else Tokens.TextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (readingMode) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

private data class MeasuredPageLayout(
    val presentation: PagePresentation,
    val renderKey: String,
    val blockTopsPx: FloatArray,
    val blockHeightsPx: FloatArray,
    val bodyLayouts: Map<Int, TextLayoutResult>,
)

private fun renderKeyFor(
    script: QuranScript,
    font: MushafFont,
    textSizeSp: Int,
    alKahfTrack: Boolean,
): String = "${script.name}|${font.name}|$textSizeSp|$alKahfTrack"

@Composable
private fun PageTextItem(
    page: Int,
    asset: PageAsset?,
    textSizeSp: Int,
    script: QuranScript,
    font: MushafFont,
    generation: Int,
    activeEndMark: EndMark?,
    track: ReadingTrack,
    basmalah: String?,
    markingEnabled: Boolean,
    showSeamMark: Boolean = false,
    onModel: (Int, Int, MeasuredPageLayout) -> Unit,
    onMarkAyah: (Int, Int, Int) -> Unit,
) {
    val composed = remember(asset) { asset?.compose() }
    val presentation = remember(composed, page, track, basmalah) {
        when {
            composed == null -> null
            basmalah == null && pageNeedsBasmalah(composed) -> null
            else -> composePagePresentation(
                page = page,
                composed = composed,
                basmalah = basmalah,
                alKahfTrack = track == ReadingTrack.AL_KAHF,
            )
        }
    }
    val style = remember(script, font, textSizeSp) {
        TextStyle(
            fontFamily = mushafFontFamily(script, font),
            fontSize = textSizeSp.sp,
            lineHeight = (textSizeSp * mushafLineHeightMultiplier(script)).sp,
            color = Tokens.ReaderInk,
            textAlign = TextAlign.Start,
            textDirection = TextDirection.Rtl,
        )
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val measurer = rememberTextMeasurer()
        val renderKey = renderKeyFor(
            script,
            font,
            textSizeSp,
            track == ReadingTrack.AL_KAHF,
        )
        val measured = remember(
            presentation,
            style,
            constraints.maxWidth,
            density,
            layoutDirection,
            activeEndMark,
            track,
            renderKey,
        ) {
            presentation?.let {
                measurePageLayout(
                    presentation = it,
                    measurer = measurer,
                    style = style,
                    widthPx = constraints.maxWidth,
                    density = density,
                    layoutDirection = layoutDirection,
                    activeEndMark = activeEndMark,
                    track = track,
                    renderKey = renderKey,
                )
            }
        }
        val latestOnModel by rememberUpdatedState(onModel)
        LaunchedEffect(measured, generation, page) {
            if (measured != null) {
                latestOnModel(page, generation, measured)
            }
        }
        if (presentation == null || measured == null) {
            Spacer(Modifier.fillMaxWidth().height(120.dp))
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                presentation.blocks.forEachIndexed { index, block ->
                    when (block) {
                        is PageBlock.JuzHeader -> JuzBoundaryDivider(block.juz)
                        is PageBlock.Opener -> {
                            val afterHeader =
                                index > 0 && presentation.blocks[index - 1] is PageBlock.JuzHeader
                            Text(
                                text = block.opener.basmalah,
                                style = style.copy(textAlign = TextAlign.Center),
                                softWrap = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = if (afterHeader) 0.dp else 8.dp,
                                        bottom = 4.dp,
                                    ),
                            )
                        }
                        is PageBlock.Body -> PageBodyText(
                            page = page,
                            body = block.body,
                            style = style,
                            textSizeSp = textSizeSp,
                            activeEndMark = activeEndMark,
                            track = track,
                            markingEnabled = markingEnabled,
                            onMarkAyah = onMarkAyah,
                        )
                    }
                }
                // In-flow page-end mark (mock A): a trailing 20dp row inside
                // this page item, absent on the track's last page and when
                // toggled off. Draw-only: no semantics, no pointer input;
                // block tops/indexes/measure keys above are untouched.
                if (showSeamMark) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .clearAndSetSemantics { },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(1.dp)
                                .background(Tokens.BorderStrong),
                        )
                    }
                }
            }
        }
    }
}

private fun measurePageLayout(
    presentation: PagePresentation,
    measurer: TextMeasurer,
    style: TextStyle,
    widthPx: Int,
    density: Density,
    layoutDirection: LayoutDirection,
    activeEndMark: EndMark?,
    track: ReadingTrack,
    renderKey: String,
): MeasuredPageLayout {
    val blocks = presentation.blocks
    val tops = FloatArray(blocks.size)
    val heights = FloatArray(blocks.size)
    val bodyLayouts = HashMap<Int, TextLayoutResult>()
    val constraints = Constraints(minWidth = widthPx, maxWidth = widthPx)
    val juzHeight = with(density) { JUZ_DIVIDER_HEIGHT.toPx() }
    val openerTopGap = with(density) { 8.dp.toPx() }
    val openerBottomGap = with(density) { 4.dp.toPx() }
    var y = 0f
    blocks.forEachIndexed { index, block ->
        tops[index] = y
        val height = when (block) {
            is PageBlock.JuzHeader -> juzHeight
            is PageBlock.Opener -> {
                val afterHeader = index > 0 && blocks[index - 1] is PageBlock.JuzHeader
                val topGap = if (afterHeader) 0f else openerTopGap
                val measured = measurer.measure(
                    text = block.opener.basmalah,
                    style = style.copy(textAlign = TextAlign.Center),
                    softWrap = true,
                    constraints = constraints,
                    layoutDirection = layoutDirection,
                    density = density,
                )
                topGap + measured.size.height.toFloat() + openerBottomGap
            }
            is PageBlock.Body -> {
                val annotated = buildSegmentText(block.body, activeEndMark, track)
                val measured = measurer.measure(
                    text = annotated,
                    style = style,
                    softWrap = true,
                    constraints = constraints,
                    layoutDirection = layoutDirection,
                    density = density,
                )
                bodyLayouts[index] = measured
                measured.size.height.toFloat()
            }
        }
        heights[index] = height
        y += height
    }
    return MeasuredPageLayout(presentation, renderKey, tops, heights, bodyLayouts)
}

@Composable
private fun PageBodyText(
    page: Int,
    body: PresentationBody,
    style: TextStyle,
    textSizeSp: Int,
    activeEndMark: EndMark?,
    track: ReadingTrack,
    markingEnabled: Boolean,
    onMarkAyah: (Int, Int, Int) -> Unit,
) {
    var hitLayout by remember(body) { mutableStateOf<TextLayoutResult?>(null) }
    val annotated = remember(body, activeEndMark, track) {
        buildSegmentText(body, activeEndMark, track)
    }
    val density = LocalDensity.current
    val tolerancePx = with(density) {
        maxOf(24.dp.toPx(), (textSizeSp * 1.2f).dp.toPx())
    }
    val pointerModifier = if (hitLayout != null && markingEnabled) {
        Modifier.pointerInput(hitLayout, body) {
            detectTapGestures(
                onLongPress = { position ->
                    val currentLayout = hitLayout ?: return@detectTapGestures
                    val hit = findMarkerAtPoint(
                        layout = currentLayout,
                        markers = body.markers,
                        sajdaSpans = body.sajdaSpans,
                        point = position,
                        tolerancePx = tolerancePx,
                    )
                    if (hit != null) {
                        onMarkAyah(page, hit.surah, hit.ayah)
                    }
                },
            )
        }
    } else {
        Modifier
    }
    Text(
        text = annotated,
        style = style,
        softWrap = true,
        modifier = Modifier
            .fillMaxWidth()
            .then(pointerModifier)
            .clearAndSetSemantics { contentDescription = body.a11yText },
        onTextLayout = { result -> hitLayout = result },
    )
}

@Composable
private fun JuzBoundaryDivider(juz: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(JUZ_DIVIDER_HEIGHT),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Tokens.BorderSubtle),
            )
            Text(
                text = "Juz $juz",
                color = Tokens.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 10.dp),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Tokens.BorderSubtle),
            )
        }
    }
}

private fun buildSegmentText(
    body: PresentationBody,
    mark: EndMark?,
    track: ReadingTrack,
): AnnotatedString = buildAnnotatedString {
    append(body.displayText)
    body.sajdaSpans.forEach { span ->
        if (span.signEnd > span.signStart) {
            addStyle(
                SpanStyle(color = Tokens.TextSecondary),
                span.signStart.coerceIn(0, body.displayText.length),
                span.signEnd.coerceIn(0, body.displayText.length),
            )
        }
        if (span.labelEnd > span.labelStart) {
            addStyle(
                SpanStyle(color = Tokens.TextSecondary),
                span.labelStart.coerceIn(0, body.displayText.length),
                span.labelEnd.coerceIn(0, body.displayText.length),
            )
        }
    }
    if (mark == null || mark.track != track) return@buildAnnotatedString
    body.markers.forEach { marker ->
        if (marker.surah == mark.surah && marker.ayah == mark.ayah) {
            val start = marker.start.coerceIn(0, body.displayText.length)
            val end = marker.end.coerceIn(start, body.displayText.length)
            if (end > start) {
                addStyle(
                    SpanStyle(
                        color = Tokens.Accent,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                    ),
                    start,
                    end,
                )
            }
        }
    }
}

private fun findMarkerAtPoint(
    layout: TextLayoutResult,
    markers: List<DisplayMarkerSpan>,
    sajdaSpans: List<DisplaySajdaSpan>,
    point: Offset,
    tolerancePx: Float,
): DisplayMarkerSpan? {
    var best: DisplayMarkerSpan? = null
    var bestDistance = Float.MAX_VALUE
    val length = layout.layoutInput.text.length
    for (marker in markers) {
        val sajda = sajdaSpans.firstOrNull { it.surah == marker.surah && it.ayah == marker.ayah }
        val start = if (sajda != null) minOf(marker.start, sajda.signStart) else marker.start
        val end = if (sajda != null) maxOf(marker.end, sajda.labelEnd) else marker.end
        if (start < 0 || end <= start || start >= length) continue
        val startBox = layout.getBoundingBox(start)
        val endBox = layout.getBoundingBox((end - 1).coerceAtMost(length - 1).coerceAtLeast(start))
        val left = minOf(startBox.left, endBox.left)
        val right = maxOf(startBox.right, endBox.right)
        val top = minOf(startBox.top, endBox.top)
        val bottom = maxOf(startBox.bottom, endBox.bottom)
        val dx = when {
            point.x < left -> left - point.x
            point.x > right -> point.x - right
            else -> 0f
        }
        val dy = when {
            point.y < top -> top - point.y
            point.y > bottom -> point.y - bottom
            else -> 0f
        }
        val distance = sqrt(dx * dx + dy * dy)
        if (distance < bestDistance) {
            bestDistance = distance
            best = marker
        }
    }
    return if (bestDistance <= tolerancePx) best else null
}

private object NoFlingBehavior : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float = 0f
}

private fun nextContentLogicalOffset(blocks: List<PageBlock>, fromIndex: Int): Int? {
    for (i in fromIndex + 1 until blocks.size) {
        when (val block = blocks[i]) {
            is PageBlock.Opener -> return block.opener.prefixStart
            is PageBlock.Body -> return block.body.logicalStart
            is PageBlock.JuzHeader -> continue
        }
    }
    for (i in fromIndex downTo 0) {
        when (val block = blocks[i]) {
            is PageBlock.Body -> return block.body.logicalEnd
            is PageBlock.Opener -> return block.opener.prefixStart
            is PageBlock.JuzHeader -> continue
        }
    }
    return null
}

private fun pageOffsetForScroll(
    state: MeasuredPageLayout?,
    scrollOffset: Int,
): Int {
    if (state == null) return 0
    val y = scrollOffset.toFloat().coerceAtLeast(0f)
    val blocks = state.presentation.blocks
    for (i in blocks.indices) {
        val top = state.blockTopsPx[i]
        val bottom = top + state.blockHeightsPx[i]
        if (y < bottom || i == blocks.lastIndex) {
            return when (val block = blocks[i]) {
                is PageBlock.JuzHeader -> nextContentLogicalOffset(blocks, i) ?: 0
                is PageBlock.Opener -> block.opener.prefixStart
                is PageBlock.Body -> {
                    val layout = state.bodyLayouts[i] ?: return block.body.logicalStart
                    val localY = (y - top).coerceIn(
                        0f,
                        (state.blockHeightsPx[i] - 1f).coerceAtLeast(0f),
                    )
                    var line = 0
                    val last = layout.lineCount - 1
                    while (line < last && layout.getLineBottom(line) <= localY) line++
                    val displayStart = layout.getLineStart(line)
                    block.body.displayToLogical(displayStart)
                }
            }
        }
    }
    return 0
}

private fun pageLastLineStartOffset(state: MeasuredPageLayout?): Int {
    if (state == null) return 0
    val blocks = state.presentation.blocks
    var lastBodyIndex = -1
    for (i in blocks.indices) {
        if (blocks[i] is PageBlock.Body) lastBodyIndex = i
    }
    if (lastBodyIndex < 0) return 0
    val body = (blocks[lastBodyIndex] as PageBlock.Body).body
    val layout = state.bodyLayouts[lastBodyIndex] ?: return body.logicalStart
    val line = (layout.lineCount - 1).coerceAtLeast(0)
    return body.displayToLogical(layout.getLineStart(line))
}

private fun pageLineTopForLogicalOffset(
    state: MeasuredPageLayout,
    logicalOffset: Int,
): Int {
    return when (val anchor = state.presentation.anchorForLogical(logicalOffset)) {
        PresentationAnchor.PageTop -> 0
        is PresentationAnchor.OpenerTop ->
            state.blockTopsPx[anchor.blockIndex].roundToInt()
        is PresentationAnchor.BodyOffset -> {
            val layout = state.bodyLayouts[anchor.blockIndex] ?: return 0
            val length = layout.layoutInput.text.length
            val local = anchor.displayOffset.coerceIn(0, (length - 1).coerceAtLeast(0))
            val line = if (length == 0) 0 else layout.getLineForOffset(local)
            (state.blockTopsPx[anchor.blockIndex] + layout.getLineTop(line)).roundToInt()
        }
    }
}

@Composable
private fun ReaderFooter(
    track: ReaderTrack,
    visiblePage: Int,
    surahNumber: Int,
    onSurahClick: (() -> Unit)? = null,
    onSurahBounds: ((Rect) -> Unit)? = null,
) {
    val page = if (track == ReaderTrack.MAIN) {
        visiblePage.coerceIn(1, JuzPages.PAGE_COUNT)
    } else {
        visiblePage.coerceIn(AlKahfEngine.FIRST_PAGE, AlKahfEngine.LAST_PAGE)
    }
    val fraction: Float
    if (track == ReaderTrack.MAIN) {
        val range = JuzPages.forPage(page)
        val pageInJuz = page - range.firstPage + 1
        fraction = pageInJuz.toFloat() / range.pageCount.toFloat()
        val left = range.lastPage - page
        val surah = SurahPages.name(surahNumber.coerceIn(1, 114))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProgressBarRow(fraction)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                if (onSurahClick != null) {
                    // Visible tap-only target (open item 20): the surah name
                    // opens the picker. No hidden gesture, no long-press.
                    Pressable(
                        onClick = onSurahClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .onGloballyPositioned {
                                onSurahBounds?.invoke(it.boundsInRoot())
                            }
                            .semantics {
                                contentDescription = "Surah $surah, open surah list"
                            },
                        shape = RoundedCornerShape(10.dp),
                        restingColor = Color.Transparent,
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = surah,
                                color = Tokens.TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(4.dp))
                            ChevronDownIcon(tint = Tokens.TextSecondary)
                        }
                    }
                } else {
                    Text(
                        text = surah,
                        color = Tokens.TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(2.dp))
                FooterFactsRow(
                    start = "Juz ${range.juz}",
                    center = "Page $pageInJuz of ${range.pageCount}",
                    end = if (left == 1) "1 page left" else "$left pages left",
                )
            }
        }
    } else {
        val index = AlKahfEngine.pageIndex(page)
        val left = AlKahfEngine.pagesLeft(page)
        fraction = index.toFloat() / AlKahfEngine.PAGE_COUNT.toFloat()
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProgressBarRow(fraction)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                FooterFactsRow(
                    start = "Page $index of ${AlKahfEngine.PAGE_COUNT}",
                    center = "Al-Kahf",
                    end = if (left == 1) "1 page left" else "$left pages left",
                    emphasizeCenter = true,
                )
            }
        }
    }
}

@Composable
private fun ProgressBarRow(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Tokens.BorderSubtle),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(3.dp)
                .background(Tokens.Accent),
        )
    }
}

@Composable
private fun FooterFactsRow(
    start: String,
    center: String,
    end: String,
    emphasizeCenter: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            FooterText(start)
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            FooterText(center, primary = emphasizeCenter)
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            FooterText(end)
        }
    }
}

@Composable
private fun FooterText(
    text: String,
    primary: Boolean = false,
) {
    Text(
        text = text,
        color = if (primary) Tokens.TextPrimary else Tokens.TextSecondary,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Normal,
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

/**
 * Passive edge progress rail (open item 18, chosen mock B): a hairline track
 * with one tick per page boundary in the current Juz (or the Al-Kahf track)
 * and a rounded celadon segment for the current page. Draw-only by design:
 * no pointer input, no semantics, no height added, footer unchanged.
 */
@Composable
private fun EdgeProgressRail(
    model: EdgeRailModel,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val trackWidth = 1.dp.toPx()
        val tickLength = 4.dp.toPx()
        val segmentWidth = 3.dp.toPx()
        val trackX = size.width - trackWidth / 2f
        drawLine(
            color = Tokens.BorderSubtle,
            start = Offset(trackX, 0f),
            end = Offset(trackX, size.height),
            strokeWidth = trackWidth,
        )
        model.tickFractions().forEach { fraction ->
            val y = size.height * fraction
            drawLine(
                color = Tokens.BorderStrong,
                start = Offset(trackX - tickLength, y),
                end = Offset(trackX, y),
                strokeWidth = trackWidth,
            )
        }
        val segmentTop = size.height * model.segmentStartFraction
        val segmentHeight = size.height * (model.segmentEndFraction - model.segmentStartFraction)
        drawRoundRect(
            color = Tokens.Accent,
            topLeft = Offset(size.width - segmentWidth, segmentTop),
            size = Size(segmentWidth, segmentHeight),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
        )
    }
}

/** Bottom-sheet surah picker (open item 20): tap a row to jump to its ayah 1. */
@Composable
private fun SurahPickerSheet(
    currentSurah: Int,
    mushafFontFamily: FontFamily,
    onSelectSurah: (Int) -> Unit,
    onDone: () -> Unit,
    onScrimClick: () -> Unit,
) {
    val sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (currentSurah - 1).coerceIn(0, 113),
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
                .fillMaxHeight(0.85f)
                .background(Tokens.SurfaceRaised, sheetShape)
                .border(1.dp, Tokens.BorderSubtle, sheetShape)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { contentDescription = "Go to surah" },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Go to surah",
                    color = Tokens.TextPrimary,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontFamily = SerifFontFamily,
                )
                Pressable(
                    onClick = onDone,
                    modifier = Modifier.heightIn(min = 48.dp),
                    restingColor = Color.Transparent,
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Done",
                        color = Tokens.Accent,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(SurahPages.spans.size, key = { SurahPages.spans[it].number }) { index ->
                    val span = SurahPages.spans[index]
                    val current = span.number == currentSurah
                    Pressable(
                        onClick = { onSelectSurah(span.number) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .semantics {
                                selected = current
                                contentDescription = if (current) {
                                    "Surah ${span.number}, ${span.name}, current"
                                } else {
                                    "Surah ${span.number}, ${span.name}"
                                }
                            },
                        shape = RoundedCornerShape(10.dp),
                        restingColor = if (current) Tokens.AccentSoft else Color.Transparent,
                        pressedColor = Tokens.Pressed,
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = span.number.toString(),
                                color = Tokens.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.width(36.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = span.name,
                                    color = if (current) Tokens.TextPrimary else Tokens.TextPrimary,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                                )
                                Text(
                                    text = span.arabicName,
                                    color = Tokens.TextSecondary,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontFamily = mushafFontFamily,
                                )
                            }
                            if (current) {
                                Text(
                                    text = "Current",
                                    color = Tokens.Accent,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplaySheet(
    dimmerState: MutableFloatState,
    textSizeSp: Int,
    onTextSizeChange: (Int) -> Unit,
    onTextSizeCommit: (Int) -> Unit,
    script: QuranScript,
    onScriptChange: (QuranScript) -> Unit,
    font: MushafFont,
    onFontChange: (MushafFont) -> Unit,
    showEdgeRail: Boolean,
    onEdgeRailChange: (Boolean) -> Unit,
    showPageEndMark: Boolean,
    onPageEndMarkChange: (Boolean) -> Unit,
    onDone: () -> Unit,
    onScrimClick: () -> Unit,
) {
    val dimmer = dimmerState.floatValue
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
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontFamily = SerifFontFamily,
                )
                Pressable(
                    onClick = onDone,
                    modifier = Modifier.heightIn(min = 48.dp),
                    restingColor = Color.Transparent,
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Done",
                        color = Tokens.Accent,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp),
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
                Text(
                    text = "With Reading mode on, long-press an ayah number to mark where you stop.",
                    color = Tokens.TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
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
                        onValueChange = { dimmerState.floatValue = DimmerPolicy.clamp(it) },
                        valueRange = DimmerPolicy.MIN_FRACTION..1f,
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
                SectionLabel("Script")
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
                                .clip(CardShape)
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
                SectionLabel("Arabic font")
                Spacer(Modifier.height(8.dp))
                if (script == QuranScript.INDOPAK) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(CardShape)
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
                                    .clip(CardShape)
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
                Spacer(Modifier.height(12.dp))
                SectionLabel("Page guides")
                Spacer(Modifier.height(8.dp))
                GuideToggleRow(
                    label = "Edge rail",
                    checked = showEdgeRail,
                    onCheckedChange = onEdgeRailChange,
                )
                Spacer(Modifier.height(8.dp))
                GuideToggleRow(
                    label = "Page-end mark",
                    checked = showPageEndMark,
                    onCheckedChange = onPageEndMarkChange,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/** One Display page-guide switch row: a single merged toggleable unit. */
@Composable
private fun GuideToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CardShape)
            .background(Tokens.Surface, CardShape)
            .border(1.dp, Tokens.BorderStrong, CardShape)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = Tokens.TextPrimary,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (checked) Tokens.Accent else Tokens.BorderStrong),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (checked) "On" else "Off",
            color = if (checked) Tokens.Accent else Tokens.TextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun StepButton(
    label: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Pressable(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .width(48.dp)
            .semantics { contentDescription = description },
        restingColor = if (enabled) Tokens.Surface else Tokens.Ground,
        borderColor = if (enabled) Tokens.BorderStrong else Tokens.BorderSubtle,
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
