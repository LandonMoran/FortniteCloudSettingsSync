package com.fortnitecloudsync.ui

import com.fortnitecloud.epic.EPIC_CLIENT_ID
import com.fortnitecloud.epic.EPIC_CLIENT_SECRET
import com.fortnitecloudsync.data.Session
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import com.fortnitecloudsync.locker.ConnectToken
import com.fortnitecloudsync.locker.LockerApi
import com.fortnitecloudsync.locker.LockerException

/**
 * The Epic sign-in side of the Locker tab: the account id, one fresh locker
 * token per call, and the API that both of them make.
 *
 * The ViewModel hands in the sentence it wants said, so the read and the write
 * paths say the same words as before.
 */
internal class LockerAccess(private val say: (String) -> Unit) {

    private val transport = UrlConnectionTransport()
    private val connect = ConnectToken(
        transport = transport,
        clientId = EPIC_CLIENT_ID,
        clientSecret = EPIC_CLIENT_SECRET
    )

    fun accountId(): String? = Session.accountId()

    /** A fresh locker token for this call. Null means nothing can be sent. */
    fun token(): String? {
        val epic = Session.epicToken()
        if (epic.isNullOrBlank()) {
            say(Session.lastFailureSentence() ?: "Sign in to Epic, then try again.")
            return null
        }
        return try {
            connect.validToken(epic)
        } catch (e: LockerException) {
            say(e.speakable)
            null
        }
    }

    fun api(account: String, bearer: String): LockerApi =
        LockerApi(transport, { bearer }, account)

    /** The connection the athena profile reads use. */
    val connection: UrlConnectionTransport get() = transport
}
