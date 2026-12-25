package io.github.hammer1900.shabgah.domain

/**
 * The exact ayah-1 start of a surah inside its first page (open item 20).
 *
 * The anchor is the ayah-1 marker's logical [AyahMarkerSpan.textStart]. For
 * page-top starts this is 0; for shared pages it lands after the previous
 * surah's tail, and for surah-opening basmalah pages it equals the opener's
 * prefix start, so `PagePresentation.anchorForLogical` resolves it to the
 * opener top in both scripts. Page top alone would be wrong on shared pages.
 */
data class SurahStart(
    val surah: Int,
    val page: Int,
    val logicalOffset: Int,
)

/** Resolves [surah]'s ayah-1 logical offset from its first page's composed text. */
fun resolveSurahStartFromComposed(
    surah: Int,
    startPage: Int,
    composed: ComposedPageText,
): SurahStart {
    require(surah in 1..114) { "Surah must be 1..114, was $surah" }
    require(startPage in 1..JuzPages.PAGE_COUNT) { "Page must be 1..604, was $startPage" }
    val offset = composed.markerFor(surah, 1)?.textStart ?: 0
    return SurahStart(
        surah = surah,
        page = startPage,
        logicalOffset = offset.coerceAtLeast(0),
    )
}
