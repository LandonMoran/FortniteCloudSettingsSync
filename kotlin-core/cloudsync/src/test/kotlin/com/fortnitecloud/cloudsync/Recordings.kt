/** Reads the recordings the Python recorder wrote. */
package com.fortnitecloud.cloudsync

import com.google.gson.JsonParser
import java.util.Base64
import java.util.zip.GZIPInputStream

data class SizeFixture(val bytes: Long, val text: String)

data class ExpectedFixture(val type: String, val value: String)

data class RequestFixture(val headers: ByteArray, val body: ByteArray, val compare: String)

data class CaseFixture(
    val name: String,
    val script: List<ScriptStep>,
    val requests: List<RequestFixture>,
    val expected: ExpectedFixture,
)

class Recordings private constructor(
    val userAgent: String,
    val sizes: List<SizeFixture>,
    val cases: Map<String, CaseFixture>,
) {
    companion object {
        fun load(): Recordings {
            val stream = Recordings::class.java.getResourceAsStream("/cloudsync/recordings.json.gz.b64")
                ?: error("recordings.json.gz.b64 is missing from the test resources")
            val compressed = Base64.getMimeDecoder().decode(stream.use { it.reader().readText() })
            val text = GZIPInputStream(compressed.inputStream()).use { it.reader().readText() }
            val root = JsonParser.parseString(text).asJsonObject

            val sizes = root.getAsJsonArray("sizes").map {
                val item = it.asJsonObject
                SizeFixture(item["bytes"].asLong, item["text"].asString)
            }

            val cases = root.getAsJsonArray("cases").associate {
                val item = it.asJsonObject
                val script = item.getAsJsonArray("script").map { element ->
                    val step = element.asJsonObject
                    when (step["kind"].asString) {
                        "respond" -> ScriptStep.Respond(base64(step["bytes_b64"].asString))
                        "close" -> ScriptStep.CloseWithoutResponse
                        "close_mid_body" -> ScriptStep.CloseMidBody(step["after"].asInt)
                        else -> error("unknown script step ${step["kind"]}")
                    }
                }
                val requests = item.getAsJsonArray("requests").map { element ->
                    val request = element.asJsonObject
                    RequestFixture(
                        headers = base64(request["headers_b64"].asString),
                        body = base64(request["body_b64"].asString),
                        compare = request["compare"].asString,
                    )
                }
                val expected = item.getAsJsonObject("expected")
                val fixture = CaseFixture(
                    name = item["name"].asString,
                    script = script,
                    requests = requests,
                    expected = ExpectedFixture(
                        expected["type"].asString,
                        expected["value"].asString,
                    ),
                )
                fixture.name to fixture
            }

            return Recordings(
                userAgent = root["user_agent"].asString,
                sizes = sizes,
                cases = cases,
            )
        }

        private fun base64(text: String): ByteArray = Base64.getDecoder().decode(text)
    }
}
