package io.github.hammer1900.shabgah.domain

/**
 * The 15 sajdah ayat marked in the fixed 604-page Madani text with a
 * presentation-only sign and label (`U+06E9` + `سجدة`).
 *
 * Keys match the `U+06E9` occurrences in the frozen Uthmani page assets and
 * the pinned quran-meta SajdaList; all are shown identically, with no fiqh
 * classification. The list is display metadata only: it never changes frozen
 * logical text, saved offsets or marker spans.
 */
object SajdaAyahs {
    const val SIGN: String = "\u06E9"
    const val LABEL: String = "سجدة"

    val keys: Set<Pair<Int, Int>> = setOf(
        7 to 206,
        13 to 15,
        16 to 50,
        17 to 109,
        19 to 58,
        22 to 18,
        25 to 60,
        27 to 26,
        32 to 15,
        38 to 24,
        41 to 38,
        53 to 62,
        84 to 21,
        96 to 19,
        22 to 77,
    )

    fun isSajda(surah: Int, ayah: Int): Boolean = (surah to ayah) in keys
}
