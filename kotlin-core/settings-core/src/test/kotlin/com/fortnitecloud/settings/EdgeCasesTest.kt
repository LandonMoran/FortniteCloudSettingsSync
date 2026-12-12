/**
 * The settings-file cases the table fixtures do not reach, compared with the Python modules.
 *
 * `kotlin-core/fixtures/generate_edge_cases.py` runs the real Python modules on `built.sav` and
 * writes both the files and the answers to `src/test/resources/tables/`. This test does the same
 * things with the port and compares the text and the bytes.
 *
 * The cases:
 *
 * * a turn key bound (`client_settings_turning`), which the row reader used to fail on;
 * * `GamepadUserOptions` kept as raw bytes, which Python shows as Game default;
 * * a raw-valued sub-struct, which Python's prune keeps;
 * * a subgame binding list that exists but is empty;
 * * an empty key name, which reads as Not bound;
 * * Python's `round(value, 1)` for the editor's `ms` field.
 */
package com.fortnitecloud.settings

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

class EdgeCasesTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun setUp() {
            SettingsCatalog.dataDirectory = findData()
        }

        /** The app's data folder, found from whichever folder the tests run in. */
        private fun findData(): Path {
            var folder: Path? = Path.of("").toAbsolutePath()
            while (folder != null) {
                val candidate = folder.resolve("app/src/main/assets/settings-data")
                if (Files.isDirectory(candidate)) return candidate
                folder = folder.parent
            }
            throw IllegalStateException("app/src/main/assets/settings-data not found")
        }
    }

    private fun text(name: String): String =
        javaClass.getResourceAsStream("/tables/$name.gz")!!.let {
            GZIPInputStream(it).reader(Charsets.UTF_8).readText()
        }

    /** A fixture's bytes; the edge-case saves are gzipped so the repository stays small. */
    private fun bytes(name: String): ByteArray =
        javaClass.getResourceAsStream("/tables/$name")!!.use { stream ->
            if (name.endsWith(".gz")) GZIPInputStream(stream).readBytes() else stream.readBytes()
        }

    private val records: List<JsonObject> by lazy {
        JsonParser.parseString(text("edge_cases.json")).asJsonArray.map { it.asJsonObject }
    }

    private fun record(name: String): JsonObject =
        records.first { it.get("case").asString == name }

    /** The Python answer for one field of a case, as plain values. */
    private fun expected(name: String, field: String): Any? = plain(record(name).get(field))

    /** Gson's tree as the plain values [Tables.line] writes. */
    private fun plain(element: JsonElement?): Any? = when {
        element == null || element.isJsonNull -> null
        element.isJsonObject -> {
            val out = linkedMapOf<String, Any?>()
            for ((key, value) in element.asJsonObject.entrySet()) out[key] = plain(value)
            out
        }
        element.isJsonArray -> element.asJsonArray.map { plain(it) }
        element.isJsonPrimitive -> {
            val primitive = element.asJsonPrimitive
            when {
                primitive.isBoolean -> primitive.asBoolean
                primitive.isNumber -> {
                    val raw = primitive.asString
                    if (raw.contains('.') || raw.contains('e') || raw.contains('E')) raw.toDouble()
                    else raw.toLong()
                }
                else -> primitive.asString
            }
        }
        else -> null
    }

    private fun check(name: String, field: String, actual: Any?) {
        val python = Tables.line(expected(name, field))
        val kotlin = Tables.line(actual)
        if (python != kotlin) {
            throw AssertionError("$name.$field\nPython: ${python.take(900)}\nKotlin: ${kotlin.take(900)}")
        }
    }

    private fun sha256(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    @Test
    fun `a bound turn key reads back like the Python`() {
        val data = bytes("built.sav")
        val save = parseSave(data)
        val original = parseSave(data)

        val results = listOf(
            SettingsTurning.apply(save, "left#1", "Q"),
            SettingsTurning.apply(save, "speed:Turn", "50"),
            SettingsTurning.apply(save, "up#1", "F"),
        )
        check("turn_apply", "results", results)
        check("turn_rows", "rows", SettingsTurning.rows(save))
        check("turn_values", "values", SettingsTurning.values(save))
        check("turn_changes", "changes", SettingsView(save, original).changes())

        val written = dumpSave(save)
        assertEquals(record("turn_sha").get("sha").asString, sha256(written), "bytes after the turn keys")
        assertArrayEquals(bytes("edge_turn.sav.gz"), written, "the file the Python wrote")
    }

    @Test
    fun `raw gamepad options show as game default like the Python`() {
        val save = parseSave(bytes("edge_raw_gamepad.sav.gz"))
        check("raw_gamepad_look", "entries", SettingsGamepad.lookEntries(save).map { listOf(it.first, it.second) })
        check("raw_gamepad_values", "values", SettingsGamepad.lookValues(save))
        // The struct is not touched, so the file is still exactly as it was.
        assertArrayEquals(bytes("edge_raw_gamepad.sav.gz"), dumpSave(save), "the raw struct is kept")
    }

    @Test
    fun `a raw sub struct survives the prune like the Python`() {
        val save = parseSave(bytes("edge_prune_input.sav.gz"))
        val result = SettingsGamepad.applyLook(save, "Basic.LookBuildModeMultiplier", "default")
        check("prune_raw", "result", result)

        val holder = save.get(SettingsGamepad.USER_OPTIONS)!!.value as Struct
        val names = (holder.props as List<*>).filterIsInstance<Prop>().map { it.name.text }
        check("prune_raw", "names", names)

        val written = dumpSave(save)
        assertEquals(record("prune_raw").get("sha").asString, sha256(written), "bytes after the prune")
        assertArrayEquals(bytes("edge_prune_expected.sav.gz"), written, "the file the Python wrote")
    }

    @Test
    fun `a new turn key goes into an empty subgame list like the Python`() {
        val save = parseSave(bytes("edge_empty_list_input.sav.gz"))
        check("empty_list", "result", SettingsTurning.apply(save, "left#1", "Q"))

        val lists = SettingsBinds.lists(save)
        fun turns(sub: String): Int = (lists[sub] ?: emptyList<Any?>()).count {
            pyStr(SettingsBinds.field(it, "ActionName").value) == "Turn"
        }
        check("empty_list", "athena", turns(SettingsBinds.MENU_LIST).toLong())
        check("empty_list", "invalid", turns(SettingsBinds.SHARED_LIST).toLong())

        val written = dumpSave(save)
        assertEquals(record("empty_list").get("sha").asString, sha256(written), "bytes after the turn key")
        assertArrayEquals(bytes("edge_empty_list_expected.sav.gz"), written, "the file the Python wrote")
    }

    @Test
    fun `an empty key name reads as not bound like the Python`() {
        val bind = SettingsBinds.keyFields("")
        check("blank_keys", "bind_value", bind["value"])
        check("blank_keys", "bind_display", bind["display"])
        check("blank_keys", "bind_label", SettingsBinds.keyLabel(""))
        check("blank_keys", "bind_none_label", SettingsBinds.keyLabel(null))
        val pad = SettingsGamepad.padKeyFields("")
        check("blank_keys", "pad_value", pad["value"])
        check("blank_keys", "pad_display", pad["display"])
    }
}
