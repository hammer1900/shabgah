package io.github.hammer1900.shabgah.domain

/**
 * One verified surah-opening basmalah found at the head of ayah 1 in the frozen
 * logical composed text. [prefixStart] is the logical start of the embedded
 * basmalah; [prefixEnd] is the exclusive end of the removed prefix (the
 * basmalah plus its single documented separator space), which is also the
 * logical start of the visible ayah 1 body.
 */
data class SurahOpener(
    val surah: Int,
    val basmalah: String,
    val prefixStart: Int,
    val prefixEnd: Int,
) {
    val bodyStart: Int get() = prefixEnd
}

/** An ayah-end marker with both logical and body-display offsets. */
data class DisplayMarkerSpan(
    val surah: Int,
    val ayah: Int,
    val start: Int,
    val end: Int,
    val logicalStart: Int,
    val logicalEnd: Int,
    val logicalTextStart: Int,
)

/** Display-only sajdah sign + label ranges for one sajdah ayah. */
data class DisplaySajdaSpan(
    val surah: Int,
    val ayah: Int,
    val signStart: Int,
    val signEnd: Int,
    val labelStart: Int,
    val labelEnd: Int,
)

data class PresentationBody(
    val index: Int,
    val logicalStart: Int,
    val logicalEnd: Int,
    val displayText: String,
    val a11yText: String,
    val markers: List<DisplayMarkerSpan>,
    val sajdaSpans: List<DisplaySajdaSpan> = emptyList(),
    private val displayToLogicalMap: IntArray,
    private val logicalToDisplayMap: IntArray,
) {
    fun displayToLogical(displayOffset: Int): Int =
        displayToLogicalMap[displayOffset.coerceIn(0, displayText.length)]

    /** Canonical forward display position for a logical offset inside this body. */
    fun logicalToDisplayAnchor(logicalOffset: Int): Int {
        val index = (logicalOffset - logicalStart).coerceIn(0, logicalEnd - logicalStart)
        return logicalToDisplayMap[index]
    }
}

sealed interface PageBlock {
    data class JuzHeader(val juz: Int) : PageBlock
    data class Opener(val opener: SurahOpener) : PageBlock
    data class Body(val body: PresentationBody) : PageBlock
}

sealed interface PresentationAnchor {
    data object PageTop : PresentationAnchor
    data class OpenerTop(val blockIndex: Int, val opener: SurahOpener) : PresentationAnchor
    data class BodyOffset(
        val blockIndex: Int,
        val body: PresentationBody,
        val displayOffset: Int,
    ) : PresentationAnchor
}

/**
 * Presentation-only projection of one page. Logical offsets into the frozen
 * [ComposedPageText] stay authoritative for persistence; display text removes
 * verified basmalah prefixes into opener blocks and tightens whitespace around
 * ayah markers without changing verified letters.
 */
data class PagePresentation(
    val page: Int,
    val logicalLength: Int,
    val blocks: List<PageBlock>,
    val openers: List<SurahOpener>,
    val clipStart: Int? = null,
    val legacyFallback: Boolean = false,
) {
    fun openerForSurah(surah: Int): SurahOpener? = openers.firstOrNull { it.surah == surah }

    fun anchorForLogical(offset: Int): PresentationAnchor {
        val target = offset.coerceAtLeast(0)
        val clip = clipStart
        if (clip != null) {
            val openerIndex = blocks.indexOfFirst {
                it is PageBlock.Opener && it.opener.surah == 18
            }
            if (target <= clip && openerIndex >= 0) {
                return PresentationAnchor.OpenerTop(
                    openerIndex,
                    (blocks[openerIndex] as PageBlock.Opener).opener,
                )
            }
        }
        if (target <= 0) return PresentationAnchor.PageTop
        blocks.forEachIndexed { index, block ->
            if (block is PageBlock.Opener &&
                target >= block.opener.prefixStart &&
                target < block.opener.prefixEnd
            ) {
                return PresentationAnchor.OpenerTop(index, block.opener)
            }
        }
        var lastBody: Pair<Int, PresentationBody>? = null
        blocks.forEachIndexed { index, block ->
            if (block is PageBlock.Body) {
                lastBody = index to block.body
                val body = block.body
                if (target >= body.logicalStart && target < body.logicalEnd) {
                    return PresentationAnchor.BodyOffset(
                        index,
                        body,
                        body.logicalToDisplayAnchor(target),
                    )
                }
            }
        }
        lastBody?.let { (index, body) ->
            return PresentationAnchor.BodyOffset(
                index,
                body,
                body.logicalToDisplayAnchor(body.logicalEnd),
            )
        }
        return PresentationAnchor.PageTop
    }
}

