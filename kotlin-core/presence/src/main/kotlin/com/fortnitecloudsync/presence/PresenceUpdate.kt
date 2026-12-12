package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.Json

/**
 * One presence record, reduced to what the app speaks: whose it is, how many
 * players are left, and whether the Fortnite namespace was in it at all.
 *
 * [playersLeft] is null when the record has no players-alive prop. That is not an
 * error: a player in the lobby, in the menu, or on a build that does not send the
 * prop simply has no number. The app then says nothing about players left, and it
 * never falls back to a party size or a total player count.
 */
data class PresenceRecord(
    val accountId: String,
    val playersLeft: Int?,
    val namespaceMatched: Boolean
)

/**
 * Reads a `presence.v1.UPDATE` payload, and the older REST presence record, into
 * [PresenceRecord].
 *
 * The socket payload he recorded:
 *
 * ```json
 * {"type":"presence.v1.UPDATE",
 *  "payload":{"accountId":"<id>",
 *             "perNs":[{"ns":"62a9473a2dca46b29ccf17577fcf42d7",
 *                       "props":{"Event_PlayersAlive":"s4"}}]}}
 * ```
 *
 * The REST answer holds the same per-namespace entries under `presences[]`.
 *
 * The players-alive value is a typed Epic string: `s4` is four players, and
 * `i4` would be the integer form. Both are read, and so is a plain `4`, because
 * the format is recorded in the endpoint docs (`"Event_PlayersAlive":"s4"`) and
 * parsed with the leading tag stripped by fnbr.js and rebootpy. A value that is a
 * map (`m{...}`) or a bool (`b...`) is not a number and gives null.
 */
object PresenceUpdate {

    /** True when this JSON is a presence update, or at least shaped like one. */
    fun isUpdateType(type: String?): Boolean {
        val text = type.orEmpty()
        return text == EpicPresence.UPDATE_TYPE || text.endsWith(EpicPresence.UPDATE_TYPE)
    }

    /**
     * The record inside one STOMP MESSAGE body, or null when the message is about
     * something else. A body with no `type` is accepted when it carries the
     * presence payload, because the type field may move in a later build.
     */
    fun parseMessage(body: String, deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID): PresenceRecord? {
        val root = try {
            Json.mapOrNull(Json.parse(body))
        } catch (e: Exception) {
            null
        } ?: return null

        val type = Json.text(root["type"])
        val payload = Json.mapOrNull(root["payload"])
        if (payload == null) {
            return if (isUpdateType(type)) record(root, deploymentId, Json.text(root["accountId"]).orEmpty()) else null
        }
        if (type != null && !isUpdateType(type)) return null

        val accountId = Json.text(payload["accountId"]).orEmpty()
        return record(payload, deploymentId, accountId)
    }

    /**
     * One entry of a REST `presences` array. [accountId] is the one the app asked
     * for, because the REST body may leave it out of the entry.
     */
    fun parsePresence(presence: Map<String, Any?>, deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID): PresenceRecord {
        val accountId = Json.text(presence["accountId"]).orEmpty()
        return record(presence, deploymentId, accountId)
    }

    private fun record(node: Map<String, Any?>, deploymentId: String, accountId: String): PresenceRecord {
        val entries = Json.listOrNull(node["perNs"]).orEmpty()
        for (entry in entries) {
            val item = Json.mapOrNull(entry) ?: continue
            if (Json.text(item["ns"]) != deploymentId) continue
            val props = Json.mapOrNull(item["props"]).orEmpty()
            return PresenceRecord(accountId, playersAlive(props), namespaceMatched = true)
        }
        // No Fortnite namespace: an Epic account can be online in another game.
        return PresenceRecord(accountId, null, namespaceMatched = false)
    }

    /**
     * The number of players left in the props map, or null.
     *
     * `Event_PlayersAlive` is the EOS name and `Event_PlayersAlive_s` is the older
     * one. Nothing else in the map is a players-left count: `FortPartySize`,
     * `Event_PartySize` and `ServerPlayerCount` mean other things, so they are not
     * read here.
     */
    fun playersAlive(props: Map<String, Any?>): Int? {
        val value = props[EpicPresence.PROP_PLAYERS_ALIVE]
            ?: props[EpicPresence.PROP_PLAYERS_ALIVE_LEGACY]
            ?: return null
        return typedInt(value)
    }

    /** Epic's typed value: `s4`, `i4` or `4`. Anything else is not a number. */
    fun typedInt(value: Any?): Int? {
        val text = when (value) {
            is Number -> value.toLong().toString()
            is String -> value.trim()
            else -> return null
        }
        if (text.isEmpty()) return null
        val digits = when (text[0]) {
            's', 'i' -> text.substring(1).trim()
            'm', 'b', 'd', '{', '[' -> return null
            else -> text
        }
        val number = digits.toLongOrNull() ?: return null
        if (number < 0L || number > Int.MAX_VALUE) return null
        return number.toInt()
    }
}

/**
 * The one sentence about players left, and nothing when there is no number.
 *
 * TalkBack reads the screen text, so this string is both the visible text and the
 * content description. `1 player left` is the only irregular plural; every other
 * count is `N players left`.
 */
object PlayersLeftSpeech {

    fun line(playersLeft: Int?): String? {
        val count = playersLeft ?: return null
        if (count < 0) return null
        return if (count == 1) "1 player left" else "$count players left"
    }
}
