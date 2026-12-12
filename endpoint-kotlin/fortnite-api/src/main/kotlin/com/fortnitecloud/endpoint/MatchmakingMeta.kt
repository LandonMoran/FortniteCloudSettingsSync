package com.fortnitecloud.endpoint

import com.fortnitecloud.endpoint.http.objectOrNull
import com.fortnitecloud.endpoint.http.stringOrNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.security.SecureRandom
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Builds and reads the two matchmaking meta values.
 *
 * The member value is `Default:MatchmakingInfo_j`. It says which island the
 * member selected for the next launch. The path to the island is
 * `islandSelection.island.LinkId`, the same path the game client uses.
 *
 * The party value is `Default:PartyMatchmakingInfo_j`. It advertises the same
 * island for the whole party.
 *
 * Both values are JSON documents stored as a string, like every other `_j` meta
 * value. The PATCH body carries the JSON text, not a quoted plain string, so pass
 * the text from [memberInfo] and [partyInfo] straight to the party client.
 */
object MatchmakingMeta {

    /** The member meta key that holds the island selection. */
    const val MEMBER_KEY = "Default:MatchmakingInfo_j"

    /** The party meta key that advertises the island selection. */
    const val PARTY_KEY = "Default:PartyMatchmakingInfo_j"

    private val TIMESTAMP: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

    /**
     * A fresh matchmaking id: 32 upper case hex characters.
     *
     * The game client makes a new id for every selection. The party service uses
     * it to tell one selection from the next, so never reuse one.
     */
    fun newMatchmakingId(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.joinToString("") { byte ->
            (byte.toInt() and 0xFF).toString(16).padStart(2, '0').uppercase()
        }
    }

    /** The timestamp text Epic uses in meta values, for example `2026-12-11T05:40:00.000Z`. */
    fun timestamp(instant: Instant): String = TIMESTAMP.format(instant)

    /**
     * The member value for [linkCode].
     *
     * The result is JSON text, ready to send as one meta update value.
     */
    fun memberInfo(linkCode: String, matchmakingId: String, timestamp: String): String {
        val island = JsonObject().apply { addProperty("LinkId", linkCode) }
        val selection = JsonObject().apply { add("island", island) }
        return JsonObject().apply {
            add("islandSelection", selection)
            addProperty("matchmakingId", matchmakingId)
            addProperty("timestamp", timestamp)
        }.toString()
    }

    /**
     * The party value for [linkCode].
     *
     * The shape is the default party matchmaking record, with the link code
     * filled in.
     */
    fun partyInfo(linkCode: String): String = JsonObject().apply {
        add(
            "PartyMatchmakingInfo",
            JsonObject().apply {
                addProperty("buildId", -1)
                addProperty("hotfixVersion", -1)
                addProperty("regionId", "")
                addProperty("playlistName", "None")
                addProperty("playlistRevision", 0)
                addProperty("tournamentId", "")
                addProperty("eventWindowId", "")
                addProperty("linkCode", linkCode)
            },
        )
    }.toString()

    /** The island link in a stored member value, or null when there is none. */
    fun linkIdOf(storedValue: String?): String? {
        val island = islandOf(storedValue) ?: return null
        return island.stringOrNull("LinkId")
    }

    /**
     * The `timestamp` in a stored member value as epoch milliseconds, or null.
     *
     * The live switch adds one second to this value, so the client keeps our
     * link instead of its own.
     */
    fun timestampMillisOf(storedValue: String?): Long? {
        val text = storedJsonOf(storedValue)?.stringOrNull("timestamp") ?: return null
        return runCatching { Instant.parse(text).toEpochMilli() }.getOrNull()
    }

    /** The match session id in a stored member value, or null when there is none. */
    fun sessionIdOf(storedValue: String?): String? {
        val island = islandOf(storedValue) ?: return null
        return island.objectOrNull("Session")?.stringOrNull("iD")
    }

    private fun islandOf(storedValue: String?): JsonObject? =
        storedJsonOf(storedValue)?.objectOrNull("islandSelection")?.objectOrNull("island")

    private fun storedJsonOf(storedValue: String?): JsonObject? {
        if (storedValue.isNullOrBlank()) return null
        return runCatching { JsonParser.parseString(storedValue).asJsonObject }.getOrNull()
    }
}
