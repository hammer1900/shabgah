package io.github.hammer1900.shabgah.domain

/**
 * Pure page-end seam-mark rule (owner-picked mock A): the mark shows at the
 * bottom of every page item except the last page of the current track, so
 * direct jumps (Continue / Choose Juz / surah picker) never open on an
 * orphan mark. Draw-only presentation; no logical text, offsets or counts.
 */
object PageGuidePolicy {
    fun shouldShowSeamMark(page: Int, track: ReadingTrack, enabled: Boolean): Boolean {
        if (!enabled) return false
        val lastPage = when (track) {
            ReadingTrack.MAIN -> JuzPages.PAGE_COUNT
            ReadingTrack.AL_KAHF -> AlKahfEngine.LAST_PAGE
        }
        return page != lastPage
    }
}
