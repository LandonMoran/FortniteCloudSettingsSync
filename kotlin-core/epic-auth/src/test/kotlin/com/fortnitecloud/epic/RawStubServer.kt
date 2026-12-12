package com.fortnitecloud.epic

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/**
 * A local HTTP server that sends scripted responses and records the exact request bytes.
 *
 * It works at the socket level on purpose: a normal test server can reorder headers or add its
 * own, which would hide the difference this test exists to find. Every request is kept as it
 * arrived, byte for byte, so the replay can compare it with Python's.
 */
class RawStubServer(responses: List<ByteArray>) {
    private val server = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
    val port: Int = server.localPort

    private val script: List<ByteArray> = responses.map { response ->
        String(response, StandardCharsets.ISO_8859_1)
            .replace("127.0.0.1:PORT", "127.0.0.1:$port")
            .toByteArray(StandardCharsets.ISO_8859_1)
    }
    val requests = CopyOnWriteArrayList<ByteArray>()

    private val worker = thread(name = "epic-stub-$port", isDaemon = true) { serve() }

    private fun serve() {
        server.soTimeout = 10_000
        var sent = 0
        try {
            while (sent < script.size) {
                val connection = server.accept()
                try {
                    requests.add(readRequest(connection))
                    connection.getOutputStream().write(script[sent])
                    connection.getOutputStream().flush()
                } finally {
                    connection.close()
                }
                sent++
            }
        } catch (_: Exception) {
            // The test closes the server when the call is done.
        }
    }

    private fun readRequest(socket: Socket): ByteArray {
        socket.soTimeout = 10_000
        val input = BufferedInputStream(socket.getInputStream())
        val raw = ByteArrayOutputStream()
        var contentLength = 0
        while (true) {
            val line = readLine(input) ?: break
            raw.write(line)
            val text = String(line, StandardCharsets.ISO_8859_1)
            if (text == "\r\n" || text == "\n") break
            if (text.startsWith("Content-Length:", ignoreCase = true)) {
                contentLength = text.substringAfter(':').trim().toIntOrNull() ?: 0
            }
        }
        if (contentLength > 0) {
            val body = readExactly(input, contentLength)
            raw.write(body)
        }
        return raw.toByteArray()
    }

    private fun readLine(input: InputStream): ByteArray? {
        val out = ByteArrayOutputStream()
        while (true) {
            val value = input.read()
            if (value < 0) return if (out.size() == 0) null else out.toByteArray()
            out.write(value)
            if (value == '\n'.code) return out.toByteArray()
        }
    }

    private fun readExactly(input: InputStream, size: Int): ByteArray {
        val out = ByteArray(size)
        var read = 0
        while (read < size) {
            val n = input.read(out, read, size - read)
            if (n < 0) break
            read += n
        }
        return out.copyOf(read)
    }

    fun stop() {
        try {
            server.close()
        } catch (_: Exception) {
            // Already closed.
        }
        worker.join(2_000)
    }

    /** The request text with this run's port replaced by the fixture's `PORT` marker. */
    fun normalized(request: ByteArray): String =
        String(request, StandardCharsets.ISO_8859_1).replace("127.0.0.1:$port", "127.0.0.1:PORT")
}
