package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AyahEnd
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.PageBlock
import io.github.hammer1900.shabgah.domain.PagePresentation
import io.github.hammer1900.shabgah.domain.PresentationAnchor
import io.github.hammer1900.shabgah.domain.PresentationBody
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.SurahPages
import io.github.hammer1900.shabgah.domain.buildPagePresentation
import io.github.hammer1900.shabgah.domain.composePagePresentation
import io.github.hammer1900.shabgah.domain.composePageText
import io.github.hammer1900.shabgah.domain.pageNeedsBasmalah
import io.github.hammer1900.shabgah.domain.surahNumberAtOffset
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PagePresentationTest {
    private val assets: Map<QuranScript, List<PageAsset>> by lazy {
        QuranScript.entries.associateWith { script ->
            (1..JuzPages.PAGE_COUNT).map { page ->
                PageAsset.parse(assetFile(script, page).readText(), script)
            }
        }
    }

    private fun assetFile(script: QuranScript, page: Int): File {
        val relative = "src/main/assets/quran/${script.assetDir}/pages/%03d.json".format(page)
        val fromModule = File(relative)
        return if (fromModule.exists()) fromModule else File("app/$relative")
    }

    private fun basmalah(script: QuranScript): String =
        assets.getValue(script)[0].basmalah()!!

    private fun mainPresentation(script: QuranScript, page: Int): PagePresentation {
        val asset = assets.getValue(script)[page - 1]
        return composePagePresentation(page, asset.compose(), basmalah(script), alKahfTrack = false)
    }

    private fun PagePresentation.markers(): List<Pair<Int, Int>> =
        blocks.filterIsInstance<PageBlock.Body>()
            .flatMap { body -> body.body.markers.map { it.surah to it.ayah } }

    @Test
    fun `logical composition stays byte identical for all pages both scripts`() {
        val expected = mapOf(
            QuranScript.UTHMANI to "46d9c0ea5890c14cdb1a8dc44bfe3b1f291604f4995ef952ace6241453336106",
            QuranScript.INDOPAK to "7658316197e142b235cf0c3932fe6f500157a197e268d2ba636ad524e5b6d028",
        )
        QuranScript.entries.forEach { script ->
            val digest = MessageDigest.getInstance("SHA-256")
            assets.getValue(script).forEach { asset ->
                digest.update(asset.compose().text.toByteArray(Charsets.UTF_8))
            }
            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            assertEquals("$script logical composed sha256", expected.getValue(script), hex)
        }
    }

    @Test
    fun `surah openers match the verified census and negatives in both scripts`() {
        val multiPages = setOf(587, 591, 595, 596, 597, 598, 599, 600, 601, 602, 603, 604)
        QuranScript.entries.forEach { script ->
            val expectedBasmalah = basmalah(script)
            var openerCount = 0
            var pageTop = 0
            var midPage = 0
            var lineZeroEnds = 0
            val pagesWithOpeners = LinkedHashMap<Int, Int>()
            val bodyBasmalahOccurrences = IntArray(1)
            val visibleBasmalahOccurrences = IntArray(1)

            for (page in 1..JuzPages.PAGE_COUNT) {
                val asset = assets.getValue(script)[page - 1]
                val composed = asset.compose()
                val presentation = composePagePresentation(page, composed, expectedBasmalah, false)
                assertFalse("$script p$page legacy fallback", presentation.legacyFallback)
                pagesWithOpeners[page] = presentation.openers.size
                openerCount += presentation.openers.size
                presentation.openers.forEach { opener ->
                    if (opener.prefixStart == 0) {
                        pageTop++
                    } else {
                        midPage++
                    }
                    assertTrue(
                        "$script p$page ${opener.surah}:1 opener text",
                        matchesVerifiedBasmalah(opener.basmalah, expectedBasmalah),
                    )
                    assertEquals(
                        opener.basmalah + " ",
                        composed.text.substring(opener.prefixStart, opener.prefixEnd),
                    )
                    val marker = composed.markerFor(opener.surah, 1)
                    assertNotNull("$script p$page ${opener.surah}:1 marker", marker)
                    assertEquals(opener.prefixStart, marker!!.textStart)
                    val ayahEnd = asset.ayahEnds.first { it.surah == opener.surah && it.ayah == 1 }
                    if (ayahEnd.line == 0) lineZeroEnds++
                }
                assertEquals(asset.ayahCount, presentation.markers().size)

                val bodies = presentation.blocks.filterIsInstance<PageBlock.Body>().map { it.body }
                bodies.forEach { body ->
                    bodyBasmalahOccurrences[0] += countOccurrences(body.a11yText, expectedBasmalah)
                }
                visibleBasmalahOccurrences[0] += presentation.openers.size
                bodies.forEach { body ->
                    visibleBasmalahOccurrences[0] += countOccurrences(body.displayText, expectedBasmalah)
                }
            }

            assertEquals("$script openers", 112, openerCount)
            assertEquals("$script page-top openers", 54, pageTop)
            assertEquals("$script mid-page openers", 58, midPage)
            assertEquals(
                "$script line0 ayah-1 ends",
                35,
                lineZeroEnds,
            )
            assertEquals(
                multiPages,
                pagesWithOpeners.filter { it.value > 1 }.keys,
            )
            assertEquals(3, pagesWithOpeners.getValue(601))
            assertEquals(3, pagesWithOpeners.getValue(602))
            assertEquals(3, pagesWithOpeners.getValue(603))
            assertEquals(3, pagesWithOpeners.getValue(604))
            assertEquals(0, pagesWithOpeners.getValue(1))
            assertTrue(pagesWithOpeners.values.none { it > 3 })

            // 112 openers + Al-Fatiha 1:1 + 27:30 in-text = 114 visible and 114 a11y occurrences.
            assertEquals(114, visibleBasmalahOccurrences[0])
            assertEquals(114, bodyBasmalahOccurrences[0] + openerCount)
            // Only the two legitimate body occurrences remain in body text (1:1 and 27:30).
            assertEquals(2, bodyBasmalahOccurrences[0])

            val p502 = mainPresentation(script, 502)
            val p502Blocks = p502.blocks
            val opener46Index = p502Blocks.indexOfFirst {
                it is PageBlock.Opener && it.opener.surah == 46
            }
            assertTrue(opener46Index >= 2)
            assertTrue(p502Blocks[opener46Index - 1] is PageBlock.JuzHeader)
            assertEquals(26, (p502Blocks[opener46Index - 1] as PageBlock.JuzHeader).juz)
            val before502 = p502Blocks[opener46Index - 2] as PageBlock.Body
            assertTrue(before502.body.markers.any { it.surah == 45 && it.ayah == 37 })
            val after502 = p502Blocks[opener46Index + 1] as PageBlock.Body
            assertTrue(after502.body.markers.any { it.surah == 46 && it.ayah == 1 })

            val p582 = mainPresentation(script, 582)
            assertTrue(p582.blocks[0] is PageBlock.JuzHeader)
            assertEquals(30, (p582.blocks[0] as PageBlock.JuzHeader).juz)
            assertTrue(p582.blocks[1] is PageBlock.Opener)
            assertEquals(78, (p582.blocks[1] as PageBlock.Opener).opener.surah)
        }
    }

    @Test
    fun `display tightening maps every marker and character back to the frozen logical text`() {
        QuranScript.entries.forEach { script ->
            for (page in 1..JuzPages.PAGE_COUNT) {
                val asset = assets.getValue(script)[page - 1]
                val composed = asset.compose()
                val presentation = mainPresentation(script, page)
                presentation.blocks.filterIsInstance<PageBlock.Body>().forEach { block ->
                    val body = block.body
                    val display = body.displayText
                    assertEquals(display.trim(), display)
                    assertFalse("$script p$page double space", display.contains("  "))
                    assertTrue(display.isNotEmpty())
                    body.markers.forEach { marker ->
                        assertTrue(marker.start in 0 until marker.end)
                        assertTrue(marker.end <= display.length)
                        assertEquals(
                            composed.text.substring(marker.logicalStart, marker.logicalEnd),
                            display.substring(marker.start, marker.end),
                        )
                        if (marker.start > 0) {
                            assertFalse(
                                "$script p$page marker ${marker.surah}:${marker.ayah} at ${marker.start} display=${display.substring((marker.start - 4).coerceAtLeast(0), (marker.start + 4).coerceAtMost(display.length))}",
                                display[marker.start - 1].isWhitespace(),
                            )
                        }
                        if (marker.end < display.length) {
                            assertTrue(
                                "$script p$page marker ${marker.surah}:${marker.ayah} must be followed by its stored space",
                                display[marker.end] == ' ',
                            )
                        }
                    }
                    for (displayOffset in display.indices) {
                        if (body.sajdaSpans.any { displayOffset in it.signStart until it.labelEnd }) {
                            continue
                        }
                        val logical = body.displayToLogical(displayOffset)
                        assertTrue(logical in body.logicalStart until body.logicalEnd)
                        assertEquals(displayOffset, body.logicalToDisplayAnchor(logical))
                    }
                    assertEquals(body.logicalEnd, body.displayToLogical(display.length))
                    var previous = -1
                    for (logical in body.logicalStart..body.logicalEnd) {
                        val anchor = body.logicalToDisplayAnchor(logical)
                        assertTrue(anchor in 0..display.length)
                        assertTrue(anchor >= previous)
                        previous = anchor
                    }
                }
            }
        }
    }

    @Test
    fun `opener and al kahf anchors preserve restore semantics`() {
        QuranScript.entries.forEach { script ->
            for (page in 1..JuzPages.PAGE_COUNT) {
                val presentation = mainPresentation(script, page)
                presentation.openers.forEach { opener ->
                    val marker = assets.getValue(script)[page - 1].compose()
                        .markerFor(opener.surah, 1)!!
                    assertEquals("$script p$page textStart", opener.prefixStart, marker.textStart)
                    val anchorStart = presentation.anchorForLogical(opener.prefixStart)
                    if (opener.prefixStart == 0) {
                        assertEquals(PresentationAnchor.PageTop, anchorStart)
                    } else {
                        assertTrue("$script p$page opener anchor $anchorStart", anchorStart is PresentationAnchor.OpenerTop)
                    }
                    val inside = presentation.anchorForLogical(opener.prefixStart + 1)
                    if (opener.prefixStart + 1 < opener.prefixEnd) {
                        assertTrue("$script p$page inside prefix $inside", inside is PresentationAnchor.OpenerTop)
                    }
                    val bodyAfter = presentation.anchorForLogical(opener.prefixEnd)
                    assertTrue("$script p$page body start $bodyAfter", bodyAfter is PresentationAnchor.BodyOffset)
                    assertEquals(opener.prefixEnd, (bodyAfter as PresentationAnchor.BodyOffset).body.logicalStart)
                    assertEquals(0, bodyAfter.displayOffset)
                }
            }

            val page1 = mainPresentation(script, 1)
            assertTrue(page1.openers.isEmpty())
            assertEquals(0, page1.blocks.count { it is PageBlock.Opener })
            val p1Markers = page1.markers()
            assertTrue(p1Markers.contains(1 to 1))
            assertTrue(pageNeedsBasmalah(assets.getValue(script)[1].compose()))

            // Surah 9 and surah 1 never get openers; 27:30 remains in the body.
            for (page in 1..JuzPages.PAGE_COUNT) {
                val presentation = mainPresentation(script, page)
                assertTrue(presentation.openers.none { it.surah == 1 || it.surah == 9 })
            }
            val surah27Pages = (1..JuzPages.PAGE_COUNT).filter { page ->
                mainPresentation(script, page).openers.any { it.surah == 27 }
            }
            assertEquals(1, surah27Pages.size)
            assertEquals(27, mainPresentation(script, surah27Pages[0]).openerForSurah(27)?.surah)

            // Main p293 keeps Al-Isra tail -> opener -> Al-Kahf 18:1.
            val main293 = mainPresentation(script, 293)
            assertNull(main293.clipStart)
            val mainOpener18 = main293.blocks.indexOfFirst {
                it is PageBlock.Opener && it.opener.surah == 18
            }
            assertTrue(mainOpener18 > 0)
            val mainBefore = main293.blocks.subList(0, mainOpener18).filterIsInstance<PageBlock.Body>().flatMap { it.body.markers }
            assertTrue(mainBefore.any { it.surah == 17 && it.ayah == 111 })
            val mainAfter = main293.blocks.subList(mainOpener18 + 1, main293.blocks.size)
                .filterIsInstance<PageBlock.Body>().flatMap { it.body.markers }
            assertTrue(mainAfter.any { it.surah == 18 && it.ayah == 1 })
            assertTrue(main293.anchorForLogical(main293.openerForSurah(18)!!.prefixStart) is PresentationAnchor.OpenerTop)

            // Al-Kahf track p293 clips the tail and keeps clipStart at the ayah-1 body start.
            val composed293 = assets.getValue(script)[292].compose()
            val kahf293 = composePagePresentation(293, composed293, basmalah(script), alKahfTrack = true)
            assertFalse(kahf293.legacyFallback)
            val opener18 = kahf293.openerForSurah(18)
            assertNotNull(opener18)
            assertEquals(opener18!!.prefixEnd, kahf293.clipStart)
            assertEquals(1, kahf293.openers.size)
            assertTrue(kahf293.blocks.first() is PageBlock.Opener)
            val kahfMarkers = kahf293.markers()
            assertTrue(kahfMarkers.isNotEmpty())
            assertTrue(kahfMarkers.first() == (18 to 1))
            assertTrue(kahfMarkers.none { it.first == 17 })
            assertTrue(kahf293.anchorForLogical(0) is PresentationAnchor.OpenerTop)
            assertTrue(kahf293.anchorForLogical(kahf293.clipStart!!) is PresentationAnchor.OpenerTop)
            val afterClip = kahf293.anchorForLogical(kahf293.clipStart!! + 1)
            assertTrue(afterClip is PresentationAnchor.BodyOffset)
            assertTrue((afterClip as PresentationAnchor.BodyOffset).body.markers.any { it.surah == 18 && it.ayah == 1 })
            assertTrue(kahf293.anchorForLogical(composed293.markerFor(18, 1)!!.textStart) is PresentationAnchor.OpenerTop)
        }
    }

    @Test
    fun `opener mismatch fails closed to legacy inline body`() {
        QuranScript.entries.forEach { script ->
            val asset = assets.getValue(script)[1] // page 2
            val composed = asset.compose()
            val failed = buildPagePresentation(
                page = 2,
                composed = composed,
                basmalah = "WRONG BASMALAH",
                topJuz = null,
                midJuz = null,
                clipToAlKahfOpening = false,
            )
            assertTrue(failed.legacyFallback)
            assertTrue(failed.openers.isEmpty())
            assertTrue(failed.blocks.none { it is PageBlock.Opener })
            val body = failed.blocks.filterIsInstance<PageBlock.Body>().single().body
            assertEquals(composed.text, body.displayText)
            assertEquals(composed.text, body.a11yText)
            body.markers.forEach { marker ->
                assertEquals(marker.logicalStart, marker.start)
            }
            assertEquals(0, body.displayToLogical(0))
            assertEquals(body.logicalEnd, body.displayToLogical(body.displayText.length))
        }
    }

    @Test
    fun `synthetic marker tightening keeps logical text as a11y string and maps deleted spaces`() {
        val composed = composePageText(
            lines = listOf("one two three", "four"),
            ayahEnds = listOf(
                AyahEnd(1, 1, 0, 7),
                AyahEnd(1, 2, 1, 4),
            ),
            marker = { s, a -> "<$s:$a>" },
        )
        assertEquals("one two <1:1> three four <1:2>", composed.text)
        val presentation = buildPagePresentation(
            page = 1,
            composed = composed,
            basmalah = null,
            topJuz = null,
            midJuz = null,
            clipToAlKahfOpening = false,
        )
        val body = presentation.blocks.filterIsInstance<PageBlock.Body>().single().body
        assertEquals("one two<1:1> three four<1:2>", body.displayText)
        assertEquals("one two <1:1> three four <1:2>", body.a11yText)
        assertEquals(2, body.markers.size)
        val firstMarker = body.markers[0]
        assertEquals("one two", body.displayText.substring(0, firstMarker.start))
        assertEquals("<1:1>", body.displayText.substring(firstMarker.start, firstMarker.end))
        assertEquals(" three four", body.displayText.substring(firstMarker.end, body.markers[1].start))
        // Deleted space before the marker maps forward to the next visible char.
        val insertedBeforeMarker = composed.text.indexOf(" <1:1>")
        assertEquals(firstMarker.start, body.logicalToDisplayAnchor(insertedBeforeMarker))
        // The stored space after the marker stays visible for line breaking.
        val storedAfterMarker = firstMarker.logicalEnd
        assertEquals(' ', composed.text[storedAfterMarker])
        assertEquals(firstMarker.end, body.logicalToDisplayAnchor(storedAfterMarker))
        assertEquals(storedAfterMarker, body.displayToLogical(firstMarker.end))
        assertEquals('t', composed.text[body.displayToLogical(firstMarker.end + 1)])
    }

    @Test
    fun `mid page juz splits survive with multiple openers and ordered blocks`() {
        QuranScript.entries.forEach { script ->
            listOf(62, 121, 201).forEach { page ->
                val presentation = mainPresentation(script, page)
                assertEquals(1, presentation.blocks.count { it is PageBlock.JuzHeader })
                assertEquals(2, presentation.blocks.count { it is PageBlock.Body })
                val headerIndex = presentation.blocks.indexOfFirst { it is PageBlock.JuzHeader }
                assertTrue(headerIndex == 1)
            }
            // Pages 601-604 each carry three opener blocks interleaved with body blocks.
            for (page in 601..604) {
                val presentation = mainPresentation(script, page)
                assertEquals(3, presentation.openers.size)
                assertEquals(3, presentation.blocks.count { it is PageBlock.Opener })
                assertTrue(presentation.blocks.count { it is PageBlock.Body } >= 3)
                presentation.blocks.forEachIndexed { index, block ->
                    if (block is PageBlock.Opener && index > 0) {
                        val previous = presentation.blocks[index - 1]
                        assertTrue(
                            "$script p$page opener $index previous=$previous",
                            previous is PageBlock.Body || previous is PageBlock.JuzHeader,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `top line surah resolver follows opener and juz ownership in both scripts`() {
        QuranScript.entries.forEach { script ->
            val bas = basmalah(script)

            val p106 = mainPresentation(script, 106)
            val opener5 = p106.openerForSurah(5)!!
            assertEquals(4, p106.surahNumberAtOffset(0))
            assertEquals(4, p106.surahNumberAtOffset(opener5.prefixStart - 1))
            assertEquals(5, p106.surahNumberAtOffset(opener5.prefixStart))
            assertEquals(5, p106.surahNumberAtOffset(opener5.bodyStart))
            assertEquals(5, p106.surahNumberAtOffset(p106.logicalLength))

            val p127 = mainPresentation(script, 127)
            assertEquals(5, p127.surahNumberAtOffset(0))
            assertEquals(5, p127.surahNumberAtOffset(p127.logicalLength))
            val p128 = mainPresentation(script, 128)
            assertEquals(listOf(6), p128.openers.map { it.surah })
            assertEquals(6, p128.surahNumberAtOffset(0))
            assertEquals(6, p128.surahNumberAtOffset(p128.logicalLength))

            val p293 = mainPresentation(script, 293)
            val opener18 = p293.openerForSurah(18)!!
            assertEquals(17, p293.surahNumberAtOffset(0))
            assertEquals(17, p293.surahNumberAtOffset(opener18.prefixStart - 1))
            assertEquals(18, p293.surahNumberAtOffset(opener18.prefixStart))
            assertEquals(18, p293.surahNumberAtOffset(p293.logicalLength))
            val alKahfClip = composePagePresentation(
                page = 293,
                composed = assets.getValue(script)[292].compose(),
                basmalah = bas,
                alKahfTrack = true,
            )
            assertEquals(18, alKahfClip.surahNumberAtOffset(0))
            assertEquals(18, alKahfClip.surahNumberAtOffset(opener18.prefixStart))
            assertEquals(18, alKahfClip.surahNumberAtOffset(alKahfClip.logicalLength))

            val p304 = mainPresentation(script, 304)
            assertEquals(18, p304.surahNumberAtOffset(0))
            assertEquals(18, p304.surahNumberAtOffset(p304.logicalLength))

            val p502 = mainPresentation(script, 502)
            val opener46 = p502.openerForSurah(46)!!
            assertEquals(45, p502.surahNumberAtOffset(0))
            assertEquals(45, p502.surahNumberAtOffset(opener46.prefixStart - 1))
            assertEquals(46, p502.surahNumberAtOffset(opener46.prefixStart))
            assertEquals(46, p502.surahNumberAtOffset(p502.logicalLength))

            val p582 = mainPresentation(script, 582)
            assertEquals(78, p582.surahNumberAtOffset(0))

            val p596 = mainPresentation(script, 596)
            assertEquals(92, p596.surahNumberAtOffset(0))
            val opener93 = p596.openerForSurah(93)!!
            assertEquals(92, p596.surahNumberAtOffset(opener93.prefixStart - 1))
            assertEquals(93, p596.surahNumberAtOffset(opener93.prefixStart))
            val opener94 = p596.openerForSurah(94)!!
            assertEquals(93, p596.surahNumberAtOffset(opener94.prefixStart - 1))
            assertEquals(94, p596.surahNumberAtOffset(opener94.prefixStart))
            assertEquals(94, p596.surahNumberAtOffset(p596.logicalLength))

            val p604 = mainPresentation(script, 604)
            assertEquals(112, p604.surahNumberAtOffset(0))
            for (surah in listOf(112, 113, 114)) {
                val opener = p604.openerForSurah(surah)!!
                assertEquals(surah, p604.surahNumberAtOffset(opener.prefixStart))
            }
            assertEquals(114, p604.surahNumberAtOffset(p604.logicalLength))

            assertEquals(1, mainPresentation(script, 1).surahNumberAtOffset(0))
        }
    }

    @Test
    fun `every verified page resolves a valid surah across its logical range`() {
        QuranScript.entries.forEach { script ->
            val bas = basmalah(script)
            for (page in 1..JuzPages.PAGE_COUNT) {
                val presentation = composePagePresentation(
                    page = page,
                    composed = assets.getValue(script)[page - 1].compose(),
                    basmalah = bas,
                    alKahfTrack = false,
                )
                val numbers = SurahPages.numbersForPage(page)
                assertEquals("$script p$page first surah", numbers.first(), presentation.surahNumberAtOffset(0))
                assertEquals(
                    "$script p$page last surah",
                    numbers.last(),
                    presentation.surahNumberAtOffset(presentation.logicalLength),
                )
                presentation.openers.forEach { opener ->
                    assertEquals(
                        "$script p$page opener ${opener.surah}",
                        opener.surah,
                        presentation.surahNumberAtOffset(opener.prefixStart),
                    )
                }
                for (offset in 0..presentation.logicalLength) {
                    val surah = presentation.surahNumberAtOffset(offset)
                    assertNotNull("$script p$page offset $offset", surah)
                    assertTrue("$script p$page offset $offset", surah!! in 1..114)
                }
            }
        }
    }

    private fun countOccurrences(text: String, needle: String): Int {
        if (needle.isEmpty()) return 0
        var count = 0
        var index = text.indexOf(needle)
        while (index >= 0) {
            count++
            index = text.indexOf(needle, index + needle.length)
        }
        return count
    }

    private fun matchesVerifiedBasmalah(candidate: String, expected: String): Boolean {
        if (candidate == expected) return true
        var source = 0
        var target = 0
        while (source < candidate.length && target < expected.length) {
            if (candidate[source] == expected[target]) {
                source++
                target++
            } else if (candidate[source] == '\u0651') {
                source++
            } else {
                return false
            }
        }
        if (target != expected.length) return false
        while (source < candidate.length && candidate[source] == '\u0651') source++
        return source == candidate.length
    }
}
