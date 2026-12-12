package com.fortnitecloudsync.eosparties

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// The party actions the Party tab calls, checked as exact requests. No socket is
// opened and no real party is touched.
private const val ME = "0123456789abcdef0123456789abcdef"
private const val FRIEND = "fedcba9876543210fedcba9876543210"
private const val PARTY = "aaaabbbbccccddddeeeeffff00001111"
private const val TOKEN = "test-token"

private class RecordingActions(vararg script: PartyResponse) : PartyTransport {
    private val scripted = ArrayDeque(script.toList())
    val requests = mutableListOf<PartyRequest>()

    override fun send(request: PartyRequest): PartyResponse {
        requests.add(request)
        return if (scripted.isEmpty()) PartyResponse(200, "{}") else scripted.removeFirst()
    }
}

private fun actionApi(transport: PartyTransport): EosPartyApi = EosPartyApi(
    transport = transport,
    accessToken = { TOKEN },
    selfAccountId = ME,
    newCorrelationId = { "correlation-id-for-test" }
)

class PartyActionsTest {

    @Test
    fun kickRemovesTheChosenMemberAndNothingElse() {
        val transport = RecordingActions(PartyResponse(204, ""))
        KickPartyMember(actionApi(transport)).kick(PARTY, FRIEND)

        val request = transport.requests.single()
        assertEquals("DELETE", request.method)
        assertEquals(
            "https://api.epicgames.dev/epic/party/internal/v2/parties/$PARTY/members/$FRIEND",
            request.url
        )
        assertNull(request.body)
    }

    @Test
    fun leaveIsTheSameCallWithMyOwnId() {
        val transport = RecordingActions(PartyResponse(204, ""))
        KickPartyMember(actionApi(transport)).leave(PARTY)

        assertEquals("DELETE", transport.requests.single().method)
        assertEquals(
            "https://api.epicgames.dev/epic/party/internal/v2/parties/$PARTY/members/$ME",
            transport.requests.single().url
        )
    }

    @Test
    fun promotePostsAnEmptyObjectToTheChosenMember() {
        val transport = RecordingActions()
        PromotePartyMember(actionApi(transport)).promote(PARTY, FRIEND)

        val request = transport.requests.single()
        assertEquals("POST", request.method)
        assertEquals(
            "https://api.epicgames.dev/epic/party/internal/v2/parties/$PARTY/members/$FRIEND/promote",
            request.url
        )
        assertEquals("{}", request.body)
    }

    @Test
    fun inviteNamesTheFriendFirstAndMeLast() {
        val transport = RecordingActions()
        InvitePartyMember(actionApi(transport)).invite(FRIEND)

        val request = transport.requests.single()
        assertEquals("POST", request.method)
        assertEquals(
            "https://api.epicgames.dev/epic/party/internal/v2/users/$FRIEND/invites/$ME",
            request.url
        )
        assertEquals("{}", request.body)
    }

    @Test
    fun anInviteToAnAccountWithNoPartyIsNotAFailure() {
        // 409 means an invite is already waiting; the app says so and does not retry.
        val transport = RecordingActions(PartyResponse(409, ""))
        val response = InvitePartyMember(actionApi(transport)).invite(FRIEND)
        assertEquals(409, response.status)
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun theOfflineAnswerKeepsItsCodeForTheAppToSpeak() {
        // The service says the player's game is offline. The app turns this code
        // into a plain sentence; here the code has to survive the error.
        val transport = RecordingActions(
            PartyResponse(
                403,
                """{"errorCode":"errors.com.epicgames.party.user_is_offline","errorMessage":"offline"}"""
            )
        )
        try {
            InvitePartyMember(actionApi(transport)).invite(FRIEND)
            fail("expected a PartyException")
        } catch (e: PartyException) {
            assertEquals(403, e.status)
            assertEquals("errors.com.epicgames.party.user_is_offline", e.errorCode)
            assertTrue(e.speakable.isNotBlank())
        }
    }

    @Test
    fun everyActionUsesTheSameHeadersAsTheRestOfThePartyCalls() {
        val transport = RecordingActions()
        PromotePartyMember(actionApi(transport)).promote(PARTY, FRIEND)

        val headers = transport.requests.single().headers
        assertEquals("Bearer $TOKEN", headers["Authorization"])
        assertEquals("application/json", headers["Accept"])
        assertEquals("application/json", headers["Content-Type"])
        assertEquals(EpicUserAgent.VALUE, headers["User-Agent"])
    }

    @Test
    fun aPartyThatIsGoneOnLeaveIsNotAFailure() {
        val transport = RecordingActions(PartyResponse(404, ""))
        val response = KickPartyMember(actionApi(transport)).leave(PARTY)
        assertEquals(404, response.status)
    }
}
