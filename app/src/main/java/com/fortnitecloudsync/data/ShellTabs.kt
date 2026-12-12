package com.fortnitecloudsync.data

/** The eight bottom tabs. There are no other tabs, and no screen below them. */
enum class ShellTab(val label: String, val spoken: String) {
    MODE("Mode", "Mode tab"),
    PARTY("Party", "Party tab"),
    LOCKER("Locker", "Locker tab"),
    SHOP("Item shop", "Item shop tab"),
    PROGRESS("Progress", "Progress tab"),
    PASSES("Passes", "Passes tab"),
    SETTINGS("Settings", "Settings tab"),
    ACCOUNT("Account", "Account tab")
}

object ShellTabs {
    val all: List<ShellTab> = ShellTab.values().toList()
    val default: ShellTab = ShellTab.MODE
}

/**
 * The pure part of the shell's state: which tab is open, and whether the mode tab
 * is asking for a team size. The screen draws this; the tests check it.
 */
data class ShellState(
    val tab: ShellTab = ShellTabs.default,
    val modeQuery: String = "",
    val choosingModeKey: String? = null
) {
    /** Open a tab. A team-size question belongs to the Mode tab only. */
    fun open(newTab: ShellTab): ShellState = copy(
        tab = newTab,
        choosingModeKey = if (newTab == ShellTab.MODE) choosingModeKey else null
    )

    /** Ask for a team size after a mode was picked. */
    fun choose(modeKey: String): ShellState = copy(choosingModeKey = modeKey)

    /** The mode whose team size is being asked for, if any. */
    val choosingMode: GameMode?
        get() = choosingModeKey?.let { ModeCatalog.byKey(it) }

    /** Stop asking for a team size. */
    fun stopChoosing(): ShellState = copy(choosingModeKey = null)
}
