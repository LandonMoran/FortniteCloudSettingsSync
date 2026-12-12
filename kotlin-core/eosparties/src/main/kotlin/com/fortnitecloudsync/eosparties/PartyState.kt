package com.fortnitecloudsync.eosparties

// The party record that GET /users/{accountId} returns, as FA11y reads it
// (lib/utilities/epic_eos.py, parse_party_state). A 404 on that call means the
// player is in no party.
data class PartyConnection(
    val id: String,
    val deploymentId: String,
    val meta: Map<String, Any?> = emptyMap()
)

data class PartyMember(
    val accountId: String,
    val displayName: String,
    val connections: List<PartyConnection>,
    val role: String = "",
    val meta: Map<String, Any?> = emptyMap()
)

data class PartyInfo(
    val id: String,
    val leaderId: String,
    val memberIds: List<String>,
    val chatConversationId: String,
    val members: List<PartyMember>,
    // The party's own meta: the playlist, the fill setting and the rest.
    val meta: Map<String, Any?> = emptyMap()
)

data class PartyInvite(
    val partyId: String,
    val inviterId: String,
    val inviterName: String = ""
)

data class PartyJoinRequest(
    val requesterId: String,
    val requesterName: String = ""
)

data class PartyState(
    val party: PartyInfo?,
    val invites: List<PartyInvite>,
    val joinRequests: List<PartyJoinRequest>
) {
    companion object {
        val NONE = PartyState(null, emptyList(), emptyList())
    }
}

// One reader for every party record. The service answers
// {"current":{...},"invites":[...],"join_requests":[...]}, and the party-by-id
// call wraps the same record under "current" (sometimes as a one-item list).
object PartyStateParser {

    fun parseState(text: String): PartyState {
        val root = Json.mapOrNull(Json.parse(text))
            ?: throw PartyException.fromMessage(
                operation = "reading your party",
                status = null,
                message = "Epic sent a party that I could not read."
            )
        return PartyState(
            party = parsePartyRecord(root["current"]),
            invites = Json.listOrNull(root["invites"]).orEmpty().mapNotNull { parseInvite(it) },
            joinRequests = Json.listOrNull(root["join_requests"]).orEmpty().mapNotNull { parseJoinRequest(it) }
        )
    }

    // "current" is an object, a one-item list, or missing.
    fun parsePartyRecord(value: Any?): PartyInfo? {
        val record = when (value) {
            is List<*> -> Json.mapOrNull(value.firstOrNull())
            else -> Json.mapOrNull(value)
        } ?: return null
        val members = Json.listOrNull(record["members"]).orEmpty().mapNotNull { parseMember(it) }
        val leader = Json.text(record["party_lead"])
            ?: members.firstOrNull { it.role == "CAPTAIN" }?.accountId
            ?: ""
        return PartyInfo(
            id = Json.text(record["id"]).orEmpty(),
            leaderId = leader,
            memberIds = members.map { it.accountId }.filter { it.isNotEmpty() },
            chatConversationId = Json.text(record["chat_conversation_id"]).orEmpty(),
            members = members,
            meta = Json.mapOrNull(record["meta"]).orEmpty()
        )
    }

    private fun parseMember(value: Any?): PartyMember? {
        val member = Json.mapOrNull(value) ?: return null
        val accountId = Json.text(member["account_id"]).orEmpty()
        if (accountId.isEmpty()) return null
        val meta = Json.mapOrNull(member["meta"])
        val name = Json.text(member["account_dn"])
            ?: Json.text(member["display_name"])
            ?: Json.text(meta?.get("urn:epic:member:dn_s"))
            ?: ""
        return PartyMember(
            accountId = accountId,
            displayName = name,
            connections = Json.listOrNull(member["connections"]).orEmpty().mapNotNull { parseConnection(it) },
            role = Json.text(member["role"]).orEmpty(),
            meta = meta.orEmpty()
        )
    }

    private fun parseConnection(value: Any?): PartyConnection? {
        val connection = Json.mapOrNull(value) ?: return null
        val id = Json.text(connection["id"]).orEmpty()
        if (id.isEmpty()) return null
        return PartyConnection(
            id = id,
            deploymentId = Json.text(connection["deployment_id"]) ?: EosPartyApi.FORTNITE_DEPLOYMENT_ID,
            meta = Json.mapOrNull(connection["meta"]).orEmpty()
        )
    }

    private fun parseInvite(value: Any?): PartyInvite? {
        val invite = Json.mapOrNull(value) ?: return null
        val meta = Json.mapOrNull(invite["meta"]).orEmpty()
        val inviter = Json.text(invite["sent_by"])
            ?: Json.text(invite["inviter_id"])
            ?: Json.text(invite["inviter"])
            ?: ""
        val partyId = Json.text(invite["party_id"]) ?: Json.text(invite["partyId"]) ?: ""
        if (inviter.isEmpty() || partyId.isEmpty()) return null
        return PartyInvite(partyId, inviter, inviteName(invite, meta))
    }

    private fun inviteName(invite: Map<String, Any?>, meta: Map<String, Any?>): String {
        for (key in listOf("inviter_dn", "sent_by_dn", "urn:epic:inviter:dn_s", "urn:epic:member:dn_s")) {
            (Json.text(invite[key]) ?: Json.text(meta[key]))?.let { return it }
        }
        return ""
    }

    private fun parseJoinRequest(value: Any?): PartyJoinRequest? {
        val request = Json.mapOrNull(value) ?: return null
        val requester = Json.text(request["requester_id"]).orEmpty()
        if (requester.isEmpty()) return null
        return PartyJoinRequest(requester, Json.text(request["requester_dn"]).orEmpty())
    }

    // The running game's connection for this account: the connection whose meta
    // says the game is Fortnite ("fn"), or whose id carries "#sub-eas-". A join
    // that names this connection is what makes the open game follow, which
    // FA11y takes about a second and a half to do.
    fun gameConnection(members: List<PartyMember>, accountId: String): PartyConnection? {
        for (member in members) {
            if (member.accountId != accountId) continue
            for (connection in member.connections) {
                if (connection.meta["game"] == "fn" || connection.id.contains("#sub-eas-")) return connection
            }
        }
        return null
    }
}
