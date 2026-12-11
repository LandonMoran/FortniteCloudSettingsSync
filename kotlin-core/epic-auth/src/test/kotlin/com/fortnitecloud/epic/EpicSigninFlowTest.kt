package com.fortnitecloud.epic

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Whole sign-in page sequences, compared with the exact JSON text `epic_signin_backend.py`
 * produced for the same pages.
 *
 * The cases cover the code on Fortnite's own redirect, Epic's JSON in text and in page source,
 * a JSON string result, a reply whose braces were dropped, a null code with a redirect, a
 * non-Epic redirect that must not be loaded, the two-try limit, and every waiting page.
 */
class EpicSigninFlowTest {
    @TestFactory
    fun `sign-in page answers match Python`(): List<DynamicTest> =
        Fixtures.cases("signin_cases.json").map { case ->
            DynamicTest.dynamicTest(case.get("name").asString) {
                EpicSigninBackend.reset()
                val calls = case.getAsJsonArray("calls")
                val outputs = case.getAsJsonArray("outputs")
                assertEquals(calls.size(), outputs.size())
                for (index in 0 until calls.size()) {
                    val call = calls[index].asJsonObject
                    val actual = if (call.get("fn").asString == "start_urls") {
                        EpicSigninBackend.startUrls()
                    } else {
                        EpicSigninBackend.readPage(
                            Fixtures.string(call.get("url")),
                            Fixtures.string(call.get("text")),
                            Fixtures.string(call.get("source")),
                        )
                    }
                    assertEquals(outputs[index].asString, actual, "${case.get("name").asString}: call $index")
                }
            }
        }
}
