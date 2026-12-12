package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.PartyResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceReaderTest {

    private var socketOpened = false

    private fun connect(record: PresenceRecord?) = EpicConnectPresence(
        accountId = ACCOUNT,
        connectionFactory = {
            socketOpened = true
            object : StompConnection {
                private var done = false
                override fun receive(timeoutMs: Int): ByteArray? {
                    if (done) return null
                    done = true
                    val body = """{"type":"presence.v1.UPDATE","payload":{"accountId":"$ACCOUNT",""" +
                        """"perNs":[{"ns":"$DEPLOYMENT","props":""" +
                        (record?.playersLeft?.let { """{"Event_PlayersAlive":"s$it"}""" } ?: "{}") +
                        """}]}}"""
                    return ("CONNECTED\nversion:1.2\n\n\u0000" +
                        "MESSAGE\nsubscription:presence\n\n" + body + "\u0000").toByteArray()
                }
                override fun send(frame: String) {}
                override fun close() {}
            }
        },
        totalTimeoutMs = 60_000
    )

    @Test
    fun theSocketIsUsedWhenTheRestRouteIsRefused() {
        val rest = PresenceRest(ReplayTransport(PartyResponse(404, Fixtures.text("presence_not_found.json"))))
        val reader = PresenceReader(rest, connect(PresenceRecord(ACCOUNT, 5, true)), ACCOUNT) { "eos-presence-token" }

        val reading = reader.read()

        assertEquals(PresenceSource.CONNECT, reading.source)
        assertEquals(5, reading.playersLeft)
        assertEquals("5 players left", reading.spoken)
        assertTrue(reading.note.contains("404"))
    }

    @Test
    fun theRestAnswerWinsWhenItHasTheNumber() {
        val rest = PresenceRest(ReplayTransport(PartyResponse(200, Fixtures.text("presence_record.json"))))
        val reader = PresenceReader(rest, connect(PresenceRecord(ACCOUNT, 5, true)), ACCOUNT) { "eos-presence-token" }

        val reading = reader.read()

        assertEquals(PresenceSource.REST, reading.source)
        assertEquals(7, reading.playersLeft)
        assertEquals(false, socketOpened)
    }

    @Test
    fun aRestRecordWithoutThePropIsAnAnswerAndNeedsNoSocket() {
        val body = Fixtures.text("presence_record.json").replace("\"Event_PlayersAlive\":\"s7\",", "")
        val rest = PresenceRest(ReplayTransport(PartyResponse(200, body)))
        val reader = PresenceReader(rest, connect(PresenceRecord(ACCOUNT, 5, true)), ACCOUNT) { "eos-presence-token" }

        val reading = reader.read()

        assertEquals(PresenceSource.REST, reading.source)
        assertNull(reading.playersLeft)
        assertNull(reading.spoken)
        assertEquals(false, socketOpened)
    }

    @Test
    fun nothingIsInventedWhenNoNumberArrives() {
        val rest = PresenceRest(ReplayTransport(PartyResponse(405, "{}")))
        val reader = PresenceReader(rest, connect(null), ACCOUNT) { "eos-presence-token" }

        val reading = reader.read()

        assertEquals(PresenceSource.CONNECT, reading.source)
        assertNull(reading.playersLeft)
        assertNull("no sentence, so TalkBack says no number", reading.spoken)
    }

    @Test
    fun aMissingSessionTokenSaysSoAndMakesNoCall() {
        val transport = ReplayTransport(PartyResponse(200, ""))
        val reader = PresenceReader(
            PresenceRest(transport),
            connect(PresenceRecord(ACCOUNT, 5, true)),
            ACCOUNT
        ) { throw PresenceException.noSignIn("read presence") }

        val reading = reader.read()

        assertEquals(PresenceSource.NONE, reading.source)
        assertNull(reading.spoken)
        assertTrue(transport.requests.isEmpty())
    }
}
