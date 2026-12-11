package com.fortnitecloud.endpoint

import com.fortnitecloud.endpoint.http.AccessTokenProvider
import com.fortnitecloud.endpoint.http.EpicApiException
import com.fortnitecloud.endpoint.http.EpicLog
import com.google.gson.JsonParser
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class LaunchClientTest {

    private lateinit var server: MockServer
    private lateinit var client: LaunchClient
    private lateinit var token: String
    private val lines = CopyOnWriteArrayList<String>()
    private var previousSink: ((String) -> Unit)? = null

    @BeforeEach
    fun setUp() {
        server = MockServer()
        token = TestTokens.jwt()
        client = LaunchClient(
            tokens = AccessTokenProvider { token },
            endpoints = ServiceEndpoints(contentBase = server.baseUrl),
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
    fun `a push posts an empty object and reads queued`() {
        server.on("POST", LINK_PATH, MockResponse(200, """{"status":"queued"}"""))

        assertEquals(LaunchLinkStatus.QUEUED, client.pushLink(CODE))

        val push = server.requestsTo("POST", LINK_PATH).single()
        assertEquals("{}", push.body)
        assertEquals("application/json", push.header("Content-Type"))
        assertEquals("Bearer $token", push.header("Authorization"))
    }

    @Test
    fun `a push reads notified when the game is running`() {
        server.on("POST", LINK_PATH, MockResponse(200, """{"status":"notified"}"""))

        assertEquals(LaunchLinkStatus.NOTIFIED, client.pushLink(CODE))
    }

    @Test
    fun `a status this code does not know is not guessed`() {
        server.on("POST", LINK_PATH, MockResponse(200, """{"status":"pending"}{}"""))

        assertEquals(LaunchLinkStatus.UNKNOWN, client.pushLink(CODE))
    }

    @Test
    fun `the launch record reads the saved link code`() {
        server.on(
            "GET",
            RECORD_PATH,
            MockResponse(200, """{"${'$'}op":"LAUNCH_LINK_CODE","${'$'}ver":1,"linkCode":"$CODE"}"""),
        )

        val record = client.launchRecord()

        assertEquals(CODE, record.linkCode)
        assertFalse(record.isEmpty)
        assertEquals("Bearer $token", server.requestsTo("GET", RECORD_PATH).single().header("Authorization"))
    }

    @Test
    fun `an empty record means nothing is set`() {
        server.on("GET", RECORD_PATH, MockResponse(200, "{}"), MockResponse(204, ""))

        assertTrue(client.launchRecord().isEmpty)
        val blank = client.launchRecord()
        assertTrue(blank.isEmpty)
        assertNull(blank.linkCode)
    }

    @Test
    fun `set mode pushes the code then reads it back`() {
        server.on("POST", LINK_PATH, MockResponse(200, """{"status":"queued"}"""))
        server.on("GET", RECORD_PATH, MockResponse(200, """{"linkCode":"$CODE"}"""))

        val setting = client.setMode(CODE)

        assertEquals(CODE, setting.linkCode)
        assertEquals(LaunchLinkStatus.QUEUED, setting.status)
        assertEquals(CODE, setting.record.linkCode)
        assertTrue(setting.saved)
        assertEquals(1, server.requestsTo("POST", LINK_PATH).size)
        assertEquals(1, server.requestsTo("GET", RECORD_PATH).size)
    }

    @Test
    fun `set mode says so when Epic saved another code`() {
        server.on("POST", LINK_PATH, MockResponse(200, """{"status":"queued"}"""))
        server.on("GET", RECORD_PATH, MockResponse(200, """{"linkCode":"playlist_hypewhale"}"""))

        val setting = client.setMode(CODE)

        assertFalse(setting.saved)
        assertEquals("playlist_hypewhale", setting.record.linkCode)
    }

    @Test
    fun `an empty link code is refused before the network`() {
        assertThrows(IllegalArgumentException::class.java) { client.pushLink("  ") }
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun `no token appears in a log line or an error message`() {
        val body = """
            {"errorCode":"errors.com.epicgames.content.test_error",
             "errorMessage":"Rejected bearer $token with access_token=$token",
             "access_token":"$token"}
        """.trimIndent()
        server.on("POST", LINK_PATH, MockResponse(500, body))

        val error = assertThrows(EpicApiException::class.java) { client.pushLink(CODE) }

        assertFalse(error.message.orEmpty().contains(token))
        assertFalse(error.responseBody.contains(token))
        assertTrue(lines.isNotEmpty())
        lines.forEach { line ->
            assertFalse(line.contains(token), "A log line leaked the token: $line")
            assertFalse(line.contains("eyJ"), "A log line leaked JWT text: $line")
        }
    }

    @Test
    fun `the pushed body is a json object, not a quoted string`() {
        server.on("POST", LINK_PATH, MockResponse(204))

        client.pushLink(CODE)

        val body = JsonParser.parseString(server.requestsTo("POST", LINK_PATH).single().body)
        assertTrue(body.isJsonObject)
        assertTrue(body.asJsonObject.isEmpty())
    }

    private companion object {
        const val CODE = "playlist_blastberrynobuildsolo"
        const val LINK_PATH = "/api/content/v2/launch/link/$CODE"
        const val RECORD_PATH = "/api/content/v2/launch-data"
    }
}
