package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TabStateTest {

    @Test
    fun there_are_exactly_eight_tabs_in_the_order_he_asked_for() {
        assertEquals(
            listOf(
                "Settings", "Locker", "Shop", "Progress",
                "Quests", "Battle Pass", "Party", "Presence"
            ),
            ShellTabs.all.map { it.label }
        )
        assertEquals(8, ShellTabs.all.size)
    }

    @Test
    fun every_tab_is_named_as_a_tab_for_talkback() {
        ShellTabs.all.forEach { tab ->
            assertTrue(tab.spoken, tab.spoken.endsWith(" tab"))
            assertTrue(tab.spoken, tab.spoken.startsWith(tab.label))
        }
        assertEquals("Presence tab", ShellTab.PRESENCE.spoken)
        assertEquals("Battle Pass tab", ShellTab.BATTLE_PASS.spoken)
    }

    @Test
    fun locker_shop_progress_quests_and_the_pass_are_their_own_tabs() {
        assertEquals(ShellTab.LOCKER.ordinal + 1, ShellTab.SHOP.ordinal)
        assertEquals(ShellTab.SHOP.ordinal + 1, ShellTab.PROGRESS.ordinal)
        assertEquals(ShellTab.PROGRESS.ordinal + 1, ShellTab.QUESTS.ordinal)
        assertEquals(ShellTab.QUESTS.ordinal + 1, ShellTab.BATTLE_PASS.ordinal)
        assertEquals(ShellTab.BATTLE_PASS.ordinal + 1, ShellTab.PARTY.ordinal)
        assertEquals(ShellTab.PARTY.ordinal + 1, ShellTab.PRESENCE.ordinal)
    }

    @Test
    fun the_app_opens_on_settings() {
        assertEquals(ShellTab.SETTINGS, ShellTabs.default)
        assertEquals(ShellTab.SETTINGS, ShellState().tab)
    }

    @Test
    fun every_tab_can_be_opened() {
        var state = ShellState()
        for (tab in ShellTabs.all) {
            state = state.open(tab)
            assertEquals(tab, state.tab)
        }
    }

    @Test
    fun picking_a_mode_asks_for_a_team_size() {
        val state = ShellState().choose("zero-build")
        assertEquals("zero-build", state.choosingModeKey)
        assertEquals("Zero Build", state.choosingMode?.name)
        assertNull(state.stopChoosing().choosingMode)
    }

    @Test
    fun opening_a_tab_closes_the_team_size_question() {
        val state = ShellState().choose("blitz").open(ShellTab.PARTY)
        assertNull(state.choosingModeKey)
        assertEquals(ShellTab.PARTY, state.tab)
    }

    @Test
    fun every_tab_speaks_its_own_name_when_it_opens() {
        ShellTabs.all.forEach { tab ->
            val line = TabSpeech.opening(tab)
            assertTrue(line, line.startsWith(tab.label))
        }
        assertEquals("Quests tab. 7 tracked.", TabSpeech.opening(ShellTab.QUESTS, quests = 7))
    }

    @Test
    fun the_presence_tab_speaks_the_count_first() {
        val reading = PresenceUiState(
            playersLeft = 47,
            checked = true,
            sentence = "47 players left",
            mode = "Reload",
            inMatch = true
        )
        assertEquals(
            "Presence tab. 47 players left. Reload. In a match.",
            TabSpeech.presence(reading)
        )
    }

    @Test
    fun the_presence_tab_invents_nothing_without_a_number() {
        val reading = PresenceUiState(checked = true, mode = "Reload", inMatch = true)
        assertEquals("Presence tab. Epic sent no number. Reload.", TabSpeech.presence(reading))
        assertEquals("Presence tab. No reading yet.", TabSpeech.presence(null))
        assertEquals("Presence tab. No reading yet.", TabSpeech.presence(PresenceUiState()))
    }
}
