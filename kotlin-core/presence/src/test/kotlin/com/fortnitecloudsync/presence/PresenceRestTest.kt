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
        val transport = ReplayTransport(PartyResponse(200, Fixtures.text("presence_now.json")))
        rest(transport).read(PRESENCE_TOKEN, ACCOUNT)

        assertEquals(Fixtures.text("rest_request.txt"), Fixtures.dump(transport.only()))
    }

    @Test
    fun theUrlAsksForBothCircles() {
        assertEquals(
            "https://presence-public-service-prod.ol.epicgames.com" +
                "/presence/api/v1/_/$ACCOUNT/presence?circle=self&circle=friends",
            PresenceRest(ReplayTransport(PartyResponse(200, "[]"))).url(ACCOUNT)
        )
    }

    @Test
    fun theProvenAnswerGivesFortyNinePlayers() {
        val transport = ReplayTransport(PartyResponse(200, Fixtures.text("presence_now.json")))
        val answer = rest(transport).read(PRESENCE_TOKEN, ACCOUNT)

        assertTrue(answer.isUsable)
        assertEquals(ACCOUNT, answer.record?.accountId)
        assertEquals(49, answer.record?.playersLeft)
        assertEquals("AthenaGameWithPlayers", answer.record?.richPresence)
        assertEquals(true, answer.record?.namespaceMatched)
    }

    @Test
    fun aFriendsNumberIsNeverRead() {
        // The fixture's friends circle says 12. The self circle says 49.
        val body = Fixtures.text("presence_now.json")
        val record = rest(ReplayTransport(PartyResponse(200, body))).selfRecord(body, ACCOUNT)

        assertEquals(49, record?.playersLeft)
    }

    @Test
    fun aNotFoundAnswerIsNotUsable() {
        val transport = ReplayTransport(PartyResponse(404, Fixtures.text("presence_not_found.json")))
        val answer = rest(transport).read(PRESENCE_TOKEN, ACCOUNT)

        assertFalse(answer.isUsable)
        assertEquals(404, answer.status)
        assertNull(answer.record)
    }

    @Test
    fun aLobbyRecordHasNoNumber() {
        val body = Fixtures.text("presence_now.json")
            .replace("\"Event_PlayersAlive\":\"s49\",", "")
            .replace("sAthenaGameWithPlayers", "sAthenaLobby")
            .replace("\"IsInZone\":\"btrue\"", "\"IsInZone\":\"bfalse\"")
        val record = rest(ReplayTransport(PartyResponse(200, body))).selfRecord(body, ACCOUNT)

        assertEquals("AthenaLobby", record?.richPresence)
        assertNull(record?.playersLeft)
    }

    @Test
    fun anotherGameHasNoFortniteNamespace() {
        val body = Fixtures.text("presence_now.json").replace(DEPLOYMENT, "a1b2c3d4e5f64789a0b1c2d3e4f56789")
        val record = rest(ReplayTransport(PartyResponse(200, body))).selfRecord(body, ACCOUNT)

        assertEquals(false, record?.namespaceMatched)
        assertNull(record?.playersLeft)
    }

    @Test
    fun anAnswerWithNoCircleFieldStillGivesTheFirstPresence() {
        val body = """[{"presences":[{"accountId":"$ACCOUNT","perNs":[""" +
            """{"ns":"$DEPLOYMENT","props":{"Event_PlayersAlive":"i7"}}]}]}]"""
        val record = rest(ReplayTransport(PartyResponse(200, body))).selfRecord(body, ACCOUNT)

        assertEquals(7, record?.playersLeft)
    }

    @Test
    fun anEmptyAnswerHasNoRecord() {
        val record = rest(ReplayTransport(PartyResponse(200, "[]"))).selfRecord("[]", ACCOUNT)
        assertNull(record)
    }
}
