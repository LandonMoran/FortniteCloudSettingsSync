package com.fortnitecloud.endpoint.auth

import java.time.Duration
import java.time.Instant

/**
 * One Epic login session.
 *
 * The class holds both tokens. It deliberately prints neither of them: [toString]
 * shows only the account, the display name and the expiry times, so the object is
 * safe to log.
 */
class EpicSession(
    val accountId: String,
    val displayName: String,
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: Instant,
    val refreshTokenExpiresAt: Instant,
) {

    /**
     * True when the access token expires inside [window] from [now].
     *
     * The auth layer refreshes the token when this returns true, with a window of
     * two minutes.
     */
    fun isAccessTokenExpiring(now: Instant, window: Duration): Boolean =
        !accessTokenExpiresAt.isAfter(now.plus(window))

    /** True when the access token is already expired at [now]. */
    fun isAccessTokenExpired(now: Instant): Boolean = !accessTokenExpiresAt.isAfter(now)

    override fun toString(): String =
        "EpicSession(accountId=$accountId, displayName=$displayName, " +
            "accessToken=<redacted>, refreshToken=<redacted>, " +
            "accessTokenExpiresAt=$accessTokenExpiresAt, " +
            "refreshTokenExpiresAt=$refreshTokenExpiresAt)"

    internal fun withTokens(
        accessToken: String,
        refreshToken: String,
        accessTokenExpiresAt: Instant,
        refreshTokenExpiresAt: Instant,
        displayName: String = this.displayName,
    ): EpicSession = EpicSession(
        accountId = accountId,
        displayName = displayName,
        accessToken = accessToken,
        refreshToken = refreshToken,
        accessTokenExpiresAt = accessTokenExpiresAt,
        refreshTokenExpiresAt = refreshTokenExpiresAt,
    )
}
