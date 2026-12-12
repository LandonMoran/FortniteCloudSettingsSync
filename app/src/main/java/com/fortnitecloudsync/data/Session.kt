package com.fortnitecloudsync.data

import android.content.Context
import com.fortnitecloudsync.data.token.SessionKeeper
import com.fortnitecloudsync.data.token.SharedPreferencesTokenStore

/**
 * The app's one sign-in. It keeps the tokens in app-private storage and renews
 * them silently, so a launch never needs a browser or a one-time code.
 */
object Session {

    private var keeper: SessionKeeper? = null

    fun configure(context: Context) {
        if (keeper == null) {
            keeper = SessionKeeper(SharedPreferencesTokenStore(context))
        }
    }

    fun hasSignIn(): Boolean = keeper?.hasSignIn() == true

    /** Restore the sign-in without a browser. False means he must sign in again. */
    fun restore(): Boolean {
        val token = keeper?.restore() ?: return false
        EpicSession.set(token, keeper?.accountId())
        return true
    }

    fun saveSignIn(
        accessToken: String,
        refreshToken: String?,
        accountId: String,
        expiresInSeconds: Long,
        refreshExpiresInSeconds: Long
    ) {
        keeper?.saveSignIn(
            accessToken = accessToken,
            refreshToken = refreshToken,
            accountId = accountId,
            expiresInSeconds = expiresInSeconds,
            refreshExpiresInSeconds = refreshExpiresInSeconds
        )
        EpicSession.set(accessToken, accountId)
    }

    /** The Epic token for cloud storage and the mode switch, renewed when it must be. */
    fun epicToken(): String? {
        val token = keeper?.epicToken()
        if (token != null) {
            EpicSession.set(token, accountId())
        }
        return token
    }

    /** The EAS token the party and chat services accept. */
    fun partyToken(): String? = keeper?.partyToken()

    fun accountId(): String? = keeper?.accountId() ?: EpicSession.accountId

    /** One spoken sentence after a failed renewal, or null. */
    fun lastFailureSentence(): String? = keeper?.lastFailure

    fun signOut() {
        keeper?.signOut()
        EpicSession.clear()
    }
}
