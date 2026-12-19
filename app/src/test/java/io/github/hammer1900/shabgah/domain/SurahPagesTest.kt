package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SurahPagesTest {

    @Test
    fun `all 114 surahs are present in order`() {
        assertEquals(114, SurahPages.spans.size)
        SurahPages.spans.forEachIndexed { index, span ->
            assertEquals(index + 1, span.number)
            assertTrue(span.name.isNotBlank())
            assertTrue(span.arabicName.isNotBlank())
            assertTrue(span.firstPage in 1..JuzPages.PAGE_COUNT)
            assertTrue(span.lastPage in span.firstPage..JuzPages.PAGE_COUNT)
        }
    }

    @Test
    fun `canonical pages name their surahs in reading order`() {
        assertEquals(listOf("Al-Fatihah"), SurahPages.namesForPage(1))
        assertEquals(listOf("Ali 'Imran"), SurahPages.namesForPage(70))
        assertEquals(listOf("Al-Isra", "Al-Kahf"), SurahPages.namesForPage(293))
        assertEquals(listOf("An-Nisa", "Al-Ma'idah"), SurahPages.namesForPage(106))
        assertEquals(listOf("Al-Layl", "Ad-Duha", "Ash-Sharh"), SurahPages.namesForPage(596))
        assertEquals(listOf("Al-Ikhlas", "Al-Falaq", "An-Nas"), SurahPages.namesForPage(604))
    }

    @Test
    fun `every page has at least one surah and Al-Kahf has its Arabic name`() {
        for (page in 1..JuzPages.PAGE_COUNT) {
            assertTrue("Page $page has no surah", SurahPages.namesForPage(page).isNotEmpty())
        }
        assertEquals("Al-Kahf", SurahPages.name(18))
        assertEquals("الكهف", SurahPages.arabicName(18))
    }
}
