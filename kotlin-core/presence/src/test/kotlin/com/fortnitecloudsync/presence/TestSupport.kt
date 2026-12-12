package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyResponse
import com.fortnitecloudsync.eosparties.PartyTransport
import java.io.File

// Fake ids and a fake token. Nothing in the fixtures is a real account or a real
// session: the recorded shapes were copied, the values were replaced.
const val EG1 = "eg1~session-token"
const val PRESENCE_TOKEN = "eg1~presence-token"
const val ACCOUNT = "0123456789abcdef0123456789abcdef"
const val OTHER_ACCOUNT = "fedcba9876543210fedcba9876543210"
const val DEPLOYMENT = EpicPresence.FORTNITE_DEPLOYMENT_ID

/** A transport that replays recorded replies in order and keeps every request. */
class ReplayTransport(private vararg val replies: PartyResponse) : PartyTransport {

    val requests = mutableListOf<PartyRequest>()
    private var index = 0

    override fun send(request: PartyRequest): PartyResponse {
        requests.add(request)
        val reply = replies.getOrElse(index) { replies.last() }
        index++
        return reply
    }

    fun only(): PartyRequest {
        check(requests.size == 1) { "expected one request, got ${requests.size}" }
        return requests.first()
    }
}

object Fixtures {

    fun text(name: String): String = File("src/test/resources/presence/$name").readText()

    /**
     * The request written out as bytes: the method, one line per header in the
     * order the transport would send them, a blank line, then the body.
     *
     * A test compares this with a recorded fixture, so the URL, the header names,
     * the header order, the header values and the body are all pinned.
     */
    fun dump(request: PartyRequest): String = buildString {
        append(request.method).append(' ').append(request.url).append('\n')
        for ((name, value) in request.headers) {
            append(name).append(": ").append(value).append('\n')
        }
        append('\n')
        request.body?.let { append(it) }
    }
}
