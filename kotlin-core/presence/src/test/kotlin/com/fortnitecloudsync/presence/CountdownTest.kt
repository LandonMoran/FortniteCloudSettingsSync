package com.fortnitecloudsync.presence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The countdown rules. Each test is one rule the owner asked for, with the exact
 * mode, playlist and count that the presence record carries.
 */
class CountdownTest {

    private fun record(
        count: Int?,
        playlist: String? = "Playlist_DefaultSolo",
        richPresence: String? = MatchPresence.IN_MATCH,
        inZone: Boolean? = true,
        namespaceMatched: Boolean = true
    ) = PresenceRecord(
        accountId = "0123456789abcdef0123456789abcdef",
        playersLeft = count,
        richPresence = richPresence,
        namespaceMatched = namespaceMatched,
        playlist = playlist,
        inZone = inZone
    )

    private fun speech() = CountdownSpeech()

    @Test
    fun a_forty_player_mode_never_fires_fifty() {
        // Reload: 40 players. A count of 45 says nothing, because 50 is not a
        // moment in this mode, and 45 is above every threshold it has.
        val reload = speech()
        assertNull(reload.onReading(record(45, "Playlist_RopeSmileSolo"), 0L))
        assertEquals(MatchMode.RELOAD, reload.currentMode)
        assertTrue(reload.spokenThresholds.isEmpty())

        // Even a count of exactly 50 is not spoken: 50 is above the start count.
        assertNull(reload.onReading(record(50, "Playlist_RopeSmileSolo"), 1_000L))

        // The 25 threshold does fire.
        assertEquals("25 players remaining", reload.onReading(record(25, "Playlist_RopeSmileSolo"), 2_000L))
    }

    @Test
    fun reload_thresholds_are_twenty_five_ten_and_five() {
        assertEquals(listOf(25, 10, 5), MatchMode.RELOAD.allowedThresholds)
        assertEquals(40, MatchMode.RELOAD.startCount)
        assertEquals(listOf(25, 10, 5), MatchMode.BLITZ.allowedThresholds)
        assertEquals(32, MatchMode.BLITZ.startCount)
        assertEquals(listOf(50, 25, 10, 5), MatchMode.BATTLE_ROYALE.allowedThresholds)
        assertEquals(100, MatchMode.BATTLE_ROYALE.startCount)
    }

    @Test
    fun battle_royale_speaks_fifty_at_forty_nine_left() {
        val br = speech()
        // The number spoken is the count in the record, not the threshold.
        assertEquals("49 players remaining", br.onReading(record(49, "Playlist_DefaultSolo"), 0L))
    }

    @Test
    fun zero_build_is_battle_royale() {
        val zeroBuild = speech()
        assertEquals("24 players remaining", zeroBuild.onReading(record(24, "Playlist_NoBuildBR_Solo"), 0L))
        assertEquals(MatchMode.BATTLE_ROYALE, zeroBuild.currentMode)
    }

    @Test
    fun blitz_royale_starts_at_thirty_two() {
        val blitz = speech()
        assertEquals(MatchMode.BLITZ, MatchModes.fromPlaylist("Playlist_BlitzRoyale"))
        assertEquals("25 players remaining", blitz.onReading(record(25, "Playlist_BlitzRoyale"), 0L))
    }

    @Test
    fun an_unknown_mode_says_nothing_above_twenty_five() {
        val unknown = speech()
        assertEquals(MatchMode.UNKNOWN, MatchModes.fromPlaylist("Playlist_ShowdownAlt_Solo"))
        assertNull(unknown.onReading(record(60, "Playlist_ShowdownAlt_Solo"), 0L))
        assertNull(unknown.onReading(record(26, "Playlist_ShowdownAlt_Solo"), 1_000L))
        assertEquals("25 players remaining", unknown.onReading(record(25, "Playlist_ShowdownAlt_Solo"), 2_000L))
    }

    @Test
    fun a_missing_playlist_is_an_unknown_mode() {
        assertNull(speech().onReading(record(40, null), 0L))
        assertEquals(MatchMode.UNKNOWN, MatchModes.fromPlaylist(null))
        assertEquals(MatchMode.UNKNOWN, MatchModes.fromPlaylist(""))
    }

    @Test
    fun one_threshold_is_said_once() {
        val br = speech()
        assertEquals("25 players remaining", br.onReading(record(25), 0L))
        assertNull(br.onReading(record(25), 15_000L))
        assertNull(br.onReading(record(24), 30_000L))
        assertNull(br.onReading(record(23), 45_000L))
        assertEquals("10 players remaining", br.onReading(record(10), 60_000L))
        assertNull(br.onReading(record(9), 75_000L))
        assertEquals("5 players remaining", br.onReading(record(5), 90_000L))
        assertNull(br.onReading(record(4), 105_000L))
    }

    @Test
    fun a_later_rise_is_never_spoken_again() {
        val br = speech()
        assertEquals("49 players remaining", br.onReading(record(49), 0L))
        assertNull(br.onReading(record(60), 15_000L))
        assertNull(br.onReading(record(49), 30_000L))
        assertNull(br.onReading(record(48), 45_000L))
        // The next threshold still works.
        assertEquals("24 players remaining", br.onReading(record(24), 60_000L))
    }

