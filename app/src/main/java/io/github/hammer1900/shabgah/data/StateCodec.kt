package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AlKahfEngine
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

class UnsupportedSchemaException(val foundVersion: Int) :
    Exception("State schema version $foundVersion is newer than supported ${AppState.SCHEMA_VERSION}")

class CorruptStateException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** One versioned JSON state blob codec (manual JsonElement mapping; no compiler plugin). */
object StateCodec {
    private const val LEGACY_SCHEMA = 1

    private fun kotlinx.serialization.json.JsonObjectBuilder.putMark(key: String, mark: EndMark?) {
        if (mark == null) {
            put(key, JsonNull)
        } else {
            putJsonObject(key) {
                put("track", mark.track.name)
                put("page", mark.page)
                put("surah", mark.surah)
                put("ayah", mark.ayah)
            }
        }
    }

    fun encode(state: AppState): String {
        val root = buildJsonObject {
            put("schemaVersion", state.schemaVersion)
            put("placePage", state.place.page)
            put("placeOffset", state.place.offset)
            put("alKahfPage", state.alKahfPlace.page)
            put("alKahfOffset", state.alKahfPlace.offset)
            put("completedPagesHex", state.completedPages.toHex())
            put("khatmLatched", state.khatmLatched)
            put("textSizeSp", state.textSizeSp)
            put("font", state.font.name)
            put("script", state.script.name)
            put("plan", state.plan.name)
            put(
                "planStartNight",
                state.planStartNight?.let { JsonPrimitive(it) } ?: JsonNull,
            )
            putJsonObject("nights") {
                state.nights.forEach { (night, counts) ->
                    putJsonObject(night) {
                        put("pages", counts.pages)
                        put("ayat", counts.ayat)
                    }
                }
            }
            put("readingMode", state.readingMode)
            // Schema v7: page-guide toggles (default ON; see AppState).
            put("showEdgeRail", state.showEdgeRail)
            put("showPageEndMark", state.showPageEndMark)
            // Schema v6: one resume mark per track (endMark = main track).
            putMark("endMark", state.endMark)
            putMark("alKahfEndMark", state.alKahfEndMark)
        }
        return root.toString()
    }

