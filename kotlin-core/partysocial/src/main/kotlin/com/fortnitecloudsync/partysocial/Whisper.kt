package com.fortnitecloudsync.partysocial

import com.fortnitecloudsync.eosparties.EosPartyApi
import com.fortnitecloudsync.eosparties.Json
import java.util.Base64
import java.util.UUID

// The first message to a friend, the way the game sends it.
//
// FA11y asks GET /users/{me}/conversations/dm/{friendId} first. For a friend he
// has never messaged, Epic answers {"active":false} with no conversationId, so
// there is no conversation to post into and that route cannot start a chat.
//
// The game uses this route instead, proven on a live account:
//
//   POST https://api.epicgames.dev/epic/chat/v1/public/{deploymentId}/whisper/{me}/{friendId}
//   {"message":{"body":"<pld>"},
//    "metadata":{"Pub":"<jwt>","Sig":"<signature>","Pld":"<pld>",
//                "PlfNm":"WIN","PlfId":"<me>","WaToRec":false}}
//
// It answers 201. A friend who blocks messages gets
// 403 errors.com.epicgames.social.chat.recipient_restricted.
//
// The payload is the same base64 JSON as other chat, with four values changed:
// rid is "None", rec is false, seq is 0, and cty is "Whisper". The signature
// covers the payload text as UTF-8 plus one NUL byte, exactly as everywhere
// else in chat.
class Whisper(
    private val api: ChatApi,
    private val keys: ChatKey,
    private val selfAccountId: String,
    private val deploymentId: String = EosPartyApi.FORTNITE_DEPLOYMENT_ID,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val newMessageId: () -> String = {
        UUID.randomUUID().toString().replace("-", "").uppercase()
    },
    private val now: () -> Long = System::currentTimeMillis
) {

    /** Send one message to a friend, starting the chat if it does not exist yet. */
    fun send(friendAccountId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) throw ChatException(null, "The message is empty.")
        if (friendAccountId.isBlank()) {
            throw ChatException(null, "I do not know who to send that to.")
        }

        val registered = keys.get()
        val pld = payload(friendAccountId, clean)
        val signature = Ed25519.sign(
            registered.privateKey,
            pld.toByteArray(Charsets.UTF_8) + byteArrayOf(0)
        )
        val body = Json.write(
            linkedMapOf<String, Any?>(
                "message" to linkedMapOf<String, Any?>("body" to pld),
                "metadata" to linkedMapOf<String, Any?>(
                    "Pub" to registered.jwt,
                    "Sig" to Base64.getEncoder().encodeToString(signature),
                    "Pld" to pld,
                    "PlfNm" to "WIN",
                    "PlfId" to selfAccountId,
                    "WaToRec" to false
                )
            )
        )

        val response = api.callUrl("POST", url(friendAccountId), body)
        if (response.isSuccess) return
        if (response.status == 403 && response.body.contains(RECIPIENT_RESTRICTED)) {
            throw ChatException(403, RESTRICTED_SENTENCE)
        }
        throw ChatException(response.status, "I could not send the message.")
    }

    /** The full whisper address for one friend. */
    fun url(friendAccountId: String): String =
        baseUrl + "/" + deploymentId + "/whisper/" + selfAccountId + "/" + friendAccountId

    /** The base64 payload for one message. Fixed ids and time make it testable. */
    fun payload(friendAccountId: String, text: String): String {
        val body = linkedMapOf<String, Any?>(
            "mid" to newMessageId(),
            "sid" to selfAccountId,
            "rid" to "None",
            "msg" to text,
            "tst" to now() / 1000,
            "seq" to 0,
            "rec" to false,
            "mts" to emptyList<Any?>(),
            "cty" to "Whisper"
        )
        return Base64.getEncoder().encodeToString(Json.write(body).toByteArray(Charsets.UTF_8))
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.epicgames.dev/epic/chat/v1/public"
        const val RECIPIENT_RESTRICTED = "errors.com.epicgames.social.chat.recipient_restricted"
        const val RESTRICTED_SENTENCE =
            "That player cannot receive messages. They may block messages from people outside their friends list."
    }
}
