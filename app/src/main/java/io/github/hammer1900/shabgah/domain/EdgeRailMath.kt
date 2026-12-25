package io.github.hammer1900.shabgah.domain

/**
 * Page-based model for the passive edge progress rail (open item 18).
 *
 * The rail is Juz-local on the main track and track-local on Al-Kahf (12 pages).
 * It deliberately knows only whole pages, never within-page scroll: it marks
 * page boundaries, it is not a scrollbar thumb or a touch target.
 */
data class EdgeRailModel(
    val totalPages: Int,
    val currentIndex: Int,
) {
    init {
        require(totalPages > 0) { "Edge rail needs at least one page, was $totalPages" }
        require(currentIndex in 0 until totalPages) {
            "Current index $currentIndex out of range for $totalPages pages"
        }
    }

    /** One tick per internal page boundary, as fractions of the rail height. */
    fun tickFractions(): List<Float> = (1 until totalPages).map { it.toFloat() / totalPages.toFloat() }

    val segmentStartFraction: Float
        get() = currentIndex.toFloat() / totalPages.toFloat()

    val segmentEndFraction: Float
        get() = (currentIndex + 1).toFloat() / totalPages.toFloat()
}

object EdgeRailMath {
    /** Main track: the Juz that owns [page] (shared pages belong to the later Juz). */
    fun forMainPage(page: Int): EdgeRailModel {
        val safePage = page.coerceIn(1, JuzPages.PAGE_COUNT)
        val range = JuzPages.forPage(safePage)
        return EdgeRailModel(
            totalPages = range.pageCount,
            currentIndex = safePage - range.firstPage,
        )
    }

    /** Al-Kahf track: the separate 12-page track on mushaf pages 293-304. */
    fun forAlKahfPage(page: Int): EdgeRailModel = EdgeRailModel(
        totalPages = AlKahfEngine.PAGE_COUNT,
        currentIndex = AlKahfEngine.clampPage(page) - AlKahfEngine.FIRST_PAGE,
    )

    fun forTrack(track: ReadingTrack, page: Int): EdgeRailModel = when (track) {
        ReadingTrack.MAIN -> forMainPage(page)
        ReadingTrack.AL_KAHF -> forAlKahfPage(page)
    }
}
