package com.fortnitecloudsync.presence

import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import java.util.Random
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * A small WebSocket client, written on the JDK socket so the app needs no new
 * library and the APK does not grow.
 *
 * Only what presence needs: one text connection, client frames masked, server
 * frames read one at a time, ping answered with pong, and a close frame that ends
 * the read. RFC 6455 sections 4 and 5.
 */
class WebSocketClient(
    private val url: String,
    private val extraHeaders: Map<String, String> = emptyMap(),
    private val connectTimeoutMs: Int = 15_000,
    private val key: String = WebSocketHandshake.newKey()
) {

    private var socket: Socket? = null
    private var output: OutputStream? = null
    private var input: InputStream? = null
    private val random = Random()

    /** Open the socket and finish the upgrade. A non-101 answer throws. */
    fun open(): WebSocketClient {
        val uri = URI(url)
        val secure = uri.scheme.equals("wss", ignoreCase = true) || uri.scheme.equals("https", ignoreCase = true)
        val host = uri.host ?: throw PresenceException(null, "Epic Connect has no address.")
        val port = if (uri.port > 0) uri.port else if (secure) 443 else 80
        val path = uri.rawPath.orEmpty().ifBlank { "/" } + (uri.rawQuery?.let { "?$it" } ?: "")

        val plain = Socket()
        plain.connect(InetSocketAddress(host, port), connectTimeoutMs)
        plain.soTimeout = connectTimeoutMs
        plain.tcpNoDelay = true
        val ready = if (secure) {
            val ssl = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                .createSocket(plain, host, port, true) as SSLSocket
            ssl.startHandshake()
            ssl
        } else {
            plain
        }

        val request = WebSocketHandshake.request(host, path, extraHeaders, key)
        ready.getOutputStream().write(request.toByteArray(Charsets.US_ASCII))
        ready.getOutputStream().flush()

        val reply = readHead(ready.getInputStream())
        val status = reply.line1.split(' ').getOrNull(1)?.toIntOrNull()
        val accept = reply.headers["sec-websocket-accept"]
        if (status != 101 || accept != WebSocketHandshake.accept(key)) {
            runCatching { ready.close() }
            throw PresenceException(status, "Epic Connect refused the connection.")
        }

        socket = ready
        output = ready.getOutputStream()
        input = ready.getInputStream()
        return this
    }

    /** Send one text frame. */
    fun sendText(text: String) {
        val payload = text.toByteArray(Charsets.UTF_8)
        val frame = WebSocketFrames.encode(WebSocketFrames.TEXT, payload, mask())
        write(frame)
    }

    /** Send a close frame and drop the socket. Safe to call twice. */
    fun close() {
        val current = socket ?: return
        runCatching { write(WebSocketFrames.encode(WebSocketFrames.CLOSE, ByteArray(0), mask())) }
        socket = null
        runCatching { current.close() }
    }

    /**
     * The next data frame's payload, or null at the timeout or at a close.
     * A ping is answered here, so the caller never sees one.
     */
    fun receive(timeoutMs: Int): ByteArray? {
        val stream = input ?: return null
        val current = socket ?: return null
        current.soTimeout = timeoutMs
        val whole = ByteArrayOutputStreamLite()
        while (true) {
            val frame = try {
                WebSocketFrames.readFrame(stream)
            } catch (e: java.net.SocketTimeoutException) {
                return null
            } catch (e: Exception) {
                return null
            } ?: return null

            when (frame.opcode) {
                WebSocketFrames.PING -> write(WebSocketFrames.encode(WebSocketFrames.PONG, frame.payload, mask()))
                WebSocketFrames.CLOSE -> return null
                WebSocketFrames.PONG -> continue
                WebSocketFrames.TEXT, WebSocketFrames.BINARY -> {
                    whole.write(frame.payload)
                    if (frame.fin) return whole.toByteArray()
                }
                WebSocketFrames.CONTINUATION -> {
                    whole.write(frame.payload)
                    if (frame.fin) return whole.toByteArray()
                }
            }
        }
    }

    private fun write(bytes: ByteArray) {
        val stream = output ?: throw PresenceException(null, "Epic Connect closed the connection.")
        stream.write(bytes)
        stream.flush()
    }

    private fun mask(): ByteArray = ByteArray(4).also { random.nextBytes(it) }

    private class Head(val line1: String, val headers: Map<String, String>)

    private fun readHead(stream: InputStream): Head {
        val text = StringBuilder()
        val limit = 16_384
        while (text.length < limit) {
            val byte = stream.read()
            if (byte < 0) break
            text.append(byte.toChar())
            if (text.endsWith("\r\n\r\n")) break
        }
        val lines = text.toString().split("\r\n").filter { it.isNotEmpty() }
        val headers = LinkedHashMap<String, String>()
        for (line in lines.drop(1)) {
            val colon = line.indexOf(':')
            if (colon <= 0) continue
            headers[line.substring(0, colon).trim().lowercase()] = line.substring(colon + 1).trim()
        }
        return Head(lines.firstOrNull().orEmpty(), headers)
    }
}

