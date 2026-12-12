package com.fortnitecloudsync.eosparties

import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

// The production transport. It uses the JDK client so the module has no
// dependencies and can run on Android without extra libraries. Calls are
// blocking: the caller runs them off the main thread.
class UrlConnectionTransport(
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 20_000
) : PartyTransport {

    override fun send(request: PartyRequest): PartyResponse {
        val connection = (URL(request.url).openConnection() as HttpURLConnection).apply {
            requestMethod = request.method
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            for ((name, value) in request.headers) setRequestProperty(name, value)
            if (request.body != null) {
                doOutput = true
                setFixedLengthStreamingMode(request.body.toByteArray(Charsets.UTF_8).size)
            }
        }

        try {
            request.body?.let { body ->
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream: InputStream? = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val text = stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
            // The chat service sends Retry-After with a 429, so keep the
            // response headers as well.
            val headers = connection.headerFields.orEmpty()
                .filterKeys { it != null }
                .mapValues { it.value?.firstOrNull().orEmpty() }
            return PartyResponse(status, text, headers)
        } finally {
            connection.disconnect()
        }
    }
}
