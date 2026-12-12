/**
 * The small pieces of Python text and URL handling that the sign-in code depends on.
 *
 * These are written to make the same bytes and the same decisions as `urllib.parse` and the
 * built-in string methods, because the Python module is the reference for this port.
 */
package com.fortnitecloud.epic

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale

/** The fields of `urllib.parse.urlparse` that this port reads. */
internal data class PyUrl(
    val scheme: String,
    val hostname: String?,
    val path: String,
    val query: String,
)

internal object PyText {
    /** Python `str.strip()`: it also strips the control and non-breaking spaces below U+3000. */
    fun strip(text: String): String {
        var start = 0
        var end = text.length
        while (start < end && isSpace(text[start])) start++
        while (end > start && isSpace(text[end - 1])) end--
        return text.substring(start, end)
    }

    fun isSpace(ch: Char): Boolean = when (ch) {
        ' ', '\t', '\n', '\u000B', '\u000C', '\r', '\u001C', '\u001D', '\u001E', '\u001F',
        '\u0085', '\u00A0', '\u1680', '\u2028', '\u2029', '\u202F', '\u205F', '\u3000' -> true
        else -> ch in '\u2000'..'\u200A'
    }

    /** Python `urllib.parse.urlparse` for the fields above. */
    fun urlParse(url: String): PyUrl {
        // Python's urlsplit takes off the leading C0 controls and spaces, and removes every
        // tab, newline and carriage return, before it parses anything. A trailing space is
        // kept, because Python keeps it too.
        var text = url.trimStart { it <= ' ' || it == '\u007F' }
        if ('\t' in text || '\n' in text || '\r' in text) {
            text = text.filterNot { it == '\t' || it == '\n' || it == '\r' }.toString()
        }
        val hash = text.indexOf('#')
        val withoutFragment = if (hash >= 0) text.substring(0, hash) else text
        var rest = withoutFragment
        var scheme = ""
        val colon = withoutFragment.indexOf(':')
        if (colon > 0) {
            val candidate = withoutFragment.substring(0, colon)
            if (isScheme(candidate)) {
                scheme = candidate.lowercase(Locale.ROOT)
                rest = withoutFragment.substring(colon + 1)
            }
        }

        var hostname: String? = null
        if (rest.startsWith("//")) {
            val authorityStart = 2
            var end = rest.length
            for (mark in charArrayOf('/', '?', '#')) {
                val found = rest.indexOf(mark, authorityStart)
                if (found in 0 until end) end = found
            }
            val authority = rest.substring(authorityStart, end)
            val hostPort = authority.substringAfterLast('@')
            hostname = if (hostPort.startsWith("[")) {
                hostPort.substringAfter('[').substringBefore(']').lowercase(Locale.ROOT)
            } else {
                hostPort.substringBefore(':').lowercase(Locale.ROOT).ifEmpty { null }
            }
            rest = rest.substring(end)
        }

        val question = rest.indexOf('?')
        val rawPath = if (question >= 0) rest.substring(0, question) else rest
        val query = if (question >= 0) rest.substring(question + 1) else ""
        // `urlparse` (not `urlsplit`) takes `;params` off the last path segment, so `.path`
        // never holds them. `urlparse('https://a.test/fnauth;x').path` is `/fnauth`.
        val slash = rawPath.lastIndexOf('/')
        val semicolon = rawPath.indexOf(';', slash + 1)
        val path = if (semicolon >= 0) rawPath.substring(0, semicolon) else rawPath
        return PyUrl(scheme, hostname, path, query)
    }

    private fun isScheme(text: String): Boolean {
        if (text.isEmpty() || !text[0].isLetter()) return false
        return text.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }
    }

    /** Python `urllib.parse.parse_qs` with `keep_blank_values=False`. */
    fun parseQs(query: String): LinkedHashMap<String, MutableList<String>> {
        val out = LinkedHashMap<String, MutableList<String>>()
        if (query.isEmpty()) return out
        for (field in query.split('&')) {
            if (field.isEmpty()) continue
            val equals = field.indexOf('=')
            val name = unquotePlus(if (equals >= 0) field.substring(0, equals) else field)
            val value = unquotePlus(if (equals >= 0) field.substring(equals + 1) else "")
            if (value.isEmpty()) continue
            out.getOrPut(name) { mutableListOf() }.add(value)
        }
        return out
    }

    /** Python `urllib.parse.unquote_plus`: percent escapes first, then `+` becomes a space. */
    fun unquotePlus(text: String): String = unquote(text.replace("+", " "))

    /**
     * Python `urllib.parse.unquote` (UTF-8, errors replaced). `%XX` becomes a byte; every other
     * character keeps its UTF-8 bytes.
     */
    fun unquote(text: String): String {
        if ('%' !in text) return text
        val out = ByteArrayOutputStream(text.length)
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (ch == '%' && i + 2 < text.length) {
                val high = hex(text[i + 1])
                val low = hex(text[i + 2])
                if (high >= 0 && low >= 0) {
                    out.write(high * 16 + low)
                    i += 3
                    continue
                }
            }
            val end = if (i + 1 < text.length && Character.isHighSurrogate(ch)) i + 2 else i + 1
            out.write(text.substring(i, end).toByteArray(StandardCharsets.UTF_8))
            i = end
        }
        return String(out.toByteArray(), StandardCharsets.UTF_8)
    }

    private fun hex(ch: Char): Int = when (ch) {
        in '0'..'9' -> ch - '0'
        in 'a'..'f' -> ch - 'a' + 10
        in 'A'..'F' -> ch - 'A' + 10
        else -> -1
    }

    /** Python `urllib.parse.quote_plus` with the default safe characters. */
    fun quotePlus(text: String): String {
        val out = StringBuilder()
        for (byte in text.toByteArray(StandardCharsets.UTF_8)) {
            val value = byte.toInt() and 0xFF
            val ch = value.toChar()
            when {
                ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '_' || ch == '.' ||
                    ch == '-' || ch == '~' -> out.append(ch)
                ch == ' ' -> out.append('+')
                else -> out.append('%').append(HEX[value ushr 4]).append(HEX[value and 0x0F])
            }
        }
        return out.toString()
    }

    /** Python `urllib.parse.urlencode` for a dict: insertion order, `quote_plus`. */
    fun urlEncode(pairs: List<Pair<String, String>>): String =
        pairs.joinToString("&") { (name, value) -> quotePlus(name) + "=" + quotePlus(value) }

    private const val HEX = "0123456789ABCDEF"

    /** Python `str()` for the values an Epic error body can hold. */
    fun str(value: Any?): String = when (value) {
        null -> "None"
        is String -> value
        is Boolean -> if (value) "True" else "False"
        is Double -> if (value == value.toLong().toDouble()) "${value.toLong()}.0" else value.toString()
        is Float -> str(value.toDouble())
        else -> value.toString()
    }
}
