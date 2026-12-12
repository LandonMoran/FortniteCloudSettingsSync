package com.fortnitecloudsync.presence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A connection that hands back recorded chunks, then closes. */
private class ScriptedConnection(private vararg val chunks: String) : StompConnection {

    val sent = mutableListOf<String>()
    private var index = 0
    var closed = false
        private set

    override fun receive(timeoutMs: Int): ByteArray? {
        val chunk = chunks.getOrNull(index) ?: return null
        index++
        return chunk.toByteArray(Charsets.UTF_8)
    }

    override fun send(frame: String) {
        sent.add(frame)
    }

    override fun close() {
        closed = true
    }
}

class EpicConnectPresenceTest {

    private fun connected() = "CONNECTED\nversion:1.2\nheart-beat:0,0\n\n\u0000"

    private fun update() = "MESSAGE\nsubscription:presence\ncontent-type:application/json\n\n" +
        Fixtures.text("presence_update.json") + "\u0000"

    @Test
    fun theReadSendsConnectThenSubscribeAndTakesTheNumber() {
        val connection = ScriptedConnection(connected(), update())
        val presence = EpicConnectPresence(
            accountId = ACCOUNT,
            connectionFactory = { connection },
            totalTimeoutMs = 60_000
        )

        val record = presence.read("eos-presence-token")

        assertEquals(4, record?.playersLeft)
        assertEquals(ACCOUNT, record?.accountId)
        assertEquals("CONNECT frame first", Stomp.connectFrame(), connection.sent[0])
        assertEquals(
            "then the subscribe frame for his account",
            Stomp.subscribeFrame("presence", "62a9473a2dca46b29ccf17577fcf42d7/account/$ACCOUNT"),
            connection.sent[1]
        )
        assertTrue("the socket is closed after the read", connection.closed)
    }

    @Test
    fun anUpdateWithoutThePropGivesNoNumber() {
        val body = Fixtures.text("presence_update.json").replace("\"Event_PlayersAlive\":\"s4\",", "")
        val connection = ScriptedConnection(
            connected(),
            "MESSAGE\nsubscription:presence\n\n" + body + "\u0000"
        )
        val presence = EpicConnectPresence(ACCOUNT, connectionFactory = { connection }, totalTimeoutMs = 60_000)

        assertNull(presence.read("eos-presence-token")?.playersLeft)
    }

    @Test
    fun anUpdateForAnotherAccountIsIgnored() {
        val body = Fixtures.text("presence_update.json").replace(ACCOUNT, OTHER_ACCOUNT)
        val connection = ScriptedConnection(
            connected(),
            "MESSAGE\nsubscription:presence\n\n" + body + "\u0000"
        )
        val presence = EpicConnectPresence(ACCOUNT, connectionFactory = { connection }, totalTimeoutMs = 60_000)

        assertNull(presence.read("eos-presence-token"))
    }

    @Test
    fun anErrorFrameGivesNoNumber() {
        val connection = ScriptedConnection(connected(), "ERROR\nmessage:bad\n\nnope\u0000")
        val presence = EpicConnectPresence(ACCOUNT, connectionFactory = { connection }, totalTimeoutMs = 60_000)

        assertNull(presence.read("eos-presence-token"))
    }

    @Test
    fun aQuietSocketGivesNoNumberAndCloses() {
        val connection = ScriptedConnection()
        val presence = EpicConnectPresence(ACCOUNT, connectionFactory = { connection }, totalTimeoutMs = 60_000)

        assertNull(presence.read("eos-presence-token"))
        assertTrue(connection.closed)
    }
}
