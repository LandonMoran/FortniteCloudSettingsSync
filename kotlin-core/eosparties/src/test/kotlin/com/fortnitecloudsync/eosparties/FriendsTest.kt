package com.fortnitecloudsync.eosparties

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

// Fake ids only. They are not real accounts.
private const val ME = "0123456789abcdef0123456789abcdef"
private const val FRIEND = "fedcba9876543210fedcba9876543210"
private const val OTHER = "11112222333344445555666677778888"
private const val TOKEN = "test-token"

private class RecordingTransport(
    vararg script: PartyResponse
) : PartyTransport {
    private val scripted = ArrayDeque(script.toList())
    val requests = mutableListOf<PartyRequest>()

    override fun send(request: PartyRequest): PartyResponse {
        requests.add(request)
        return if (scripted.isEmpty()) PartyResponse(200, "{}") else scripted.removeFirst()
    }
}

private fun friends(transport: PartyTransport, token: String? = TOKEN): Friends = Friends(
    transport = transport,
    accessToken = { token },
    accountId = ME,
    newCorrelationId = { "correlation-id-for-test" }
)

private const val TWO_FRIENDS = """
{"friends":[
 {"accountId":"$FRIEND","displayName":"Sam","alias":"sam123","groups":["FRIEND"]},
 {"accountId":"$OTHER","alias":"Alexa","groups":["FRIEND"]}
],"incomingRequests":[]}
"""

class FriendsTest {

    @Test
    fun theReadUsesTheFriendsServiceSummaryRoute() {
        val transport = RecordingTransport(PartyResponse(200, TWO_FRIENDS))
        friends(transport).all()

        val request = transport.requests.single()
        assertEquals("GET", request.method)
        assertEquals(
            "https://friends-public-service-prod06.ol.epicgames.com/friends/api/v1/$ME/summary",
            request.url
        )
        assertNull(request.body)
    }

    @Test
    fun theFriendRequestsComeFromTheSameSummaryAnswer() {
        val transport = RecordingTransport(
            PartyResponse(
                200,
                """{"friends":[],"incomingRequests":[
                  {"accountId":"$FRIEND","displayName":"Sam","sent_at":"2026-12-12T00:00:00Z"},
                  {"accountId":"$OTHER","alias":"Alexa"}]}"""
            )
        )

        val requests = friends(transport).requests()

        assertEquals(2, requests.size)
        assertEquals(FRIEND, requests[0].accountId)
        assertEquals("Sam", requests[0].displayName)
        assertEquals("Alexa", requests[1].displayName)
        assertEquals("one read answers both lists", 1, transport.requests.size)
    }

    @Test
    fun anAnswerWithNoRequestsHasNone() {
        val transport = RecordingTransport(PartyResponse(200, TWO_FRIENDS))
        assertTrue(friends(transport).requests().isEmpty())
    }

    @Test
    fun everyReadCarriesOneBearerTokenAndTheOneUserAgent() {
        val transport = RecordingTransport(PartyResponse(200, TWO_FRIENDS))
        friends(transport).all()

        val headers = transport.requests.single().headers
        assertEquals("Bearer $TOKEN", headers["Authorization"])
        assertEquals("application/json", headers["Accept"])
        assertEquals("correlation-id-for-test", headers["X-Epic-Correlation-ID"])
        assertEquals(EpicUserAgent.VALUE, headers["User-Agent"])
        assertTrue("no content type on a read", "Content-Type" !in headers)
    }

    @Test
    fun aFriendIsTheAccountIdAndTheNameTheAliasStandsInFor() {
        val transport = RecordingTransport(PartyResponse(200, TWO_FRIENDS))
        val all = friends(transport).all()

        assertEquals(2, all.size)
        assertEquals(FRIEND, all[0].accountId)
        assertEquals("Sam", all[0].displayName)
        assertEquals("Alexa", all[1].displayName)
    }

    @Test
    fun aBlockedFriendIsNotOffered() {
        val transport = RecordingTransport(
            PartyResponse(
                200,
                """{"friends":[{"accountId":"$FRIEND","displayName":"Sam","groups":["BLOCKED"]}]}"""
            )
        )
        assertTrue(friends(transport).all().isEmpty())
    }

    @Test
    fun searchIgnoresCaseAndSortsByName() {
        val transport = RecordingTransport(
            PartyResponse(
                200,
                """{"friends":[
                  {"accountId":"$FRIEND","displayName":"sam"},
                  {"accountId":"$OTHER","displayName":"Sammy"},
                  {"accountId":"33334444555566667777888899990000","displayName":"Alex"}]}"""
            )
        )
        val found = friends(transport).search("SAM")

        assertEquals(listOf("sam", "Sammy"), found.map { it.displayName })
    }

    @Test
    fun searchStopsAtTenMatches() {
        val list = (1..12).joinToString(",") { index ->
            """{"accountId":"acc$index","displayName":"Player $index"}"""
        }
        val transport = RecordingTransport(PartyResponse(200, """{"friends":[$list]}"""))

        val found = friends(transport).search("player")

        assertEquals(10, found.size)
        assertEquals("Player 1", found.first().displayName)
    }

    @Test
    fun aBlankSearchSendsNothing() {
        val transport = RecordingTransport(PartyResponse(200, TWO_FRIENDS))
        val found = friends(transport).search("   ")

        assertTrue(found.isEmpty())
        assertTrue("no call for a blank query", transport.requests.isEmpty())
    }

    @Test
    fun aRefusedReadIsOneSpokenSentence() {
        val transport = RecordingTransport(PartyResponse(403, """{"errorCode":"errors.com.epicgames.forbidden"}"""))
        try {
            friends(transport).all()
            fail("expected a PartyException")
        } catch (e: PartyException) {
            assertEquals(403, e.status)
            assertEquals("The party service refused reading your friends. Please sign in again.", e.speakable)
        }
    }

    @Test
    fun aMissingTokenStopsBeforeTheNetwork() {
        val transport = RecordingTransport()
        try {
            friends(transport, token = null).all()
            fail("expected a PartyException")
        } catch (e: PartyException) {
            assertTrue(e.speakable.contains("not signed in"))
            assertTrue(transport.requests.isEmpty())
        }
    }
}
