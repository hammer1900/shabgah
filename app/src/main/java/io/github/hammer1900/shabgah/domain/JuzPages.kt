package io.github.hammer1900.shabgah.domain

/**
 * The corrected page table for the 604-page, 15-line Madani mushaf.
 *
 * The page containing the start of a Juz belongs to that later Juz. Four pages
 * begin a Juz partway down: 62 (3:92/3:93), 121 (5:81/5:82), 201 (9:92/9:93)
 * and 502 (45:37/46:1).
 */
data class JuzPageRange(
    val juz: Int,
    val firstPage: Int,
    val lastPage: Int,
) {
    val pageCount: Int
        get() = lastPage - firstPage + 1
}

object JuzPages {
    const val PAGE_COUNT = 604

    val ranges: List<JuzPageRange> = listOf(
        JuzPageRange(1, 1, 21),
        JuzPageRange(2, 22, 41),
        JuzPageRange(3, 42, 61),
        JuzPageRange(4, 62, 81),
        JuzPageRange(5, 82, 101),
        JuzPageRange(6, 102, 120),
        JuzPageRange(7, 121, 141),
        JuzPageRange(8, 142, 161),
        JuzPageRange(9, 162, 181),
        JuzPageRange(10, 182, 200),
        JuzPageRange(11, 201, 221),
        JuzPageRange(12, 222, 241),
        JuzPageRange(13, 242, 261),
        JuzPageRange(14, 262, 281),
        JuzPageRange(15, 282, 301),
        JuzPageRange(16, 302, 321),
        JuzPageRange(17, 322, 341),
        JuzPageRange(18, 342, 361),
        JuzPageRange(19, 362, 381),
        JuzPageRange(20, 382, 401),
        JuzPageRange(21, 402, 421),
        JuzPageRange(22, 422, 441),
        JuzPageRange(23, 442, 461),
        JuzPageRange(24, 462, 481),
        JuzPageRange(25, 482, 501),
        JuzPageRange(26, 502, 521),
        JuzPageRange(27, 522, 541),
        JuzPageRange(28, 542, 561),
        JuzPageRange(29, 562, 581),
        JuzPageRange(30, 582, 604),
    )

    private val byPage: Array<JuzPageRange> = Array(PAGE_COUNT + 1) { index ->
        if (index == 0) {
            JuzPageRange(0, 0, 0)
        } else {
            ranges.first { index in it.firstPage..it.lastPage }
        }
    }

    fun range(juz: Int): JuzPageRange {
        require(juz in 1..30) { "Juz must be 1..30, was $juz" }
        return ranges[juz - 1]
    }

    fun forPage(page: Int): JuzPageRange {
        require(page in 1..PAGE_COUNT) { "Page must be 1..$PAGE_COUNT, was $page" }
        return byPage[page]
    }

    /** Zero-based page position inside its Juz, e.g. page 70 -> 8. */
    fun indexInJuz(page: Int): Int {
        val range = forPage(page)
        return page - range.firstPage
    }

    /** Pages after the current page in its Juz, e.g. page 70 -> 11. */
    fun pagesLeftInJuz(page: Int): Int {
        val range = forPage(page)
        return range.lastPage - page
    }
}
