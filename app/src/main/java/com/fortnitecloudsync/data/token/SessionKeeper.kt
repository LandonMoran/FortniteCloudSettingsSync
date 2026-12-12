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
import com.fortnitecloudsync.eosparties.PartyException
import com.fortnitecloudsync.eosparties.PartyTransport
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import java.util.Base64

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
 * A renewal that fails is said once, in one sentence, and is not tried again
 * until he signs in. That is the "do not spin" rule: one request, one sentence,
 * no loop.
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

    /** The last renewal failure, as one sentence TalkBack can read. */
    var lastFailure: String? = null
        private set

    private var eas: EasToken? = null
    private var renewalFailed = false

    /** True when a sign-in can be restored without the browser. */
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

    /** Restore the Epic token silently. Null means he must sign in again. */
    fun restore(): String? = epicToken()

    /**
     * The Epic access token, renewed when it is about to expire. Null means the
     * sign-in has ended; [lastFailure] holds the sentence for the screen.
     */
    fun epicToken(): String? {
        if (renewalFailed) return null
        // A first launch has nothing saved. Python starts on "Ready. Please login with your
        // Epic Games account." and never says a sign-in ended, so an empty store is silence:
        // there is no session to end and nothing to renew.
        val saved = store.read() ?: return null
        val nowMs = now()

        val current = saved.epicAccessToken
        if (!current.isNullOrBlank() && nowMs < saved.epicExpiresAtMs - EXPIRY_MARGIN_MS) {
            return current
        }

        // No saved refresh token means the same thing: nothing to renew, and no sentence.
        val refresh = saved.epicRefreshToken?.takeIf { it.isNotBlank() } ?: return null
        if (saved.epicRefreshExpiresAtMs in 1 until nowMs) return fail()

        val response = try {
            epicTransport.send(refreshRequest(refresh))
        } catch (e: Exception) {
            return fail()
        }
        if (response.status != 200) return fail()

        val newAccess = field(response.body, "access_token") ?: return fail()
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
        val saved = store.read() ?: return fail()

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
            fail()
        } catch (e: Exception) {
            fail()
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

    private fun fail(): String? {
        renewalFailed = true
        lastFailure = SIGN_IN_AGAIN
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
        const val EXPIRY_MARGIN_MS = 60_000L
        const val DEFAULT_ACCESS_SECONDS = 7_200L
        const val SIGN_IN_AGAIN = "Your Epic sign-in has ended. Please sign in again."
    }
}
