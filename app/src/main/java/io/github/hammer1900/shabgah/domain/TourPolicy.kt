package io.github.hammer1900.shabgah.domain

/** Steps of the one-time contextual Reading mode tour (first On in main reader). */
enum class TourStep {
    MODE_ON_HINT,
    MARK_HINT,
    MODE_OFF_HINT,
    FINISH,
}

/**
 * Pure rules for the contextual hands-on tour. The tour is practice-only in
 * memory and never persists reading-state changes; only the seen flag lives
 * in repository preferences.
 */
object TourPolicy {
    const val STEP_COUNT = 4

    /** The fresh-install Continue action opens the main reader into the tour. */
    fun shouldStartOnContinue(tourSeen: Boolean?): Boolean = tourSeen == false

    fun next(step: TourStep): TourStep? = when (step) {
        TourStep.MODE_ON_HINT -> TourStep.MARK_HINT
        TourStep.MARK_HINT -> TourStep.MODE_OFF_HINT
        TourStep.MODE_OFF_HINT -> TourStep.FINISH
        TourStep.FINISH -> null
    }

    fun isLast(step: TourStep): Boolean = step == TourStep.FINISH
}
