package com.fortnitecloudsync.presence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StompTest {

    @Test
    fun theConnectFrameIsTheOneHeRecorded() {
        // Written with explicit line ends and a NUL terminator, so the test pins
        // the bytes and not the formatting.
        val expected = "CONNECT\n" +
            "accept-version:1.2\n" +
            "host:connect.epicgames.dev\n" +
            "heart-beat:0,0\n" +
            "\n" +
            "\u0000"
        assertEquals(expected, Stomp.connectFrame())
    }

    @Test
    fun theSubscribeDestinationIsTheDeploymentThenTheAccount() {
        val expected = "SUBSCRIBE\n" +
            "id:presence\n" +
            "destination:62a9473a2dca46b29ccf17577fcf42d7/account/0123456789abcdef0123456789abcdef\n" +
            "\n" +
            "\u0000"
        assertEquals(
            expected,
            Stomp.subscribeFrame(EpicConnectPresence.SUBSCRIPTION_ID, EpicPresence.connectDestination(DEPLOYMENT, ACCOUNT))
        )
    }

    @Test
    fun aFrameIsParsedWithItsCommandHeadersAndBody() {
        val frame = StompFrameBuffer.parse(
            "MESSAGE\nsubscription:presence\ncontent-type:application/json\n\n" +
                """{"type":"presence.v1.UPDATE"}"""
        )

        assertEquals("MESSAGE", frame?.command)
        assertEquals("presence", frame?.header("subscription"))
        assertEquals("application/json", frame?.header("Content-Type"))
        assertEquals("""{"type":"presence.v1.UPDATE"}""", frame?.body)
    }

    @Test
    fun theBufferHandsBackWholeFramesOnly() {
        val buffer = StompFrameBuffer()
        val first = "CONNECTED\nversion:1.2\n\n\u0000"
        val second = "MESSAGE\nsubscription:presence\n\n" + Fixtures.text("presence_update.json") + "\u0000"
        val bytes = (first + second).toByteArray(Charsets.UTF_8)

        // A half frame gives nothing, then the rest gives both.
        assertTrue(buffer.feed(bytes, 10).isEmpty())
        val frames = buffer.feed(bytes.copyOfRange(10, bytes.size))
        assertEquals(2, frames.size)
        assertEquals("CONNECTED", frames[0].command)
        assertEquals("MESSAGE", frames[1].command)
    }

    @Test
    fun aHeartBeatIsNotAFrame() {
        assertEquals(0, StompFrameBuffer().feed("\n\n".toByteArray()).size)
    }

    @Test
    fun onlyMessagesCarryAPresenceBody() {
        val connected = StompFrame("CONNECTED", mapOf("version" to "1.2"), "")
        assertNull(Stomp.presenceBody(connected))
        assertNull(Stomp.presenceBody(StompFrame("MESSAGE", emptyMap(), "   ")))
    }
}
