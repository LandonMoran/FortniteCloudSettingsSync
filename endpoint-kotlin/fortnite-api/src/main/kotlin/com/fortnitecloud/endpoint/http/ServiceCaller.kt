package com.fortnitecloud.endpoint.http

import com.google.gson.JsonObject

internal class ServiceCaller(
    private val transport: EpicTransport,
    private val tokens: AccessTokenProvider?,
    private val userAgent: String = USER_AGENT,
) {

    fun get(url: String): EpicResponse = send("GET", url, body = null)

    fun patch(url: String, body: JsonObject): EpicResponse = send("PATCH", url, body)

    fun post(url: String, body: JsonObject): EpicResponse = send("POST", url, body)

    fun delete(url: String): EpicResponse = send("DELETE", url, body = null)

    private fun send(method: String, url: String, body: JsonObject?): EpicResponse {
        val headers = mutableMapOf(
            "Accept" to "application/json",
            "User-Agent" to userAgent,
        )
        tokens?.let { headers["Authorization"] = "Bearer ${it.accessToken()}" }
        if (body != null) headers["Content-Type"] = "application/json"

        EpicLog.info("$method $url")
        val response = transport.send(
            EpicRequest(method = method, url = url, headers = headers, body = body?.toString()),
        )
        if (!response.isSuccess) {
            val error = EpicErrors.from(response.statusCode, response.body)
            EpicLog.warn("$method $url failed: HTTP ${response.statusCode} ${error.errorCode.orEmpty()}.")
            throw error
        }
        return response
    }

    companion object {
        const val USER_AGENT = "FortniteCloudEndpoint-Kotlin/0.1"
    }
}

/** Percent-encodes one path segment. Spaces become `%20`, not `+`. */
internal fun encodePathSegment(value: String): String =
    java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20")
