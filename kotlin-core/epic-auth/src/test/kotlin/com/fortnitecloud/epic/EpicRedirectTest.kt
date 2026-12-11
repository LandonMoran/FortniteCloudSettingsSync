package com.fortnitecloud.epic

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * The redirect reader and the URL predicates, compared with `epic_redirect.py`.
 *
 * The page text can be plain JSON, JSON inside HTML (`&quot;` and tags), a JSON string, or a
 * viewer that dropped the braces. The URL cases cover trailing slashes, upper-case hosts,
 * lookalike hosts and the `code` query.
 */
class EpicRedirectTest {
    @TestFactory
    fun `redirect replies match Python`(): List<DynamicTest> =
        Fixtures.cases("parse_cases.json").map { case ->
            DynamicTest.dynamicTest("parse $case") {
                val texts = Fixtures.array(case.get("texts"))!!.map { it.asString }.toTypedArray()
                val reply = parseRedirectResponse(*texts)
                val expected = case.get("reply")
                if (expected == null || expected.isJsonNull) {
                    assertNull(reply)
                } else {
                    val values = expected.asJsonArray
                    assertEquals(Fixtures.string(values[0]), reply?.code)
                    assertEquals(Fixtures.string(values[1]), reply?.destination)
                }
            }
        }

    @TestFactory
    fun `URL predicates and safe URLs match Python`(): List<DynamicTest> =
        Fixtures.cases("url_cases.json").map { case ->
            val url = case.get("url").asString
            DynamicTest.dynamicTest("url $url") {
                assertEquals(case.get("safe").asString, safeUrl(url), "safeUrl")
                assertEquals(case.get("redirect").asBoolean, isRedirectEndpoint(url), "isRedirectEndpoint")
                assertEquals(case.get("fnauth").asBoolean, isFnauthPage(url), "isFnauthPage")
                assertEquals(case.get("login").asBoolean, isLoginPage(url), "isLoginPage")
                assertEquals(Fixtures.string(case.get("code")), codeFromAuthUrl(url), "codeFromAuthUrl")
            }
        }

    @Test
    fun `failure sentences match Python`() {
        val expected = Fixtures.root("failure_cases.json").getAsJsonArray("cases").map { it.asString }
        val inputs = listOf(null, "", "   ", "invalid code", "  spaced  ")
        assertEquals(expected.size, inputs.size)
        for ((index, input) in inputs.withIndex()) {
            assertEquals(expected[index], EpicSigninBackend.describeFailure(input), "describeFailure($input)")
        }
    }

    @TestFactory
    fun `HTML unescape matches Python`(): List<DynamicTest> =
        Fixtures.cases("html_cases.json").map { case ->
            DynamicTest.dynamicTest("html ${case.get("input").asString}") {
                assertEquals(case.get("output").asString, Html.unescape(case.get("input").asString))
            }
        }
}
