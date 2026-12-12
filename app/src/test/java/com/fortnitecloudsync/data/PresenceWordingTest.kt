package com.fortnitecloudsync.data

import com.fortnitecloudsync.presence.PlayersLeftSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Party tab shows this exact line, so it is pinned here too. */
class PresenceWordingTest {

    @Test
    fun noNumberMeansNoSentence() {
        assertNull(PlayersLeftSpeech.line(null))
    }

    @Test
    fun onePlayerIsSingular() {
        assertEquals("1 player left", PlayersLeftSpeech.line(1))
    }

    @Test
    fun otherCountsArePlain() {
        assertEquals("7 players left", PlayersLeftSpeech.line(7))
        assertEquals("0 players left", PlayersLeftSpeech.line(0))
    }
}
