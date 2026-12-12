package com.fortnitecloud.endpoint

import com.fortnitecloud.endpoint.http.AccessTokenProvider
import com.fortnitecloud.endpoint.http.EpicErrors
import com.fortnitecloud.endpoint.http.EpicTransport
import com.fortnitecloud.endpoint.http.JdkEpicTransport
import com.fortnitecloud.endpoint.http.ServiceCaller
import com.fortnitecloud.endpoint.http.encodePathSegment
import com.fortnitecloud.endpoint.http.objectOrNull
import com.fortnitecloud.endpoint.http.stringOrNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** What the content service did with a pushed launch link. */
enum class LaunchLinkStatus(val wireName: String) {
    /** Fortnite was not running. The link waits for the next launch. */
    QUEUED("queued"),

    /** Fortnite was running and was told now. */
    NOTIFIED("notified"),

    /** The reply did not say, or said something new. */
    UNKNOWN("unknown"),
    ;

    companion object {
        /** Reads the `status` text of a push reply. Anything unknown becomes [UNKNOWN]. */
        fun from(text: String?): LaunchLinkStatus {
            val wanted = text?.trim()
            return entries.firstOrNull { it.wireName.equals(wanted, ignoreCase = true) } ?: UNKNOWN
        }
    }
}

/**
 * The launch record of the account: the link code Fortnite opens with.
 *
 * The live reply is `{"$op":"LAUNCH_LINK_CODE","$ver":1,"linkCode":"..."}`. An
 * empty object means nothing is set.
 */
class LaunchRecord internal constructor(
    /** The saved link code, or null when nothing is set. */
    val linkCode: String?,
    val raw: JsonObject,
) {
    /** True when no link is set. */
    val isEmpty: Boolean get() = linkCode.isNullOrBlank()

    override fun toString(): String = "LaunchRecord(linkCode=${linkCode ?: "none"})"
}

/** The result of [LaunchClient.setMode]: the push status and the saved record. */
class LaunchSetting internal constructor(
    /** The link code that was pushed. */
    val linkCode: String,
    val status: LaunchLinkStatus,
    val record: LaunchRecord,
) {
    /** True when Epic saved the code that was pushed. */
    val saved: Boolean get() = record.linkCode == linkCode

    override fun toString(): String =
        "LaunchSetting(linkCode=$linkCode, status=$status, saved=$saved)"
}

/**
 * Sets the link Fortnite opens from, through the content service.
 *
 * This is the route that changes the mode of the next launch:
 * 1. `POST /api/content/v2/launch/link/{linkCode}` with the body `{}`. The reply
 *    says `queued` or `notified`.
 * 2. `GET /api/content/v2/launch-data` reads the record back.
 *
 * `queued` means Fortnite was closed and will open the link next time.
 * `notified` means Fortnite was running and was told now.
 *
 * Use [com.fortnitecloud.endpoint.LinksClient] to check a code before you push
 * it. Every call blocks, and no call prints a token.
 */
class LaunchClient(
    private val tokens: AccessTokenProvider,
    private val endpoints: ServiceEndpoints = ServiceEndpoints(),
    private val transport: EpicTransport = JdkEpicTransport(),
) {

    private val caller = ServiceCaller(transport, tokens)

    /** The launch record of the account. An empty body means nothing is set. */
    fun launchRecord(): LaunchRecord {
        val body = caller.get(joinUrl(endpoints.contentBase, RECORD_PATH)).body
        if (body.isBlank()) return LaunchRecord(null, JsonObject())
        val json = EpicErrors.parseObject(body, "the launch record")
        val code = json.stringOrNull("linkCode")
            ?: json.objectOrNull("data")?.stringOrNull("linkCode")
            ?: json.objectOrNull("launchData")?.stringOrNull("linkCode")
        return LaunchRecord(code, json)
    }

    /**
     * Pushes [linkCode] to the launch service.
     *
     * @return [LaunchLinkStatus.QUEUED] when the link waits for the next launch,
     * [LaunchLinkStatus.NOTIFIED] when a running game was told now.
     */
    fun pushLink(linkCode: String): LaunchLinkStatus {
        val code = linkCode.trim()
        require(code.isNotEmpty()) { "The link code is empty." }
        val url = joinUrl(endpoints.contentBase, "$LINK_PATH${encodePathSegment(code)}")
        val response = caller.post(url, JsonObject())
        return LaunchLinkStatus.from(statusText(response.body))
    }

    /** Pushes [linkCode], then reads the launch record back. */
    fun setMode(linkCode: String): LaunchSetting {
        val status = pushLink(linkCode)
        return LaunchSetting(linkCode.trim(), status, launchRecord())
    }

    private fun statusText(body: String): String? =
        runCatching { JsonParser.parseString(body).asJsonObject.stringOrNull("status") }.getOrNull()

    private companion object {
        const val LINK_PATH = "/api/content/v2/launch/link/"
        const val RECORD_PATH = "/api/content/v2/launch-data"
    }
}
