package com.fortnitecloudsync.data.token

/**
 * What the app keeps between launches so it does not ask for a browser or a
 * one-time code every time.
 *
 * The Epic refresh token and its expiry are the important pair. The party (EAS)
 * token is kept too, so the party service is not asked for a new one at every
 * start. No token is ever written to the repository: the Android store is
 * app-private storage.
 */
data class SavedTokens(
    val accountId: String? = null,
    val epicAccessToken: String? = null,
    val epicRefreshToken: String? = null,
    val epicExpiresAtMs: Long = 0L,
    val epicRefreshExpiresAtMs: Long = 0L,
    val easAccessToken: String? = null,
    val easRefreshToken: String? = null,
    val easExpiresAtMs: Long = 0L
)

/** Where [SavedTokens] lives. The Android app uses app-private storage; tests use memory. */
interface TokenStore {
    fun read(): SavedTokens?

    fun write(tokens: SavedTokens)
}

/** A store in memory, for tests and for a first launch. */
class MemoryTokenStore(initial: SavedTokens? = null) : TokenStore {
    private var tokens: SavedTokens? = initial

    override fun read(): SavedTokens? = tokens

    override fun write(tokens: SavedTokens) {
        this.tokens = tokens
    }
}
