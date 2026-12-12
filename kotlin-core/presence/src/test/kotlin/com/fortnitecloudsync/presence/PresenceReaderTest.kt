package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.PartyResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceReaderTest {

    @Test
    fun theProvenAnswerIsSpokenAsFortyNinePlayers() {
        val rest = PresenceRest(ReplayTransport(PartyResponse(200, Fixtures.text("presence_now.json"))))
        val reader = PresenceReader(rest, ACCOUNT) { PRESENCE_TOKEN }

        val reading = reader.read()

        assertEquals(PresenceSource.REST, reading.source)
        assertEquals(49, reading.playersLeft)
        assertEquals("49 players left", reading.spoken)
        assertEquals("", reading.note)
    }

    @Test
    fun aRecordWithoutThePropSaysNothingAndInventsNothing() {
        val body = Fixtures.text("presence_now.json").replace("\"Event_PlayersAlive\":\"s49\",", "")
        val rest = PresenceRest(ReplayTransport(PartyResponse(200, body)))
        val reader = PresenceReader(rest, ACCOUNT) { PRESENCE_TOKEN }

        val reading = reader.read()

        assertEquals(PresenceSource.REST, reading.source)
        assertNull(reading.playersLeft)
        assertNull("no sentence, so TalkBack says no number", reading.spoken)
        assertEquals("the record has no players-left prop", reading.note)
    }

    @Test
    fun aRefusalGivesNoNumberAndKeepsTheStatusForTheLog() {
        val rest = PresenceRest(ReplayTransport(PartyResponse(403, "{}")))
        val reader = PresenceReader(rest, ACCOUNT) { PRESENCE_TOKEN }

        val reading = reader.read()

        assertEquals(PresenceSource.NONE, reading.source)
        assertNull(reading.playersLeft)
        assertNull(reading.spoken)
        assertTrue(reading.note.contains("403"))
    }

    @Test
    fun aMissingSessionTokenSaysSoAndMakesNoCall() {
        val transport = ReplayTransport(PartyResponse(200, "[]"))
        val reader = PresenceReader(PresenceRest(transport), ACCOUNT) {
            throw PresenceException.noSignIn("read presence")
        }

        val reading = reader.read()

        assertEquals(PresenceSource.NONE, reading.source)
        assertNull(reading.spoken)
        assertTrue(transport.requests.isEmpty())
    }
}