/**
 * The surah owning the top reading anchor at [logicalOffset] on this page.
 *
 * Ownership follows the same anchor the reader uses to save and restore a
 * place: an opener block owns its verified basmalah and surrounding lead-in,
 * a Juz header resolves to the content it introduces, and a body belongs to
 * the surah of its ayah markers. Offsets before the first content clamp to the
 * page's opening surah; offsets past the last content clamp to its last surah.
 * Returns null only when the presentation carries no identifiable surah.
 */
fun PagePresentation.surahNumberAtOffset(logicalOffset: Int): Int? =
    when (val anchor = anchorForLogical(logicalOffset)) {
        PresentationAnchor.PageTop -> firstContentSurah()
        is PresentationAnchor.OpenerTop -> anchor.opener.surah
        is PresentationAnchor.BodyOffset -> {
            val bodyLogical = anchor.body.displayToLogical(anchor.displayOffset)
            surahForBody(anchor.blockIndex, anchor.body, bodyLogical)
        }
    }

private fun PagePresentation.firstContentSurah(): Int? {
    for (block in blocks) {
        when (block) {
            is PageBlock.Opener -> return block.opener.surah
            is PageBlock.Body -> if (block.body.markers.isNotEmpty()) {
                return block.body.markers.first().surah
            }
            is PageBlock.JuzHeader -> Unit
        }
    }
    return null
}

private fun PagePresentation.surahForBody(
    blockIndex: Int,
    body: PresentationBody,
    logicalOffset: Int,
): Int? {
    if (body.markers.isNotEmpty()) {
        val markers = body.markers.sortedBy { it.logicalStart }
        var surah = markers.first().surah
        val target = logicalOffset.coerceIn(body.logicalStart, body.logicalEnd)
        for (i in 1 until markers.size) {
            val previous = markers[i - 1]
            val marker = markers[i]
            if (marker.surah != previous.surah) {
                val boundary = marker.logicalTextStart.coerceIn(body.logicalStart, body.logicalEnd)
                if (target >= boundary) surah = marker.surah
            }
        }
        return surah
    }
    // Fail closed to the nearest identifiable content when a body has no markers.
    for (i in blockIndex downTo 0) {
        when (val block = blocks[i]) {
            is PageBlock.Opener -> return block.opener.surah
            is PageBlock.Body -> if (block.body.markers.isNotEmpty()) {
                return block.body.markers.last().surah
            }
            is PageBlock.JuzHeader -> Unit
        }
    }
    for (i in blockIndex + 1 until blocks.size) {
        when (val block = blocks[i]) {
            is PageBlock.Opener -> return block.opener.surah
            is PageBlock.Body -> if (block.body.markers.isNotEmpty()) {
                return block.body.markers.first().surah
            }
            is PageBlock.JuzHeader -> Unit
        }
    }
    return null
}

private fun hasSurahOpening(composed: ComposedPageText): Boolean =
    composed.markers.any { it.ayah == 1 && it.surah in 2..114 && it.surah != 9 }

fun composePagePresentation(
    page: Int,
    composed: ComposedPageText,
    basmalah: String?,
    alKahfTrack: Boolean,
): PagePresentation = buildPagePresentation(
    page = page,
    composed = composed,
    basmalah = basmalah,
    topJuz = JuzPages.juzAtPageTop(page),
    midJuz = JuzPages.midPageStart(page),
    clipToAlKahfOpening = alKahfTrack && page == AlKahfEngine.FIRST_PAGE,
)

