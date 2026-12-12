package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyResponse
import com.fortnitecloudsync.eosparties.PartyTransport
import java.util.Base64

/**
 * The EOS presence token, and its expiry.
 *
 * Two calls, byte for byte as he proved them on his own account:
 *
 * ```
 * GET https://account-public-service-prod.ol.epicgames.com/account/api/oauth/exchange
 * Authorization: Bearer <existing session token>
 * -> {"expiresInSeconds":299,"code":"<32 hex>"}
 *
 * POST https://api.epicgames.dev/epic/oauth/v2/token
 * Authorization: Basic <base64(clientId:clientSecret)>
 * Content-Type: application/x-www-form-urlencoded
 *
 * grant_type=exchange_code
 * &exchange_code=<code>
 * &deployment_id=62a9473a2dca46b29ccf17577fcf42d7
 * &token_type=epic_id
 * &scope=basic_profile+friends_list+presence
 * ```
 *
 * `token_type=epic_id` and the `scope` field are both needed. `token_type` makes
 * Epic answer with the epic account id, and `scope` is what makes the token carry
 * `presence`. His live answer read
 * `"scope":"basic_profile friends_list offline_access presence"`.
 *
 * The token lasts two hours. When it is within [EXPIRY_MARGIN_MS] of expiry, this
 * class asks the existing session token for a new exchange code and trades it
 * again. The refresh token is kept in [state] for the log, but the code does not
 * use the refresh grant: the proven call is the exchange, and one shape is easier
 * to trust than two.
 */
data class EosPresenceTokenState(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val accountId: String? = null,
    /** The scope Epic said it granted, which is not always the one asked for. */
    val grantedScope: String? = null,
    val expiresAtMs: Long = 0L
)

class EosPresenceAuth(
    private val transport: PartyTransport,
    private val clientId: String = EpicPresence.FORTNITE_CLIENT_ID,
    private val clientSecret: String = EpicPresence.FORTNITE_CLIENT_SECRET,
    private val deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID,
    private val scope: String = EpicPresence.PRESENCE_SCOPE,
    private val accountBaseUrl: String = EpicPresence.ACCOUNT_BASE_URL,
    private val tokenBaseUrl: String = EpicPresence.TOKEN_BASE_URL,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) {

    var state: EosPresenceTokenState = EosPresenceTokenState()
        private set

    /** Put back a saved state. A token past its expiry is renewed on the next call. */
    fun restore(saved: EosPresenceTokenState) {
        state = saved
    }

    /** True when the scope Epic granted includes presence. */
    fun hasPresenceScope(): Boolean =
        state.grantedScope.orEmpty().split(' ').any { it == "presence" }

    /**
     * A token the presence service accepts right now. It is reused until one
     * minute before it expires, then minted again from [epicAccessToken].
     */
    fun token(epicAccessToken: String): String {
        val current = state.accessToken
        if (!current.isNullOrBlank() && nowMs() < state.expiresAtMs - EpicPresence.EXPIRY_MARGIN_MS) {
            return current
        }
        val code = exchangeCode(epicAccessToken)
        return requestToken(code)
    }

    /** Step one: trade the session token for a single-use exchange code. */
    fun exchangeCode(epicAccessToken: String): String {
        if (epicAccessToken.isBlank()) throw PresenceException.noSignIn("read presence")

        val response = try {
            transport.send(
                PartyRequest(
                    method = "GET",
                    url = accountBaseUrl.trimEnd('/') + EpicPresence.EXCHANGE_PATH,
                    // Only the one header he sent. The shape has to stay identical.
                    headers = mapOf("Authorization" to "Bearer $epicAccessToken"),
                    body = null
                )
            )
        } catch (e: Exception) {
            throw PresenceException.connection("reading the exchange code")
        }

        if (!response.isSuccess) throw PresenceException.refusal(response.status, "reading the exchange code")

        val code = field(response.body, "code")
            ?: throw PresenceException(
                response.status,
                "Epic did not return an exchange code. Please sign in again."
            )
        return code
    }

    /** Step two: trade the code for the presence token. */
    fun requestToken(exchangeCode: String): String {
        val response = try {
            transport.send(
                PartyRequest(
                    method = "POST",
                    url = tokenBaseUrl.trimEnd('/') + EpicPresence.TOKEN_PATH,
                    headers = mapOf(
                        "Authorization" to "Basic " + basic(clientId, clientSecret),
                        "Content-Type" to "application/x-www-form-urlencoded"
                    ),
                    body = body(exchangeCode)
                )
            )
        } catch (e: Exception) {
            throw PresenceException.connection("getting the presence token")
        }

        if (!response.isSuccess) throw PresenceException.refusal(response.status, "getting the presence token")

        val token = field(response.body, "access_token")
            ?: throw PresenceException(
                response.status,
                "Epic did not return a presence token. Please sign in again."
            )

        val seconds = field(response.body, "expires_in")?.toLongOrNull() ?: DEFAULT_SECONDS
        state = EosPresenceTokenState(
            accessToken = token,
            refreshToken = field(response.body, "refresh_token"),
            accountId = field(response.body, "account_id"),
            grantedScope = field(response.body, "scope"),
            expiresAtMs = nowMs() + seconds * 1000L
        )
        return token
    }

    /**
     * The exact form body. Field order, the `token_type` field and the `+` in the
     * scope all match his live call. A test compares this string byte for byte.
     */
    fun body(exchangeCode: String): String = buildString {
        append("grant_type=exchange_code")
        append("&exchange_code=").append(Form.encode(exchangeCode))
        append("&deployment_id=").append(Form.encode(deploymentId))
        append("&token_type=epic_id")
        append("&scope=").append(Form.encode(scope))
    }

    companion object {
        // Epic's usual answer when it leaves expires_in out.
        const val DEFAULT_SECONDS = 7_200L

        fun basic(clientId: String, clientSecret: String): String =
            Base64.getEncoder().encodeToString(
                "$clientId:$clientSecret".toByteArray(Charsets.UTF_8)
            )

        /** Pull one flat field out of a JSON reply without a JSON library. */
        fun field(body: String, name: String): String? {
            val text = Regex("\"" + Regex.escape(name) + "\"\\s*:\\s*\"([^\"]*)\"")
                .find(body)?.groupValues?.get(1)
            if (text != null) return text
            return Regex("\"" + Regex.escape(name) + "\"\\s*:\\s*(-?[0-9]+)")
                .find(body)?.groupValues?.get(1)
        }

        /** A reply read as a JSON object, or null when it is not one. */
        fun objectOf(body: String): Map<String, Any?>? = try {
            Json.mapOrNull(Json.parse(body))
        } catch (e: Exception) {
            null
        }
    }
}
