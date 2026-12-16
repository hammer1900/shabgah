package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.KhatmPlan
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.NightCounts
import io.github.hammer1900.shabgah.domain.PageBitset
import io.github.hammer1900.shabgah.domain.Place
import io.github.hammer1900.shabgah.domain.TextSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StateCodecTest {
    @Test
    fun `state codec round trips schema v2 state`() {
        val state = AppState(
            place = Place(70, 1234),
            alKahfPlace = Place(295, 42),
            completedPages = PageBitset.ofPages(listOf(1, 62, 70, 604)),
            khatmLatched = false,
            textSizeSp = 28,
            font = MushafFont.SCHEHERAZADE,
            nights = mapOf(
                "2026-12-15" to NightCounts(8, 62),
                "2026-12-14" to NightCounts(0, 0),
            ),
            plan = KhatmPlan.THIRTY_NIGHTS,
            planStartNight = "2026-12-04",
        )
        val raw = StateCodec.encode(state)
        val decoded = StateCodec.decode(raw)
        assertEquals(state, decoded)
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
        assertEquals(Place(70, 0), decoded.place)
        assertEquals(Place(295, 0), decoded.alKahfPlace)
        assertEquals(MushafFont.DEFAULT, decoded.font)
        assertEquals(2, decoded.completedPages.count)
        assertEquals(28, decoded.textSizeSp)
        assertEquals(NightCounts(2, 12), decoded.nights["2026-12-15"])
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
            .replace("\"font\":\"NOTO_NASKH\"", "\"font\":\"FUTURE_FONT\"")
        val decoded = StateCodec.decode(raw)
        assertEquals(TextSize.MAX_SP, decoded.textSizeSp)
        assertEquals(MushafFont.DEFAULT, decoded.font)
    }

    @Test
    fun `page asset marker uses arabic digits and ornate parentheses`() {
        assertEquals("\uFD3F١٢٣\uFD3E", PageAsset.ayahMarker(123))
    }
}
