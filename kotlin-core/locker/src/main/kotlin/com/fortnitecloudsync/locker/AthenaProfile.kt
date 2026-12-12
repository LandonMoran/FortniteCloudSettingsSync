package com.fortnitecloudsync.locker

import com.fortnitecloudsync.eosparties.EpicUserAgent
import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyResponse
import com.fortnitecloudsync.eosparties.PartyTransport
import java.util.UUID

// One style channel on an item, as the athena profile keeps it:
// {"channel":"Material","active":"...","owned":["...", ...]}.
data class ProfileVariant(val channel: String, val active: String, val owned: List<String>)

// One item in the athena profile. The map key is the template id; itemId is the
// guid the batch unarchive call takes.
data class ProfileItem(
    val templateId: String,
    val itemId: String,
    val archived: Boolean,
    val variants: List<ProfileVariant>
)

/**
 * The athena profile, for the two things the Locker service does not carry: the
 * archived flag on an item, and the owned style tags.
 *
 * Both routes are the MCP client routes, proven live with his own account:
 *
 *   POST /fortnite/api/game/v2/profile/{accountId}/client/QueryProfile
 *        ?profileId=athena&rvn=-1
 *
 *   POST /fortnite/api/game/v2/profile/{accountId}/client/SetItemArchivedStatusBatch
 *        ?profileId=athena&rvn=-1
 *        {"itemIds":["<guid>", ...],"archived":false}
 *
 * The single-item archived operations do not exist; only this batch call is
 * used. It answers 200.
 */
class AthenaProfile(
    private val transport: PartyTransport,
    private val accessToken: () -> String?,
    private val accountId: String,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val newCorrelationId: () -> String = { UUID.randomUUID().toString() },
    private val userAgent: String = EpicUserAgent.VALUE
) {

    fun queryUrl(): String = baseUrl.trimEnd('/') + "/fortnite/api/game/v2/profile/" +
        accountId + "/client/QueryProfile?profileId=athena&rvn=-1"

    fun unarchiveUrl(): String = baseUrl.trimEnd('/') + "/fortnite/api/game/v2/profile/" +
        accountId + "/client/SetItemArchivedStatusBatch?profileId=athena&rvn=-1"

    /** Every item in the athena profile, keyed by template id. */
    fun items(): Map<String, ProfileItem> {
        val response = call("POST", queryUrl(), "{}", "reading your items")
        val root = runCatching { Json.mapOrNull(Json.parse(response.body)) }.getOrNull() ?: return emptyMap()
        val changes = Json.listOrNull(root["profileChanges"]).orEmpty()
        val profile = changes.mapNotNull { Json.mapOrNull(it)?.let { change -> Json.mapOrNull(change["profile"]) } }
            .firstOrNull()
        val items = profile?.let { Json.mapOrNull(it["items"]) } ?: return emptyMap()

        val out = LinkedHashMap<String, ProfileItem>()
        for ((key, raw) in items) {
            val item = Json.mapOrNull(raw) ?: continue
            val templateId = Json.text(item["templateId"]) ?: key
            if (templateId.isBlank()) continue
            val attributes = Json.mapOrNull(item["attributes"])
            out[templateId] = ProfileItem(
                templateId = templateId,
                itemId = Json.text(item["itemId"]).orEmpty(),
                archived = attributes?.get("archived") == true,
                variants = Json.listOrNull(item["variants"]).orEmpty().mapNotNull { entry ->
                    val variant = Json.mapOrNull(entry) ?: return@mapNotNull null
                    val channel = Json.text(variant["channel"]).orEmpty()
                    if (channel.isBlank()) return@mapNotNull null
                    ProfileVariant(
                        channel = channel,
                        active = Json.text(variant["active"]).orEmpty(),
                        owned = Json.listOrNull(variant["owned"]).orEmpty().mapNotNull { tag -> Json.text(tag) }
                    )
                }
            )
        }
        return out
    }

    /** The batch call: one request for as many items as he picked. */
    fun unarchive(itemIds: List<String>): PartyResponse {
        val clean = itemIds.filter { it.isNotBlank() }
        if (clean.isEmpty()) {
            throw LockerException.fromMessage(null, "There is nothing to unarchive.")
        }
        val body = Json.write(
            linkedMapOf<String, Any?>(
                "itemIds" to clean,
                "archived" to false
            )
        )
        return call("POST", unarchiveUrl(), body, "unarchiving that item")
    }

    private fun call(method: String, url: String, body: String, operation: String): PartyResponse {
        val token = accessToken()
        if (token.isNullOrBlank()) {
            throw LockerException.fromMessage(null, "You are not signed in, so I cannot do $operation.")
        }
        val response = try {
            transport.send(
                PartyRequest(
                    method = method,
                    url = url,
                    headers = mapOf(
                        "Authorization" to "Bearer $token",
                        "Accept" to "application/json",
                        "Content-Type" to "application/json",
                        "X-Epic-Correlation-ID" to newCorrelationId(),
                        "User-Agent" to userAgent
                    ),
                    body = body
                )
            )
        } catch (e: Exception) {
            throw LockerException.fromMessage(null, "I could not reach the item service for $operation. Check your connection.")
        }
        if (!response.isSuccess) throw LockerException.fromResponse(operation, response.status, response.body)
        return response
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://fortnite-public-service-prod11.ol.epicgames.com"
    }
}
