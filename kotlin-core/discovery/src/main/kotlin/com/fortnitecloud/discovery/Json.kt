package com.fortnitecloud.discovery

/** Renders the small JSON bodies the services expect, in a fixed field order. */
internal fun jsonObject(vararg fields: Pair<String, String>): String =
    fields.joinToString(",", "{", "}") { (name, value) -> jsonString(name) + ":" + value }

internal fun jsonArray(values: List<String>): String = values.joinToString(",", "[", "]")

internal fun jsonString(value: String): String = buildString {
    append('"')
    for (character in value) {
        when (character) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            else -> if (character < ' ') append("\\u%04x".format(character.code)) else append(character)
        }
    }
    append('"')
}
