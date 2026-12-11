package com.fortnitecloud.endpoint

import com.fortnitecloud.endpoint.http.AccessTokenProvider
import com.fortnitecloud.endpoint.http.EpicErrors
import com.fortnitecloud.endpoint.http.EpicTransport
import com.fortnitecloud.endpoint.http.JdkEpicTransport
import com.fortnitecloud.endpoint.http.ServiceCaller
import com.fortnitecloud.endpoint.http.arrayOrNull
import com.fortnitecloud.endpoint.http.booleanOrNull
import com.fortnitecloud.endpoint.http.encodePathSegment
import com.fortnitecloud.endpoint.http.joinUrl
import com.fortnitecloud.endpoint.http.objectOrNull
import com.fortnitecloud.endpoint.http.stringOrNull
import com.google.gson.JsonObject

/**
 * One page of Creative islands, from favorites or history.
 *
 * The live responses put the items in a `results` array. Every item has a
 * `linkData` object with the mnemonic and link type, plus `linkCode` and a
 * `lastVisited` time. [raw] holds the full response.
 */
class CreativePage internal constructor(
    val results: List<CreativeLink>,
    val hasMore: Boolean,
    val raw: JsonObject,
) {
    val isEmpty: Boolean get() = results.isEmpty()

    override fun toString(): String = "CreativePage(results=${results.size}, hasMore=$hasMore)"
}

/** One Creative island entry. */
class CreativeLink internal constructor(
    val linkCode: String,
    val mnemonic: String?,
    val linkType: String?,
    val isFavorite: Boolean?,
    val lastVisited: String?,
    val metadata: JsonObject,
) {
    /** The island title from the link metadata, when Epic sends one. */
    val title: String?
        get() = metadata.stringOrNull("title") ?: metadata.stringOrNull("name")

    override fun toString(): String = "CreativeLink(linkCode=$linkCode, mnemonic=${mnemonic ?: "-"})"
}

/**
 * Reads the Creative favorites and history of an account.
 *
 * Both calls are read-only. Every call blocks. On Android, call from a worker
 * thread.
 */
class CreativeClient(
    private val tokens: AccessTokenProvider,
    private val endpoints: ServiceEndpoints = ServiceEndpoints(),
    private val transport: EpicTransport = JdkEpicTransport(),
) {

    private val caller = ServiceCaller(transport, tokens)

    /** Islands the account marked as a favorite. */
    fun favorites(accountId: String, limit: Int? = null): CreativePage =
        fetch("favorites", accountId, limit)

    /** Islands the account played most recently. */
    fun history(accountId: String, limit: Int? = null): CreativePage =
        fetch("history", accountId, limit)

    private fun fetch(kind: String, accountId: String, limit: Int?): CreativePage {
        val path = "/fortnite/api/game/v2/creative/$kind/${encodePathSegment(accountId)}" +
            (limit?.let { "?limit=$it" } ?: "")
        val url = joinUrl(endpoints.creativeBase, path)
        val json = EpicErrors.parseObject(caller.get(url).body, "the Creative $kind response")

        val results = json.arrayOrNull("results").mapNotNull { element ->
            val item = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val linkData = item.objectOrNull("linkData") ?: JsonObject()
            val linkCode = item.stringOrNull("linkCode")
                ?: linkData.stringOrNull("mnemonic")
                ?: return@mapNotNull null
            CreativeLink(
                linkCode = linkCode,
                mnemonic = linkData.stringOrNull("mnemonic"),
                linkType = linkData.stringOrNull("linkType") ?: item.stringOrNull("linkType"),
                isFavorite = item.booleanOrNull("isFavorite"),
                lastVisited = item.stringOrNull("lastVisited"),
                metadata = linkData.objectOrNull("metadata") ?: JsonObject(),
            )
        }
        return CreativePage(
            results = results,
            hasMore = json.booleanOrNull("hasMore") ?: false,
            raw = json,
        )
    }
}
