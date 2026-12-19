package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.PageBlock
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.composePagePresentation
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageAssetTest {

    private fun assetFile(script: QuranScript, page: Int): File {
        val relative = "src/main/assets/quran/${script.assetDir}/pages/%03d.json".format(page)
        val fromModule = File(relative)
        return if (fromModule.exists()) fromModule else File("app/$relative")
    }

    @Test
    fun `basmalah is read verbatim from page one of each script`() {
        QuranScript.entries.forEach { script ->
            val asset = PageAsset.parse(assetFile(script, 1).readText(), script)
            val basmalah = asset.basmalah()
            assertNotNull("$script page 1 basmalah", basmalah)
            assertTrue(basmalah!!.startsWith("بِسْمِ "))
            assertTrue(basmalah.length < 64)
        }
    }

    @Test
    fun `basmalah is null on other pages`() {
        QuranScript.entries.forEach { script ->
            val asset = PageAsset.parse(assetFile(script, 2).readText(), script)
            assertNull(asset.basmalah())
        }
    }

    @Test
    fun `all ayah markers are present in composed text with valid ranges`() {
        QuranScript.entries.forEach { script ->
            var totalMarkers = 0
            var totalAyat = 0
            for (page in 1..JuzPages.PAGE_COUNT) {
                val asset = PageAsset.parse(assetFile(script, page).readText(), script)
                val composed = asset.compose()
                totalMarkers += composed.markers.size
                totalAyat += asset.ayahCount
                assertEquals(asset.ayahCount, composed.markers.size)
                composed.markers.forEach { marker ->
                    assertTrue(marker.start in 0 until marker.end)
                    assertTrue(marker.end <= composed.text.length)
                    assertTrue(marker.textStart in 0..marker.end)
                    assertTrue(marker.end <= composed.text.length)
                }
            }
            assertTrue(totalAyat > 6000)
            assertEquals(totalAyat, totalMarkers)
        }
    }

    @Test
    fun `mid page juz boundaries exist in both script assets`() {
        QuranScript.entries.forEach { script ->
            JuzPages.midPageStarts.forEach { start ->
                val asset = PageAsset.parse(assetFile(script, start.page).readText(), script)
                val composed = asset.compose()
                val previous = composed.markerFor(start.afterSurah, start.afterAyah)
                val target = composed.markerFor(start.startSurah, start.startAyah)
                assertNotNull("$script p${start.page} previous marker", previous)
                assertNotNull("$script p${start.page} start marker", target)
                assertTrue(target!!.start > previous!!.end)
            }
        }
    }

    @Test
    fun `al kahf track opening clips isra tail and starts at 18 1 with verified basmalah`() {
        QuranScript.entries.forEach { script ->
            val page1 = PageAsset.parse(assetFile(script, 1).readText(), script)
            val page293 = PageAsset.parse(assetFile(script, 293).readText(), script)
            val basmalah = page1.basmalah()
            assertNotNull("$script basmalah", basmalah)
            val composed = page293.compose()
            val marker181 = composed.markerFor(18, 1)
            assertNotNull("$script 18:1 marker", marker181)
            assertNotNull("$script 17:111 marker", composed.markerFor(17, 111))
            assertNotNull("$script 17:105 marker", composed.markerFor(17, 105))
            // The inline page-293 basmalah matches the verified page-1 basmalah.
            assertTrue(
                "$script inline basmalah",
                composed.text.startsWith(basmalah!!, startIndex = marker181!!.textStart),
            )
            val main = composePagePresentation(293, composed, basmalah, alKahfTrack = false)
            val kahf = composePagePresentation(293, composed, basmalah, alKahfTrack = true)
            assertNull(main.clipStart)
            assertNotNull(kahf.clipStart)
            val opener181 = kahf.openers.single()
            assertEquals(18, opener181.surah)
            assertEquals(basmalah, opener181.basmalah)
            assertEquals(opener181.prefixEnd, kahf.clipStart)
            assertTrue(opener181.prefixStart < marker181.start)
            assertTrue(opener181.prefixEnd > opener181.prefixStart)
            assertTrue(kahf.blocks.first() is PageBlock.Opener)
            val kahfBodies = kahf.blocks.filterIsInstance<PageBlock.Body>().map { it.body }
            assertTrue(kahfBodies.flatMap { it.markers }.none { it.surah == 17 })
            assertEquals(18, kahfBodies.flatMap { it.markers }.first().surah)
            assertEquals(1, kahfBodies.flatMap { it.markers }.first().ayah)
            assertTrue(kahfBodies.all { it.displayText.isNotEmpty() })
            // Main Quran track composition is untouched: it still contains Al-Isra 17:111.
            assertNotNull(composed.markerFor(17, 111))
            assertTrue(main.blocks.any { it is PageBlock.Opener && it.opener.surah == 18 })
            // Page 304 tail is purely Al-Kahf 18:98-18:110; Juz 16 divider on 302 stays.
            val page304 = PageAsset.parse(assetFile(script, 304).readText(), script)
            assertTrue(page304.ayahEnds.all { it.surah == 18 })
            assertEquals(18, page304.ayahEnds.first().surah)
            assertEquals(98, page304.ayahEnds.first().ayah)
            assertEquals(110, page304.ayahEnds.last().ayah)
            assertEquals(16, JuzPages.juzAtPageTop(302))
            assertEquals(12, AlKahfEngine.pageIndex(304))
        }
    }
}
