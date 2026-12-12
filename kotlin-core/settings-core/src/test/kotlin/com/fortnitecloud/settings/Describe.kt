package com.fortnitecloud.settings

/**
 * The canonical text form of a parsed save, used to compare this port with the Python module.
 *
 * `kotlin-core/fixtures/generate_fixtures.py` writes the expected text with exactly these rules,
 * and the fixture test compares the two strings byte for byte. Nothing here is part of the port.
 */
internal object Describe {
    private fun hex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    /** Quote by UTF-16 code unit, so a surrogate pair reads the same in both languages. */
    private fun quote(text: String): String {
        val out = StringBuilder("\"")
        for (ch in text) {
            val unit = ch.code
            when {
                unit == 0x22 -> out.append("\\\"")
                unit == 0x5C -> out.append("\\\\")
                unit in 0x20 until 0x7F -> out.append(ch)
                else -> out.append("\\u%04x".format(unit))
            }
        }
        return out.append('"').toString()
    }

    private fun bits(value: Double): String =
        value.toRawBits().toULong().toString(16).padStart(16, '0')

    fun fstr(value: FStr): String {
        val wide = when (value.wide) {
            null -> "?"
            true -> "w"
            false -> "n"
        }
        return "fs" + wide + (if (value.emptyZero) "z" else "") + ":" + quote(value.text)
    }

    fun value(value: Any?): String = when (value) {
        is Raw -> "raw:" + hex(value.data)
        is Save -> "save{" + saveBody(value) + "}"
        is Struct -> "struct:" + value.name + ":" + when (val props = value.props) {
            is Raw -> value(props)
            is List<*> -> "props{" + props.joinToString(" ") { prop(it as Prop) } + "}"
            else -> value(props)
        }
        is Array -> {
            val removed = value.removed
            (if (removed == null) "arr" else "set[" + removed.joinToString(",") { value(it) } + "]") +
                "[" + value.items.joinToString(",") { value(it) } + "]"
        }
        is MapValue -> "map[" + value.removed.joinToString(",") { value(it) } + "]{" +
            value.items.joinToString(";") { (key, entry) -> value(key) + "=>" + value(entry) } + "}"
        is FStr -> fstr(value)
        is Boolean -> "bool:" + value
        is Long -> "int:$value"
        is Int -> "int:$value"
        is ULong -> "int:${value.toString()}"
        is Double -> "double:" + bits(value)
        is ByteArray -> "bytes:" + hex(value)
        else -> "other:" + value.toString()
    }

    fun prop(p: Prop): String =
        "prop{name=" + fstr(p.name) + " type=" + p.type + " flags=0x%02x".format(p.flags) +
            " idx=" + p.arrayIndex + " guid=" + hex(p.guid) + " ext=" + hex(p.ext) +
            " value=" + value(p.value) + "}"

    private fun saveBody(save: Save): String =
        "header=" + hex(save.header) + " props[" +
            save.props.joinToString(" ") { prop(it) } + "] tail=" + hex(save.tail)

    fun dump(save: Save): String {
        val lines = mutableListOf("header " + hex(save.header))
        save.props.forEachIndexed { index, p -> lines.add("prop[$index] " + prop(p)) }
        lines.add("tail " + hex(save.tail))
        return lines.joinToString("\n") + "\n"
    }

    fun walkText(save: Save): String =
        walk(save.props).joinToString("\n") { (path, p) ->
            path + "\t" + p.type + "\t" + fstr(p.name) + "\t" + value(p.value)
        } + "\n"
}
