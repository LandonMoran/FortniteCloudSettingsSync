/**
 * The parts of Python's text handling that the cloud module's messages and responses show.
 *
 * The module's messages contain URL-encoded names, `json.dumps` text and `format(x, '.1f')`
 * sizes. These helpers make the Kotlin output the same text as the Python output, because the
 * record/replay test compares those strings.
 */
package com.fortnitecloud.cloudsync

import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.charset.StandardCharsets

internal object PyCompat {
    private const val UNRESERVED = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_.-~"

    /** `urllib.parse.quote(text, safe="")`: every byte outside the unreserved set is escaped. */
    fun quote(text: String): String = buildString {
        for (byte in text.toByteArray(StandardCharsets.UTF_8)) {
            val value = byte.toInt() and 0xFF
            val char = value.toChar()
            if (char in UNRESERVED) append(char)
            else append('%').append(PERCENT_HEX[value shr 4]).append(PERCENT_HEX[value and 0x0F])
        }
    }

    /** `urllib.parse.quote_plus`: like quote, but a space becomes `+`. */
    fun quotePlus(text: String): String = buildString {
        for (byte in text.toByteArray(StandardCharsets.UTF_8)) {
            val value = byte.toInt() and 0xFF
            val char = value.toChar()
            when {
                char == ' ' -> append('+')
                char in UNRESERVED -> append(char)
                else -> append('%').append(PERCENT_HEX[value shr 4])
                    .append(PERCENT_HEX[value and 0x0F])
            }
        }
    }

    /** `urllib.parse.unquote`, which decodes the escapes as UTF-8 and replaces bad bytes. */
    fun unquote(text: String): String {
        val out = ByteArrayOutputStream()
        var index = 0
        while (index < text.length) {
            val char = text[index]
            if (char == '%' && index + 2 < text.length) {
                val high = hexValue(text[index + 1])
                val low = hexValue(text[index + 2])
                if (high >= 0 && low >= 0) {
                    out.write((high shl 4) or low)
                    index += 3
                    continue
                }
            }
            val codePoint = text.codePointAt(index)
            val piece = String(Character.toChars(codePoint)).toByteArray(StandardCharsets.UTF_8)
            out.write(piece)
            index += Character.charCount(codePoint)
        }
        return String(out.toByteArray(), StandardCharsets.UTF_8)
    }

    /** Python `format(value, '.<digits>f')`, rounding the exact binary value half to even. */
    fun fixed(value: Double, digits: Int): String {
        if (value.isNaN()) return "nan"
        if (value.isInfinite()) return if (value > 0) "inf" else "-inf"
        return BigDecimal(value).setScale(digits, RoundingMode.HALF_EVEN).toPlainString()
    }

    /** `json.dumps(value)`: Python's separators, key order, escaping and float text. */
    fun json(value: Any?): String = buildString { writeJson(this, value) }

    /** Python `str(list)` for a list of strings, e.g. `['files', 'data']`. */
    fun listRepr(values: List<String>): String =
        values.joinToString(", ", "[", "]") { repr(it) }

    /** Python `repr(str)`. */
    fun repr(text: String): String {
        val quote = if (text.contains('\'') && !text.contains('"')) '"' else '\''
        return buildString {
            append(quote)
            for (char in text) {
                when {
                    char == quote -> append('\\').append(char)
                    char == '\\' -> append("\\\\")
                    char == '\n' -> append("\\n")
                    char == '\r' -> append("\\r")
                    char == '\t' -> append("\\t")
                    char < ' ' || char.code == 0x7F ->
                        append("\\x").append(HEX[(char.code shr 4) and 0xF]).append(HEX[char.code and 0xF])
                    else -> append(char)
                }
            }
            append(quote)
        }
    }

    /** Python `type(value).__name__` for a parsed JSON value. */
    fun jsonTypeName(value: Any?): String = when (value) {
        null -> "NoneType"
        is Boolean -> "bool"
        is Map<*, *> -> "dict"
        is List<*> -> "list"
        is String -> "str"
        is Number -> if (value is Float || value is Double) "float" else "int"
        else -> value.javaClass.simpleName
    }

    private fun writeJson(out: StringBuilder, value: Any?) {
        when (value) {
            null -> out.append("null")
            is Boolean -> out.append(if (value) "true" else "false")
            is String -> writeJsonString(out, value)
            is Map<*, *> -> {
                out.append('{')
                var first = true
                for ((key, item) in value) {
                    if (!first) out.append(", ")
                    first = false
                    writeJsonString(out, key.toString())
                    out.append(": ")
                    writeJson(out, item)
                }
                out.append('}')
            }
            is Iterable<*> -> {
                out.append('[')
                var first = true
                for (item in value) {
                    if (!first) out.append(", ")
                    first = false
                    writeJson(out, item)
                }
                out.append(']')
            }
            is Array<*> -> writeJson(out, value.asList())
            is Double -> out.append(pyFloatText(value))
            is Float -> out.append(pyFloatText(value.toDouble()))
            is Number -> out.append(value.toString())
            else -> writeJsonString(out, value.toString())
        }
    }

    /** `json.dumps` writes floats through `repr`: a whole number keeps its `.0`. */
    private fun pyFloatText(value: Double): String = when {
        value.isNaN() -> "NaN"
        value == Double.POSITIVE_INFINITY -> "Infinity"
        value == Double.NEGATIVE_INFINITY -> "-Infinity"
        else -> {
            val text = value.toString()
            when {
                text.contains('E') -> {
                    // Java writes 1.0E20; Python writes 1e+20.
                    val mantissa = text.substringBefore('E')
                    val exponent = text.substringAfter('E').toInt()
                    mantissa + "e" + (if (exponent < 0) "-" else "+") +
                        java.lang.String.format(java.util.Locale.ROOT, "%02d", Math.abs(exponent))
                }
                text.contains('.') -> text
                else -> text + ".0"
            }
        }
    }

    private fun writeJsonString(out: StringBuilder, text: String) {
        out.append('"')
        for (char in text) {
            when (char) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                else -> {
                    val code = char.code
                    // Python escapes every code unit outside printable ASCII. A surrogate
                    // pair therefore becomes two \uXXXX escapes, which is what it writes.
                    if (code < 0x20 || code > 0x7E) {
                        out.append("\\u").append(hex4(code))
                    } else {
                        out.append(char)
                    }
                }
            }
        }
        out.append('"')
    }

    private fun hex4(value: Int): String = buildString {
        append(HEX[(value shr 12) and 0xF])
        append(HEX[(value shr 8) and 0xF])
        append(HEX[(value shr 4) and 0xF])
        append(HEX[value and 0xF])
    }

    private fun hexValue(char: Char): Int = when (char) {
        in '0'..'9' -> char - '0'
        in 'a'..'f' -> char - 'a' + 10
        in 'A'..'F' -> char - 'A' + 10
        else -> -1
    }

    private val HEX = "0123456789abcdef".toCharArray()

    /** `urllib.parse.quote` writes its escapes in upper case: `%2B`, not `%2b`. */
    private val PERCENT_HEX = "0123456789ABCDEF".toCharArray()
}