    @Test
    fun a_jump_says_the_number_once_and_arms_every_passed_threshold() {
        val br = speech()
        // 60 to 8 passes 50, 25 and 10. One sentence, then silence.
        assertEquals("8 players remaining", br.onReading(record(8), 0L))
        assertEquals(setOf(50, 25, 10), br.spokenThresholds)
        assertNull(br.onReading(record(7), 15_000L))
        assertEquals("5 players remaining", br.onReading(record(5), 30_000L))
    }

    @Test
    fun a_new_playlist_starts_a_new_match_and_arms_the_thresholds() {
        val br = speech()
        assertEquals("25 players remaining", br.onReading(record(25, "Playlist_DefaultSolo"), 0L))
        assertEquals(1, br.matchesStarted)
        // The same count in a new match, on a new playlist, is spoken again.
        assertEquals("25 players remaining", br.onReading(record(25, "Playlist_RopeSmileSolo"), 15_000L))
        assertEquals(2, br.matchesStarted)
        assertEquals(MatchMode.RELOAD, br.currentMode)
    }

    @Test
    fun the_match_word_becoming_in_match_starts_a_new_match() {
        val br = speech()
        assertEquals("25 players remaining", br.onReading(record(25), 0L))
        // The lobby, then the same playlist in a new match.
        assertNull(br.onReading(record(null, "Playlist_DefaultSolo", MatchPresence.LOBBY, false), 15_000L))
        assertEquals("25 players remaining", br.onReading(record(25, "Playlist_DefaultSolo"), 30_000L))
        assertEquals(2, br.matchesStarted)
    }

    @Test
    fun a_lobby_says_nothing() {
        val br = speech()
        assertNull(
            br.onReading(record(49, "Playlist_DefaultSolo", MatchPresence.LOBBY, false), 0L)
        )
        // `sAthenaLobby` alone is enough, even with a number in the record.
        assertNull(br.onReading(record(49, "Playlist_DefaultSolo", MatchPresence.LOBBY, null), 1_000L))
        // `bfalse` alone is enough too.
        assertNull(br.onReading(record(49, "Playlist_DefaultSolo", MatchPresence.IN_MATCH, false), 2_000L))
    }

    @Test
    fun a_missing_number_says_nothing() {
        val br = speech()
        assertNull(br.onReading(record(null), 0L))
        assertNull(br.onReading(null, 15_000L))
        assertTrue(br.spokenThresholds.isEmpty())
    }

    @Test
    fun another_games_record_says_nothing() {
        assertNull(speech().onReading(record(49, "Playlist_DefaultSolo", namespaceMatched = false), 0L))
    }

    @Test
    fun a_negative_count_says_nothing() {
        assertNull(speech().onReading(record(-1), 0L))
    }

    @Test
    fun an_old_reading_is_known_to_be_old() {
        val br = speech()
        assertFalse(br.isStale(0L))
        br.onReading(record(49), 1_000L)
        assertFalse(br.isStale(30_000L))
        assertTrue(br.isStale(60_000L))
    }

    @Test
    fun the_playlist_names_the_mode() {
        assertEquals(MatchMode.RELOAD, MatchModes.fromPlaylist("Playlist_RopeSmileSolo"))
        assertEquals(MatchMode.RELOAD, MatchModes.fromPlaylist("Playlist_RopeSmileDuo"))
        assertEquals(MatchMode.BLITZ, MatchModes.fromPlaylist("Playlist_BlitzRoyale"))
        assertEquals(MatchMode.BATTLE_ROYALE, MatchModes.fromPlaylist("Playlist_DefaultSquad"))
        assertEquals(MatchMode.BATTLE_ROYALE, MatchModes.fromPlaylist("Playlist_DefaultTrios"))
        assertEquals(MatchMode.BATTLE_ROYALE, MatchModes.fromPlaylist("Playlist_NoBuildBR_Duo"))
        assertEquals(MatchMode.UNKNOWN, MatchModes.fromPlaylist("Playlist_SomethingNew"))
    }

    @Test
    fun the_recorded_payload_names_reload() {
        val root = com.fortnitecloudsync.eosparties.Json.parse(Fixtures.text("presence_now.json")) as List<*>
        val self = root.first() as Map<*, *>
        val presence = (self["presences"] as List<*>).first() as Map<*, *>
        @Suppress("UNCHECKED_CAST")
        val record = PresenceUpdate.parsePresence(presence as Map<String, Any?>)

        assertEquals("Playlist_RopeSmileSolo", record.playlist)
        assertEquals(true, record.inZone)
        assertEquals(MatchMode.RELOAD, record.mode)
        assertTrue(record.inMatch)
        assertEquals(false, record.inLobby)
        // 49 left in a Reload match is above every threshold Reload has, so it is
        // not spoken. Thirty seconds later, 25 left is.
        val speech = CountdownSpeech()
        assertNull(speech.onReading(record, 0L))
        val later = record.copy(playersLeft = 25)
        assertEquals("25 players remaining", speech.onReading(later, 15_000L))
    }
}
