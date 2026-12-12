package com.fortnitecloudsync.presence

import com.fortnitecloudsync.eosparties.PartyResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EosPresenceAuthTest {

    private var clock = 1_700_000_000_000L

    private fun auth(transport: ReplayTransport) = EosPresenceAuth(
        transport = transport,
        nowMs = { clock }
    )

    private fun exchangeReply() = PartyResponse(200, Fixtures.text("exchange_reply.json"))

    private fun tokenReply(token: String = "eos-presence-token") =
        PartyResponse(200, Fixtures.text("token_reply.json").replace("eos-presence-token", token))

    @Test
    fun exchangeRequestIsTheRecordedShape() {
        val transport = ReplayTransport(exchangeReply(), tokenReply())
        auth(transport).token(EG1)

        assertEquals(Fixtures.text("exchange_request.txt"), Fixtures.dump(transport.requests[0]))
    }

    @Test
    fun tokenRequestIsTheRecordedShape() {
        val transport = ReplayTransport(exchangeReply(), tokenReply())
        auth(transport).token(EG1)

        assertEquals(Fixtures.text("token_request.txt"), Fixtures.dump(transport.requests[1]))
    }

    @Test
    fun formBodyKeepsFieldOrderAndPlusEncoding() {
        // The one string that carries the missing scope. Compared as the app sends it.
        assertEquals(
            "grant_type=exchange_code" +
                "&exchange_code=exchange-code-1" +
                "&deployment_id=62a9473a2dca46b29ccf17577fcf42d7" +
                "&token_type=epic_id" +
                "&scope=basic_profile+friends_list+presence",
            auth(ReplayTransport(exchangeReply(), tokenReply())).body("exchange-code-1")
        )
    }

    @Test
    fun grantedScopeIsKeptAndCarriesPresence() {
        val auth = auth(ReplayTransport(exchangeReply(), tokenReply()))
        auth.token(EG1)

        assertEquals("basic_profile friends_list offline_access presence", auth.state.grantedScope)
        assertTrue(auth.hasPresenceScope())
        assertEquals("0123456789abcdef0123456789abcdef", auth.state.accountId)
        assertEquals("eos-refresh-token", auth.state.refreshToken)
    }

    @Test
    fun aScopeWithoutPresenceIsSeenAsSuch() {
        val reply = PartyResponse(200, Fixtures.text("token_reply.json").replace(
            "basic_profile friends_list offline_access presence",
            "basic_profile"
        ))
        val auth = auth(ReplayTransport(exchangeReply(), reply))
        auth.token(EG1)

        assertFalse(auth.hasPresenceScope())
    }

    @Test
    fun theTokenIsReusedWhileItLasts() {
        val transport = ReplayTransport(exchangeReply(), tokenReply())
        val auth = auth(transport)

        assertEquals("eos-presence-token", auth.token(EG1))
        clock += 3_600_000L
        assertEquals("eos-presence-token", auth.token(EG1))
        assertEquals("one exchange and one token call", 2, transport.requests.size)
    }

    @Test
    fun aTokenNearExpiryIsMintedAgainFromTheSessionToken() {
        val transport = ReplayTransport(
            exchangeReply(),
            tokenReply("eos-presence-token"),
            exchangeReply(),
            tokenReply("eos-presence-token-2")
        )
        val auth = auth(transport)
        auth.token(EG1)

        // One minute before the two hours are up: refresh now, not at the deadline.
        clock += 7_200_000L - 30_000L
        assertEquals("eos-presence-token-2", auth.token(EG1))

        // A new exchange code came first, then the token call, with the same body.
        assertEquals(4, transport.requests.size)
        assertEquals(Fixtures.text("exchange_request.txt"), Fixtures.dump(transport.requests[2]))
        assertEquals(Fixtures.text("token_request.txt"), Fixtures.dump(transport.requests[3]))
    }

    @Test
    fun anEmptySessionTokenMakesNoCall() {
        val transport = ReplayTransport(exchangeReply(), tokenReply())
        try {
            auth(transport).token("")
            throw AssertionError("an empty token must not be accepted")
        } catch (e: PresenceException) {
            assertTrue(e.spoken.contains("not signed in"))
        }
        assertTrue(transport.requests.isEmpty())
    }

    @Test
    fun formEncodingMatchesAFormBody() {
        assertEquals("basic_profile+friends_list+presence", Form.encode(EpicPresence.PRESENCE_SCOPE))
        assertEquals("a%26b%3Dc", Form.encode("a&b=c"))
        assertEquals("a-b_c.d*e", Form.encode("a-b_c.d*e"))
    }
}
