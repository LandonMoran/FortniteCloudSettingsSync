package com.fortnitecloudsync.locker

/**
 * The copy of the active loadout group kept just before a write.
 *
 * The locker service replaces a whole schema on every PUT, so the group as it was
 * read is the only record of what the other slots held. [writer] is the app's own
 * file sink; a test points it at a string. With no writer set, a save does nothing
 * and never fails a write.
 */
object LockerBackup {

    @Volatile
    var writer: (String) -> Unit = {}

    /** Save the group's JSON. A failed backup never stops the write that follows. */
    fun save(group: LockerGroup) {
        runCatching { writer(group.snapshot()) }
    }
}
