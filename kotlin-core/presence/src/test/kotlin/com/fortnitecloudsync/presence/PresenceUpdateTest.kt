package com.fortnitecloudsync.presence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceUpdateTest {

    private fun props(): Map<String, Any?> {
        // The props of the self entry in the recorded payload.
        val root = com.fortnitecloudsync.eosparties.Json.parse(Fixtures.text("presence_now.json"))
        val circles = root as List<*>
        val self = circles.first() as Map<*, *>
        val presence = (self["presences"] as List<*>).first() as Map<*, *>
        val entry = (presence["perNs"] as List<*>).first() as Map<*, *>
        @Suppress("UNCHECKED_CAST")
        return entry["props"] as Map<String, Any?>
    }

    @Test
    fun theRecordedPropsGiveFortyNinePlayers() {
        assertEquals(49, PresenceUpdate.playersAlive(props()))
    }

    @Test
    fun theConsoleClientPublishesTheNumber() {
        // EOS_Platform is XBL in the recorded payload: the Xbox client sends it.
        assertEquals("XBL", PresenceUpdate.typedText(props()["EOS_Platform"]))
        assertEquals("AthenaGameWithPlayers", PresenceUpdate.typedText(props()[EpicPresence.PROP_RICH_PRESENCE]))
        assertEquals(true, PresenceUpdate.typedBool(props()["IsInZone"]))
        assertEquals("Playlist_RopeSmileSolo", PresenceUpdate.typedText(props()["GamePlaylistName"]))
    }

    @Test
    fun theTypePrefixIsStripped() {
        assertEquals(49, PresenceUpdate.typedInt("s49"))
        assertEquals(49, PresenceUpdate.typedInt("i49"))
        assertEquals(49, PresenceUpdate.typedInt("49"))
        assertEquals(49, PresenceUpdate.typedInt(49L))
        assertEquals("AthenaGameWithPlayers", PresenceUpdate.typedText("sAthenaGameWithPlayers"))
        assertEquals("AthenaGameWithPlayers", PresenceUpdate.typedText("AthenaGameWithPlayers"))
        assertEquals(true, PresenceUpdate.typedBool("btrue"))
        assertEquals(false, PresenceUpdate.typedBool("bfalse"))
        assertNull(PresenceUpdate.typedInt("m{\"players\":4}"))
        assertNull(PresenceUpdate.typedText("m{\"players\":4}"))
        assertNull(PresenceUpdate.typedBool("m{\"in\":true}"))
        assertNull(PresenceUpdate.typedInt(""))
        assertNull(PresenceUpdate.typedInt("-1"))
        assertNull(PresenceUpdate.typedInt(null))
    }

    @Test
    fun aPartySizeIsNeverReadAsPlayersLeft() {
        // Three counts that are not the players-left number.
        val props = mapOf<String, Any?>(
            "Event_PartySize" to "s4",
            "Event_PartyMaxSize" to "s16",
            "Event_PartiesAlive" to "s24"
        )
        assertNull(PresenceUpdate.playersAlive(props))
    }

    @Test
    fun theLegacyPropNameIsReadToo() {
        assertEquals(0, PresenceUpdate.playersAlive(mapOf("Event_PlayersAlive_s" to "0")))
    }

    @Test
    fun anotherGameNamespaceHasNoNumber() {
        val presence = mapOf<String, Any?>(
            "accountId" to ACCOUNT,
            "perNs" to listOf(mapOf("ns" to "a1b2c3d4e5f64789a0b1c2d3e4f56789", "props" to mapOf("Event_PlayersAlive" to "s4")))
        )
        val record = PresenceUpdate.parsePresence(presence)

        assertFalse(record.namespaceMatched)
        assertNull(record.playersLeft)
    }

    @Test
    fun theSentenceSaysNothingWithoutANumber() {
        assertNull(PlayersLeftSpeech.line(null))
        assertEquals("0 players left", PlayersLeftSpeech.line(0))
        assertEquals("1 player left", PlayersLeftSpeech.line(1))
        assertEquals("49 players left", PlayersLeftSpeech.line(49))
        assertTrue(PresenceUpdate.playersAlive(props())!! > 0)
    }
}
