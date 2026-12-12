/**
 * Reading Epic's answer to the browser sign-in.
 *
 * This is the port of `fa11y_epic/epic_redirect.py` (FA11y's own
 * `lib/utilities/epic_redirect.py`). Epic's redirect page answers with a small JSON document
 * holding the authorization code. The code is null when the browser is not signed in to
 * Fortnite's own sign in (`accounts.epicgames.com/fnauth`). The web view can hand that document
 * back as plain text, as page source with the JSON inside `<pre>`, or as a JSON string, so all
 * three are read here.
 */
package com.fortnitecloud.epic

const val REDIRECT_HOST = "www.epicgames.com"
const val REDIRECT_PATH = "/id/api/redirect"
const val AUTH_HOST = "accounts.epicgames.com"
const val AUTH_PATH = "/fnauth"
const val FNAUTH_URL = "https://accounts.epicgames.com/fnauth"

private const val MAX_OBJECT_STARTS = 20

/** Epic's reply: the code (null while signed out) and the redirect it named. */
data class RedirectReply(val code: String?, val destination: String?)

/** Where a URL points, for the log. The query is left out because it can hold a sign-in code. */
fun safeUrl(url: String?): String {
    val parsed = PyText.urlParse(url ?: "")
    return "${parsed.scheme}://${parsed.hostname ?: ""}${parsed.path}"
}

/** True for Epic's redirect page, whatever it was asked for. */
fun isRedirectEndpoint(url: String?): Boolean {
    val parsed = PyText.urlParse(url ?: "")
    return parsed.hostname == REDIRECT_HOST && parsed.path.trimEnd('/') == REDIRECT_PATH
}

/** True on Fortnite's own sign-in page once the browser is signed in there (no code yet). */
fun isFnauthPage(url: String?): Boolean {
    val parsed = PyText.urlParse(url ?: "")
    return parsed.hostname == AUTH_HOST && parsed.path.trimEnd('/') == AUTH_PATH
}

/** True on either of Epic's sign-in pages. */
fun isLoginPage(url: String?): Boolean {
    val parsed = PyText.urlParse(url ?: "")
    return (parsed.hostname == AUTH_HOST && parsed.path.startsWith("/auth/login")) ||
        (parsed.hostname == REDIRECT_HOST && parsed.path.startsWith("/id/login"))
}

/**
 * The sign-in code in Fortnite's own redirect, or null. Other pages in a sign-in carry a code
 * too (Google's and Facebook's come back with `code=`), and those are not Epic's, so only the
 * Fortnite redirect counts.
 */
fun codeFromAuthUrl(url: String?): String? {
    val parsed = PyText.urlParse(url ?: "")
    if (parsed.hostname != AUTH_HOST || parsed.path.trimEnd('/') != AUTH_PATH) return null
    return PyText.parseQs(parsed.query)["code"]?.firstOrNull()?.ifEmpty { null }
}

private fun candidates(text: String): Sequence<String> = sequence {
    yield(text)
    val stripped = Html.unescape(removeTags(text))
    if (stripped != text) yield(stripped)
    // Some web views return a script result as a JSON string. Python reads the whole text
    // with `json.loads`, which rejects a document that has anything but spaces after the
    // value, so a string with trailing text is not followed.
    if (text.startsWith("\"")) {
        val inner = MiniJson.rawDecode(text, 0) ?: return@sequence
        val rest = text.substring(inner.second)
        if (rest.any { it != ' ' && it != '\t' && it != '\n' && it != '\r' }) return@sequence
        val value = inner.first
        if (value is String) yieldAll(candidates(value))
    }
}

/** Remove `<[^>]*>`, Python's `_TAG` pattern. */
private fun removeTags(text: String): String {
    if ('<' !in text) return text
    val out = StringBuilder(text.length)
    var index = 0
    while (index < text.length) {
        val ch = text[index]
        if (ch == '<') {
            val close = text.indexOf('>', index + 1)
            if (close < 0) {
                out.append(text, index, text.length)
                break
            }
            index = close + 1
        } else {
            out.append(ch)
            index++
        }
    }
    return out.toString()
}

