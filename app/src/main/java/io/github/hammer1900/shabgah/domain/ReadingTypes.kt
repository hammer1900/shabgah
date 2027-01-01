package io.github.hammer1900.shabgah.domain

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/** Saved reading position: page plus a logical character offset inside that page's frozen composed text. */
data class Place(
    val page: Int,
    val offset: Int = 0,
) {
    init {
        require(page in 1..JuzPages.PAGE_COUNT) { "Place page must be 1..604, was $page" }
        require(offset >= 0) { "Place offset must be non-negative, was $offset" }
    }
}

enum class ReadingTrack { MAIN, AL_KAHF }

/**
 * Canonical end-of-reading mark: the ayah the reader chose as "ending here".
 * Stored as surah/ayah (script-independent) plus its 604-page; no raw
 * character offset is persisted because offsets are script-specific.
 */
/** Persistent end-of-session mark: the ayah to resume from, not the last-read pointer. */
data class EndMark(
    val track: ReadingTrack,
    val page: Int,
    val surah: Int,
    val ayah: Int,
) {
    init {
        require(page in 1..JuzPages.PAGE_COUNT) { "EndMark page must be 1..604, was $page" }
        require(surah in 1..114) { "EndMark surah must be 1..114, was $surah" }
        require(ayah >= 1) { "EndMark ayah must be positive, was $ayah" }
    }
}

enum class QuranScript(val label: String, val assetDir: String) {
    INDOPAK("Indo-Pak", "indopak"),
    UTHMANI("Uthmani", "uthmani");

    companion object {
        val DEFAULT = INDOPAK

        fun fromName(name: String?): QuranScript? =
            entries.firstOrNull { it.name == name }
    }
}

enum class MushafFont(val label: String) {
    KFGQPC_HAFS("KFGQPC Hafs"),
    SCHEHERAZADE("Scheherazade New");

    companion object {
        val DEFAULT = KFGQPC_HAFS

        fun fromName(name: String?): MushafFont =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

object TextSize {
    const val MIN_SP = 20
    const val MAX_SP = 44
    const val STEP_SP = 2
    const val DEFAULT_SP = 30

    fun clamp(sp: Int): Int =
        (((sp.coerceIn(MIN_SP, MAX_SP) + STEP_SP / 2) / STEP_SP) * STEP_SP)
            .coerceIn(MIN_SP, MAX_SP)
}

enum class KhatmPlan { NONE, THIRTY_NIGHTS, SIXTY_NIGHTS }

data class NightCounts(
    val pages: Int = 0,
    val ayat: Int = 0,
)

/**
 * Immutable 604-bit set of completed pages in the current cycle.
 * Page numbers are 1-based.
 */
class PageBitset private constructor(private val words: LongArray) {
    operator fun contains(page: Int): Boolean {
        if (page !in 1..PAGE_COUNT) return false
        val index = page - 1
        return (words[index ushr 6] and (1L shl (index and 63))) != 0L
    }

    fun withPage(page: Int): PageBitset {
        require(page in 1..PAGE_COUNT) { "Page must be 1..$PAGE_COUNT, was $page" }
        val index = page - 1
        val bit = 1L shl (index and 63)
        val wordIndex = index ushr 6
        if ((words[wordIndex] and bit) != 0L) return this
        val copy = words.copyOf()
        copy[wordIndex] = copy[wordIndex] or bit
        return PageBitset(copy)
    }

    val count: Int get() = words.sumOf { java.lang.Long.bitCount(it) }
    fun allCompleted(): Boolean = count == PAGE_COUNT
    fun isEmpty(): Boolean = words.all { it == 0L }
    fun toPageList(): List<Int> = (1..PAGE_COUNT).filter { it in this }

    fun toHex(): String = words.joinToString("") { "%016x".format(it) }

    override fun equals(other: Any?): Boolean =
        other is PageBitset && words.contentEquals(other.words)

    override fun hashCode(): Int = words.contentHashCode()

    override fun toString(): String = "PageBitset(count=$count)"

    companion object {
        const val PAGE_COUNT = 604
        private const val WORD_COUNT = (PAGE_COUNT + 63) / 64 // 10

        fun empty(): PageBitset = PageBitset(LongArray(WORD_COUNT))

        fun ofPages(pages: Collection<Int>): PageBitset {
            var result = empty()
            pages.forEach { result = result.withPage(it) }
            return result
        }

        fun fromHex(hex: String): PageBitset {
            require(WORD_COUNT * 16 == hex.length) {
                "PageBitset hex must be ${WORD_COUNT * 16} characters"
            }
            val words = LongArray(WORD_COUNT) { index ->
                java.lang.Long.parseUnsignedLong(hex.substring(index * 16, (index + 1) * 16), 16)
            }
            // Mask off unused high bits in the final word (604 bits = 9*64 + 28).
            val used = PAGE_COUNT - (WORD_COUNT - 1) * 64
            words[WORD_COUNT - 1] = words[WORD_COUNT - 1] and ((1L shl used) - 1L)
            return PageBitset(words)
        }
    }
}

data class AppState(
    val schemaVersion: Int = SCHEMA_VERSION,
    val place: Place = Place(1, 0),
    val alKahfPlace: Place = Place(293, 0),
    val completedPages: PageBitset = PageBitset.empty(),
    val khatmLatched: Boolean = false,
    val textSizeSp: Int = TextSize.DEFAULT_SP,
    val font: MushafFont = MushafFont.DEFAULT,
    val script: QuranScript = QuranScript.DEFAULT,
    val nights: Map<String, NightCounts> = emptyMap(),
    val plan: KhatmPlan = KhatmPlan.NONE,
    val planStartNight: String? = null,
    val readingMode: Boolean = false,
    /** Main-track resume mark. Al-Kahf has its own mark below (schema v6):
     *  marking in one track must never overwrite the other track's mark. */
    val endMark: EndMark? = null,
    val alKahfEndMark: EndMark? = null,
    /** Page guides (schema v7): both default ON for fresh installs and for
     *  v1-v6 migration (edge rail ON preserves pre-v7 behaviour; the new
     *  page-end mark is ON on update per owner decision 2027-01-01). */
    val showEdgeRail: Boolean = true,
    val showPageEndMark: Boolean = true,
) {
    /** The resume mark for [track] (MAIN -> [endMark], AL_KAHF -> [alKahfEndMark]). */
    fun endMarkFor(track: ReadingTrack): EndMark? = when (track) {
        ReadingTrack.MAIN -> endMark
        ReadingTrack.AL_KAHF -> alKahfEndMark
    }

    companion object {
        const val SCHEMA_VERSION = 7
    }
}

/** Local noon to next local noon, keyed by the LocalDate of the evening it begins. */
fun nightKey(instant: Instant, zone: ZoneId): String {
    val local = instant.atZone(zone)
    val date = if (local.toLocalTime() < LocalTime.NOON) {
        local.toLocalDate().minusDays(1)
    } else {
        local.toLocalDate()
    }
    return date.toString()
}
