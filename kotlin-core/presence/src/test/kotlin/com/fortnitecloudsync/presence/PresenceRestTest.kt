package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.PartyResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceRestTest {

    private fun rest(transport: ReplayTransport) = PresenceRest(transport)

    @Test
    fun theReadIsTheRecordedShape() {
        val transport = ReplayTransport(PartyResponse(200, Fixtures.text("presence_record.json")))
        rest(transport).read("eos-presence-token", ACCOUNT)

        assertEquals(Fixtures.text("rest_request.txt"), Fixtures.dump(transport.only()))
    }

    @Test
    fun theRecordedAnswerGivesSevenPlayers() {
        val transport = ReplayTransport(PartyResponse(200, Fixtures.text("presence_record.json")))
        val answer = rest(transport).read("eos-presence-token", ACCOUNT)

        assertTrue(answer.isUsable)
        assertEquals(1, answer.records.size)
        assertEquals(ACCOUNT, answer.records.first().accountId)
        assertEquals(7, answer.records.first().playersLeft)
        assertEquals(true, answer.records.first().namespaceMatched)
    }

    @Test
    fun aNotFoundAnswerIsNotUsableAndHoldsNoNumber() {
        val transport = ReplayTransport(PartyResponse(404, Fixtures.text("presence_not_found.json")))
        val answer = rest(transport).read("eos-presence-token", ACCOUNT)

        assertFalse(answer.isUsable)
        assertEquals(404, answer.status)
        assertTrue(answer.records.isEmpty())
    }

    @Test
    fun aRecordWithoutThePropHasNoNumber() {
        val body = Fixtures.text("presence_record.json").replace("\"Event_PlayersAlive\":\"s7\",", "")
        val transport = ReplayTransport(PartyResponse(200, body))
        val answer = rest(transport).read("eos-presence-token", ACCOUNT)

        assertTrue(answer.isUsable)
        assertNull(answer.records.first().playersLeft)
    }

    @Test
    fun aRecordForAnotherGameHasNoFortniteNamespace() {
        val body = Fixtures.text("presence_record.json")
            .replace(DEPLOYMENT, "a1b2c3d4e5f64789a0b1c2d3e4f56789")
        val transport = ReplayTransport(PartyResponse(200, body))
        val answer = rest(transport).read("eos-presence-token", ACCOUNT)

        assertEquals(false, answer.records.first().namespaceMatched)
        assertNull(answer.records.first().playersLeft)
    }
}
