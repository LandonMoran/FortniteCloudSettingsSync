/**
 * Record/replay proof that the Kotlin cloud sync sends the Python module's bytes.
 *
 * `kotlin-core/fixtures/generate_cloudsync_fixtures.py` ran the real Python module against a
 * raw stub and stored every request byte and every response byte in `recordings.json`. Each
 * test below starts the same stub, replays the stored responses, runs the Kotlin call, and
 * compares the request head (in order, with the stub port normalized), the body bytes and the
 * result text with Python's.
 */
package com.fortnitecloud.cloudsync

import com.fortnitecloud.epic.PYTHON_REQUESTS_USER_AGENT
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Base64

class CloudSyncRecordReplayTest {
    private val recordings = Recordings.load()

    private val uploadBytes = "GAME-SETTINGS-BYTES\u0000\u0001".toByteArray(Charsets.ISO_8859_1)

    @Test
    fun `list_empty_array`() = check("list_empty_array")

    @Test
    fun `list_empty_folder`() = check("list_empty_folder")

    @Test
    fun `list_files_filtered`() = check("list_files_filtered")

    @Test
    fun `list_unexpected_format`() = check("list_unexpected_format")

    @Test
    fun `list_redirects`() = check("list_redirects")

    @Test
    fun `list_gzip`() = check("list_gzip")

    @Test
    fun `list_expired_token_401`() = check("list_expired_token_401")

    @Test
    fun `list_without_token`() = check("list_without_token")

    @Test
    fun `download_file`() = check("download_file")

    @Test
    fun `download_encoded_name`() = check("download_encoded_name")

    @Test
    fun `download_forbidden_403`() = check("download_forbidden_403")

    @Test
    fun `download_restricted`() = check("download_restricted")

    @Test
    fun `upload_new`() = check("upload_new")

    @Test
    fun `upload_replace`() = check("upload_replace")

    @Test
    fun `upload_conflict_409`() = check("upload_conflict_409")

    @Test
    fun `upload_expired_token_401`() = check("upload_expired_token_401")

    @Test
    fun `upload_forbidden_403`() = check("upload_forbidden_403")

    @Test
    fun `upload_connection_lost`() = check("upload_connection_lost")

    @Test
    fun `upload_partial_body`() = check("upload_partial_body")

    @Test
    fun `upload_restricted`() = check("upload_restricted")

    @Test
    fun `delete_ok`() = check("delete_ok")

    @Test
    fun `delete_forbidden_403`() = check("delete_forbidden_403")

    @Test
    fun `token_exchange_ok`() = check("token_exchange_ok")

    @Test
    fun `token_exchange_error`() = check("token_exchange_error")

    @Test
    fun `verify_ok`() = check("verify_ok")

    @Test
    fun `verify_invalid`() = check("verify_invalid")

    @Test
    fun `format_size_matches_python`() {
        for (size in recordings.sizes) {
            assertEquals(size.text, CloudSyncBackend.formatSize(size.bytes), "size ${size.bytes}")
        }
    }

    @Test
    fun `user_agent_matches_python`() {
        assertEquals(recordings.userAgent, PYTHON_REQUESTS_USER_AGENT)
    }

    private fun check(name: String) {
        val case = recordings.cases[name] ?: error("no recording named $name")
        StubServer(case.script).use { server ->
            val base = "http://127.0.0.1:${server.port}"
            prepare(base, authenticated = name != "list_without_token")

            val actual = runAction(name)
            server.awaitRequests(case.requests.size)

            when (case.expected.type) {
                "message_prefix" -> assertTrue(
                    normalizeText(actual).startsWith(case.expected.value),
                    "$name message ${normalizeText(actual)} does not start with ${case.expected.value}",
                )
                else -> assertEquals(case.expected.value, normalizeText(actual), "$name result")
            }

            assertEquals(
                case.requests.size,
                server.requests.size,
                "$name sent ${server.requests.size} requests, Python sent ${case.requests.size}",
            )
            for (index in case.requests.indices) {
                val expected = case.requests[index]
                val sent = server.requests[index]
                assertEquals(expected.compare, sent.compare, "$name request $index compare mode")
                assertEquals(
                    headerText(expected.headers),
                    headerText(sent.headers),
                    "$name request $index headers",
                )
                if (expected.compare == "exact") {
                    assertArrayEquals(expected.body, sent.body, "$name request $index body")
                }
            }
        }
    }

    /** Points the module-level objects at the stub, as the Python recorder does with its globals. */
    private fun prepare(base: String, authenticated: Boolean) {
        CloudSyncBackend.AUTH.clearSession()
        if (authenticated) {
            CloudSyncBackend.AUTH.accessToken = "test-access-token"
            CloudSyncBackend.AUTH.accountId = "account-1234"
        }
        CloudSyncBackend.AUTH.accountBaseUrl = base
        CloudSyncBackend.CLOUD.baseUrl = base
    }

    private fun runAction(name: String): String = when (name) {
        "list_empty_array", "list_empty_folder", "list_files_filtered",
        "list_unexpected_format", "list_redirects", "list_gzip",
        "list_expired_token_401", "list_without_token",
        -> CloudSyncBackend.listFilesJson()

        "download_file" ->
            Base64.getEncoder().encodeToString(
                CloudSyncBackend.downloadFileBytes("ClientSettings.Sav"),
            )

        "download_encoded_name" ->
            Base64.getEncoder().encodeToString(
                CloudSyncBackend.downloadFileBytes("Landon Settings+\u00fc.Sav"),
            )

        "download_forbidden_403" ->
            messageOf { CloudSyncBackend.downloadFileBytes("ClientSettings.Sav") }

        "download_restricted" ->
            messageOf { CloudSyncBackend.downloadFileBytes("ClientSettingsSwitch.Sav") }

        "upload_new", "upload_replace", "upload_conflict_409", "upload_expired_token_401",
        "upload_forbidden_403", "upload_connection_lost", "upload_partial_body",
        -> messageOf { CloudSyncBackend.uploadFileBytes("ClientSettings.Sav", uploadBytes) }

        "upload_restricted" ->
            messageOf { CloudSyncBackend.uploadFileBytes("ClientSettingsSwitch.Sav", uploadBytes) }

        "delete_ok", "delete_forbidden_403" ->
            messageOf { CloudSyncBackend.deleteFile("ClientSettings.Sav") }

        "token_exchange_ok" -> CloudSyncBackend.exchangeCodeLoginJson("abc%2Bdef%20ghi")

        "token_exchange_error" -> CloudSyncBackend.exchangeCodeLoginJson("bad-code")

        "verify_ok", "verify_invalid" -> CloudSyncBackend.verifyToken().toString()

        else -> error("no action for $name")
    }

    private fun messageOf(block: () -> Any?): String = try {
        block().toString()
    } catch (exc: RuntimeException) {
        exc.message ?: exc.toString()
    }

    private fun headerText(bytes: ByteArray): String =
        normalizeText(String(bytes, Charsets.ISO_8859_1))

    private fun normalizeText(text: String): String = STUB_ADDRESS.replace(text, "127.0.0.1:PORT")

    private companion object {
        val STUB_ADDRESS = Regex("""127\.0\.0\.1:\d+""")
    }
}
