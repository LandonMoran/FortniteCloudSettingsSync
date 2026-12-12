package com.fortnitecloudsync.eosparties

import java.util.UUID

// One friend, as the invite screen speaks them: the account id the party invite
// needs, and the name to say.
data class Friend(val accountId: String, val displayName: String)

// One person who asked to be a friend. The friends summary carries these under
// "incomingRequests"; the app only reads them, because accepting one is a write
// that no proven call in this repository covers.
data class FriendRequest(val accountId: String, val displayName: String = "")

// The friend list, from Epic's friends service.
//
// FA11y reads the same record before it invites anyone:
//   GET https://friends-public-service-prod06.ol.epicgames.com
//       /friends/api/v1/{accountId}/summary
//       Authorization: Bearer <EAS token>
//
// The answer holds every friend under "friends". A friend is skipped when it has
// no account id, and when it sits in the BLOCKED group, because an invite to that
// account is refused by the service anyway.
//
// The friends service is not the party service, so this class sends its own
// request. It copies EosPartyApi's headers exactly: one Bearer token, one Accept,
// one correlation id and the one user agent every Epic call in the app uses.
class Friends(
    private val transport: PartyTransport,
    private val accessToken: () -> String?,
    private val accountId: String,
    private val friendsBaseUrl: String = DEFAULT_FRIENDS_BASE_URL,
    private val newCorrelationId: () -> String = { UUID.randomUUID().toString() },
    private val userAgent: String = EpicUserAgent.VALUE
) {

    /** Every friend of this account. */
    fun all(): List<Friend> {
        val root = readSummary() ?: return emptyList()

        return Json.listOrNull(root["friends"]).orEmpty().mapNotNull { item ->
            val record = Json.mapOrNull(item) ?: return@mapNotNull null
            val id = Json.text(record["accountId"]).orEmpty()
            if (id.isBlank()) return@mapNotNull null
            if (blocked(record)) return@mapNotNull null
            val name = Json.text(record["displayName"])
                ?: Json.text(record["alias"])
                ?: ""
            Friend(id, name)
        }
    }

    /**
     * The people who asked to be this account's friend, from the same summary read.
     * One call answers both lists, so [requests] sends the same request as [all].
     */
    fun requests(): List<FriendRequest> {
        val root = readSummary() ?: return emptyList()

        return Json.listOrNull(root["incomingRequests"]).orEmpty().mapNotNull { item ->
            val record = Json.mapOrNull(item) ?: return@mapNotNull null
            val id = Json.text(record["accountId"]).orEmpty()
            if (id.isBlank()) return@mapNotNull null
            val name = Json.text(record["displayName"])
                ?: Json.text(record["alias"])
                ?: ""
            FriendRequest(id, name)
        }
    }

    /** One read of the friends summary, or null when the body is not an object. */
    private fun readSummary(): Map<String, Any?>? {
        val token = accessToken()
        if (token.isNullOrBlank()) {
            throw PartyException.fromMessage(
                operation = "reading your friends",
                status = null,
                message = "You are not signed in, so I cannot read your friends."
            )
        }

        val response = try {
            transport.send(
                PartyRequest(
                    method = "GET",
                    url = friendsBaseUrl.trimEnd('/') + "/friends/api/v1/" +
                        PartyJson.encode(accountId) + "/summary",
                    headers = mapOf(
                        "Authorization" to "Bearer $token",
                        "Accept" to "application/json",
                        "X-Epic-Correlation-ID" to newCorrelationId(),
                        "User-Agent" to userAgent
                    ),
                    body = null
                )
            )
        } catch (e: Exception) {
            throw PartyException.fromMessage(
                operation = "reading your friends",
                status = null,
                message = "The connection failed during reading your friends. Check your connection."
            )
        }

        if (!response.isSuccess) throw PartyException.fromResponse("reading your friends", response)

        return try {
            Json.mapOrNull(Json.parse(response.body))
        } catch (e: Exception) {
            null
        }
    }

    /**
     * The friends whose name holds [query], in name order, at most ten. A blank
     * query asks for nothing, so it makes no call.
     */
    fun search(query: String): List<Friend> {
        val wanted = query.trim()
        if (wanted.isEmpty()) return emptyList()
        return all()
            .filter { it.displayName.contains(wanted, ignoreCase = true) }
            .sortedBy { it.displayName.lowercase() }
            .take(MAX_RESULTS)
    }

    private fun blocked(record: Map<String, Any?>): Boolean =
        Json.listOrNull(record["groups"]).orEmpty()
            .mapNotNull { Json.text(it) }
            .any { it.equals("BLOCKED", ignoreCase = true) }

    companion object {
        const val DEFAULT_FRIENDS_BASE_URL = "https://friends-public-service-prod06.ol.epicgames.com"

        /** Enough to read out, few enough to tap without scrolling for long. */
        const val MAX_RESULTS = 10
    }
}
