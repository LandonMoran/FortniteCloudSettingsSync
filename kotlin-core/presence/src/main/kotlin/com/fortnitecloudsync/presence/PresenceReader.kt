package com.fortnitecloudsync.presence

/** What the reading used: the documented REST route, the socket, or neither. */
enum class PresenceSource {
    REST,
    CONNECT,
    NONE
}

/**
 * The result of one presence read. [playersLeft] is null when no number could be
 * read; [note] is a short English reason for the log, never spoken and never
 * shown as a number.
 */
data class PresenceReading(
    val accountId: String,
    val playersLeft: Int?,
    val source: PresenceSource,
    val note: String = ""
) {
    /** The one sentence for the screen, or null when there is no number. */
    val spoken: String? get() = PlayersLeftSpeech.line(playersLeft)

    companion object {
        fun unavailable(accountId: String, note: String) =
            PresenceReading(accountId, null, PresenceSource.NONE, note)
    }
}

/**
 * Reads presence the only way this app can: REST first, then the socket.
 *
 * REST runs first because it answers at once when it works. The documented route
 * is on the old presence host and needs a permission an EOS token may not have,
 * so a refusal is expected and is not reported to him as a failure. Then the
 * socket runs: it is the route that the documented REST answer cannot cover.
 *
 * Unproven, and said so here: no source in this repository or on the web shows a
 * working EOS REST read for presence. The two probes he ran returned 404
 * (`errors.com.epicgames.social.presence.not_found`) and 405
 * (`method_not_allowed`), so the socket is the real route, and REST is a cheap
 * first try that is kept because it may work with the new scope.
 */
class PresenceReader(
    private val rest: PresenceRest,
    private val connect: EpicConnectPresence,
    private val accountId: String,
    /** The live EOS presence token. It refreshes itself when it is close to expiry. */
    private val presenceToken: () -> String
) {

    fun read(): PresenceReading {
        val token = try {
            presenceToken()
        } catch (e: PresenceException) {
            return PresenceReading.unavailable(accountId, e.spoken)
        }

        var restNote: String
        try {
            val answer = rest.read(token, accountId)
            if (answer.isUsable) {
                val record = answer.records.firstOrNull { it.accountId == accountId }
                    ?: answer.records.firstOrNull()
                return if (record != null) {
                    PresenceReading(
                        accountId = accountId,
                        playersLeft = record.playersLeft,
                        source = PresenceSource.REST,
                        note = if (record.playersLeft == null) "the REST record has no players-left prop" else ""
                    )
                } else {
                    PresenceReading(accountId, null, PresenceSource.REST, "the REST record has no presence entry")
                }
            }
            restNote = "REST refused with ${answer.status}"
        } catch (e: PresenceException) {
            restNote = e.spoken
        } catch (e: Exception) {
            restNote = "REST failed"
        }

        return try {
            val record = connect.read(token)
            PresenceReading(
                accountId = accountId,
                playersLeft = record?.playersLeft,
                source = PresenceSource.CONNECT,
                note = when {
                    record == null -> "$restNote; no presence update arrived"
                    record.playersLeft == null -> "$restNote; the update has no players-left prop"
                    else -> restNote
                }
            )
        } catch (e: PresenceException) {
            PresenceReading.unavailable(accountId, "$restNote; ${e.spoken}")
        } catch (e: Exception) {
            PresenceReading.unavailable(accountId, "$restNote; the socket failed")
        }
    }
}