fun buildPagePresentation(
    page: Int,
    composed: ComposedPageText,
    basmalah: String?,
    topJuz: Int?,
    midJuz: MidPageJuzStart?,
    clipToAlKahfOpening: Boolean,
): PagePresentation {
    val text = composed.text
    val length = text.length
    val cleanBasmalah = basmalah?.takeIf { it.isNotEmpty() }
    val openerMarkers = composed.markers
        .filter { it.ayah == 1 && it.surah in 2..114 && it.surah != 9 }
        .sortedBy { it.textStart }

    val openers = ArrayList<SurahOpener>()
    var failed = false
    if (openerMarkers.isNotEmpty()) {
        if (cleanBasmalah == null) {
            failed = true
        } else {
            var previousPrefixEnd = -1
            for (marker in openerMarkers) {
                val start = marker.textStart
                val prefixEnd = matchVerifiedBasmalahPrefix(text, start, cleanBasmalah)
                val valid = start in 0..length &&
                    start >= previousPrefixEnd &&
                    prefixEnd != null &&
                    prefixEnd <= length &&
                    prefixEnd < marker.start &&
                    marker.end <= length
                if (!valid) {
                    failed = true
                    break
                }
                val openerText = text.substring(start, prefixEnd!! - 1)
                openers.add(SurahOpener(marker.surah, openerText, start, prefixEnd))
                previousPrefixEnd = prefixEnd
            }
        }
    }
    if (failed) openers.clear()
    val effectiveOpeners = openers.sortedBy { it.prefixStart }

    val bodyRanges = ArrayList<Pair<Int, Int>>()
    var cursor = 0
    for (opener in effectiveOpeners) {
        if (cursor < opener.prefixStart) bodyRanges.add(cursor to opener.prefixStart)
        cursor = maxOf(cursor, opener.prefixEnd)
    }
    if (cursor < length) bodyRanges.add(cursor to length)

    var splitStart: Int? = null
    if (midJuz != null) {
        val previous = composed.markerFor(midJuz.afterSurah, midJuz.afterAyah)
        if (previous != null) {
            var split = previous.end.coerceIn(0, length)
            while (split < length && text[split].isWhitespace()) split++
            if (split < length) splitStart = split
        }
    }

    val splitRanges = ArrayList<Pair<Int, Int>>()
    for ((a, b) in bodyRanges) {
        val split = splitStart
        if (split != null && split > a && split < b) {
            splitRanges.add(a to split)
            splitRanges.add(split to b)
        } else {
            splitRanges.add(a to b)
        }
    }

    data class PositionedBlock(val position: Int, val order: Int, val block: PageBlock)
    val positioned = ArrayList<PositionedBlock>()
    if (topJuz != null) positioned.add(PositionedBlock(0, 0, PageBlock.JuzHeader(topJuz)))
    if (splitStart != null && midJuz != null) {
        positioned.add(PositionedBlock(splitStart, 0, PageBlock.JuzHeader(midJuz.juz)))
    }
    var bodyIndex = 0
    for ((a, b) in splitRanges) {
        if (a >= b) continue
        val body = buildPresentationBody(bodyIndex, a, b, composed, tighten = !failed)
        if (body.displayText.isNotEmpty() || body.markers.isNotEmpty()) {
            positioned.add(PositionedBlock(a, 2, PageBlock.Body(body)))
            bodyIndex++
        }
    }
    for (opener in effectiveOpeners) {
        positioned.add(PositionedBlock(opener.prefixStart, 1, PageBlock.Opener(opener)))
    }
    positioned.sortWith(compareBy<PositionedBlock> { it.position }.thenBy { it.order })
    var blocks = positioned.map { it.block }

    var clipStart: Int? = null
    var finalOpeners = effectiveOpeners
    if (clipToAlKahfOpening && page == AlKahfEngine.FIRST_PAGE && !failed) {
        val opener18 = effectiveOpeners.firstOrNull { it.surah == 18 }
        val startIndex = blocks.indexOfFirst {
            it is PageBlock.Opener && it.opener.surah == 18
        }
        if (opener18 != null && startIndex >= 0) {
            blocks = blocks.subList(startIndex, blocks.size).toList()
            finalOpeners = listOf(opener18)
            clipStart = opener18.prefixEnd
        }
    }

    return PagePresentation(
        page = page,
        logicalLength = length,
        blocks = blocks,
        openers = finalOpeners,
        clipStart = clipStart,
        legacyFallback = failed,
    )
}

