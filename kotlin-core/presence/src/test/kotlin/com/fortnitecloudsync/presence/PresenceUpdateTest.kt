package com.fortnitecloudsync.presence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceUpdateTest {

    @Test
    fun theRecordedUpdateGivesFourPlayers() {
        val record = PresenceUpdate.parseMessage(Fixtures.text("presence_update.json"))

        assertEquals(ACCOUNT, record?.accountId)
        assertEquals(4, record?.playersLeft)
        assertEquals(true, record?.namespaceMatched)
    }

    @Test
    fun anUpdateWithoutThePropHasNoNumber() {
        val body = Fixtures.text("presence_update.json").replace("\"Event_PlayersAlive\":\"s4\",", "")
        val record = PresenceUpdate.parseMessage(body)

        assertEquals(ACCOUNT, record?.accountId)
        assertNull(record?.playersLeft)
    }

    @Test
    fun aPartySizeIsNeverReadAsPlayersLeft() {
        // The two names that look like a count but are not one.
        val body = Fixtures.text("presence_update.json")
            .replace("\"Event_PlayersAlive\":\"s4\",", "")
            .replace("\"Event_PartySize\":\"s2\"", "\"Event_PartySize\":\"s9\"")
            .replace("\"Event_PartyMaxSize\":\"s16\"", "\"ServerPlayerCount\":\"s88\"")
        assertNull(PresenceUpdate.parseMessage(body)?.playersLeft)
    }

    @Test
    fun typedValuesAreRead() {
        assertEquals(4, PresenceUpdate.typedInt("s4"))
        assertEquals(4, PresenceUpdate.typedInt("i4"))
        assertEquals(4, PresenceUpdate.typedInt("4"))
        assertEquals(4, PresenceUpdate.typedInt(4L))
        assertEquals(12, PresenceUpdate.typedInt(" s12 "))
        assertNull(PresenceUpdate.typedInt("m{\"players\":4}"))
        assertNull(PresenceUpdate.typedInt("btrue"))
        assertNull(PresenceUpdate.typedInt(""))
        assertNull(PresenceUpdate.typedInt("-1"))
        assertNull(PresenceUpdate.typedInt(null))
    }

    @Test
    fun theLegacyPropNameIsReadToo() {
        val props = mapOf<String, Any?>("Event_PlayersAlive_s" to "0")
        assertEquals(0, PresenceUpdate.playersAlive(props))
    }

    @Test
    fun anotherMessageTypeIsNotPresence() {
        assertNull(
            PresenceUpdate.parseMessage("""{"type":"party.v1.UPDATE","payload":{"accountId":"$ACCOUNT"}}""")
        )
    }

    @Test
    fun aMessageWithNoNamespaceHasNoNumber() {
        val body = """{"type":"presence.v1.UPDATE","payload":{"accountId":"$ACCOUNT",""" +
            """"perNs":[{"ns":"a1b2c3d4e5f64789a0b1c2d3e4f56789","props":{"Event_PlayersAlive":"s4"}}]}}"""
        val record = PresenceUpdate.parseMessage(body)

        assertEquals(ACCOUNT, record?.accountId)
        assertFalse(record!!.namespaceMatched)
        assertNull(record.playersLeft)
    }

    @Test
    fun aMessageWithNoTypeIsAcceptedWhenItCarriesThePayload() {
        val body = """{"payload":{"accountId":"$ACCOUNT","perNs":[{"ns":"$DEPLOYMENT",""" +
            """"props":{"Event_PlayersAlive":"s3"}}]}}"""
        assertEquals(3, PresenceUpdate.parseMessage(body)?.playersLeft)
    }

    @Test
    fun theSentenceSaysNothingWithoutANumber() {
        assertNull(PlayersLeftSpeech.line(null))
        assertEquals("0 players left", PlayersLeftSpeech.line(0))
        assertEquals("1 player left", PlayersLeftSpeech.line(1))
        assertEquals("7 players left", PlayersLeftSpeech.line(7))
        assertTrue(PresenceUpdate.isUpdateType("presence.v1.UPDATE"))
    }
}
