/**
 * The two catalog helpers the table modules call.
 *
 * The full settings catalog is not part of this port yet. `splitWords` is the Python module's
 * own word splitter, and `loadDefaults` reads the game's defaults from the classpath when the
 * data file is packaged; without it every row simply says "Game default", which is what the
 * Python module does when its defaults file is missing.
 */
package com.fortnitecloud.settings

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object SettingsCatalog {
    private val boundary = Regex("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])")
    private val beginsWithB = Regex("^b[A-Z]")

    /** Python `split_words`: `bAutoOpenDoorsNonMobile` -> `Auto open doors non mobile`. */
    fun splitWords(name: String): String {
        var text = name
        if (beginsWithB.containsMatchIn(text)) text = text.substring(1)
        val words = boundary.replace(text, " ").replace('_', ' ').split(Regex("\\s+")).filter { it.isNotEmpty() }
        val joined = words.joinToString(" ")
        if (joined.isEmpty()) return name
        return joined.substring(0, 1).uppercase() + joined.substring(1).lowercase()
    }

    @Volatile
    private var defaults: Map<String, Any?>? = null

    /** The game's defaults, or an empty map when the data file is not on the classpath. */
    fun loadDefaults(): Map<String, Any?> {
        defaults?.let { return it }
        synchronized(this) {
            defaults?.let { return it }
            val loaded = readDefaults()
            defaults = loaded
            return loaded
        }
    }

    private fun readDefaults(): Map<String, Any?> {
        val stream = SettingsCatalog::class.java.getResourceAsStream("/data/client_settings_defaults.json")
            ?: return emptyMap()
        return try {
            InputStreamReader(stream, StandardCharsets.UTF_8).use { reader ->
                val type = object : TypeToken<Map<String, Any?>>() {}.type
                Gson().fromJson<Map<String, Any?>>(reader, type) ?: emptyMap()
            }
        } catch (error: Exception) {
            emptyMap()
        }
    }
}
