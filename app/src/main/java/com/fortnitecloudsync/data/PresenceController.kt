package com.fortnitecloudsync.data

import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import com.fortnitecloudsync.presence.EosPresenceAuth
import com.fortnitecloudsync.presence.EpicConnectPresence
import com.fortnitecloudsync.presence.PresenceReader
import com.fortnitecloudsync.presence.PresenceRest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * What the Party tab shows about players left.
 *
 * [playersLeft] is null when Epic sent no number. [sentence] is the one line to
 * read out: "7 players left", or null when there is nothing to say. It is null on
 * purpose, so the screen cannot show or speak a count the service did not send.
 */
data class PresenceUiState(
    val playersLeft: Int? = null,
    val busy: Boolean = false,
    val checked: Boolean = false,
    val sentence: String? = null
)

/**
 * Reads players left for the signed-in account, outside the main view model.
 *
 * The screen needs one button and one line, so this keeps its own small state and
 * its own thread. The read is blocking (an HTTP call and then a socket that may
 * wait a few seconds), so it never runs on the main thread.
 *
 * Only the exact prop `Event_PlayersAlive` gives a number. When it is missing, or
 * when the socket stays quiet, [PresenceUiState.playersLeft] stays null and
 * [PresenceUiState.sentence] stays null: nothing is said about players. There is
 * no fallback to a party size or a total player count.
 *
 * The EOS token is kept here, so a second tap reuses it until it is close to
 * expiry instead of minting a new one. A second tap while a read runs does
 * nothing.
 */
object PresenceController {

    private val _state = MutableStateFlow(PresenceUiState())
    val state: StateFlow<PresenceUiState> = _state.asStateFlow()

    private val running = AtomicBoolean(false)

    // Kept across taps so the token's two-hour life is used.
    private var auth: EosPresenceAuth? = null

    fun refresh() {
        if (!running.compareAndSet(false, true)) return

        val account = Session.accountId()
        val epic = Session.epicToken()
        if (account.isNullOrBlank() || epic.isNullOrBlank()) {
            running.set(false)
            _state.value = _state.value.copy(busy = false, checked = true, playersLeft = null, sentence = null)
            return
        }

        _state.value = _state.value.copy(busy = true)
        Thread({
            try {
                val token = auth ?: EosPresenceAuth(UrlConnectionTransport()).also { auth = it }
                val reader = PresenceReader(
                    rest = PresenceRest(UrlConnectionTransport()),
                    connect = EpicConnectPresence(account),
                    accountId = account,
                    presenceToken = { token.token(epic) }
                )
                val reading = reader.read()
                _state.value = PresenceUiState(
                    playersLeft = reading.playersLeft,
                    busy = false,
                    checked = true,
                    sentence = reading.spoken
                )
            } catch (e: Exception) {
                // No number, and no guess. The screen says it has not received one.
                _state.value = _state.value.copy(busy = false, checked = true, playersLeft = null, sentence = null)
            } finally {
                running.set(false)
            }
        }, "presence-read").apply { isDaemon = true }.start()
    }
}
