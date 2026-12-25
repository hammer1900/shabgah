package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.PresentationAnchor
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.SurahPages
import io.github.hammer1900.shabgah.domain.composePagePresentation
import io.github.hammer1900.shabgah.domain.resolveSurahStartFromComposed
import io.github.hammer1900.shabgah.domain.surahNumberAtOffset
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SurahStartTest {
    private fun assetFile(script: QuranScript, page: Int): File {
        val relative = "src/main/assets/quran/${script.assetDir}/pages/%03d.json".format(page)
        val fromModule = File(relative)
        return if (fromModule.exists()) fromModule else File("app/$relative")
    }

    private fun asset(script: QuranScript, page: Int): PageAsset =
        PageAsset.parse(assetFile(script, page).readText(), script)

    private fun basmalah(script: QuranScript): String = asset(script, 1).basmalah()!!

    @Test
    fun `every surah resolves to its ayah one marker on its first page in both scripts`() {
        QuranScript.entries.forEach { script ->
            val expectedBasmalah = basmalah(script)
            SurahPages.spans.forEach { span ->
                val pageAsset = asset(script, span.firstPage)
                val composed = pageAsset.compose()
                val marker = composed.markerFor(span.number, 1)
                assertNotNull("$script surah ${span.number}:1 marker", marker)
                val start = resolveSurahStartFromComposed(span.number, span.firstPage, composed)
                assertEquals("$script surah ${span.number} page", span.firstPage, start.page)
                assertEquals("$script surah ${span.number} offset", marker!!.textStart, start.logicalOffset)
                assertTrue(
                    "$script surah ${span.number} offset in range",
                    start.logicalOffset in 0..composed.text.length,
                )

                val presentation = composePagePresentation(
                    span.firstPage,
                    composed,
                    expectedBasmalah,
                    alKahfTrack = false,
                )
                assertEquals(
                    "$script surah ${span.number} footer resolves back to itself",
                    span.number,
                    presentation.surahNumberAtOffset(start.logicalOffset),
                )
                val anchor = presentation.anchorForLogical(start.logicalOffset)
                assertTrue(
                    "$script surah ${span.number} lands on page top or opener top",
                    anchor == PresentationAnchor.PageTop || anchor is PresentationAnchor.OpenerTop,
                )
            }
        }
    }

    @Test
    fun `shared page anchors are not page top and page top anchors are zero`() {
        val cases = mapOf(
            // surah to expected non-zero offset (script-specific values checked loosely)
            5 to 106,
            18 to 293,
            46 to 502,
            93 to 596,
            94 to 596,
            114 to 604,
        )
        QuranScript.entries.forEach { script ->
            cases.forEach { (surah, page) ->
                val span = SurahPages.spans[surah - 1]
                assertEquals(page, span.firstPage)
                val composed = asset(script, page).compose()
                val start = resolveSurahStartFromComposed(surah, page, composed)
                assertTrue("$script surah $surah mid-page offset", start.logicalOffset > 0)
            }
            listOf(1 to 1, 2 to 2, 9 to 187, 78 to 582).forEach { (surah, page) ->
                val composed = asset(script, page).compose()
                val start = resolveSurahStartFromComposed(surah, page, composed)
                assertEquals("$script surah $surah page", page, start.page)
                assertEquals("$script surah $surah offset", 0, start.logicalOffset)
            }
        }
    }
}
