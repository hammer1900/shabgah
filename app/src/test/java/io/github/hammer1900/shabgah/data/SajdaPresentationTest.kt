package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.PageBlock
import io.github.hammer1900.shabgah.domain.PagePresentation
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.SajdaAyahs
import io.github.hammer1900.shabgah.domain.composePagePresentation
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SajdaPresentationTest {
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

    @Test
    fun `sajda list matches frozen Uthmani signs and Indo-Pak source has none`() {
        assertEquals(15, SajdaAyahs.keys.size)

        val uthmaniSigns = LinkedHashSet<Pair<Int, Int>>()
        var uthmaniSignCount = 0
        var indoPakSignCount = 0
        QuranScript.entries.forEach { script ->
            val markers = LinkedHashSet<Pair<Int, Int>>()
            assets.getValue(script).forEach { asset ->
                val composed = asset.compose()
                val signCount = composed.text.count { it == '\u06E9' }
                if (script == QuranScript.UTHMANI) uthmaniSignCount += signCount
                else indoPakSignCount += signCount
                composed.markers.forEach { marker ->
                    if (SajdaAyahs.isSajda(marker.surah, marker.ayah)) {
                        markers.add(marker.surah to marker.ayah)
                    }
                    var before = marker.start
                    while (before > 0 && composed.text[before - 1].isWhitespace()) before--
                    if (before > 0 && composed.text[before - 1] == '\u06E9') {
                        if (script == QuranScript.UTHMANI) {
                            uthmaniSigns.add(marker.surah to marker.ayah)
                        }
                    }
                }
            }
            assertEquals("$script sajda keys", SajdaAyahs.keys, markers)
        }
        assertEquals(15, uthmaniSignCount)
        assertEquals(SajdaAyahs.keys, uthmaniSigns)
        assertEquals(0, indoPakSignCount)
    }

    @Test
    fun `all 15 sajda ayat display sign then label before their marker in both scripts`() {
        QuranScript.entries.forEach { script ->
            val seen = LinkedHashSet<Pair<Int, Int>>()
            var spanCount = 0
            for (page in 1..JuzPages.PAGE_COUNT) {
                val presentation = mainPresentation(script, page)
                presentation.blocks.filterIsInstance<PageBlock.Body>().forEach { block ->
                    val body = block.body
                    body.sajdaSpans.forEach { span ->
                        spanCount++
                        seen.add(span.surah to span.ayah)
                        val marker = body.markers.firstOrNull {
                            it.surah == span.surah && it.ayah == span.ayah
                        }
                        assertTrue("$script ${span.surah}:${span.ayah} marker", marker != null)
                        marker!!
                        assertTrue(span.signStart >= 0)
                        assertTrue(span.signStart < span.signEnd)
                        assertTrue(span.signEnd < span.labelStart)
                        assertTrue(span.labelStart < span.labelEnd)
                        assertEquals(
                            "$script ${span.surah}:${span.ayah} label abuts marker",
                            marker.start,
                            span.labelEnd,
                        )
                        assertEquals(
                            SajdaAyahs.SIGN,
                            body.displayText.substring(span.signStart, span.signEnd),
                        )
                        assertEquals(
                            SajdaAyahs.LABEL,
                            body.displayText.substring(span.labelStart, span.labelEnd),
                        )
                        assertTrue("$script ${span.surah}:${span.ayah} sign has content before it", span.signStart > 0)
                        if (script == QuranScript.INDOPAK) {
                            assertTrue(
                                "${span.surah}:${span.ayah} space before inserted sign",
                                body.displayText[span.signStart - 1] == ' ',
                            )
                        }
                        assertTrue(
                            "$script ${span.surah}:${span.ayah} space between sign and label",
                            body.displayText[span.signEnd] == ' ',
                        )
                        assertFalse(
                            "$script ${span.surah}:${span.ayah} double space",
                            body.displayText.contains("  "),
                        )
                    }
                    assertEquals(
                        "$script p$page sajda spans match sajda markers",
                        body.markers.count { SajdaAyahs.isSajda(it.surah, it.ayah) },
                        body.sajdaSpans.size,
                    )
                }
            }
            assertEquals("$script sajda span count", 15, spanCount)
            assertEquals("$script sajda keys", SajdaAyahs.keys, seen)
        }

        // Hand-written snippets for 96:19.
        val indoPak = findSajdaSnippet(QuranScript.INDOPAK, 96, 19)
        assertEquals("۩ سجدة١٩", indoPak)
        val uthmani = findSajdaSnippet(QuranScript.UTHMANI, 96, 19)
        assertEquals("۩ سجدة١٩", uthmani)
    }

    @Test
    fun `sajda offsets map inserted sign and label back to the owning ayah`() {
        QuranScript.entries.forEach { script ->
            for (page in 1..JuzPages.PAGE_COUNT) {
                mainPresentation(script, page).blocks.filterIsInstance<PageBlock.Body>().forEach { block ->
                    val body = block.body
                    body.sajdaSpans.forEach { span ->
                        val marker = body.markers.first {
                            it.surah == span.surah && it.ayah == span.ayah
                        }
                        val target = marker.logicalStart
                        assertEquals(
                            "$script ${span.surah}:${span.ayah} marker anchor",
                            marker.start,
                            body.logicalToDisplayAnchor(target),
                        )
                        for (offset in span.labelStart until span.labelEnd) {
                            assertEquals(
                                "$script ${span.surah}:${span.ayah} label maps to marker start",
                                target,
                                body.displayToLogical(offset),
                            )
                        }
                        if (script == QuranScript.INDOPAK) {
                            for (offset in span.signStart until span.signEnd) {
                                assertEquals(
                                    "${span.surah}:${span.ayah} inserted sign maps to marker start",
                                    target,
                                    body.displayToLogical(offset),
                                )
                            }
                        } else {
                            val signLogical = body.displayToLogical(span.signStart)
                            assertTrue(signLogical in body.logicalStart until target)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `a11y text carries the sign and label for sajda bodies`() {
        QuranScript.entries.forEach { script ->
            var count = 0
            for (page in 1..JuzPages.PAGE_COUNT) {
                mainPresentation(script, page).blocks.filterIsInstance<PageBlock.Body>().forEach { block ->
                    val body = block.body
                    val sajdaCount = body.markers.count { SajdaAyahs.isSajda(it.surah, it.ayah) }
                    val occurrences = countSubstring(body.a11yText, "${SajdaAyahs.SIGN} ${SajdaAyahs.LABEL}")
                    assertEquals("$script p$page a11y sajda tokens", sajdaCount, occurrences)
                    count += occurrences
                }
            }
            assertEquals("$script a11y sajda count", 15, count)
        }
    }

    @Test
    fun `Al-Kahf clip drops 17 109 while main page 293 keeps it`() {
        QuranScript.entries.forEach { script ->
            val composed = assets.getValue(script)[292].compose()
            val main = mainPresentation(script, 293)
            val mainKeys = main.blocks.filterIsInstance<PageBlock.Body>()
                .flatMap { it.body.sajdaSpans.map { span -> span.surah to span.ayah } }
            assertEquals(listOf(17 to 109), mainKeys)

            val kahf = composePagePresentation(293, composed, basmalah(script), alKahfTrack = true)
            val kahfKeys = kahf.blocks.filterIsInstance<PageBlock.Body>()
                .flatMap { it.body.sajdaSpans.map { span -> span.surah to span.ayah } }
            assertTrue("$script Al-Kahf clip must drop 17:109", kahfKeys.isEmpty())
        }
    }

    private fun findSajdaSnippet(script: QuranScript, surah: Int, ayah: Int): String {
        for (page in 1..JuzPages.PAGE_COUNT) {
            val presentation = mainPresentation(script, page)
            presentation.blocks.filterIsInstance<PageBlock.Body>().forEach { block ->
                val body = block.body
                val span = body.sajdaSpans.firstOrNull { it.surah == surah && it.ayah == ayah }
                if (span != null) {
                    val marker = body.markers.first { it.surah == surah && it.ayah == ayah }
                    return body.displayText.substring(span.signStart, marker.end)
                }
            }
        }
        error("missing sajda $surah:$ayah in $script")
    }

    private fun countSubstring(text: String, needle: String): Int {
        var count = 0
        var from = 0
        while (true) {
            val index = text.indexOf(needle, from)
            if (index < 0) return count
            count++
            from = index + needle.length
        }
    }
}
