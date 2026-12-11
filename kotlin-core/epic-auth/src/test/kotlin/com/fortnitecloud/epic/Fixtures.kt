package com.fortnitecloud.epic

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.zip.GZIPInputStream

/** Reads the gzipped fixtures `tools/generate_fixtures.py` wrote with the real Python modules. */
object Fixtures {
    private val gson = Gson()

    fun root(name: String): JsonObject {
        val stream = Fixtures::class.java.getResourceAsStream("/fixtures/epic/$name.gz")
            ?: error("missing fixture $name.gz")
        return GZIPInputStream(stream).use { gson.fromJson(it.reader(Charsets.UTF_8), JsonObject::class.java) }
    }

    fun cases(name: String): List<JsonObject> =
        root(name).getAsJsonArray("cases").map { it.asJsonObject }

    fun string(element: JsonElement?): String? =
        if (element == null || element.isJsonNull) null else element.asString

    fun array(element: JsonElement?): JsonArray? =
        if (element == null || element.isJsonNull) null else element.asJsonArray
}
