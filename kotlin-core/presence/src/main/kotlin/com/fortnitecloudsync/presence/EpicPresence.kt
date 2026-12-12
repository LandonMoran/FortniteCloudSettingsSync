package com.fortnitecloudsync.presence

// Every fixed value the presence module uses, in one place, so a test can compare
// a request against the same constant the app sends.
//
// Where each value comes from:
//
// * the two token calls and the scope: proven live on his own account, 2026-12-12.
//   The exchange code is traded for an EOS token whose `scope` field reads
//   `basic_profile friends_list offline_access presence`. Every earlier token in
//   this app left `scope` out, so Epic granted `basic_profile` only, and presence
//   was refused.
// * the deployment id: Fortnite's EOS deployment. The same one the party module uses.
// * the REST presence address: the only documented read path, from
//   FortniteEndpointsDocumentation/EpicGames/PresenceService/Presence/GetPresence.md.
//   It sits on the old presence host with namespace `_`, not on api.epicgames.dev.
// * the socket: the shape he recorded by hand. The STOMP frame bodies below are
//   still unproven against the live service; see Stomp.kt.
object EpicPresence {

    const val FORTNITE_DEPLOYMENT_ID = "62a9473a2dca46b29ccf17577fcf42d7"

    // fortnitePCGameClient, the same public client the party module exchanges with.
    const val FORTNITE_CLIENT_ID = "ec684b8c687f479fadea3cb2ad83f5c6"
    const val FORTNITE_CLIENT_SECRET = "e1f31c211f28413186262d37a13fc84d"

    // Exactly the three scopes he proved. `presence` is the one that matters, and
    // `offline_access` comes back on its own.
    const val PRESENCE_SCOPE = "basic_profile friends_list presence"

    // The host he proved the exchange against. It is not prod03, which the party
    // token code uses; this module sends the address from his live run.
    const val ACCOUNT_BASE_URL = "https://account-public-service-prod.ol.epicgames.com"
    const val TOKEN_BASE_URL = "https://api.epicgames.dev"

    const val EXCHANGE_PATH = "/account/api/oauth/exchange"
    const val TOKEN_PATH = "/epic/oauth/v2/token"

    // The documented read path. Its permission is `presence:_:{accountId} READ`,
    // which an EOS deployment token may not hold, so the reader treats a refusal
    // here as "no REST answer" and falls to the socket.
    const val LEGACY_PRESENCE_BASE_URL = "https://presence-public-service-prod.ol.epicgames.com"
    const val LEGACY_PRESENCE_NAMESPACE = "_"

    // Epic Connect, the STOMP endpoint that pushes presence updates.
    const val CONNECT_URL = "wss://connect.epicgames.dev"
    const val CONNECT_HOST = "connect.epicgames.dev"
    // The destination is the deployment id, then /account/, then the account id.
    fun connectDestination(deploymentId: String, accountId: String): String =
        deploymentId + "/account/" + accountId

    const val UPDATE_TYPE = "presence.v1.UPDATE"

    // The prop that holds the number of players left. Both spellings are read:
    // the EOS presence record carries `Event_PlayersAlive` with a typed string
    // value like `s4`, and the older XMPP form carried `Event_PlayersAlive_s`.
    // fnbr.js, rebootpy and fortnitepy all read one of these two names.
    const val PROP_PLAYERS_ALIVE = "Event_PlayersAlive"
    const val PROP_PLAYERS_ALIVE_LEGACY = "Event_PlayersAlive_s"

    // Refresh a minute early, so a read never races the expiry.
    const val EXPIRY_MARGIN_MS = 60_000L
}

/**
 * A presence read that failed. [spoken] is one sentence TalkBack can read; it
 * never names a token, an account id or a service error code.
 */
class PresenceException(
    val status: Int?,
    val spoken: String,
    val errorCode: String? = null
) : Exception(spoken) {

    companion object {
        fun refusal(status: Int, operation: String, errorCode: String? = null): PresenceException {
            val sentence = when (status) {
                401, 403 -> "Epic refused $operation. Please sign in again."
                404 -> "Epic has no presence for that account."
                405 -> "Epic does not offer $operation at this address."
                429 -> "Epic is busy. Wait a moment and try again."
                in 500..599 -> "Epic had a problem with $operation. Try again in a moment."
                else -> "Epic refused $operation. It sent code $status."
            }
            return PresenceException(status, sentence, errorCode)
        }

        fun noSignIn(operation: String): PresenceException =
            PresenceException(null, "You are not signed in, so I cannot do $operation.")

        fun connection(operation: String): PresenceException =
            PresenceException(null, "The connection failed during $operation. Check your connection.")
    }
}

/**
 * `application/x-www-form-urlencoded`, the way a browser form body is written:
 * a space becomes `+`, and only the bytes that are not safe are escaped.
 *
 * The live token call sent `scope=basic_profile+friends_list+presence`, and this
 * encoder produces exactly that.
 */
internal object Form {

    private val HEX = "0123456789ABCDEF".toCharArray()

    fun encode(value: String): String = buildString {
        for (byte in value.toByteArray(Charsets.UTF_8)) {
            val code = byte.toInt() and 0xff
            val char = code.toChar()
            when {
                char == ' ' -> append('+')
                code < 128 && (char.isLetterOrDigit() || char in "-._*") -> append(char)
                else -> append('%').append(HEX[code shr 4]).append(HEX[code and 0x0f])
            }
        }
    }
}
