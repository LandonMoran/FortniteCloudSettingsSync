package com.fortnitecloud.endpoint.party

import com.fortnitecloud.endpoint.http.MalformedResponseException
import com.fortnitecloud.endpoint.http.arrayOrNull
import com.fortnitecloud.endpoint.http.longOrNull
import com.fortnitecloud.endpoint.http.objectOrNull
import com.fortnitecloud.endpoint.http.stringOrNull
import com.google.gson.JsonObject

/**
 * A Fortnite party.
 *
 * `meta` and `config` are kept as raw JSON objects because Epic adds keys without
 * notice. Meta values are JSON documents encoded as strings. Use [PartyMeta] to
 * read or write them.
 */
class Party internal constructor(
    val id: String,
    val revision: Long,
    val config: JsonObject,
    val meta: JsonObject,
    val members: List<PartyMember>,
    val raw: JsonObject,
) {

    /** The member with [accountId], or null. */
    fun member(accountId: String): PartyMember? =
        members.firstOrNull { it.accountId.equals(accountId, ignoreCase = true) }

    /** The current captain, if the party has one. */
    val captain: PartyMember?
        get() = members.firstOrNull { it.role.equals("CAPTAIN", ignoreCase = true) }

    override fun toString(): String = "Party(id=$id, revision=$revision, members=${members.size})"

    internal companion object {
        fun fromJson(json: JsonObject): Party {
            val id = json.stringOrNull("id")
                ?: throw MalformedResponseException("The party response has no id.")
            val members = json.arrayOrNull("members").mapNotNull { element ->
                element.takeIf { it.isJsonObject }?.asJsonObject?.let { memberFromJson(it) }
            }
            return Party(
                id = id,
                revision = json.longOrNull("revision") ?: 0L,
                config = json.objectOrNull("config") ?: JsonObject(),
                meta = json.objectOrNull("meta") ?: JsonObject(),
                members = members,
                raw = json,
            )
        }

        private fun memberFromJson(json: JsonObject): PartyMember? {
            val accountId = json.stringOrNull("account_id")
                ?: json.stringOrNull("accountId")
                ?: return null
            return PartyMember(
                accountId = accountId,
                revision = json.longOrNull("revision") ?: 0L,
                meta = json.objectOrNull("meta") ?: JsonObject(),
                connections = json.arrayOrNull("connections")
                    .mapNotNull { it.takeIf { element -> element.isJsonObject }?.asJsonObject },
                role = json.stringOrNull("role"),
                joinedAt = json.stringOrNull("joined_at"),
                updatedAt = json.stringOrNull("updated_at"),
            )
        }
    }
}

/** One member of a party. [revision] is the member's own revision. */
class PartyMember internal constructor(
    val accountId: String,
    val revision: Long,
    val meta: JsonObject,
    val connections: List<JsonObject>,
    val role: String?,
    val joinedAt: String?,
    val updatedAt: String?,
) {

    /** True when at least one connection says the member is online. */
    val isConnected: Boolean
        get() = connections.any { it.get("connected")?.let { value -> value.isJsonPrimitive && value.asBoolean } == true }

    override fun toString(): String =
        "PartyMember(accountId=$accountId, revision=$revision, role=${role ?: "unknown"})"
}

/**
 * Reads the party list response of `GET /party/api/v1/Fortnite/user/{accountId}`.
 *
 * The live service sends `{"current": [ ... ], "pending": [], ...}`. A single party
 * object is also accepted, because the party endpoints use that shape.
 */
internal fun parseCurrentParty(json: JsonObject): Party? {
    val current = json.get("current")
    if (current != null && current.isJsonArray) {
        val first = current.asJsonArray.firstOrNull { it.isJsonObject }?.asJsonObject
            ?: return null
        return Party.fromJson(first)
    }
    if (json.has("id")) return Party.fromJson(json)
    return null
}
