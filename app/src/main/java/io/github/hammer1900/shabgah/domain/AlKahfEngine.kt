package io.github.hammer1900.shabgah.domain

/** Separate Al-Kahf track (mushaf pages 293-304); excluded from Quran totals. */
object AlKahfEngine {
    const val FIRST_PAGE = 293
    const val LAST_PAGE = 304
    const val PAGE_COUNT = 12

    fun pageIndex(globalPage: Int): Int {
        require(globalPage in FIRST_PAGE..LAST_PAGE) { "Not an Al-Kahf page: $globalPage" }
        return globalPage - FIRST_PAGE + 1
    }

    fun pagesLeft(globalPage: Int): Int = LAST_PAGE - globalPage

    fun clampPage(page: Int): Int = page.coerceIn(FIRST_PAGE, LAST_PAGE)

    /**
     * Al-Kahf-track page 293 opens at 18:1 (basmalah opener); older track end
     * marks pointing into the clipped Al-Isra tail resolve to 18:1 instead.
     */
    fun normalizeEndMark(mark: EndMark): EndMark =
        if (mark.track == ReadingTrack.AL_KAHF && mark.page == FIRST_PAGE && mark.surah < 18) {
            mark.copy(surah = 18, ayah = 1)
        } else {
            mark
        }
}
