package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.KhatmPlan
import io.github.hammer1900.shabgah.domain.MushafFont
import io.github.hammer1900.shabgah.domain.NightCounts
import io.github.hammer1900.shabgah.domain.PageBitset
import io.github.hammer1900.shabgah.domain.Place
import io.github.hammer1900.shabgah.domain.QuranScript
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
            val place = Place(
                page = root.getValue("placePage").jsonPrimitive.int,
                // v1 had no offsets; v2 offsets are into Uthmani text and the
                // v2 -> v3 migration switches to Indo-Pak, so both offsets reset.
                offset = if (version >= AppState.SCHEMA_VERSION) {
                    root.getValue("placeOffset").jsonPrimitive.int
                } else {
                    0
                },
            )
            val alKahf = Place(
                page = root.getValue("alKahfPage").jsonPrimitive.int,
                offset = if (version >= AppState.SCHEMA_VERSION) {
                    root.getValue("alKahfOffset").jsonPrimitive.int
                } else {
                    0
                },
            )
            val bits = PageBitset.fromHex(root.getValue("completedPagesHex").jsonPrimitive.content)
            val latched = root.getValue("khatmLatched").jsonPrimitive.content.toBooleanStrict()
            val textSize = TextSize.clamp(root.getValue("textSizeSp").jsonPrimitive.int)
            val font = if (!legacy) {
                MushafFont.fromName(root["font"]?.jsonPrimitive?.contentOrNullSafe())
            } else {
                MushafFont.DEFAULT
            }
            val script = if (version >= 3) {
                val name = root["script"]?.jsonPrimitive?.contentOrNullSafe()
                QuranScript.fromName(name)
                    ?: throw CorruptStateException("Missing or unknown state script: $name")
            } else {
                // v1/v2 only had Uthmani text; the migration opens the default Indo-Pak script.
                QuranScript.INDOPAK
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
