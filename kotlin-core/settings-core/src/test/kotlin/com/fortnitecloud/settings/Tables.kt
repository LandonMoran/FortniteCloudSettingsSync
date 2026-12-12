/**
 * The canonical JSON text the table fixtures are written in.
 *
 * `kotlin-core/fixtures/generate_tables.py` writes each fixture with Python's `json` module
 * (`ensure_ascii=True`, no spaces), one record per line. This writer makes the same text in
 * Kotlin, so the test can compare whole files byte for byte.
 */
package com.fortnitecloud.settings

import java.util.Locale

object Tables {
    /** One JSON value, written the way Python's `json.dumps` writes it. */
    fun line(value: Any?): String = when (value) {
        null -> "null"
        is Boolean -> if (value) "true" else "false"
        is String -> quote(value)
        is FStr -> quote(value.text)
        is Int -> value.toString()
        is Long -> value.toString()
        is Double -> pyRepr(value)
        is Float -> pyRepr(value.toDouble())
        is ULong -> value.toString()
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") {
            quote(it.key as String) + ":" + line(it.value)
        }
        is List<*> -> value.joinToString(",", "[", "]") { line(it) }
        is kotlin.Array<*> -> value.joinToString(",", "[", "]") { line(it) }
        else -> throw IllegalArgumentException("cannot write ${value::class}")
    }

    /** A fixture file: a JSON array with one record per line. */
    fun text(records: List<Any?>): String = "[\n" + records.joinToString(",\n") { line(it) } + "\n]\n"

    private fun quote(text: String): String {
        val out = StringBuilder("\"")
        for (ch in text) {
            when {
                ch == '"' -> out.append("\\\"")
                ch == '\\' -> out.append("\\\\")
                ch == '\n' -> out.append("\\n")
                ch == '\r' -> out.append("\\r")
                ch == '\t' -> out.append("\\t")
                ch == '\b' -> out.append("\\b")
                ch == '\u000C' -> out.append("\\f")
                ch.code < 0x20 || ch.code > 0x7E -> out.append(String.format(Locale.ROOT, "\\u%04x", ch.code))
                else -> out.append(ch)
            }
        }
        return out.append('"').toString()
    }
}
