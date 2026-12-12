/**
 * Compares the Kotlin port of the four table modules with the Python modules themselves.
 *
 * `kotlin-core/fixtures/generate_tables.py` asks the Python modules every question the settings
 * editor asks and writes the answers to `src/test/resources/tables/`. These tests ask the Kotlin
 * port the same questions and compare the text byte for byte.
 */
package com.fortnitecloud.settings

import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest

class TablesTest {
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

    /** A fixture comes gzipped, so the repository keeps the whole text without the bulk. */
    private fun text(name: String): String =
        javaClass.getResourceAsStream("/tables/$name.gz")!!.let {
            java.util.zip.GZIPInputStream(it).reader(Charsets.UTF_8).readText()
        }

    private fun bytes(name: String): ByteArray = javaClass.getResourceAsStream("/tables/$name")!!.readBytes()

    private fun check(name: String, records: List<Any?>) {
        val expected = text(name)
        val actual = Tables.text(records)
        if (expected == actual) return
        val python = expected.split("\n")
        val kotlin = actual.split("\n")
        for (i in 0 until minOf(python.size, kotlin.size)) {
            if (python[i] != kotlin[i]) {
                throw AssertionError(
                    "$name line ${i + 1}\nPython: ${python[i].take(700)}\nKotlin: ${kotlin[i].take(700)}"
                )
            }
        }
        throw AssertionError("$name: ${python.size} lines from Python, ${kotlin.size} from Kotlin")
    }

    private fun built(): Save = parseSave(bytes("built.sav"))

    private fun slim(row: Map<String, Any?>): LinkedHashMap<String, Any?> {
        val out = linkedMapOf<String, Any?>()
        for ((key, value) in row) if (key != "description" && key != "show_description") out[key] = value
        return out
    }

