package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.EndMark
import io.github.hammer1900.shabgah.domain.KhatmPlan
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.NightCounts
import io.github.hammer1900.shabgah.domain.PageBitset
import io.github.hammer1900.shabgah.domain.Place
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.ReadingTrack
import io.github.hammer1900.shabgah.domain.TextSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class StateCodecTest {
    @Test
    fun `state codec round trips schema v7 state for both scripts`() {
        val state = AppState(
            place = Place(70, 1234),
            alKahfPlace = Place(295, 42),
            completedPages = PageBitset.ofPages(listOf(1, 62, 70, 604)),
            khatmLatched = false,
            textSizeSp = 28,
            font = MushafFont.SCHEHERAZADE,
            script = QuranScript.UTHMANI,
            nights = mapOf(
                "2026-12-15" to NightCounts(8, 62),
                "2026-12-14" to NightCounts(0, 0),
            ),
            plan = KhatmPlan.THIRTY_NIGHTS,
            planStartNight = "2026-12-04",
            readingMode = true,
            endMark = EndMark(ReadingTrack.MAIN, 70, 4, 13),
            alKahfEndMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10),
        )
        val raw = StateCodec.encode(state)
        val decoded = StateCodec.decode(raw)
        assertEquals(state, decoded)
        assertEquals(QuranScript.UTHMANI, decoded.script)
        assertTrue(decoded.readingMode)
        assertEquals(EndMark(ReadingTrack.MAIN, 70, 4, 13), decoded.endMark)
        assertEquals(EndMark(ReadingTrack.AL_KAHF, 300, 18, 10), decoded.alKahfEndMark)

        val indopak = state.copy(script = QuranScript.INDOPAK)
        assertEquals(indopak, StateCodec.decode(StateCodec.encode(indopak)))
        assertEquals(QuranScript.INDOPAK, AppState().script)
    }

    @Test
    fun `legacy schema v2 migrates to indopak with offsets reset and history kept`() {
        val legacy = """
            {
              "schemaVersion": 2,
              "placePage": 70,
              "placeOffset": 1234,
              "alKahfPage": 295,
              "alKahfOffset": 42,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62, 70)).toHex()}",
              "khatmLatched": true,
              "textSizeSp": 28,
              "font": "SCHEHERAZADE",
              "plan": "SIXTY_NIGHTS",
              "planStartNight": "2026-12-01",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}}
            }
        """.trimIndent()
        val decoded = StateCodec.decode(legacy)
        assertEquals(AppState.SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(QuranScript.INDOPAK, decoded.script)
        assertEquals(Place(70, 0), decoded.place)
        assertEquals(Place(295, 0), decoded.alKahfPlace)
        assertEquals(MushafFont.SCHEHERAZADE, decoded.font)
        assertEquals(3, decoded.completedPages.count)
        assertTrue(decoded.khatmLatched)
        assertEquals(28, decoded.textSizeSp)
        assertEquals(KhatmPlan.SIXTY_NIGHTS, decoded.plan)
        assertEquals("2026-12-01", decoded.planStartNight)
        assertEquals(NightCounts(2, 12), decoded.nights["2026-12-15"])
    }

    @Test
    fun `legacy schema v3 migrates with reading mode off and no end mark`() {
        val legacy = """
            {
              "schemaVersion": 3,
              "placePage": 70,
              "placeOffset": 1234,
              "alKahfPage": 295,
              "alKahfOffset": 42,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62, 70)).toHex()}",
              "khatmLatched": false,
              "textSizeSp": 28,
              "font": "AMIRI_QURAN",
              "script": "UTHMANI",
              "plan": "THIRTY_NIGHTS",
              "planStartNight": "2026-12-04",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}}
            }
        """.trimIndent()
        val decoded = StateCodec.decode(legacy)
        assertEquals(7, decoded.schemaVersion)
        assertEquals(QuranScript.UTHMANI, decoded.script)
        assertEquals(Place(70, 0), decoded.place)
        assertEquals(Place(295, 0), decoded.alKahfPlace)
        assertEquals(MushafFont.KFGQPC_HAFS, decoded.font)
        assertFalse(decoded.readingMode)
        assertEquals(null, decoded.endMark)
        assertEquals(null, decoded.alKahfEndMark)
    }

    @Test
    fun `al kahf end mark in the clipped isra tail normalizes to 18 1 on decode`() {
        val raw = StateCodec.encode(
            AppState(
                readingMode = false,
                alKahfEndMark = EndMark(ReadingTrack.AL_KAHF, 293, 17, 105),
            ),
        )
        assertEquals(
            EndMark(ReadingTrack.AL_KAHF, 293, 18, 1),
            StateCodec.decode(raw).alKahfEndMark,
        )
        assertEquals(null, StateCodec.decode(raw).endMark)
        val normal = StateCodec.encode(
            AppState(alKahfEndMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)),
        )
        assertEquals(
            EndMark(ReadingTrack.AL_KAHF, 300, 18, 10),
            StateCodec.decode(normal).alKahfEndMark,
        )
    }

    @Test
    fun `schema v5 single mark migrates to its own track field`() {
        val base = """
            {
              "schemaVersion": 5,
              "placePage": 70,
              "placeOffset": 1234,
              "alKahfPage": 300,
              "alKahfOffset": 42,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62, 70)).toHex()}",
              "khatmLatched": false,
              "textSizeSp": 28,
              "font": "KFGQPC_HAFS",
              "script": "INDOPAK",
              "plan": "THIRTY_NIGHTS",
              "planStartNight": "2026-12-04",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}},
              "readingMode": true,
              "endMark": {"track": "TRACK", "page": PAGE, "surah": SURAH, "ayah": AYAH}
            }
        """.trimIndent()
        val main = StateCodec.decode(
            base.replace("TRACK", "MAIN").replace("PAGE", "70")
                .replace("SURAH", "4").replace("AYAH", "13"),
        )
        assertEquals(7, main.schemaVersion)
        assertEquals(EndMark(ReadingTrack.MAIN, 70, 4, 13), main.endMark)
        assertEquals(null, main.alKahfEndMark)
        assertEquals(Place(70, 1234), main.place)

        val kahf = StateCodec.decode(
            base.replace("TRACK", "AL_KAHF").replace("PAGE", "300")
                .replace("SURAH", "18").replace("AYAH", "10"),
        )
        assertEquals(null, kahf.endMark)
        assertEquals(EndMark(ReadingTrack.AL_KAHF, 300, 18, 10), kahf.alKahfEndMark)
        assertEquals(Place(300, 42), kahf.alKahfPlace)
    }

    @Test
    fun `invalid end mark track or page is corrupt`() {
        val good = StateCodec.encode(
            AppState(alKahfEndMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)),
        )
        assertEquals(
            EndMark(ReadingTrack.AL_KAHF, 300, 18, 10),
            StateCodec.decode(good).alKahfEndMark,
        )
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(good.replace("\"AL_KAHF\"", "\"FUTURE_TRACK\""))
        }
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(good.replace("\"page\":300", "\"page\":999"))
        }
    }

    @Test
    fun `schema v3 requires a valid script but unknown font still falls back`() {
        val missing = StateCodec.encode(AppState())
            .replace(Regex(",\"script\":\"[A-Z_]+\""), "")
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(missing)
        }
        val unknown = StateCodec.encode(AppState())
            .replace("\"script\":\"INDOPAK\"", "\"script\":\"FUTURE_SCRIPT\"")
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(unknown)
        }
        val badFont = StateCodec.encode(AppState())
            .replace("\"font\":\"KFGQPC_HAFS\"", "\"font\":\"FUTURE_FONT\"")
        assertEquals(MushafFont.DEFAULT, StateCodec.decode(badFont).font)
    }

    @Test
    fun `legacy schema v1 state migrates pages and keeps history`() {
        val legacy = """
            {
              "schemaVersion": 1,
              "placePage": 70,
              "placeSlot": 3,
              "alKahfPage": 295,
              "alKahfSlot": 1,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62)).toHex()}",
              "khatmLatched": false,
              "textSizeSp": 28,
              "plan": "THIRTY_NIGHTS",
              "planStartNight": "2026-12-04",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}}
            }
        """.trimIndent()
        val decoded = StateCodec.decode(legacy)
        assertEquals(AppState.SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(QuranScript.INDOPAK, decoded.script)
        assertEquals(Place(70, 0), decoded.place)
        assertEquals(Place(295, 0), decoded.alKahfPlace)
        assertEquals(MushafFont.DEFAULT, decoded.font)
        assertEquals(2, decoded.completedPages.count)
        assertEquals(28, decoded.textSizeSp)
        assertEquals(NightCounts(2, 12), decoded.nights["2026-12-15"])
    }

    @Test
    fun `schema v4 uthmani offsets reset to page top and indopak offsets survive`() {
        val base = """
            {
              "schemaVersion": 4,
              "placePage": 70,
              "placeOffset": 1234,
              "alKahfPage": 295,
              "alKahfOffset": 42,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62, 70)).toHex()}",
              "khatmLatched": false,
              "textSizeSp": 28,
              "font": "AMIRI_QURAN",
              "script": "SCRIPT",
              "plan": "THIRTY_NIGHTS",
              "planStartNight": "2026-12-04",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}},
              "readingMode": true,
              "endMark": {"track": "MAIN", "page": 70, "surah": 4, "ayah": 13}
            }
        """.trimIndent()
        val uthmani = StateCodec.decode(base.replace("SCRIPT", "UTHMANI"))
        assertEquals(7, uthmani.schemaVersion)
        assertEquals(Place(70, 0), uthmani.place)
        assertEquals(Place(295, 0), uthmani.alKahfPlace)
        assertEquals(MushafFont.KFGQPC_HAFS, uthmani.font)
        assertEquals(EndMark(ReadingTrack.MAIN, 70, 4, 13), uthmani.endMark)
        assertTrue(uthmani.readingMode)

        val indopak = StateCodec.decode(base.replace("SCRIPT", "INDOPAK"))
        assertEquals(7, indopak.schemaVersion)
        assertEquals(Place(70, 1234), indopak.place)
        assertEquals(Place(295, 42), indopak.alKahfPlace)
        assertEquals(MushafFont.KFGQPC_HAFS, indopak.font)
    }

    @Test
    fun `saved noto naskh preference falls back to kfgqpc hafs`() {
        val raw = StateCodec.encode(
            AppState(
                place = Place(70, 1234),
                font = MushafFont.SCHEHERAZADE,
                script = QuranScript.UTHMANI,
                endMark = EndMark(ReadingTrack.MAIN, 70, 4, 13),
            ),
        ).replace("\"font\":\"SCHEHERAZADE\"", "\"font\":\"NOTO_NASKH\"")
        val decoded = StateCodec.decode(raw)
        assertEquals(7, decoded.schemaVersion)
        assertEquals(MushafFont.KFGQPC_HAFS, decoded.font)
        assertEquals(Place(70, 1234), decoded.place)
        assertEquals(EndMark(ReadingTrack.MAIN, 70, 4, 13), decoded.endMark)
        assertTrue(StateCodec.encode(decoded).contains("\"font\":\"KFGQPC_HAFS\""))
    }

    @Test
    fun `unknown newer schema is rejected without pretending to decode`() {
        val raw = """{"schemaVersion":99}"""
        val error = assertThrows(UnsupportedSchemaException::class.java) {
            StateCodec.decode(raw)
        }
        assertEquals(99, error.foundVersion)
    }

    @Test
    fun `corrupt state and invalid schema throw corrupt state exception`() {
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode("not json")
        }
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode("""{"schemaVersion":0}""")
        }
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(
                StateCodec.encode(AppState()).replace(
                    Regex("\"completedPagesHex\":\"[0-9a-f]+\""),
                    "\"completedPagesHex\":\"bad\"",
                ),
            )
        }
    }

    @Test
    fun `text size decodes clamped and unknown font falls back`() {
        val raw = StateCodec.encode(AppState(textSizeSp = 30))
            .replace("\"textSizeSp\":30", "\"textSizeSp\":999")
            .replace("\"font\":\"KFGQPC_HAFS\"", "\"font\":\"FUTURE_FONT\"")
        val decoded = StateCodec.decode(raw)
        assertEquals(TextSize.MAX_SP, decoded.textSizeSp)
        assertEquals(MushafFont.DEFAULT, decoded.font)
    }

    @Test
    fun `frozen schema v6 blob migrates with both page guides on`() {
        // Hand-written v6 fixture (frozen before the v7 bump so v6 input
        // coverage cannot silently become a v7 round-trip).
        val legacy = """
            {
              "schemaVersion": 6,
              "placePage": 70,
              "placeOffset": 1234,
              "alKahfPage": 295,
              "alKahfOffset": 42,
              "completedPagesHex": "${PageBitset.ofPages(listOf(1, 62, 70)).toHex()}",
              "khatmLatched": false,
              "textSizeSp": 28,
              "font": "KFGQPC_HAFS",
              "script": "INDOPAK",
              "plan": "THIRTY_NIGHTS",
              "planStartNight": "2026-12-04",
              "nights": {"2026-12-15": {"pages": 2, "ayat": 12}},
              "readingMode": true,
              "endMark": {"track": "MAIN", "page": 70, "surah": 4, "ayah": 13},
              "alKahfEndMark": {"track": "AL_KAHF", "page": 300, "surah": 18, "ayah": 10}
            }
        """.trimIndent()
        val decoded = StateCodec.decode(legacy)
        assertEquals(7, decoded.schemaVersion)
        assertTrue(decoded.showEdgeRail)
        assertTrue(decoded.showPageEndMark)
        assertEquals(Place(70, 1234), decoded.place)
        assertEquals(Place(295, 42), decoded.alKahfPlace)
        assertEquals(EndMark(ReadingTrack.MAIN, 70, 4, 13), decoded.endMark)
        assertEquals(EndMark(ReadingTrack.AL_KAHF, 300, 18, 10), decoded.alKahfEndMark)
        assertTrue(decoded.readingMode)
    }

    @Test
    fun `schema v7 page guide toggles round trip in all four combinations`() {
        val base = AppState(place = Place(70, 1234))
        for ((rail, mark) in listOf(true to true, true to false, false to true, false to false)) {
            val state = base.copy(showEdgeRail = rail, showPageEndMark = mark)
            val decoded = StateCodec.decode(StateCodec.encode(state))
            assertEquals(state, decoded)
            assertEquals(rail, decoded.showEdgeRail)
            assertEquals(mark, decoded.showPageEndMark)
        }
    }

    @Test
    fun `schema v7 blob missing a page guide field is corrupt`() {
        val raw = StateCodec.encode(AppState())
            .replace(",\"showEdgeRail\":true", "")
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(raw)
        }
        val rawMark = StateCodec.encode(AppState())
            .replace(",\"showPageEndMark\":true", "")
        assertThrows(CorruptStateException::class.java) {
            StateCodec.decode(rawMark)
        }
    }

    @Test
    fun `page asset marker uses bare arabic digits for both scripts`() {
        assertEquals("١٢٣", PageAsset.ayahMarker(123))
    }

    @Test
    fun `indopak marker is digits only and page asset validates script`() {
        assertEquals("١٢٣", PageAsset.indopakAyahMarker(123))
        val raw = """
            {"schema":2,"script":"indopak","page":2,"juz":1,"lines":["a b"],
             "ayahEnds":[{"surah":2,"ayah":1,"line":0,"offset":3}]}
        """.trimIndent()
        val asset = PageAsset.parse(raw, QuranScript.INDOPAK)
        assertEquals(QuranScript.INDOPAK, asset.script)
        assertEquals("a b ١", asset.compose().text)
        assertThrows(IllegalArgumentException::class.java) {
            PageAsset.parse(raw, QuranScript.UTHMANI)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PageAsset.parse(raw.replace("\"schema\":2", "\"schema\":1"), QuranScript.INDOPAK)
        }
    }
}
