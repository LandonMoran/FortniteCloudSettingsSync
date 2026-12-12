package com.fortnitecloudsync.presence

/**
 * One open Epic Connect connection, as the presence reader sees it.
 *
 * The interface is small on purpose: the reader can then be tested with a scripted
 * connection, and the production class below is the only code that touches a
 * socket.
 */
interface StompConnection {
    /** The next bytes from the socket, or null at the timeout or at a close. */
    fun receive(timeoutMs: Int): ByteArray?

    fun send(frame: String)

    fun close()
}

/** The production connection: a WebSocket to Epic Connect, STOMP inside it. */
class WebSocketStompConnection(
    private val token: String,
    private val url: String = EpicPresence.CONNECT_URL,
    private val connectTimeoutMs: Int = 15_000
) : StompConnection {

    private var client: WebSocketClient? = null

    /**
     * The three headers he recorded, and nothing else. The device id header is
     * sent with an empty value. The protocol header says `stomp`.
     */
    fun headers(): Map<String, String> = linkedMapOf(
        "Authorization" to "Bearer $token",
        "Epic-Connect-Device-Id" to "",
        "Epic-Connect-Protocol" to "stomp"
    )

    override fun send(frame: String) {
        val socket = client ?: WebSocketClient(url, headers(), connectTimeoutMs).open().also { client = it }
        socket.sendText(frame)
    }

    override fun receive(timeoutMs: Int): ByteArray? {
        val socket = client ?: return null
        return socket.receive(timeoutMs)
    }

    override fun close() {
        client?.close()
        client = null
    }
}

/**
 * Reads one presence update from Epic Connect.
 *
 * The flow he recorded:
 *
 * 1. connect to `wss://connect.epicgames.dev` with the EOS presence token;
 * 2. send CONNECT, wait for CONNECTED;
 * 3. SUBSCRIBE to `<deploymentId>/account/<accountId>`;
 * 4. read `presence.v1.UPDATE` messages until one carries a players-alive prop,
 *    or until the time limit.
 *
 * The socket only pushes changes, so a quiet socket means "no number yet". The
 * reader then says nothing about players left. It never guesses.
 */
class EpicConnectPresence(
    private val accountId: String,
    private val deploymentId: String = EpicPresence.FORTNITE_DEPLOYMENT_ID,
    private val connectionFactory: (String) -> StompConnection = { token -> WebSocketStompConnection(token) },
    private val totalTimeoutMs: Int = 25_000,
    private val frameTimeoutMs: Int = 5_000,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) {

    fun destination(): String = EpicPresence.connectDestination(deploymentId, accountId)

    /**
     * The first matching update with a players-alive number. When the time limit
     * passes, the last matching update without a number, or null when none came.
     */
    fun read(token: String): PresenceRecord? {
        if (token.isBlank()) throw PresenceException.noSignIn("read presence")

        val connection = try {
            connectionFactory(token)
        } catch (e: PresenceException) {
            throw e
        } catch (e: Exception) {
            throw PresenceException.connection("opening Epic Connect")
        }

        val buffer = StompFrameBuffer()
        var connected = false
        var last: PresenceRecord? = null
        val deadline = nowMs() + totalTimeoutMs

        try {
            connection.send(Stomp.connectFrame())
            while (nowMs() < deadline) {
                val bytes = connection.receive(frameTimeoutMs) ?: break
                for (frame in buffer.feed(bytes)) {
                    when (frame.command) {
                        "CONNECTED" -> {
                            connection.send(Stomp.subscribeFrame(SUBSCRIPTION_ID, destination()))
                            connected = true
                        }
                        "ERROR" -> return null
                        "MESSAGE" -> {
                            val body = Stomp.presenceBody(frame) ?: continue
                            val record = PresenceUpdate.parseMessage(body, deploymentId) ?: continue
                            if (record.accountId.isNotBlank() && record.accountId != accountId) continue
                            if (record.playersLeft != null) return record
                            last = record
                        }
                    }
                }
                if (!connected) continue
            }
            return last
        } catch (e: PresenceException) {
            throw e
        } catch (e: Exception) {
            throw PresenceException.connection("reading presence from Epic Connect")
        } finally {
            runCatching { connection.close() }
        }
    }

    companion object {
        const val SUBSCRIPTION_ID = "presence"
    }
}
