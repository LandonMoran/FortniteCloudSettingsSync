package com.fortnitecloudsync.data.token

import com.fortnitecloud.epic.EPIC_CLIENT_ID
import com.fortnitecloud.epic.EPIC_CLIENT_SECRET
import com.fortnitecloud.epic.PYTHON_REQUESTS_USER_AGENT
import com.fortnitecloud.epic.refreshTokenBody
import com.fortnitecloudsync.data.EpicRequest
import com.fortnitecloudsync.data.EpicTransport
import com.fortnitecloudsync.data.HttpUrlConnectionTransport
import com.fortnitecloudsync.data.field
import com.fortnitecloudsync.eosparties.EasToken
import com.fortnitecloudsync.eosparties.EasTokenState
import com.fortnitecloudsync.eosparties.EosPartyApi
import com.fortnitecloudsync.eosparties.EpicUserAgent
import com.fortnitecloudsync.eosparties.PartyException
import com.fortnitecloudsync.eosparties.PartyTransport
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import java.util.Base64

/** What a saved sign-in turned out to be. */
enum class SignInProof {
    /** Nothing is saved: he has never signed in, or he signed out. Never an error. */
    NO_SIGN_IN,

    /** Epic accepted the saved token. The signed-in screens may open. */
    WORKING,

    /** Epic rejected the saved token. It was cleared, so the sign-in screen opens. */
    REJECTED,

    /** Epic could not be asked. The sign-in is kept, but it is not proved. */
    UNREACHABLE
}

/**
 * Keeps the sign-in alive without asking for a browser.
 *
 * Two tokens are kept, each renewed one minute before it expires:
 *
 * * the Epic `eg1` access token, from `grant_type=refresh_token`; Epic answers
 *   with a new refresh token and the old one stops working, so the new one is
 *   saved every time;
 * * the party (EAS) token, minted in the two proven steps and then renewed with
 *   its own refresh token.
 *
 * There are two different states, and they are never mixed up:
 *
 * * no saved sign-in: nothing is saved, so nothing has ended. [lastFailure] stays
 *   null and no sentence is said;
 * * a saved sign-in that failed: one sentence is said, once, and no renewal is
 *   tried again until he signs in. That is the "do not spin" rule.
 *
 * [prove] then makes one cheap call that needs a real token, because a stored
 * token can be dead even when every stored field looks right.
 */
