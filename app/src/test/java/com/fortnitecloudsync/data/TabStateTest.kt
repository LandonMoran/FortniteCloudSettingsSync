package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TabStateTest {

    @Test
    fun there_are_exactly_eight_tabs_in_order() {
        assertEquals(
            listOf(
                "Mode", "Party", "Locker", "Item shop",
                "Progress", "Passes", "Settings", "Account"
            ),
            ShellTabs.all.map { it.label }
        )
        assertEquals(8, ShellTabs.all.size)
    }

    @Test
    fun the_item_shop_sits_right_after_the_locker() {
        assertEquals(ShellTab.LOCKER.ordinal + 1, ShellTab.SHOP.ordinal)
        assertEquals("Item shop tab", ShellTab.SHOP.spoken)
    }

    @Test
    fun progress_and_passes_sit_right_after_the_item_shop() {
        assertEquals(ShellTab.SHOP.ordinal + 1, ShellTab.PROGRESS.ordinal)
        assertEquals(ShellTab.PROGRESS.ordinal + 1, ShellTab.PASSES.ordinal)
        assertEquals("Progress tab", ShellTab.PROGRESS.spoken)
        assertEquals("Passes tab", ShellTab.PASSES.spoken)
    }

    @Test
    fun the_app_opens_on_mode() {
        assertEquals(ShellTab.MODE, ShellTabs.default)
        assertEquals(ShellTab.MODE, ShellState().tab)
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
    fun leaving_the_mode_tab_closes_the_team_size_question() {
        val state = ShellState().choose("blitz").open(ShellTab.PARTY)
        assertNull(state.choosingModeKey)
        assertEquals(ShellTab.PARTY, state.tab)
    }

    @Test
    fun coming_back_to_the_mode_tab_does_not_reopen_the_question() {
        val state = ShellState().choose("reload").open(ShellTab.ACCOUNT).open(ShellTab.MODE)
        assertNull(state.choosingModeKey)
    }
}
