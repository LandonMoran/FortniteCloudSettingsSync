package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyTransport

/**
 * The presence read that answers 200, and nothing invented.
 *
 * ```
 * GET https://presence-public-service-prod.ol.epicgames.com
 *     /presence/api/v1/_/{accountId}/presence?circle=self&circle=friends
 * Authorization: Bearer <presence token from PresenceAuth>
 * ```
 *
 * The answer is an array of circles. The `self` circle holds his own presence: its
 * first `presences[]` entry, then the `perNs[]` entry whose `ns` is Fortnite's
 * deployment. Only that entry is read. The `friends` circle holds other players
 * and is never read for a number.
 *
 * It is a read: the module never sends PATCH or DELETE to this service, and it
 * never sends a party, storefront or profile call with this token.
 */
class PresenceRest(
    private val transport: PartyTransport,
    private val baseUrl: String = EpicPresence.PRESENCE_BASE_URL,
    private val namespace: String = EpicPresence.PRESENCE_NAMESPACE,
    private val deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID
) {

    /** One REST answer: the status, the body, and the self record when there is one. */
    data class Answer(
        val status: Int,
        val body: String,
        val record: PresenceRecord?
    ) {
        /** True when the service answered with presence, not with a refusal. */
        val isUsable: Boolean get() = status in 200..299
    }

    fun url(accountId: String): String =
        baseUrl.trimEnd('/') + "/presence/api/v1/" + namespace + "/" + accountId +
            "/presence?" + EpicPresence.PRESENCE_CIRCLES

    /** The request, byte for byte. A test compares it with the proven shape. */
    fun request(accessToken: String, accountId: String): PartyRequest = PartyRequest(
        method = "GET",
        url = url(accountId),
        headers = mapOf("Authorization" to "Bearer $accessToken"),
        body = null
    )

    fun read(accessToken: String, accountId: String): Answer {
        if (accessToken.isBlank()) throw PresenceException.noSignIn("read presence")
        val response = try {
            transport.send(request(accessToken, accountId))
        } catch (e: Exception) {
            throw PresenceException.connection("reading presence")
        }
        return Answer(
            status = response.status,
            body = response.body,
            record = selfRecord(response.body, accountId)
        )
    }

    /**
     * His own record out of an answer.
     *
     * The `self` circle is the answer. When the array holds no `self` entry, the
     * first entry with presence is used, because a one-circle answer may leave the
     * circle field out. The first `presences[]` entry is the account's own
     * presence; the rest of the circle is not read.
     */
    fun selfRecord(body: String, accountId: String): PresenceRecord? {
        val root = try {
            Json.parse(body)
        } catch (e: Exception) {
            return null
        }
        val circles = when (root) {
            is List<*> -> root
            is Map<*, *> -> listOf(root)
            else -> return null
        }
        val entries = circles.mapNotNull { Json.mapOrNull(it) }
        val self = entries.firstOrNull { Json.text(it["circle"]) == "self" }
            ?: entries.firstOrNull { Json.listOrNull(it["presences"])?.isNotEmpty() == true }
            ?: return null
        val presence = Json.listOrNull(self["presences"])
            ?.firstOrNull()
            ?.let { Json.mapOrNull(it) }
            ?: return null
        val record = PresenceUpdate.parsePresence(presence, deploymentId)
        return if (record.accountId.isBlank()) record.copy(accountId = accountId) else record
    }
}