    private fun sha256(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    // The fixed tables -------------------------------------------------------------------------

    @Test
    fun catalogTables() {
        val schema = SettingsCatalog.specs()
        val records = mutableListOf<Any?>()
        records.add(linkedMapOf("table" to "CURATED", "entries" to SettingsCatalog.CURATED.map {
            listOf(it.tab, it.group, it.property, it.label, it.description)
        }))
        records.add(linkedMapOf("table" to "BOOL_LABELS", "entries" to SettingsCatalog.BOOL_LABELS.map {
            listOf(it.key, listOf(it.value.first, it.value.second))
        }))
        records.add(linkedMapOf("table" to "VOLUMES", "entries" to SettingsCatalog.VOLUMES.map {
            listOf(it.first, it.second)
        }))
        records.add(linkedMapOf("table" to "CHOICE_LABELS", "entries" to SettingsCatalog.CHOICE_LABELS.map {
            listOf(it.key, it.value.map { pair -> listOf(pair.first, pair.second) })
        }))
        records.add(linkedMapOf("table" to "PROPERTY_CHOICES", "entries" to SettingsCatalog.PROPERTY_CHOICES.map {
            listOf(it.key, it.value.map { pair -> listOf(pair.first, pair.second) })
        }))
        records.add(linkedMapOf("table" to "NOT_CHOICES", "entries" to SettingsCatalog.NOT_CHOICES.sorted()))
        records.add(linkedMapOf("table" to "TABS", "entries" to SettingsCatalog.TABS))
        records.add(linkedMapOf("table" to "NUMBER_TYPES", "entries" to SettingsCatalog.NUMBER_TYPES.map {
            listOf(it.key, it.value)
        }))
        records.add(
            linkedMapOf(
                "table" to "CONSTANTS",
                "entries" to listOf(
                    listOf("RECORD", SettingsCatalog.RECORD), listOf("VOLUME", SettingsCatalog.VOLUME),
                    listOf("DEFAULT", SettingsCatalog.DEFAULT), listOf("ENUM_PACKAGE", SettingsCatalog.ENUM_PACKAGE),
                    listOf("VOLUME_MAP", SettingsCatalog.VOLUME_MAP),
                    listOf("LOOK_HEADING", SettingsCatalog.LOOK_HEADING),
                    listOf("VOICE_METHOD", SettingsCatalog.VOICE_METHOD),
                    listOf("VOICE_LEGACY", SettingsCatalog.VOICE_LEGACY),
                    listOf("VOICE_SELF_MUTED", SettingsCatalog.VOICE_SELF_MUTED),
                    listOf("NOT_SHOWN", SettingsCatalog.NOT_SHOWN),
                ),
            )
        )
        val names = SettingsCatalog.CURATED.map { it.property } +
            listOf("bAutoOpenDoorsNonMobile", "chat", "x", "b", "", "GP", "Gamepad_FaceButton_Bottom", "A_B_C")
        records.add(linkedMapOf(
            "table" to "split_words",
            "entries" to names.associateWith { SettingsCatalog.splitWords(it) }.entries
                .sortedBy { it.key }.map { listOf(it.key, it.value) },
        ))
        val known = SettingsCatalog.CURATED.map { it.property } + SettingsGamepad.USER_OPTIONS
        records.add(linkedMapOf("table" to "default_value", "entries" to known.map {
            listOf(it, SettingsCatalog.defaultValue(it))
        }))
        records.add(linkedMapOf("table" to "type_name", "entries" to known.filter { it in schema }.map {
            listOf(it, SettingsCatalog.typeName(schema.getValue(it), null).toString())
        }))
        val numbers = listOf<Any?>(
            0L, 1L, -1L, 7L, 0.5, 1.0, 90.5, 0.25, 0.0001, 1234.5678, 1e7, -2.5, 2147483647L, 0.1 + 0.2,
        )
        records.add(linkedMapOf("table" to "number_text", "entries" to numbers.map {
            listOf(it, SettingsCatalog.numberText(it))
        }))
        check("catalog_tables.json", records)
    }

    @Test
    fun bindsTables() {
        val records = mutableListOf<Any?>()
        records.add(linkedMapOf("table" to "CONSTANTS", "entries" to listOf(
            listOf("BIND", SettingsBinds.BIND), listOf("SENS", SettingsBinds.SENS),
            listOf("BINDINGS", SettingsBinds.BINDINGS), listOf("MENU_LIST", SettingsBinds.MENU_LIST),
            listOf("SHARED_LIST", SettingsBinds.SHARED_LIST), listOf("UNBOUND", SettingsBinds.UNBOUND),
            listOf("CAMERA_HEADING", SettingsBinds.CAMERA_HEADING),
            listOf("GYRO_HEADING", SettingsBinds.GYRO_HEADING), listOf("GYRO_NOTE", SettingsBinds.GYRO_NOTE),
        )))
        records.add(linkedMapOf("table" to "SENSITIVITY", "entries" to SettingsBinds.SENSITIVITY.map {
            listOf(it.key, it.label, it.props, it.factor, it.low, it.high)
        }))
        records.add(linkedMapOf("table" to "SENS_DESCRIPTIONS", "entries" to SettingsBinds.SENS_DESCRIPTIONS.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "KEYS", "entries" to SettingsBinds.KEYS.map { listOf(it.first, it.second) }))
        records.add(linkedMapOf("table" to "KEY_LABELS", "entries" to SettingsBinds.KEY_LABELS.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "CAMERA", "entries" to SettingsBinds.CAMERA.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "GYRO", "entries" to SettingsBinds.GYRO.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "LEFT_OUT", "entries" to SettingsBinds.LEFT_OUT.sorted()))
        records.add(linkedMapOf("table" to "NOTES", "entries" to SettingsBinds.NOTES.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "GROUPS", "entries" to SettingsBinds.GROUPS.map {
            listOf(it.first, it.second)
        }))
        records.add(linkedMapOf("table" to "LABELS", "entries" to SettingsBinds.LABELS.map {
            when (val key = it.first) {
                is Pair<*, *> -> listOf(listOf(key.first, key.second), it.second)
                else -> listOf(key, it.second)
            }
        }))
        records.add(linkedMapOf("table" to "SENS_PROPERTIES", "entries" to SettingsBinds.SENS_PROPERTIES.sorted()))
        check("binds_tables.json", records)
    }

    @Test
    fun gamepadTables() {
        val records = mutableListOf<Any?>()
        records.add(linkedMapOf("table" to "CONSTANTS", "entries" to listOf(
            listOf("LOOK", SettingsGamepad.LOOK), listOf("PAD_BIND", SettingsGamepad.PAD_BIND),
            listOf("PAD_PRESET", SettingsGamepad.PAD_PRESET),
            listOf("USER_OPTIONS", SettingsGamepad.USER_OPTIONS),
            listOf("LOCAL_OPTIONS", SettingsGamepad.LOCAL_OPTIONS),
            listOf("PAD_BINDINGS", SettingsGamepad.PAD_BINDINGS), listOf("PRESET", SettingsGamepad.PRESET),
            listOf("CUSTOM_PRESET", SettingsGamepad.CUSTOM_PRESET), listOf("FG", SettingsGamepad.FG),
            listOf("DEFAULT", SettingsGamepad.DEFAULT),
            listOf("SENSITIVITY_ENUM", SettingsGamepad.SENSITIVITY_ENUM),
            listOf("CURVE_ENUM", SettingsGamepad.CURVE_ENUM), listOf("UINT_HIGH", SettingsGamepad.UINT_HIGH),
        )))
        records.add(linkedMapOf("table" to "LOOK_OPTIONS", "entries" to SettingsGamepad.LOOK_OPTIONS.map {
            listOf(it.part, it.name, it.label, it.kind, it.description)
        }))
        records.add(linkedMapOf("table" to "SENSITIVITY_PRESETS", "entries" to SettingsGamepad.SENSITIVITY_PRESETS))
        records.add(linkedMapOf("table" to "ENUM_CHOICES", "entries" to SettingsGamepad.ENUM_CHOICES.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "PAD_KEYS", "entries" to SettingsGamepad.PAD_KEYS.map {
            listOf(it.first, it.second)
        }))
        records.add(linkedMapOf("table" to "PAD_KEY_LABELS", "entries" to SettingsGamepad.PAD_KEY_LABELS.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "PAD_LABELS", "entries" to SettingsGamepad.PAD_LABELS.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "PAD_NOTES", "entries" to SettingsGamepad.PAD_NOTES.map {
            listOf(it.key, it.value)
        }))
        records.add(linkedMapOf("table" to "PRESETS", "entries" to SettingsGamepad.PRESETS.map {
            listOf(it.first, it.second)
        }))
        check("gamepad_tables.json", records)
    }

    @Test
    fun turningTables() {
        val records = mutableListOf<Any?>()
        records.add(linkedMapOf("table" to "CONSTANTS", "entries" to listOf(
            listOf("TURN", SettingsTurning.TURN),
            listOf("DEFAULT_SPEED", SettingsTurning.DEFAULT_SPEED),
            listOf("SPEED_LOW", SettingsTurning.SPEED_LOW),
            listOf("SPEED_HIGH", SettingsTurning.SPEED_HIGH),
        )))
        records.add(linkedMapOf("table" to "DIRECTIONS", "entries" to SettingsTurning.DIRECTIONS.map {
            listOf(it.row, it.axis, it.sign, it.label, it.description)
        }))
        records.add(linkedMapOf("table" to "SPEEDS", "entries" to SettingsTurning.SPEEDS.map {
            listOf(it.first, it.second, it.third)
        }))
        records.add(linkedMapOf("table" to "AXES", "entries" to SettingsTurning.AXES.sorted()))
        check("turning_tables.json", records)
    }

    // What the editor shows --------------------------------------------------------------------

    @Test
    fun composition() {
        val view = SettingsView(built(), built(), controller = true)
        val records = mutableListOf<Any?>()
        for (tab in view.schema()) {
            @Suppress("UNCHECKED_CAST")
            for (group in tab["groups"] as List<Map<String, Any?>>) {
                @Suppress("UNCHECKED_CAST")
                val settings = group["settings"] as List<Map<String, Any?>>
                records.add(
                    linkedMapOf(
                        "tab" to tab["name"],
                        "group" to group["heading"],
                        "ids" to settings.map { it["id"] },
                    )
                )
            }
        }
        check("composition.json", records)
    }

    @Test
    fun records() {
        val view = SettingsView(built(), built())
        val schema = SettingsCatalog.specs()
        val limits = mapOf("BoolProperty" to 6, "EnumProperty" to 99, "FloatProperty" to 6)
        val counts = mutableMapOf<String, Int>()
        val records = mutableListOf<Any?>()
        for (item in SettingsCatalog.CURATED) {
            val spec = schema[item.property] ?: continue
            val kind = spec["type"] as String
            val seen = (counts[kind] ?: 0) + 1
            counts[kind] = seen
            if (seen > (limits[kind] ?: 99)) continue
            val entry = view.entry(item.property, item.label, item.description)
            entry.remove("description")
            entry.remove("show_description")
            records.add(linkedMapOf("name" to item.property, "entry" to entry))
        }
        check("records.json", records)
    }

    @Test
    fun rows() {
        val save = built()
        val records = mutableListOf<Any?>()
        for ((heading, entries) in SettingsBinds.bindGroups(save)) {
            for (entry in entries) records.add(linkedMapOf("what" to "bind", "heading" to heading, "row" to slim(entry)))
        }
        for (entry in SettingsBinds.sensEntries(save)) records.add(linkedMapOf("what" to "sens", "row" to slim(entry)))
        for ((heading, entries) in SettingsGamepad.lookEntries(save)) {
            for (entry in entries) records.add(linkedMapOf("what" to "look", "heading" to heading, "row" to slim(entry)))
        }
        for ((heading, entries) in SettingsGamepad.padGroups(save)) {
            for (entry in entries) records.add(linkedMapOf("what" to "pad", "heading" to heading, "row" to slim(entry)))
        }
        for (entry in SettingsTurning.rows(save)) records.add(linkedMapOf("what" to "turn", "row" to slim(entry)))
        for ((key, value) in SettingsBinds.bindValues(save)) {
            records.add(linkedMapOf("what" to "bind_value", "key" to key, "value" to value))
        }
        for ((key, value) in SettingsGamepad.lookValues(save)) {
            records.add(linkedMapOf("what" to "look_value", "key" to key, "value" to value))
        }
        for ((key, value) in SettingsGamepad.padValues(save)) {
            records.add(linkedMapOf("what" to "pad_value", "key" to key, "value" to value))
        }
        for ((key, value) in SettingsTurning.values(save)) {
            records.add(linkedMapOf("what" to "turn_value", "key" to key, "value" to value))
        }
        for (entry in SettingsView(save, save).volumeEntries()) {
            records.add(linkedMapOf("what" to "volume", "row" to slim(entry)))
        }
        records.add(linkedMapOf("what" to "preset", "value" to SettingsGamepad.preset(save)))

        val empty = parseSave(bytes("empty.sav"))
        records.add(
            linkedMapOf(
                "what" to "empty",
                "bind_rows" to SettingsBinds.bindGroups(empty).sumOf { it.second.size },
                "pad_headings" to SettingsGamepad.padGroups(empty).map { it.first },
                "turn" to SettingsTurning.rows(empty).map { it["value"] },
                "preset" to SettingsGamepad.preset(empty),
                "volumes" to SettingsView(empty, empty).volumeEntries().size,
                "sens" to SettingsBinds.sensEntries(empty).size,
            )
        )
        check("rows.json", records)
    }

    @Test
    fun labels() {
        val keys = mutableListOf<Pair<String, String>>()
        keys.add(SettingsBinds.BIND to "Jump@1#1")
        keys.add(SettingsBinds.BIND to "Unknown@1#1")
        keys.add(SettingsBinds.SENS to "x")
        keys.add(SettingsGamepad.LOOK to "Basic.LookSensitivityPreset")
        keys.add(SettingsTurning.TURN to "left#1")
        keys.add(SettingsTurning.TURN to "speed:Turn")
        keys.add(SettingsGamepad.PAD_BIND to "GamepadJump@1#1")
        keys.add(SettingsGamepad.PAD_PRESET to "InputPresetNameForAthena")
        keys.add(SettingsCatalog.VOLUME to "CB_Slider_Main")
        keys.add(SettingsCatalog.VOLUME to "CB_Slider_NotThere")
        keys.add(SettingsCatalog.RECORD to "NotASetting")
        for (item in SettingsCatalog.CURATED) keys.add(SettingsCatalog.RECORD to item.property)
        val records = mutableListOf<Any?>()
        for (save in listOf(built(), parseSave(bytes("empty.sav")))) {
            val view = SettingsView(save, save, controller = true)
            for ((section, key) in keys) {
                records.add(linkedMapOf("section" to section, "key" to key, "label" to view.label(section, key)))
            }
        }
        check("labels.json", records)
    }

    // Applying changes --------------------------------------------------------------------------

    private fun runOps(): Triple<SettingsView, Save, MutableList<Any?>> {
        val data = bytes("built.sav")
        val save = parseSave(data)
        val original = parseSave(data)
        val view = SettingsView(save, original, controller = true)
        val ops = JsonParser.parseString(text("ops.json")).asJsonArray
        val results = mutableListOf<Any?>()
        for (element in ops) {
            val op = element.asJsonObject.getAsJsonArray("op")
            val section = op[0].asString
            val key = op[1].asString
            val value: Any? = if (op[2].isJsonNull) null else op[2].asString
            val record = linkedMapOf<String, Any?>("op" to listOf<Any?>(section, key, value))
            try {
                record["result"] = view.apply(section, key, value)
            } catch (e: Exception) {
                record["error"] = e.message
            }
            record["sha"] = sha256(dumpSave(save))
            results.add(record)
        }
        return Triple(view, original, results)
    }

    @Test
    fun ops() {
        val (_, _, results) = runOps()
        check("ops_results.json", results)
    }

    @Test
    fun changes() {
        val (view, _, _) = runOps()
        check("changes.json", view.changes().map { linkedMapOf("what" to "change", "label" to it) })
    }

    @Test
    fun originals() {
        val data = bytes("built.sav")
        val fresh = SettingsView(parseSave(data), parseSave(data), controller = true)
        val ops = JsonParser.parseString(text("ops.json")).asJsonArray
        val records = mutableListOf<Any?>()
        for (element in ops) {
            val op = element.asJsonObject.getAsJsonArray("op")
            val section = op[0].asString
            val key = op[1].asString
            val value: Any? = try {
                fresh.originalValue(section, key)
            } catch (e: Exception) {
                "error"
            }
            records.add(linkedMapOf("section" to section, "key" to key, "value" to value))
        }
        check("originals.json", records)
    }

    // Order, named explicitly -------------------------------------------------------------------

    @Test
    fun catalogueEntryOrder() {
        val view = SettingsView(built(), built(), controller = true)
        val schema = view.schema()
        assertEquals("Game", schema.first()["name"])
        assertEquals("Account and Privacy", schema.last()["name"])
        @Suppress("UNCHECKED_CAST")
        val game = schema.first()["groups"] as List<Map<String, Any?>>
        assertEquals("Camera", game.first()["heading"])
        @Suppress("UNCHECKED_CAST")
        val camera = game.first()["settings"] as List<Map<String, Any?>>
        val curated = SettingsCatalog.CURATED.filter { it.tab == "Game" && it.group == "Camera" }
            .filter { it.property in SettingsCatalog.specs() }
        assertEquals(curated.map { "record/${it.property}" }, camera.take(curated.size).map { it["id"] })
    }

    @Test
    fun optionOrder() {
        val view = SettingsView(built(), built())
        @Suppress("UNCHECKED_CAST")
        val bool = view.entry("bToggleSprint", "x", "")["choices"] as List<Map<String, Any?>>
        assertEquals(listOf("default", "on", "off"), bool.map { it["value"] })
        @Suppress("UNCHECKED_CAST")
        val follow = view.entry("ThirdPersonAutoFollowMode", "x", "")["choices"] as List<Map<String, Any?>>
        val enum = SettingsCatalog.specs().getValue("ThirdPersonAutoFollowMode")["enum"] as String
        val names = SettingsCatalog.enums().getValue(enum)
        assertEquals("default", follow.first()["value"])
        assertEquals(names.filter { it !in SettingsCatalog.NOT_CHOICES }.map { "$enum::$it" }, follow.drop(1).map { it["value"] })
        @Suppress("UNCHECKED_CAST")
        val presets = SettingsGamepad.lookEntries(built()).first { it.first == "Look Sensitivity" }.second
            .first { it["key"] == "Basic.LookSensitivityPreset" }["choices"] as List<Map<String, Any?>>
        assertEquals("1 Slow", presets[1]["label"])
        assertEquals("10 Insane", presets.last()["label"])
    }

    @Test
    fun bindTableOrder() {
        val groups = SettingsBinds.bindGroups(built())
        assertEquals("Camera", groups.first().first)
        assertEquals("Gyro Aiming", groups.last().first)
        assertEquals("bind/GamepadResetCamera@1#1", groups.first().second.first()["id"])
        assertEquals("bind/GamepadGyroModifier@1#2", groups.last().second.last()["id"])
        assertEquals(
            listOf("turn/left#1", "turn/right#1", "turn/up#1", "turn/down#1", "turn/speed:Turn", "turn/speed:LookUp"),
            SettingsTurning.rows(built()).map { it["id"] },
        )
    }
}
