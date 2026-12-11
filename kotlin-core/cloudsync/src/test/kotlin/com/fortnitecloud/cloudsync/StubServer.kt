/**
 * The replay half of the record/replay test: a raw TCP server that reads one request per
 * connection, keeps its exact bytes, and sends the next recorded response.
 *
 * It reads the bytes itself instead of using an HTTP server library, so the test sees the
 * request line, the header order and the body exactly as they arrived, the same way the Python
 * recorder saw them.
 */
package com.fortnitecloud.cloudsync

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

sealed interface ScriptStep {
    data class Respond(val bytes: ByteArray) : ScriptStep
    data object CloseWithoutResponse : ScriptStep
    data class CloseMidBody(val after: Int) : ScriptStep
}

data class CapturedRequest(
    val headers: ByteArray,
    val body: ByteArray,
    val compare: String,
)

class StubServer(private val script: List<ScriptStep>) : AutoCloseable {
    private val serverSocket = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
    val port: Int get() = serverSocket.localPort
    val requests: MutableList<CapturedRequest> = CopyOnWriteArrayList()

    @Volatile
    private var failure: Throwable? = null

    private var next = 0
    private val thread = Thread({ serve() }, "cloudsync-stub").apply {
        isDaemon = true
        start()
    }

    private fun serve() {
        while (!serverSocket.isClosed) {
            val connection = try {
                serverSocket.accept()
            } catch (_: IOException) {
                return
            }
            connection.use {
                try {
                    handle(it)
                } catch (_: IOException) {
                } catch (exc: Throwable) {
                    failure = exc
                }
            }
        }
    }

    private fun handle(connection: Socket) {
        val input = BufferedInputStream(connection.inputStream)
        val head = ByteArrayOutputStream()
        var contentLength = 0L

        fun readHeaderLine(): String? {
            val line = ByteArrayOutputStream()
            var previous = -1
            while (true) {
                val value = input.read()
                if (value == -1) return null
                head.write(value)
                if (previous == 13 && value == 10) {
                    val bytes = line.toByteArray()
                    return String(bytes, 0, (bytes.size - 1).coerceAtLeast(0), Charsets.ISO_8859_1)
                }
                line.write(value)
                previous = value
            }
        }

        readHeaderLine() ?: return
        while (true) {
            val line = readHeaderLine() ?: return
            if (line.isEmpty()) break
            val separator = line.indexOf(':')
            if (separator <= 0) continue
            if (line.substring(0, separator).trim().equals("Content-Length", ignoreCase = true)) {
                contentLength = line.substring(separator + 1).trim().toLongOrNull() ?: 0L
            }
        }

        val step = synchronized(this) { script[next++] }
        val headerBytes = head.toByteArray()

        if (step is ScriptStep.CloseMidBody) {
            val body = ByteArrayOutputStream()
            while (body.size() < step.after) {
                val value = input.read()
                if (value == -1) break
                body.write(value)
            }
            requests.add(CapturedRequest(headerBytes, body.toByteArray(), "headers"))
            return
        }

        val body = ByteArrayOutputStream()
        while (body.size() < contentLength) {
            val value = input.read()
            if (value == -1) break
            body.write(value)
        }
        requests.add(CapturedRequest(headerBytes, body.toByteArray(), "exact"))

        if (step is ScriptStep.Respond) {
            connection.getOutputStream().apply {
                write(step.bytes)
                flush()
            }
        }
    }

    /** Waits until the server thread has recorded the requests the action sent. */
    fun awaitRequests(count: Int, timeoutMillis: Long = 3_000) {
        val deadline = System.currentTimeMillis() + timeoutMillis
        while (requests.size < count && System.currentTimeMillis() < deadline) Thread.sleep(5)
        failure?.let { throw AssertionError("stub server failed", it) }
    }

    override fun close() {
        serverSocket.close()
        thread.join(2_000)
    }
}
