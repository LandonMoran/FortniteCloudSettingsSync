package com.fortnitecloudsync.presence

/**
 * The small part of STOMP 1.2 that Epic Connect needs: three frames out, and a
 * parser for the frames that come back.
 *
 * The shapes below follow what he recorded from the socket:
 *
 * * connect to `wss://connect.epicgames.dev` with the three Epic headers;
 * * send a CONNECT frame;
 * * send a SUBSCRIBE frame whose destination is
 *   `62a9473a2dca46b29ccf17577fcf42d7/account/{accountId}`;
 * * read MESSAGE frames whose body is a `presence.v1.UPDATE` JSON object.
 *
 * Unproven: the exact CONNECT headers Epic wants (`accept-version`, `host`,
 * `heart-beat`) and whether it requires a login/passcode. He did not record them.
 * The frames here are the smallest legal STOMP 1.2 request for an anonymous
 * connection, so they are a starting point, not a proven byte string.
 */
data class StompFrame(
    val command: String,
    val headers: Map<String, String>,
    val body: String
) {
    fun header(name: String): String? = headers.entries
        .firstOrNull { it.key.equals(name, ignoreCase = true) }
        ?.value
}

object Stomp {

    /** The frame terminator. Every frame ends with one NUL byte. */
    const val NUL = '\u0000'

    /** A CONNECT frame. No login or passcode: this is the anonymous shape. */
    fun connectFrame(
        host: String = EpicPresence.CONNECT_HOST,
        acceptVersion: String = "1.2",
        heartBeat: String = "0,0"
    ): String = buildString {
        append("CONNECT\n")
        append("accept-version:").append(acceptVersion).append('\n')
        append("host:").append(host).append('\n')
        append("heart-beat:").append(heartBeat).append('\n')
        append('\n')
        append(NUL)
    }

    /** A SUBSCRIBE frame with one header, `id`, and one `destination`. */
    fun subscribeFrame(id: String, destination: String): String = buildString {
        append("SUBSCRIBE\n")
        append("id:").append(id).append('\n')
        append("destination:").append(destination).append('\n')
        append('\n')
        append(NUL)
    }

    /**
     * The body of a MESSAGE frame, or null for another frame. A RECEIPT is
     * ignored, and so is an ERROR: the caller decides whether an error ends the
     * read.
     */
    fun presenceBody(frame: StompFrame): String? {
        if (frame.command != "MESSAGE") return null
        val body = frame.body.trim()
        return body.ifBlank { null }
    }
}

/**
 * Collects bytes from the socket and hands back whole frames.
 *
 * STOMP frames end at a NUL byte. Between frames the server may send bare line
 * feeds as heart-beats, and those produce no frame.
 */
class StompFrameBuffer(private val maxBytes: Int = 1 shl 20) {

    private val buffer = StringBuilder()

    fun feed(bytes: ByteArray, count: Int = bytes.size): List<StompFrame> {
        buffer.append(String(bytes, 0, count, Charsets.UTF_8))
        val frames = mutableListOf<StompFrame>()
        while (true) {
            val end = buffer.indexOf(Stomp.NUL)
            if (end < 0) break
            val raw = buffer.substring(0, end)
            buffer.delete(0, end + 1)
            val frame = parse(raw)
            if (frame != null) frames.add(frame)
        }
        // A frame this large is not presence. Drop it rather than grow forever.
        if (buffer.length > maxBytes) buffer.setLength(0)
        return frames
    }

    /** True when the buffer holds bytes but no complete frame yet. */
    fun hasPartial(): Boolean = buffer.isNotBlank()

    companion object {

        /** Parse one frame body without its NUL. A blank frame is a heart-beat. */
        fun parse(raw: String): StompFrame? {
            val text = raw.replace("\r\n", "\n")
            if (text.isBlank()) return null
            val separator = text.indexOf("\n\n")
            val head = if (separator < 0) text else text.substring(0, separator)
            val body = if (separator < 0) "" else text.substring(separator + 2)
            val lines = head.split('\n').filter { it.isNotEmpty() }
            if (lines.isEmpty()) return null
            val command = lines.first().trim()
            if (command.isEmpty()) return null
            val headers = LinkedHashMap<String, String>()
            for (line in lines.drop(1)) {
                val colon = line.indexOf(':')
                if (colon <= 0) continue
                headers[line.substring(0, colon).trim()] = line.substring(colon + 1)
            }
            return StompFrame(command, headers, body)
        }
    }
}