/** True when a page needs the verified page-1 basmalah before it can render openers. */
fun pageNeedsBasmalah(composed: ComposedPageText): Boolean = hasSurahOpening(composed)

/**
 * Matches the verified basmalah prefix at the start of ayah 1 and returns the
 * exclusive end of the prefix plus its single separator space, or null.
 *
 * Exact verbatim matches are the rule. Two verified Uthmani assets (95:1 and
 * 97:1 in the historical Tanzil source carried an extra shadda on the first
 * letter; only extra U+0651 marks were accepted there and the opener
 * keeps the source substring verbatim. No letter, vowel or mark is ever
 * dropped or substituted; anything else fails closed.
 */
private fun matchVerifiedBasmalahPrefix(
    text: String,
    start: Int,
    basmalah: String,
): Int? {
    if (start < 0 || start > text.length) return null
    if (text.startsWith(basmalah, startIndex = start)) {
        val end = start + basmalah.length
        return if (end < text.length && text[end] == ' ') end + 1 else null
    }
    var source = start
    var target = 0
    while (source < text.length && target < basmalah.length) {
        val sourceChar = text[source]
        val targetChar = basmalah[target]
        if (sourceChar == targetChar) {
            source++
            target++
        } else if (sourceChar == '\u0651') {
            source++
        } else {
            return null
        }
    }
    if (target != basmalah.length) return null
    while (source < text.length && text[source] == '\u0651') source++
    return if (source < text.length && text[source] == ' ') source + 1 else null
}

