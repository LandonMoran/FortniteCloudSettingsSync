package com.fortnitecloud.endpoint

import com.fortnitecloud.endpoint.auth.EpicSession
import com.fortnitecloud.endpoint.http.AccessTokenProvider
import com.fortnitecloud.endpoint.http.EpicApiException
import com.fortnitecloud.endpoint.http.EpicLog
import com.fortnitecloud.endpoint.party.PartyClient
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList

class SecurityTest {

    private lateinit var server: MockServer
    private lateinit var client: PartyClient
    private lateinit var token: String
    private val lines = CopyOnWriteArrayList<String>()
    private var previousSink: ((String) -> Unit)? = null

    @BeforeEach
    fun setUp() {
        server = MockServer()
        token = TestTokens.jwt(listOf("social:party"))
        client = PartyClient(
            tokens = AccessTokenProvider { token },
            endpoints = ServiceEndpoints(partyBase = server.baseUrl),
        )
        previousSink = EpicLog.sink
        EpicLog.sink = { line -> lines += line }
    }

    @AfterEach
    fun tearDown() {
        previousSink?.let { EpicLog.sink = it }
        server.close()
    }

    @Test
    fun `no token appears in a log line or an error message`() {
        val body = """
            {"errorCode":"errors.com.epicgames.party.test_error",
             "errorMessage":"Rejected bearer $token with access_token=$token refresh_token=$token",
             "access_token":"$token"}
        """.trimIndent()
        server.on("GET", USER_PATH, MockResponse(500, body))

        val error = assertThrows(EpicApiException::class.java) {
            client.requireCurrentParty("me")
        }

        assertFalse(error.message.orEmpty().contains(token))
        assertFalse(error.responseBody.contains(token))
        assertTrue(lines.isNotEmpty())
        lines.forEach { line ->
            assertFalse(line.contains(token), "A log line leaked the token: $line")
            assertFalse(line.contains("eyJ"), "A log line leaked JWT text: $line")
        }
    }

    @Test
    fun `a session prints no tokens`() {
        val session = EpicSession(
            accountId = "account-1",
            displayName = "Blind Player",
            accessToken = token,
            refreshToken = "refresh-secret",
            accessTokenExpiresAt = Instant.parse("2026-01-01T01:00:00Z"),
            refreshTokenExpiresAt = Instant.parse("2026-02-01T00:00:00Z"),
        )

        val text = session.toString()

        assertTrue(text.contains("account-1"))
        assertFalse(text.contains(token))
        assertFalse(text.contains("refresh-secret"))
    }

    @Test
    fun `the log sink redacts a token passed by mistake`() {
        EpicLog.info("test $token")

        assertTrue(lines.isNotEmpty())
        assertFalse(lines.single().contains(token))
    }

    private companion object {
        const val USER_PATH = "/party/api/v1/Fortnite/user/me"
    }
}
