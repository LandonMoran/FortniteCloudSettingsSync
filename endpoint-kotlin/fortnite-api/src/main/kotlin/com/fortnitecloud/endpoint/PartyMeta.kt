package com.fortnitecloud.endpoint

import com.google.gson.Gson
import com.google.gson.JsonParser

/**
 * Party meta values are JSON documents stored as strings.
 *
 * For example, the playlist mnemonic `playlist_defaultsolo` is stored as the
 * string `"playlist_defaultsolo"`, including the quotes. The PATCH body then
 * carries those quotes escaped inside its own JSON string.
 */
object PartyMeta {

    private val gson = Gson()

    /** Encodes a plain text value as a JSON string, for example `"abc"`. */
    fun encodeString(value: String): String = gson.toJson(value)

    /**
     * Turns a stored meta value into text for display.
     *
     * When the value is a JSON string, the quotes are removed. Any other value is
     * returned unchanged.
     */
    fun displayValue(storedValue: String): String {
        val parsed = runCatching { JsonParser.parseString(storedValue) }.getOrNull()
            ?: return storedValue
        if (parsed.isJsonPrimitive && parsed.asJsonPrimitive.isString) return parsed.asString
        return storedValue
    }
}