/** A growable byte buffer, so the module keeps no other helper class. */
private class ByteArrayOutputStreamLite {
    private var bytes = ByteArray(256)
    private var size = 0

    fun write(chunk: ByteArray) {
        if (size + chunk.size > bytes.size) {
            bytes = bytes.copyOf(maxOf(bytes.size * 2, size + chunk.size))
        }
        System.arraycopy(chunk, 0, bytes, size, chunk.size)
        size += chunk.size
    }

    fun toByteArray(): ByteArray = bytes.copyOf(size)
}

/** The upgrade request, as a pure string, so a test can compare it byte for byte. */
object WebSocketHandshake {

    const val GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"

    fun newKey(): String {
        val bytes = ByteArray(16)
        java.security.SecureRandom().nextBytes(bytes)
        return java.util.Base64.getEncoder().encodeToString(bytes)
    }

    fun accept(key: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-1")
        digest.update((key + GUID).toByteArray(Charsets.US_ASCII))
        return java.util.Base64.getEncoder().encodeToString(digest.digest())
    }

    /**
     * The header block. Epic's three headers come after the standard ones, with
     * their exact names and values:
     *
     * ```
     * Authorization: Bearer <EOS presence token>
     * Epic-Connect-Device-Id: <empty>
     * Epic-Connect-Protocol: stomp
     * ```
     *
     * The empty device id header is sent with no value, which is what he recorded.
     */
    fun request(host: String, path: String, extraHeaders: Map<String, String>, key: String): String =
        buildString {
            append("GET ").append(path).append(" HTTP/1.1\r\n")
            append("Host: ").append(host).append("\r\n")
            append("Upgrade: websocket\r\n")
            append("Connection: Upgrade\r\n")
            append("Sec-WebSocket-Key: ").append(key).append("\r\n")
            append("Sec-WebSocket-Version: 13\r\n")
            for ((name, value) in extraHeaders) {
                append(name).append(": ")
                if (value.isNotEmpty()) append(value)
                append("\r\n")
            }
            append("\r\n")
        }
}

/** Frame reading and writing. Client frames are masked, as RFC 6455 requires. */
object WebSocketFrames {

    const val CONTINUATION = 0x0
    const val TEXT = 0x1
    const val BINARY = 0x2
    const val CLOSE = 0x8
    const val PING = 0x9
    const val PONG = 0xA

    data class Frame(val opcode: Int, val payload: ByteArray, val fin: Boolean)

    fun encode(opcode: Int, payload: ByteArray, mask: ByteArray): ByteArray {
        require(mask.size == 4) { "a mask is four bytes" }
        val header = ArrayList<Byte>(payload.size + 14)
        header.add((0x80 or opcode).toByte()) // FIN, then the opcode
        when {
            payload.size < 126 -> header.add((0x80 or payload.size).toByte())
            payload.size <= 0xffff -> {
                header.add((0x80 or 126).toByte())
                header.add(((payload.size shr 8) and 0xff).toByte())
                header.add((payload.size and 0xff).toByte())
            }
            else -> {
                header.add((0x80 or 127).toByte())
                for (shift in 56 downTo 0 step 8) {
                    header.add(((payload.size.toLong() shr shift) and 0xff).toByte())
                }
            }
        }
        header.addAll(mask.toList())
        val out = ByteArray(header.size + payload.size)
        for (index in header.indices) out[index] = header[index]
        for (index in payload.indices) {
            out[header.size + index] = (payload[index].toInt() xor mask[index % 4].toInt()).toByte()
        }
        return out
    }

    /** Read exactly one frame. Null at the end of the stream. */
    fun readFrame(input: InputStream): Frame? {
        val first = input.read()
        if (first < 0) return null
        val second = input.read()
        if (second < 0) return null

        val fin = (first and 0x80) != 0
        val opcode = first and 0x0f
        val masked = (second and 0x80) != 0
        var length = (second and 0x7f).toLong()
        if (length == 126L) {
            length = ((readByte(input) shl 8) or readByte(input)).toLong()
        } else if (length == 127L) {
            length = 0L
            for (index in 0 until 8) length = (length shl 8) or readByte(input).toLong()
        }
        if (length > MAX_PAYLOAD) throw PresenceException(null, "Epic Connect sent a message that is too large.")

        val mask = if (masked) ByteArray(4) { readByte(input).toByte() } else null
        val payload = ByteArray(length.toInt())
        var read = 0
        while (read < payload.size) {
            val count = input.read(payload, read, payload.size - read)
            if (count < 0) return null
            read += count
        }
        if (mask != null) {
            for (index in payload.indices) {
                payload[index] = (payload[index].toInt() xor mask[index % 4].toInt()).toByte()
            }
        }
        return Frame(opcode, payload, fin)
    }

    private fun readByte(input: InputStream): Int {
        val byte = input.read()
        if (byte < 0) throw PresenceException(null, "Epic Connect closed the connection.")
        return byte
    }

    private const val MAX_PAYLOAD = 1 shl 20
}
