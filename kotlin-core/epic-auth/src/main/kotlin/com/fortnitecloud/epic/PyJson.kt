/**
 * Python `json.dumps` text, with the default separators and `ensure_ascii=True`.
 *
 * The Python sign-in module answers with JSON text, and the Compose screens will read the same
 * answers. Writing the text with Python's rules keeps the port and the fixtures comparable byte
 * for byte, including the spaces after `,` and `:` and the escaped non-ASCII characters.
 */
package com.fortnitecloud.epic

internal object PyJson {
    fun dumps(value: Any?): String {
        val out = StringBuilder()
        write(out, value)
        return out.toString()
    }

    private fun write(out: StringBuilder, value: Any?) {
        when (value) {
            null -> out.append("null")
            is Boolean -> out.append(if (value) "true" else "false")
            is String -> quote(out, value)
            is Char -> quote(out, value.toString())
            is Int, is Long, is Short, is Byte -> out.append(value.toString())
            is ULong -> out.append(value.toString())
            is Double -> out.append(pyFloat(value))
            is Float -> out.append(pyFloat(value.toDouble()))
            is Map<*, *> -> {
                out.append('{')
                var first = true
                for ((key, item) in value) {
                    if (!first) out.append(", ")
                    first = false
                    quote(out, key as? String ?: key.toString())
                    out.append(": ")
                    write(out, item)
                }
                out.append('}')
            }
            is Iterable<*> -> {
                out.append('[')
                var first = true
                for (item in value) {
                    if (!first) out.append(", ")
                    first = false
                    write(out, item)
                }
                out.append(']')
            }
            is Array<*> -> write(out, value.asList())
            else -> quote(out, value.toString())
        }
    }

    private fun pyFloat(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
        val text = value.toString()
        return if (text.endsWith(".0")) text else text
    }

    private fun quote(out: StringBuilder, text: String) {
        out.append('"')
        for (ch in text) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                in ' '..'~' -> out.append(ch)
                else -> out.append("\\u").append(hex4(ch.code))
            }
        }
        out.append('"')
    }

    private fun hex4(value: Int): String {
        val digits = "0123456789abcdef"
        return buildString(4) {
            append(digits[(value ushr 12) and 0x0F])
            append(digits[(value ushr 8) and 0x0F])
            append(digits[(value ushr 4) and 0x0F])
            append(digits[value and 0x0F])
        }
    }
}