    fun decode(raw: String): AppState {
        try {
            val root = Json.parseToJsonElement(raw).jsonObject
            val version = root.getValue("schemaVersion").jsonPrimitive.int
            if (version > AppState.SCHEMA_VERSION) throw UnsupportedSchemaException(version)
            if (version !in LEGACY_SCHEMA..AppState.SCHEMA_VERSION) {
                throw CorruptStateException("Unsupported state version $version")
            }
            val legacy = version < 2
            val script = if (version >= 3) {
                val name = root["script"]?.jsonPrimitive?.contentOrNullSafe()
                QuranScript.fromName(name)
                    ?: throw CorruptStateException("Missing or unknown state script: $name")
            } else {
                // v1/v2 only had Uthmani text; the migration opens the default Indo-Pak script.
                QuranScript.INDOPAK
            }
            // v4 Uthmani offsets are into Tanzil page text; v5 switches Uthmani
            // to QPC Hafs text and resets those offsets to the saved page top.
            // Indo-Pak offsets (unchanged Quranpedia text) and EndMark survive.
            val resetUthmaniOffsets = version < 5 && script == QuranScript.UTHMANI
            val keepOffsets = version >= 3 && !resetUthmaniOffsets
            val place = Place(
                page = root.getValue("placePage").jsonPrimitive.int,
                offset = if (keepOffsets) root.getValue("placeOffset").jsonPrimitive.int else 0,
            )
            val alKahf = Place(
                page = root.getValue("alKahfPage").jsonPrimitive.int,
                offset = if (keepOffsets) root.getValue("alKahfOffset").jsonPrimitive.int else 0,
            )
            val bits = PageBitset.fromHex(root.getValue("completedPagesHex").jsonPrimitive.content)
            val latched = root.getValue("khatmLatched").jsonPrimitive.content.toBooleanStrict()
            val textSize = TextSize.clamp(root.getValue("textSizeSp").jsonPrimitive.int)
            val font = if (!legacy) {
                MushafFont.fromName(root["font"]?.jsonPrimitive?.contentOrNullSafe())
            } else {
                MushafFont.DEFAULT
            }
            val plan = KhatmPlan.valueOf(root.getValue("plan").jsonPrimitive.content)
            val planStartNight = root["planStartNight"]?.takeUnless { it is JsonNull }?.jsonPrimitive?.content
            val nights = root.getValue("nights").jsonObject.mapValues { (_, value) ->
                val obj = value.jsonObject
                val pages = obj.getValue("pages").jsonPrimitive.int
                val ayat = obj.getValue("ayat").jsonPrimitive.int
                require(pages >= 0 && ayat >= 0) { "Negative night counts" }
                NightCounts(pages, ayat)
            }
            val readingMode = if (version >= 4) {
                root.getValue("readingMode").jsonPrimitive.content.toBooleanStrict()
            } else {
                false
            }
            // Schema v7 page guides: strict reads at v7 (missing/wrong-type
            // is corrupt, like every other required field); v1-v6 migrate
            // to both ON.
            val showEdgeRail = if (version >= 7) {
                root.getValue("showEdgeRail").jsonPrimitive.content.toBooleanStrict()
            } else {
                true
            }
            val showPageEndMark = if (version >= 7) {
                root.getValue("showPageEndMark").jsonPrimitive.content.toBooleanStrict()
            } else {
                true
            }
            fun parseMark(value: kotlinx.serialization.json.JsonElement?): EndMark? {
                if (value == null || value is JsonNull) return null
                val obj = value.jsonObject
                val trackName = obj.getValue("track").jsonPrimitive.content
                val track = ReadingTrack.entries.firstOrNull { it.name == trackName }
                    ?: throw CorruptStateException("Unknown end mark track: $trackName")
                return EndMark(
                    track = track,
                    page = obj.getValue("page").jsonPrimitive.int,
                    surah = obj.getValue("surah").jsonPrimitive.int,
                    ayah = obj.getValue("ayah").jsonPrimitive.int,
                )
            }
            // Schema v6 keeps one mark per track. v4/v5 stored a single mark:
            // it migrates to the field for its stored track, so a main mark
            // survives an Al-Kahf mark and vice versa from then on.
            val legacyMark = if (version >= 4) parseMark(root["endMark"]) else null
            var mainMark: EndMark? = legacyMark?.takeIf { it.track == ReadingTrack.MAIN }
            var kahfMark: EndMark? = legacyMark?.takeIf { it.track == ReadingTrack.AL_KAHF }
            if (version >= 6) {
                parseMark(root["endMark"])?.let { parsed ->
                    if (parsed.track == ReadingTrack.MAIN) mainMark = parsed else kahfMark = parsed
                }
                parseMark(root["alKahfEndMark"])?.let { parsed ->
                    if (parsed.track == ReadingTrack.AL_KAHF) kahfMark = parsed else mainMark = parsed
                }
            }
            val endMark = mainMark
            val alKahfEndMark = kahfMark
            return AppState(
                schemaVersion = AppState.SCHEMA_VERSION,
                place = place,
                alKahfPlace = alKahf,
                completedPages = bits,
                khatmLatched = latched,
                textSizeSp = textSize,
                font = font,
                script = script,
                nights = nights,
                plan = plan,
                planStartNight = planStartNight,
                readingMode = readingMode,
                endMark = endMark?.let { AlKahfEngine.normalizeEndMark(it) },
                alKahfEndMark = alKahfEndMark?.let { AlKahfEngine.normalizeEndMark(it) },
                showEdgeRail = showEdgeRail,
                showPageEndMark = showPageEndMark,
            )
        } catch (e: UnsupportedSchemaException) {
            throw e
        } catch (e: Exception) {
            if (e is CorruptStateException) throw e
            throw CorruptStateException("Could not parse state blob: ${e.message}", e)
        }
    }

    private fun JsonPrimitive.contentOrNullSafe(): String? =
        runCatching { content }.getOrNull()

    fun emptyObject(): JsonObject = JsonObject(emptyMap())
}
