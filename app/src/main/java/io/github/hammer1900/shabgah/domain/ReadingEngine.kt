package io.github.hammer1900.shabgah.domain

import java.time.Instant
import java.time.ZoneId

/** Pure continuous-reader rules: position, page/ayah counting, Juz/khatm, preferences. */
object ReadingEngine {
    fun openPlace(app: AppState): Place = app.place

    fun savePosition(app: AppState, page: Int, offset: Int): AppState {
        val safePage = page.coerceIn(1, JuzPages.PAGE_COUNT)
        val safeOffset = offset.coerceAtLeast(0)
        val next = Place(safePage, safeOffset)
        return if (next == app.place) app else app.copy(place = next)
    }

    fun saveAlKahfPosition(app: AppState, page: Int, offset: Int): AppState {
        val safePage = page.coerceIn(AlKahfEngine.FIRST_PAGE, AlKahfEngine.LAST_PAGE)
        val safeOffset = offset.coerceAtLeast(0)
        val next = Place(safePage, safeOffset)
        return if (next == app.alKahfPlace) app else app.copy(alKahfPlace = next)
    }

    fun setReadingMode(app: AppState, enabled: Boolean): AppState =
        if (app.readingMode == enabled) app else app.copy(readingMode = enabled)

    /**
     * Marking, moving or clearing the resume ayah is only possible while
     * reading mode is on. Each track keeps its own mark (schema v6): setting
     * a mark in one track never touches the other track's mark, so an
     * Al-Kahf mark can no longer steal main Continue's resume point. Setting
     * a mark auto-turns reading mode off; clearing falls back to the marked
     * page so Continue never jumps to an unrelated stale scroll position.
     */
    fun setEndMark(app: AppState, mark: EndMark): AppState {
        if (!app.readingMode) return app
        val normalized = AlKahfEngine.normalizeEndMark(mark)
        val next = when (normalized.track) {
            ReadingTrack.MAIN -> app.copy(endMark = normalized, readingMode = false)
            ReadingTrack.AL_KAHF -> app.copy(alKahfEndMark = normalized, readingMode = false)
        }
        return if (next == app) app else next
    }

    /** Clears only [track]'s mark (the other track's mark is untouched). */
    fun clearEndMark(app: AppState, track: ReadingTrack): AppState {
        if (!app.readingMode) return app
        val existing = app.endMarkFor(track) ?: return app
        val next = when (track) {
            ReadingTrack.MAIN -> app.copy(
                endMark = null,
                place = if (app.place.page == existing.page) app.place else Place(existing.page, 0),
            )
            ReadingTrack.AL_KAHF -> app.copy(
                alKahfEndMark = null,
                alKahfPlace = if (app.alKahfPlace.page == existing.page) app.alKahfPlace else Place(existing.page, 0),
            )
        }
        return if (next == app) app else next
    }

    /**
     * Opening Continue at the persistent mark: places that track at the marked
     * ayah start and keeps the mark intact. Credits no pages.
     */
    fun resumeAtEndMark(
        app: AppState,
        track: ReadingTrack,
        offset: Int,
    ): AppState {
        val mark = app.endMarkFor(track)?.takeIf { it.track == track } ?: return app
        val safeOffset = offset.coerceAtLeast(0)
        return when (track) {
            ReadingTrack.MAIN -> app.copy(
                place = Place(mark.page.coerceIn(1, JuzPages.PAGE_COUNT), safeOffset),
            )
            ReadingTrack.AL_KAHF -> app.copy(
                alKahfPlace = Place(AlKahfEngine.clampPage(mark.page), safeOffset),
            )
        }
    }

    /**
     * Scrolling forward past one or more page ends: each completed page counts
     * its page and ayat for tonight atomically; the unique cycle set never
     * duplicates. Returns the new state with the new position saved.
     */
    fun advanceReading(
        app: AppState,
        completed: List<Pair<Int, Int>>,
        newPage: Int,
        newOffset: Int,
        now: Instant,
        zone: ZoneId,
    ): AppState {
        var next = app
        for ((page, ayat) in completed) {
            if (page !in 1..JuzPages.PAGE_COUNT) continue
            next = completeOnePage(next, page, ayat, now, zone)
        }
        return savePosition(next, newPage, newOffset)
    }

    fun jumpTo(app: AppState, page: Int, offset: Int = 0): AppState {
        val safePage = page.coerceIn(1, JuzPages.PAGE_COUNT)
        return app.copy(place = Place(safePage, offset.coerceAtLeast(0)))
    }

    /** Page-guide toggles are app-wide preferences: they touch nothing else. */
    fun setShowEdgeRail(app: AppState, enabled: Boolean): AppState =
        if (enabled == app.showEdgeRail) app else app.copy(showEdgeRail = enabled)

    fun setShowPageEndMark(app: AppState, enabled: Boolean): AppState =
        if (enabled == app.showPageEndMark) app else app.copy(showPageEndMark = enabled)

    fun setTextSize(app: AppState, sp: Int): AppState {
        val clamped = TextSize.clamp(sp)
        return if (clamped == app.textSizeSp) app else app.copy(textSizeSp = clamped)
    }

    fun setFont(app: AppState, font: MushafFont): AppState =
        if (font == app.font) app else app.copy(font = font)

    /**
     * Switching script keeps both track pages but resets character offsets to
     * 0: offsets are into a script-specific composed page text. Counts,
     * nights, plan, cycle set and latch are untouched.
     */
    fun setScript(app: AppState, script: QuranScript): AppState =
        if (script == app.script) {
            app
        } else {
            app.copy(
                script = script,
                place = app.place.copy(offset = 0),
                alKahfPlace = app.alKahfPlace.copy(offset = 0),
            )
        }

    fun startNewCycle(app: AppState): AppState = app.copy(
        place = Place(1, 0),
        completedPages = PageBitset.empty(),
        khatmLatched = false,
        plan = KhatmPlan.NONE,
        planStartNight = null,
        endMark = null,
        alKahfEndMark = null,
    )

    private fun completeOnePage(
        app: AppState,
        page: Int,
        ayat: Int,
        now: Instant,
        zone: ZoneId,
    ): AppState {
        val key = nightKey(now, zone)
        val previous = app.nights[key] ?: NightCounts()
        val nights = app.nights + (key to NightCounts(
            pages = previous.pages + 1,
            ayat = previous.ayat + ayat.coerceAtLeast(0),
        ))
        val bits = app.completedPages.withPage(page)
        val latched = app.khatmLatched || bits.allCompleted()
        return app.copy(
            completedPages = bits,
            khatmLatched = latched,
            nights = nights,
        )
    }
}
