package com.fortnitecloudsync.data

/**
 * The one line said when a tab opens. It names the tab, then the state that tab
 * holds, so a blind user hears where they are and what is there before any button.
 */
object TabSpeech {

    fun opening(tab: ShellTab, presence: PresenceUiState? = null, quests: Int = 0): String =
        when (tab) {
            ShellTab.SETTINGS -> "Settings tab."
            ShellTab.LOCKER -> "Locker tab."
            ShellTab.SHOP -> "Shop tab."
            ShellTab.PROGRESS -> "Progress tab."
            ShellTab.QUESTS -> if (quests > 0) "Quests tab. $quests tracked." else "Quests tab."
            ShellTab.BATTLE_PASS -> "Battle Pass tab."
            ShellTab.PARTY -> "Party tab."
            ShellTab.PRESENCE -> presence(presence)
        }

    /** The Presence tab's own state: the count first, then the mode and the match. */
    fun presence(state: PresenceUiState?): String {
        if (state == null || !state.checked) return "Presence tab. No reading yet."
        val count = state.playersLeft
            ?: return "Presence tab. Epic sent no number. ${state.mode}."
        val place = if (state.inMatch) "In a match" else "Not in a match"
        return "Presence tab. $count players left. ${state.mode}. $place."
    }
}
