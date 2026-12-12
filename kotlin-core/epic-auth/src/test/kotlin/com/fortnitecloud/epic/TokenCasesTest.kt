package com.fortnitecloud.epic

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import java.util.Base64

/**
 * The token request, the error sentence and the empty-token check, compared with the real
 * Python `fortnite_cloud_sync_backend.EpicGamesAuth` and with `requests` itself.
 *
 * `tools/generate_token_cases.py` ran Python against a raw socket server and stored the exact
 * request bytes, the scripted reply and the exact `(success, message)` pair. The cases are the
 * ones where a Kotlin port drifts: a null, zero, empty or numeric `errorCode` adds no `[code]`
 * in Python, a numeric `errorMessage` keeps its own text, and an empty access token makes no
 * verify request at all.
 *
 * The refresh bodies are what `requests` writes for the same fields (Python has no refresh of
 * its own), so the app's refresh request can be held to a real Python request too.
 */
class TokenCasesTest {

    @TestFactory
    fun `token requests, sentences and the empty-token check match Python`(): List<DynamicTest> =
        Fixtures.cases("token_cases.json").map { case ->
            DynamicTest.dynamicTest(case.get("name").asString) { check(case) }
        }

    @Test
    fun `refresh bodies match the requests encoding`() {
        val bodies = Fixtures.root("token_cases.json").getAsJsonArray("refresh_bodies")
        assertTrue(bodies.size() > 0, "the fixture must hold the refresh bodies")
        for (body in bodies) {
            val value = body.asJsonObject
            assertEquals(
                value.get("body").asString,
                refreshTokenBody(value.get("token").asString),
                "refresh body for ${value.get("name").asString}",
            )
        }
    }

    private fun check(case: com.google.gson.JsonObject) {
        val name = case.get("name").asString
        val responses = Fixtures.array(case.get("responses_b64"))?.map {
            Base64.getDecoder().decode(it.asString)
        } ?: emptyList()
        val expectedRequests = Fixtures.array(case.get("requests_b64"))?.map {
            String(Base64.getDecoder().decode(it.asString), Charsets.ISO_8859_1)
        } ?: emptyList()

        val stub = if (responses.isEmpty()) null else RawStubServer(responses)
        try {
            val auth = if (stub == null) {
                EpicGamesAuth()
            } else {
                EpicGamesAuth(baseUrl = "http://127.0.0.1:${stub.port}")
            }
            val initial = case.getAsJsonObject("initial")
            if (initial != null) {
                auth.restoreSession(
                    accessToken = Fixtures.string(initial.get("access")),
                    accountId = Fixtures.string(initial.get("account")),
                    refreshToken = Fixtures.string(initial.get("refresh")),
                )
            }

            when (case.get("kind").asString) {
                "exchange" -> {
                    val (success, message) = auth.exchangeCodeLogin(case.get("code").asString)
                    val expected = case.getAsJsonArray("result")
                    assertEquals(expected[0].asBoolean, success, "$name: success")
                    assertEquals(expected[1].asString, message, "$name: message")
                }
                "verify" -> {
                    assertEquals(case.get("result").asBoolean, auth.verifyToken(), "$name: result")
                }
            }

            if (stub != null) {
                assertEquals(expectedRequests.size, stub.requests.size, "$name: request count")
                for ((index, expected) in expectedRequests.withIndex()) {
                    assertEquals(
                        expected,
                        stub.normalized(stub.requests[index]),
                        "$name: request $index",
                    )
                }
            } else {
                assertEquals(0, expectedRequests.size, "$name: no request was expected")
            }
        } finally {
            stub?.stop()
        }
    }
}