private fun firstKeyIndex(text: String): Int {
    val redirect = text.indexOf("\"redirectUrl\"")
    val code = text.indexOf("\"authorizationCode\"")
    return when {
        redirect < 0 -> code
        code < 0 -> redirect
        else -> minOf(redirect, code)
    }
}

private fun replyObject(text: String): Map<String, Any?>? {
    for (candidate in candidates(text)) {
        val key = firstKeyIndex(candidate)
        if (key < 0) continue
        var start = key
        var attempts = 0
        while (attempts < MAX_OBJECT_STARTS) {
            attempts++
            start = candidate.lastIndexOf('{', start - 1)
            if (start < 0) break
            val decoded = MiniJson.rawDecode(candidate, start) ?: continue
            val value = decoded.first
            if (value is Map<*, *> &&
                (value.containsKey("redirectUrl") || value.containsKey("authorizationCode"))
            ) {
                @Suppress("UNCHECKED_CAST")
                return value as Map<String, Any?>
            }
        }
    }
    return null
}

/** The string after `"key":` in a page, whatever the page does with braces. */
private fun valueAfterKey(text: String, key: String): String? {
    for (candidate in candidates(text)) {
        val marker = "\"$key\""
        var index = candidate.indexOf(marker)
        while (index >= 0) {
            var scan = index + marker.length
            while (scan < candidate.length && PyText.isSpace(candidate[scan])) scan++
            if (scan < candidate.length && candidate[scan] == ':') {
                scan++
                while (scan < candidate.length && PyText.isSpace(candidate[scan])) scan++
                if (scan < candidate.length && candidate[scan] == '"') {
                    scan++
                    val raw = StringBuilder()
                    var closed = false
                    var stopped = false
                    while (scan < candidate.length) {
                        val ch = candidate[scan++]
                        if (ch == '\\') {
                            // Python's `\\.` never matches a backslash before a newline
                            // (`.` excludes it), so this position is not a match.
                            if (scan >= candidate.length || candidate[scan] == '\n') {
                                stopped = true
                                break
                            }
                            raw.append(ch).append(candidate[scan++])
                            continue
                        }
                        if (ch == '"') {
                            closed = true
                            break
                        }
                        raw.append(ch)
                    }
                    if (stopped) {
                        index = candidate.indexOf(marker, index + 1)
                        continue
                    }
                    if (closed) return decodeJsonString(raw.toString())
                }
            }
            index = candidate.indexOf(marker, index + 1)
        }
    }
    return null
}

/** Python `json.loads('"' + value + '"')`, falling back to the raw text when it is not JSON. */
private fun decodeJsonString(value: String): String {
    val wrapped = "\"$value\""
    val decoded = MiniJson.rawDecode(wrapped, 0) ?: return value
    val parsed = decoded.first
    if (parsed is String && decoded.second == wrapped.length) return parsed
    return value
}

private fun replyFromValue(value: Map<String, Any?>): RedirectReply {
    var code = value["authorizationCode"] as? String ?: ""
    code = PyText.strip(code)
    var destination = value["redirectUrl"] as? String ?: ""
    destination = PyText.strip(destination)
    if (code.isEmpty() && destination.isNotEmpty()) {
        code = PyText.parseQs(PyText.urlParse(destination).query)["code"]?.firstOrNull() ?: ""
    }
    return RedirectReply(code.ifEmpty { null }, destination.ifEmpty { null })
}

/**
 * Epic's reply from page text or source, or null when none of the texts holds one.
 *
 * `code` is null while the browser is not signed in. `destination` is the redirect Epic named.
 * The web view can show that reply through a JSON viewer that drops the braces, so the two
 * fields are also read on their own before giving up.
 */
fun parseRedirectResponse(vararg texts: String): RedirectReply? {
    for (text in texts) {
        if (text.isEmpty()) continue
        val value = replyObject(text)
        if (value != null) return replyFromValue(value)
    }
    val codes = texts.map { valueAfterKey(it, "authorizationCode") }
    val destinations = texts.map { valueAfterKey(it, "redirectUrl") }
    val code = codes.firstOrNull { !it.isNullOrEmpty() }
    val destination = destinations.firstOrNull { !it.isNullOrEmpty() }
    if (code != null || destination != null) {
        return replyFromValue(linkedMapOf("authorizationCode" to code, "redirectUrl" to destination))
    }
    return null
}