class SessionKeeper(
    private val store: TokenStore,
    private val epicTransport: EpicTransport = HttpUrlConnectionTransport(),
    private val partyTransport: PartyTransport = UrlConnectionTransport(),
    private val clientId: String = EPIC_CLIENT_ID,
    private val clientSecret: String = EPIC_CLIENT_SECRET,
    private val deploymentId: String = EosPartyApi.FORTNITE_DEPLOYMENT_ID,
    private val now: () -> Long = System::currentTimeMillis
) {

    /** The last failure, as one sentence TalkBack can read. Null when there was none. */
    var lastFailure: String? = null
        private set

    private var eas: EasToken? = null
    private var renewalFailed = false

    /** True when a saved sign-in can be tried without the browser. */
    fun hasSignIn(): Boolean {
        val saved = store.read() ?: return false
        return !saved.epicRefreshToken.isNullOrBlank() && !saved.accountId.isNullOrBlank()
    }

    fun accountId(): String? = store.read()?.accountId

    /** Keep what a finished sign-in returned. */
    fun saveSignIn(
        accessToken: String,
        refreshToken: String?,
        accountId: String,
        expiresInSeconds: Long = DEFAULT_ACCESS_SECONDS,
        refreshExpiresInSeconds: Long = 0L
    ) {
        val saved = store.read() ?: SavedTokens()
        val nowMs = now()
        store.write(
            saved.copy(
                accountId = accountId,
                epicAccessToken = accessToken,
                epicRefreshToken = refreshToken?.takeIf { it.isNotBlank() } ?: saved.epicRefreshToken,
                epicExpiresAtMs = nowMs + seconds(expiresInSeconds, DEFAULT_ACCESS_SECONDS),
                epicRefreshExpiresAtMs = if (refreshExpiresInSeconds > 0) {
                    nowMs + refreshExpiresInSeconds * 1000L
                } else {
                    saved.epicRefreshExpiresAtMs
                }
            )
        )
        eas = null
        renewalFailed = false
        lastFailure = null
    }

    /** Restore the Epic token silently. Null means there is no working token. */
    fun restore(): String? = epicToken()

    /**
     * Prove the saved sign-in before a signed-in screen is shown.
     *
     * One cheap call asks Epic whether the access token is still valid. A token
     * Epic rejects is cleared, because it can never work again. A call that gets
     * no answer does not clear anything: the sign-in is only unproved.
     */
    fun prove(): SignInProof {
        if (!hasSignIn()) {
            lastFailure = null
            return SignInProof.NO_SIGN_IN
        }
        val token = epicToken() ?: return when (lastFailure) {
            SIGN_IN_AGAIN -> {
                signOut()
                SignInProof.REJECTED
            }
            else -> SignInProof.UNREACHABLE
        }

        val status = try {
            epicTransport.send(verifyRequest(token)).status
        } catch (e: Exception) {
            return SignInProof.UNREACHABLE
        }
        return when (status) {
            200 -> SignInProof.WORKING
            400, 401, 403 -> {
                signOut()
                SignInProof.REJECTED
            }
            else -> SignInProof.UNREACHABLE
        }
    }

    /**
     * The Epic access token, renewed when it is about to expire. Null means there
     * is no working token; [lastFailure] holds the sentence, or null when nothing
     * is saved at all.
     */
    fun epicToken(): String? {
        if (renewalFailed) return null
        val saved = store.read()
        if (saved == null) return noSignIn()
        if (saved.epicRefreshToken.isNullOrBlank() || saved.accountId.isNullOrBlank()) {
            return noSignIn()
        }
        val nowMs = now()

        val current = saved.epicAccessToken
        if (!current.isNullOrBlank() && nowMs < saved.epicExpiresAtMs - EXPIRY_MARGIN_MS) {
            return current
        }

        // No saved refresh token means there is nothing to renew, and no sentence.
        val refresh = saved.epicRefreshToken?.takeIf { it.isNotBlank() } ?: return null
        if (saved.epicRefreshExpiresAtMs in 1 until nowMs) return fail(dead = true)

        val response = try {
            epicTransport.send(refreshRequest(refresh))
        } catch (e: Exception) {
            return fail(dead = false)
        }
        if (response.status != 200) {
            // Epic says the refresh token is not valid. Only Epic says that.
            return fail(dead = response.status in DEAD_STATUSES)
        }

        val newAccess = field(response.body, "access_token") ?: return fail(dead = false)
        // Single use: keep the new refresh token, every time.
        val newRefresh = field(response.body, "refresh_token") ?: refresh
        val accessSeconds = numberField(response.body, "expires_in")
            ?: DEFAULT_ACCESS_SECONDS
        val refreshSeconds = numberField(response.body, "refresh_expires_in")

        store.write(
            saved.copy(
                epicAccessToken = newAccess,
                epicRefreshToken = newRefresh,
                epicExpiresAtMs = nowMs + accessSeconds * 1000L,
                epicRefreshExpiresAtMs = refreshSeconds?.let { nowMs + it * 1000L }
                    ?: saved.epicRefreshExpiresAtMs
            )
        )
        lastFailure = null
        return newAccess
    }

    /**
     * The party (EAS) token. It is minted once, reused until a minute before it
     * expires, then renewed with its own refresh token.
     */
    fun partyToken(): String? {
        if (renewalFailed) return null
        val epic = epicToken() ?: return null
        val saved = store.read() ?: return noSignIn()

        val token = eas ?: EasToken(
            transport = partyTransport,
            clientId = clientId,
            clientSecret = clientSecret,
            deploymentId = deploymentId,
            nowMs = now
        ).also { created ->
            if (!saved.easAccessToken.isNullOrBlank()) {
                created.restore(
                    EasTokenState(
                        accessToken = saved.easAccessToken,
                        refreshToken = saved.easRefreshToken,
                        accountId = saved.accountId,
                        expiresAtMs = saved.easExpiresAtMs
                    )
                )
            }
        }.also { eas = it }

        return try {
            val granted = token.validToken(epic)
            val state = token.state()
            val latest = store.read() ?: saved
            store.write(
                latest.copy(
                    easAccessToken = state.accessToken,
                    easRefreshToken = state.refreshToken,
                    easExpiresAtMs = state.expiresAtMs,
                    accountId = state.accountId ?: latest.accountId
                )
            )
            lastFailure = null
            granted
        } catch (e: PartyException) {
            fail(dead = false, sentence = PARTY_REFUSED)
        } catch (e: Exception) {
            fail(dead = false, sentence = PARTY_REFUSED)
        }
    }

    /** Forget everything. The next sign-in writes a fresh pair. */
    fun signOut() {
        store.write(SavedTokens())
        eas = null
        renewalFailed = false
        lastFailure = null
    }

    private fun refreshRequest(refreshToken: String): EpicRequest = EpicRequest(
        method = "POST",
        url = ACCOUNT_HOST + TOKEN_PATH,
        // `requests` writes its own headers first and the call's headers after them, in this
        // order, as the recorded Python token request shows. The refresh is the same endpoint
        // and the same shape, so it keeps those lines and that order.
        headers = listOf(
            "User-Agent" to PYTHON_REQUESTS_USER_AGENT,
            "Accept-Encoding" to "gzip, deflate",
            "Accept" to "*/*",
            "Connection" to "keep-alive",
            "Authorization" to "basic " + Base64.getEncoder()
                .encodeToString("$clientId:$clientSecret".toByteArray(Charsets.UTF_8)),
            "Content-Type" to "application/x-www-form-urlencoded"
        ),
        // `urllib.parse.urlencode`, as the Python token request writes it: a space is `+`.
        body = refreshTokenBody(refreshToken)
    )

    /** The one cheap call that needs a real token: Epic's own token check. */
    private fun verifyRequest(token: String): EpicRequest = EpicRequest(
        method = "GET",
        url = ACCOUNT_HOST + VERIFY_PATH,
        headers = listOf(
            "Authorization" to "bearer $token",
            "Accept" to "*/*",
            "User-Agent" to EpicUserAgent.VALUE,
            "Accept-Encoding" to "gzip, deflate",
            "Connection" to "keep-alive"
        ),
        body = null
    )

    /** Nothing is saved, so nothing has ended. Say nothing. */
    private fun noSignIn(): String? {
        lastFailure = null
        return null
    }

    /** A saved sign-in failed. [dead] means Epic rejected it, not the connection. */
    private fun fail(
        dead: Boolean,
        sentence: String = if (dead) SIGN_IN_AGAIN else SIGN_IN_UNPROVED
    ): String? {
        renewalFailed = true
        lastFailure = sentence
        return null
    }

    private fun seconds(value: Long, fallback: Long): Long =
        if (value > 0) value * 1000L else fallback * 1000L

    private fun numberField(body: String, name: String): Long? =
        Regex("\"" + Regex.escape(name) + "\"\\s*:\\s*([0-9]+)")
            .find(body)?.groupValues?.get(1)?.toLongOrNull()

    companion object {
        const val ACCOUNT_HOST = "https://account-public-service-prod03.ol.epicgames.com"
        const val TOKEN_PATH = "/account/api/oauth/token"
        const val VERIFY_PATH = "/account/api/oauth/verify"
        const val EXPIRY_MARGIN_MS = 60_000L
        const val DEFAULT_ACCESS_SECONDS = 7_200L

        /** Epic answered that the saved sign-in is not valid any more. */
        const val SIGN_IN_AGAIN = "Your saved Epic sign-in is no longer valid. Sign in again."

        /** Epic could not be asked, so the saved sign-in is only unproved. */
        const val SIGN_IN_UNPROVED =
            "Epic could not confirm your saved sign-in. Check your connection, then sign in again."

        /** The party service refused the token. This is not an ended Epic sign-in. */
        const val PARTY_REFUSED =
            "The party service refused your sign-in. Sign in again."

        /** The statuses Epic uses for a token that is not valid. */
        private val DEAD_STATUSES = setOf(400, 401, 403)
    }
}
