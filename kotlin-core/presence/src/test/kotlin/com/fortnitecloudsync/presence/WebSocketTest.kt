package com.fortnitecloudsync.presence

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class WebSocketTest {

    @Test
    fun theUpgradeRequestIsTheRecordedShape() {
        val headers = WebSocketStompConnection("eos-presence-token").headers()
        val request = WebSocketHandshake.request(
            host = "connect.epicgames.dev",
            path = "/",
            extraHeaders = headers,
            key = "dGhlIHNhbXBsZSBub25jZQ=="
        )

        // The three Epic headers, with the exact names and the empty device id.
        val expected = "GET / HTTP/1.1\r\n" +
            "Host: connect.epicgames.dev\r\n" +
            "Upgrade: websocket\r\n" +
            "Connection: Upgrade\r\n" +
            "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\n" +
            "Sec-WebSocket-Version: 13\r\n" +
            "Authorization: Bearer eos-presence-token\r\n" +
            "Epic-Connect-Device-Id: \r\n" +
            "Epic-Connect-Protocol: stomp\r\n" +
            "\r\n"
        assertEquals(expected, request)
    }

    @Test
    fun theEpicHeadersAreOnlyTheThree() {
        val headers = WebSocketStompConnection("eos-presence-token").headers()
        assertEquals(
            listOf("Authorization", "Epic-Connect-Device-Id", "Epic-Connect-Protocol"),
            headers.keys.toList()
        )
        assertEquals("", headers["Epic-Connect-Device-Id"])
        assertEquals("stomp", headers["Epic-Connect-Protocol"])
    }

    @Test
    fun aMaskedClientFrameDecodesBackToItsText() {
        val payload = "CONNECT\nhost:connect.epicgames.dev\n\n\u0000".toByteArray(Charsets.UTF_8)
        val mask = byteArrayOf(1, 2, 3, 4)
        val frame = WebSocketFrames.encode(WebSocketFrames.TEXT, payload, mask)

        // The client frame must be masked: bit 0x80 of the second byte.
        assertEquals(0x81, frame[0].toInt() and 0xff)
        assertEquals(0x80, frame[1].toInt() and 0x80)

        val back = WebSocketFrames.readFrame(ByteArrayInputStream(frame))
        assertEquals(WebSocketFrames.TEXT, back?.opcode)
        assertArrayEquals(payload, back?.payload)
    }

    @Test
    fun aServerFrameWithTheExtendedLengthDecodes() {
        val payload = ByteArray(130) { 'a'.code.toByte() }
        val raw = StringBuilder()
        raw.append(0x81.toChar()) // FIN + text
        raw.append(126.toChar()) // the 16-bit length form
        raw.append(((payload.size shr 8) and 0xff).toChar())
        raw.append((payload.size and 0xff).toChar())
        val header = raw.toString().toByteArray(Charsets.ISO_8859_1)
        val input = ByteArrayInputStream(header + payload)

        val frame = WebSocketFrames.readFrame(input)
        assertEquals(WebSocketFrames.TEXT, frame?.opcode)
        assertEquals(true, frame?.fin)
        assertArrayEquals(payload, frame?.payload)
    }

    @Test
    fun theAcceptValueFollowsTheStandardExample() {
        // RFC 6455 section 1.3.
        assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", WebSocketHandshake.accept("dGhlIHNhbXBsZSBub25jZQ=="))
    }
}