private fun buildPresentationBody(
    index: Int,
    a: Int,
    b: Int,
    composed: ComposedPageText,
    tighten: Boolean,
): PresentationBody {
    val text = composed.text
    val markers = composed.markers
        .filter { it.start >= a && it.end <= b }
        .sortedBy { it.start }
    if (!tighten) {
        val raw = text.substring(a, b)
        val displayToLogical = IntArray(raw.length + 1) { a + it }
        val logicalToDisplay = IntArray(b - a + 1) { it }
        val displayMarkers = markers.map {
            DisplayMarkerSpan(
                surah = it.surah,
                ayah = it.ayah,
                start = it.start - a,
                end = it.end - a,
                logicalStart = it.start,
                logicalEnd = it.end,
                logicalTextStart = it.textStart,
            )
        }
        return PresentationBody(
            index = index,
            logicalStart = a,
            logicalEnd = b,
            displayText = raw,
            a11yText = raw,
            markers = displayMarkers,
            displayToLogicalMap = displayToLogical,
            logicalToDisplayMap = logicalToDisplay,
        )
    }

    val rangeLength = b - a
    val charDisplay = IntArray(rangeLength) { -1 }
    val display = StringBuilder()
    val displayLogical = ArrayList<Int>(rangeLength)

    fun appendLogical(from: Int, to: Int) {
        var i = from
        while (i < to) {
            val displayIndex = display.length
            display.append(text[i])
            displayLogical.add(i)
            charDisplay[i - a] = displayIndex
            i++
        }
    }

    fun appendInserted(value: Char, logicalIndex: Int) {
        display.append(value)
        displayLogical.add(logicalIndex)
    }

    val displayMarkers = ArrayList<DisplayMarkerSpan>()
    val sajdaSpans = ArrayList<DisplaySajdaSpan>()
    var cursor = a
    for (marker in markers) {
        val markerStart = marker.start.coerceIn(a, b)
        val markerEnd = marker.end.coerceIn(markerStart, b)
        // Display-only gap policy: keep the marker attached to its ayah's last
        // word (no space before), but preserve normal spacing after it so the
        // line breaker has a proper break opportunity after the marker and no
        // oversized glued tokens form. The logical string above is never edited.
        var beforeEnd = markerStart
        while (beforeEnd > cursor && text[beforeEnd - 1].isWhitespace()) beforeEnd--
        val isSajda = SajdaAyahs.isSajda(marker.surah, marker.ayah)
        if (beforeEnd > cursor) appendLogical(cursor, beforeEnd)
        if (isSajda) {
            // Uthmani already carries the frozen U+06E9 before its marker; keep
            // it and add only the label. Indo-Pak has no sign in the source, so
            // both the sign and the label are presentation-only insertions.
            val hasExistingSign = beforeEnd > cursor &&
                text[beforeEnd - 1] == SajdaAyahs.SIGN[0]
            val signStart: Int
            val signEnd: Int
            if (hasExistingSign) {
                val signDisplay = charDisplay[beforeEnd - 1 - a]
                signStart = signDisplay
                signEnd = signDisplay + 1
                if (beforeEnd < markerStart) {
                    appendLogical(beforeEnd, beforeEnd + 1)
                } else {
                    appendInserted(' ', markerStart)
                }
            } else {
                if (beforeEnd < markerStart) {
                    appendLogical(beforeEnd, beforeEnd + 1)
                } else {
                    appendInserted(' ', markerStart)
                }
                signStart = display.length
                appendInserted(SajdaAyahs.SIGN[0], markerStart)
                signEnd = display.length
                appendInserted(' ', markerStart)
            }
            val labelStart = display.length
            SajdaAyahs.LABEL.forEach { appendInserted(it, markerStart) }
            val labelEnd = display.length
            sajdaSpans.add(
                DisplaySajdaSpan(
                    surah = marker.surah,
                    ayah = marker.ayah,
                    signStart = signStart,
                    signEnd = signEnd,
                    labelStart = labelStart,
                    labelEnd = labelEnd,
                )
            )
        }
        val displayStart = display.length
        if (markerEnd > markerStart) appendLogical(markerStart, markerEnd)
        val displayEnd = display.length
        if (displayEnd > displayStart) {
            displayMarkers.add(
                DisplayMarkerSpan(
                    surah = marker.surah,
                    ayah = marker.ayah,
                    start = displayStart,
                    end = displayEnd,
                    logicalStart = markerStart,
                    logicalEnd = markerEnd,
                    logicalTextStart = marker.textStart,
                )
            )
        }
        cursor = markerEnd
    }
    var tailEnd = b
    while (tailEnd > cursor && text[tailEnd - 1].isWhitespace()) tailEnd--
    var tailStart = cursor
    if (display.isEmpty()) {
        while (tailStart < tailEnd && text[tailStart].isWhitespace()) tailStart++
    }
    if (tailEnd > tailStart) appendLogical(tailStart, tailEnd)

    val displayText = display.toString()
    val displayToLogical = IntArray(displayText.length + 1)
    for (i in displayText.indices) displayToLogical[i] = displayLogical[i]
    displayToLogical[displayText.length] = b
    val logicalToDisplay = IntArray(rangeLength + 1)
    logicalToDisplay[rangeLength] = displayText.length
    for (i in rangeLength - 1 downTo 0) {
        val displayIndex = charDisplay[i]
        logicalToDisplay[i] = if (displayIndex >= 0) displayIndex else logicalToDisplay[i + 1]
    }
    return PresentationBody(
        index = index,
        logicalStart = a,
        logicalEnd = b,
        displayText = displayText,
        a11yText = buildSajdaA11yText(text, a, b, markers),
        markers = displayMarkers,
        sajdaSpans = sajdaSpans,
        displayToLogicalMap = displayToLogical,
        logicalToDisplayMap = logicalToDisplay,
    )
}

private fun buildSajdaA11yText(
    text: String,
    a: Int,
    b: Int,
    markers: List<AyahMarkerSpan>,
): String {
    val sajdaMarkers = markers.filter {
        SajdaAyahs.isSajda(it.surah, it.ayah) && it.start >= a && it.end <= b
    }
    if (sajdaMarkers.isEmpty()) return text.substring(a, b).trim()
    val base = StringBuilder(text.substring(a, b))
    sajdaMarkers.sortedByDescending { it.start }.forEach { marker ->
        val markerStart = (marker.start - a).coerceIn(0, base.length)
        var whitespaceStart = markerStart
        while (whitespaceStart > 0 && base[whitespaceStart - 1].isWhitespace()) {
            whitespaceStart--
        }
        val hasSign = whitespaceStart > 0 &&
            base[whitespaceStart - 1] == SajdaAyahs.SIGN[0]
        val replacement = if (hasSign) {
            " ${SajdaAyahs.LABEL}"
        } else {
            " ${SajdaAyahs.SIGN} ${SajdaAyahs.LABEL}"
        }
        base.replace(whitespaceStart, markerStart, replacement)
    }
    return base.toString().trim()
}
