package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyTransport

/**
 * The one documented REST presence read, and nothing invented.
 *
 * ```
 * GET https://presence-public-service-prod.ol.epicgames.com
 *     /presence/api/v1/_/{accountId}/presence?circle=self
 * Authorization: Bearer <EOS presence token>
 * ```
 *
 * This is the shape in FortniteEndpointsDocumentation (GetPresence.md). Its
 * permission is `presence:_:{accountId} READ`, and an EOS deployment token may
 * not hold it, so a 401, 403 or 404 here tells the reader to use the socket
 * instead. It is a read: the module never sends PATCH or DELETE to this service.
 *
 * There is no read route on `api.epicgames.dev/epic/presence/v1`. That host has
 * only the record write (`PATCH .../{deploymentId}/{accountId}/presence/{connectionId}`)
 * and the `last-online` read. `/presence/query`, `/presence/self` and
 * `/presence/subscriptions` answer 405 method_not_allowed, which proves the
 * namespace exists and those paths do not. So no code here calls them.
 */
class PresenceRest(
    private val transport: PartyTransport,
    private val baseUrl: String = EpicPresence.LEGACY_PRESENCE_BASE_URL,
    private val namespace: String = EpicPresence.LEGACY_PRESENCE_NAMESPACE,
    private val deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID
) {

    /** One REST answer: the status, the body, and the presence entries it held. */
    data class Answer(
        val status: Int,
        val body: String,
        val records: List<PresenceRecord>
    ) {
        /** True when the service answered with presence, not with a refusal. */
        val isUsable: Boolean get() = status in 200..299
    }

    fun url(accountId: String): String =
        baseUrl.trimEnd('/') + "/presence/api/v1/" + namespace + "/" + accountId + "/presence?circle=self"

    /** The request, byte for byte. A test compares it with the documented shape. */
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
            records = records(response.body, accountId)
        )
    }

    /**
     * The records in a REST answer. The body is an array of
     * `{"circle":"self","presences":[...]}` objects; a single object is accepted
     * as well, because a circle with one entry may be flattened in a later build.
     */
    fun records(body: String, accountId: String): List<PresenceRecord> {
        val root = try {
            Json.parse(body)
        } catch (e: Exception) {
            return emptyList()
        }
        val out = mutableListOf<PresenceRecord>()
        when (root) {
            is List<*> -> for (circle in root) {
                val item = Json.mapOrNull(circle) ?: continue
                val presences = Json.listOrNull(item["presences"])
                if (presences != null) {
                    for (presence in presences) {
                        val record = Json.mapOrNull(presence) ?: continue
                        out.add(PresenceUpdate.parsePresence(record, deploymentId))
                    }
                } else if (Json.text(item["accountId"]) != null) {
                    out.add(PresenceUpdate.parsePresence(item, deploymentId))
                }
            }
            is Map<*, *> -> {
                val item = Json.mapOrNull(root) ?: return emptyList()
                val presences = Json.listOrNull(item["presences"])
                if (presences != null) {
                    for (presence in presences) {
                        val record = Json.mapOrNull(presence) ?: continue
                        out.add(PresenceUpdate.parsePresence(record, deploymentId))
                    }
                } else if (Json.text(item["accountId"]) != null) {
                    out.add(PresenceUpdate.parsePresence(item, deploymentId))
                }
            }
        }
        return out.map { if (it.accountId.isBlank()) it.copy(accountId = accountId) else it }
    }
}
