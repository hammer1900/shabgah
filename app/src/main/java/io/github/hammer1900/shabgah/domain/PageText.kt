package io.github.hammer1900.shabgah.domain

/** One ayah end marker position inside a generated page's logical lines. */
data class AyahEnd(
    val surah: Int,
    val ayah: Int,
    val line: Int,
    val offset: Int,
)

/** One ayah marker's UTF-16 range in the composed page string. */
data class AyahMarkerSpan(
    val surah: Int,
    val ayah: Int,
    val start: Int,
    val end: Int,
    val textStart: Int,
)

data class ComposedPageText(
    val text: String,
    val markers: List<AyahMarkerSpan> = emptyList(),
) {
    fun markerFor(surah: Int, ayah: Int): AyahMarkerSpan? =
        markers.firstOrNull { it.surah == surah && it.ayah == ayah }
}

/**
 * Composes a page's verified text for natural reflow: stored line breaks are
 * joined with single spaces (never displayed as fixed lines), and ayah-end
 * markers are inserted at their recorded offsets.
 */
fun composePageText(
    lines: List<String>,
    ayahEnds: List<AyahEnd>,
    marker: (surah: Int, ayah: Int) -> String,
): ComposedPageText {
    val builder = StringBuilder()
    val byLine = ayahEnds.groupBy { it.line }
    val rawMarkers = ArrayList<AyahMarkerSpan>()

    lines.forEachIndexed { lineIndex, line ->
        val lineEnds = byLine[lineIndex].orEmpty().sortedBy { it.offset }
        var cursor = 0
        for (end in lineEnds) {
            val offset = end.offset.coerceIn(cursor, line.length)
            builder.append(line, cursor, offset)
            if (builder.isNotEmpty() && builder.last() != ' ') {
                builder.append(' ')
            }
            val markerStart = builder.length
            builder.append(marker(end.surah, end.ayah))
            rawMarkers.add(
                AyahMarkerSpan(
                    surah = end.surah,
                    ayah = end.ayah,
                    start = markerStart,
                    end = builder.length,
                    textStart = 0,
                ),
            )
            cursor = offset
        }
        if (cursor < line.length) {
            builder.append(line, cursor, line.length)
        }
        if (lineIndex != lines.lastIndex) {
            builder.append(' ')
        }
    }
    val composed = builder.toString()
    val markers = rawMarkers.mapIndexed { index, span ->
        var textStart = if (index == 0) 0 else rawMarkers[index - 1].end
        while (textStart < composed.length && composed[textStart].isWhitespace()) textStart++
        span.copy(textStart = textStart)
    }
    return ComposedPageText(composed, markers)
}
