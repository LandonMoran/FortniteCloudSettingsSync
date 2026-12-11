package com.fortnitecloud.endpoint

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors

/** One scripted response of the mock server. */
data class MockResponse(val status: Int, val body: String = "")

/** One request the mock server received. */
class RecordedRequest(
    val method: String,
    val path: String,
    private val headers: Map<String, String>,
    val body: String,
) {
    /** Header value, with a case-insensitive name. */
    fun header(name: String): String? =
        headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

    /** Parses an `application/x-www-form-urlencoded` body. */
    fun form(): Map<String, String> = body
        .split("&")
        .filter { it.isNotBlank() }
        .associate { pair ->
            val parts = pair.split("=", limit = 2)
            val name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8)
            val value = URLDecoder.decode(parts.getOrElse(1) { "" }, StandardCharsets.UTF_8)
            name to value
        }
}

/**
 * A local HTTP server for tests.
 *
 * Scripts responses per method and path. Every response is used once, in order.
 * All received requests are recorded.
 */
class MockServer : AutoCloseable {

    private val executor = Executors.newCachedThreadPool()
    private val server: HttpServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val routes = ConcurrentHashMap<String, ConcurrentLinkedQueue<MockResponse>>()

    val requests: MutableList<RecordedRequest> = CopyOnWriteArrayList()

    /** The base URL, for example `http://127.0.0.1:34567`. */
    val baseUrl: String

    init {
        server.createContext("/", ::handle)
        server.executor = executor
        server.start()
        baseUrl = "http://127.0.0.1:${server.address.port}"
    }

    /** Queues [responses] for one method and path. */
    fun on(method: String, path: String, vararg responses: MockResponse) {
        routes.computeIfAbsent(key(method, path)) { ConcurrentLinkedQueue() }.addAll(responses)
    }

    /** Every received request for one method and path, in order. */
    fun requestsTo(method: String, path: String): List<RecordedRequest> =
        requests.filter { it.method == method && it.path == path }

    private fun key(method: String, path: String): String = "$method $path"

    private fun handle(exchange: HttpExchange) {
        try {
            val body = exchange.requestBody.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            val recorded = RecordedRequest(
                method = exchange.requestMethod,
                path = exchange.requestURI.path,
                headers = exchange.requestHeaders.entries.associate { (name, values) ->
                    name to values.joinToString(",")
                },
                body = body,
            )
            requests += recorded

            val response = routes[key(recorded.method, recorded.path)]?.poll()
                ?: MockResponse(
                    500,
                    """{"errorCode":"mock.unmatched","errorMessage":"No mock response for ${recorded.method} ${recorded.path}"}""",
                )
            val bytes = response.body.toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(response.status, if (bytes.isEmpty()) -1L else bytes.size.toLong())
            if (bytes.isNotEmpty()) {
                exchange.responseBody.use { it.write(bytes) }
            }
        } finally {
            exchange.close()
        }
    }

    override fun close() {
        server.stop(0)
        executor.shutdownNow()
    }
}
