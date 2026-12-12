package com.fortnitecloud.discovery

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class EpicModesTest {
    @Test
    fun `the table holds the verified codes in lobby order`() {
        assertEquals(
            listOf(
                "experience_br",
                "playlist_nobuildbr_solo",
                "playlist_nobuildbr_duo",
                "playlist_nobuildbr_squad",
                "experience_reload",
                "playlist_forbiddenfruitnobuildbrsolo",
                "playlist_forbiddenfruitnobuildbrduo",
                "playlist_forbiddenfruitnobuildbrsquad",
            ),
            EpicModes.all.map { it.code },
        )
    }

    @Test
    fun `blitz team sizes are one two and four`() {
        assertEquals(1, EpicModes.byCode(EpicModes.BLITZ_ROYALE_SOLO)?.teamSize)
        assertEquals(2, EpicModes.byCode(EpicModes.BLITZ_ROYALE_DUO)?.teamSize)
        assertEquals(4, EpicModes.byCode(EpicModes.BLITZ_ROYALE_SQUAD)?.teamSize)
    }

    @Test
    fun `a name search finds every variant`() {
        assertEquals(3, EpicModes.search("blitz").size)
        assertEquals(3, EpicModes.search("zero build").size)
    }

    @Test
    fun `a short word finds a mode`() {
        assertEquals(3, EpicModes.search("zb").size)
        assertEquals(3, EpicModes.search("nobuild").size)
        assertNotNull(EpicModes.byCode(EpicModes.BATTLE_ROYALE))
    }

    @Test
    fun `an unknown name finds nothing`() {
        assertEquals(emptyList<EpicMode>(), EpicModes.search("save the world"))
        assertNull(EpicModes.byCode("playlist_missing"))
    }
}
