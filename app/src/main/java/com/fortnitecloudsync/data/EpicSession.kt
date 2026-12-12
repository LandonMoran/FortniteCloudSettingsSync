package com.fortnitecloudsync.data

/**
 * The signed-in token, for the tools that need it.
 *
 * AuthRepository owns the session and mirrors it here. Nothing else writes it.
 * The mode switch and party privacy screens read it, so they do not need the
 * main screen's view model and cannot hold a second, stale copy.
 */
object EpicSession {

    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var accountId: String? = null
        private set

    fun set(token: String?, account: String?) {
        accessToken = token
        accountId = account
    }

    fun clear() {
        accessToken = null
        accountId = null
    }
}
