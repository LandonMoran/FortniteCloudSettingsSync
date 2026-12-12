package com.fortnitecloud.endpoint.http

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

/** One HTTP request, independent of the HTTP client that sends it. */
data class EpicRequest(
    val method: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
)

/** One HTTP response, independent of the HTTP client that received it. */
data class EpicResponse(
    val statusCode: Int,
    val body: String,
) {
    /** True for every 2xx status, including 204 No Content. */
    val isSuccess: Boolean get() = statusCode in 200..299
}

/**
 * Sends HTTP requests.
 *
 * The default implementation is [JdkEpicTransport], which uses
 * [java.net.http.HttpClient]. `java.net.http` is part of Java 11 and later, but it
 * is not part of the Android SDK. An Android app can implement this interface with
 * `HttpURLConnection` or OkHttp, and pass that implementation to every client.
 *
 * Implementations must be safe to call from several threads.
 */
fun interface EpicTransport {
    fun send(request: EpicRequest): EpicResponse
}

/**
 * An [EpicTransport] built on [java.net.http.HttpClient].
 *
 * This class runs on the JVM only. Calls block until the response arrives, so do
 * not call it on the Android main thread.
 */
class JdkEpicTransport(
    private val client: HttpClient = defaultHttpClient(),
) : EpicTransport {

    override fun send(request: EpicRequest): EpicResponse {
        val builder = HttpRequest.newBuilder(URI.create(request.url))
            .timeout(Duration.ofSeconds(30))
        request.headers.forEach { (name, value) -> builder.header(name, value) }

        val body = request.body
        val publisher = if (body == null) {
            HttpRequest.BodyPublishers.noBody()
        } else {
            HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)
        }
        builder.method(request.method, publisher)

        val response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        return EpicResponse(response.statusCode(), response.body() ?: "")
    }

    companion object {
        /** A client with timeouts and normal redirect handling. */
        fun defaultHttpClient(): HttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()
    }
}
