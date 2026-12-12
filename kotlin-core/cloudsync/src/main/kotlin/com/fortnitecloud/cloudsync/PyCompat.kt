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

    /** Python truthiness, for the module's own `if value:` tests. */
    fun isTruthy(value: Any?): Boolean = when (value) {
        null -> false
        is Boolean -> value
        is Number -> value.toDouble() != 0.0
        is String -> value.isNotEmpty()
        is Collection<*> -> value.isNotEmpty()
        is Map<*, *> -> value.isNotEmpty()
        else -> true
    }

    /** Python `type(value).__name__` for a parsed JSON value. */
    fun jsonTypeName(value: Any?): String = when (value) {
        null -> "NoneType"
        is Boolean -> "bool"
        is Map<*, *> -> "dict"
        is List<*> -> "list"
        is String -> "str"
        // A number from the response is `int` or `float` by the text the server sent, not by
        // the Kotlin class: Python keeps `5` and `5.0` apart.
        is PyNumber -> if (value.isFloat) "float" else "int"
        is Number -> if (value is Float || value is Double) "float" else "int"
        else -> value.javaClass.simpleName
    }

    /**
     * `repr(float(json.loads(text)))`: what Python writes back for a number with a `.` or an
     * exponent. Python keeps such a number as a float and writes its shortest form, so `5e2`
     * comes back as `500.0` and `1e-7` as `1e-07`.
     */
    fun pythonFloatText(raw: String): String {
        val value = raw.trim().toDoubleOrNull() ?: return raw
        if (value.isNaN()) return "NaN"
        if (value == Double.POSITIVE_INFINITY) return "Infinity"
        if (value == Double.NEGATIVE_INFINITY) return "-Infinity"
        val negative = raw.trimStart().startsWith("-")
        if (value == 0.0) return if (negative) "-0.0" else "0.0"

        var mantissa = Math.abs(value).toString()
        var exponent = 0
        val marker = mantissa.indexOf('E')
        if (marker >= 0) {
            exponent = mantissa.substring(marker + 1).toInt()
            mantissa = mantissa.substring(0, marker)
        }
        val point = mantissa.indexOf('.').let { if (it < 0) mantissa.length else it }
        var digits = mantissa.replace(".", "")
        var exp10 = point - 1 + exponent
        while (digits.length > 1 && digits[0] == '0') {
            digits = digits.substring(1)
            exp10 -= 1
        }
        digits = digits.trimEnd('0').ifEmpty { "0" }
        // Java 17 writes `1e23` as `9.999999999999999E22`. Rounding that up gives the shorter
        // digits Python writes, and the rounded value is the same double.
        val shortened = shortenByRoundingUp(digits, exp10, Math.abs(value))
        digits = shortened.first
        exp10 = shortened.second

        val body = if (exp10 < -4 || exp10 >= 16) scientific(digits, exp10) else fixed(digits, exp10)
        return if (negative) "-$body" else body
    }

    /** The rounded-up digits when they are shorter and still the same value, else the input. */
    private fun shortenByRoundingUp(digits: String, exp10: Int, value: Double): Pair<String, Int> {
        if (digits.all { it == '9' }.not()) return digits to exp10
        val rounded = (digits.toBigInteger() + java.math.BigInteger.ONE).toString()
        // Rounding changes how many digits there are, so the exponent moves with it.
        val newExp = exp10 + (rounded.length - digits.length)
        var newDigits = rounded
        while (newDigits.length > 1 && newDigits.endsWith("0")) {
            newDigits = newDigits.dropLast(1)
        }
        if (newDigits.length >= digits.length) return digits to exp10
        val mantissa = if (newDigits.length > 1) newDigits[0] + "." + newDigits.substring(1)
        else newDigits
        val rebuilt = (mantissa + "e" + newExp).toDouble()
        return if (rebuilt == value) newDigits to newExp else digits to exp10
    }

    private fun fixed(digits: String, exp10: Int): String = if (exp10 >= 0) {
        val whole = if (digits.length > exp10 + 1) digits.substring(0, exp10 + 1)
        else digits + "0".repeat(exp10 + 1 - digits.length)
        val fraction = if (digits.length > exp10 + 1) digits.substring(exp10 + 1) else ""
        whole + "." + fraction.ifEmpty { "0" }
    } else {
        "0." + "0".repeat(-exp10 - 1) + digits
    }

    private fun scientific(digits: String, exp10: Int): String {
        val mantissa = if (digits.length > 1) digits[0] + "." + digits.substring(1) else digits
        val sign = if (exp10 < 0) "-" else "+"
        val size = Math.abs(exp10)
        val exponent = if (size < 10) "0$size" else size.toString()
        return mantissa + "e" + sign + exponent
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
