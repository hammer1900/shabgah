package io.github.hammer1900.shabgah.domain

/** Steps of the one-time contextual Reading mode tour (first On in main reader). */
enum class TourStep {
    MODE_ON_HINT,
    MARK_HINT,
    MODE_OFF_HINT,
    EDGE_RAIL_HINT,
    SURAH_PICKER_HINT,
    DISPLAY_HINT,
    STATUS_BARS_HINT,
    FINISH,
}

/** What a regular Home Continue tap should do once the tour state is known. */
enum class ContinueEntryDecision {
    /** Tour-seen state has not loaded yet; do not navigate yet. */
    WAIT,
    /** Fresh install: open in the practice-only tour. */
    START_TOUR,
    /** Regular life: open the main reader with Reading mode On for this entry. */
    OPEN_READING_MODE_ON,
}

/**
 * Pure rules for the contextual hands-on tour. The tour is practice-only in
 * memory and never persists reading-state changes; only the seen flag lives
 * in repository preferences.
 */
object TourPolicy {
    const val STEP_COUNT = 8

    /** The fresh-install Continue action opens the main reader into the tour. */
    fun shouldStartOnContinue(tourSeen: Boolean?): Boolean = tourSeen == false

    /**
     * Home Continue decision (open item 17): a still-loading tour-seen flag
     * waits; a fresh install starts the practice tour; every regular-life
     * Continue opens with Reading mode On for that entry. Choose Juz and the
     * Al-Kahf entry do not use this decision and keep the persisted mode.
     */
    fun continueEntryDecision(tourSeen: Boolean?): ContinueEntryDecision = when (tourSeen) {
        null -> ContinueEntryDecision.WAIT
        false -> ContinueEntryDecision.START_TOUR
        true -> ContinueEntryDecision.OPEN_READING_MODE_ON
    }

    fun next(step: TourStep): TourStep? = when (step) {
        TourStep.MODE_ON_HINT -> TourStep.MARK_HINT
        TourStep.MARK_HINT -> TourStep.MODE_OFF_HINT
        TourStep.MODE_OFF_HINT -> TourStep.EDGE_RAIL_HINT
        TourStep.EDGE_RAIL_HINT -> TourStep.SURAH_PICKER_HINT
        TourStep.SURAH_PICKER_HINT -> TourStep.DISPLAY_HINT
        TourStep.DISPLAY_HINT -> TourStep.STATUS_BARS_HINT
        TourStep.STATUS_BARS_HINT -> TourStep.FINISH
        TourStep.FINISH -> null
    }

    fun isLast(step: TourStep): Boolean = step == TourStep.FINISH
}
