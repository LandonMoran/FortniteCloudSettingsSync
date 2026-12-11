/** JSON helpers that keep the order and the number text of the server's response. */
package com.fortnitecloud.cloudsync

import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonParser

internal object JsonValue {
    /**
     * `response.json()`, as plain Kotlin values.
     *
     * Objects become [LinkedHashMap], so their key order stays the order the server sent and
     * the message text the Python module builds keeps that order too.
     */
    fun parse(text: String): Any? {
        val element = try {
            JsonParser.parseString(text)
        } catch (exc: Exception) {
            throw CloudRequestException("JSON decode error: ${exc.message}")
        }
        return convert(element)
    }

    fun convert(element: JsonElement?): Any? = when {
        element == null || element is JsonNull -> null
        element.isJsonObject -> {
            val map = LinkedHashMap<String, Any?>()
            for ((key, value) in element.asJsonObject.entrySet()) {
                map[key] = convert(value)
            }
            map
        }
        element.isJsonArray -> element.asJsonArray.toList().map { convert(it) }
        else -> {
            val primitive = element.asJsonPrimitive
            when {
                primitive.isBoolean -> primitive.asBoolean
                primitive.isNumber -> PyNumber(primitive.asString)
                primitive.isString -> primitive.asString
                else -> null
            }
        }
    }

    /** Python `str(value)` for a value that came out of the JSON body. */
    fun pyText(value: Any?): String = when (value) {
        null -> "None"
        is String -> value
        is Boolean -> if (value) "True" else "False"
        is Number -> value.toString()
        else -> value.toString()
    }

    fun asStringMap(value: Any?): Map<String, Any?>? =
        (value as? Map<*, *>)?.entries?.associateTo(LinkedHashMap()) { it.key.toString() to it.value }

    fun stringOrNull(value: Any?): String? = value as? String
}

/**
 * A number from the response, kept as the exact text the server sent.
 *
 * Python's `json.loads` keeps `1` and `1.0` apart, and `json.dumps` writes `1.0` back with the
 * `.0`, so the port must not turn the text into a `Double` on the way through.
 */
internal class PyNumber(private val text: String) : Number() {
    override fun toByte(): Byte = text.toDouble().toInt().toByte()
    override fun toDouble(): Double = text.toDouble()
    override fun toFloat(): Float = text.toFloat()
    override fun toInt(): Int = text.toDouble().toInt()
    override fun toLong(): Long = text.toDouble().toLong()
    override fun toShort(): Short = text.toDouble().toInt().toShort()
    override fun toString(): String = text
}
