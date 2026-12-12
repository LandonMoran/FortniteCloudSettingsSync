package com.fortnitecloud.settings

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

/**
 * Compare the Kotlin port with the Python module on the same files.
 *
 * The fixtures in `src/test/resources/fixtures` come from
 * `kotlin-core/fixtures/generate_fixtures.py`, which parses and writes each file with
 * `fa11y_settings/client_settings.py`. For every case the test checks the parsed values (the
 * canonical dump), every walked setting path and value, and the bytes written back.
 */
class ClientSettingsFixtureTest {
    private val root: Path = Path.of(requireNotNull(javaClass.getResource("/fixtures")).toURI())

    private fun folder(name: String): Path = root.resolve(name)

    private fun bytes(name: String, file: String): ByteArray = Files.readAllBytes(folder(name).resolve(file))

    private fun text(name: String, file: String): String =
        String(bytes(name, file), Charsets.UTF_8)

    /** The whole-file case has no dump: its walk file already lists every key and value. */
    private fun checkCase(name: String, withDump: Boolean = true) {
        val file = parseFile(bytes(name, "input.sav"))
        if (withDump) {
            assertEquals(text(name, "expected_dump.txt"), Describe.dump(file.save), "$name: parsed values")
        }
        assertEquals(text(name, "expected_walk.txt"), Describe.walkText(file.save), "$name: walked settings")
        assertArrayEquals(bytes(name, "expected.sav"), file.toBytes(), "$name: written bytes")
    }

    @Test
    fun `whole settings file round trips like the Python`() {
        checkCase("whole", withDump = false)
        val file = parseFile(bytes("whole", "input.sav"))
        assertNotNull(file.wrapper, "the whole file is wrapped")
        assertEquals(0xF619L to 1L, file.wrapper)
        assertArrayEquals(bytes("whole", "input.sav"), file.toBytes(), "an unchanged file gives the same bytes")
    }

    @Test
    fun `a plain settings file has no cloud wrapper`() {
        val file = parseFile(bytes("unknown_key", "input.sav"))
        assertNull(file.wrapper)
    }

    @Test
    fun `unknown keys are kept`() = checkCase("unknown_key")

    @Test
    fun `wrong type values are kept as raw bytes`() = checkCase("wrong_type")

    @Test
    fun `text storage is kept`() = checkCase("fstr")

    @Test
    fun `missing keys read as null`() {
        checkCase("missing_key")
        val save = parseFile(bytes("missing_key", "input.sav")).save
        val lines = text("missing_key", "checks.txt").trim().lines()
        assertEquals(5, lines.size)
        for (line in lines) {
            val parts = line.split(" ")
            val found = save.get(parts[0]) != null
            assertEquals(parts[1] == "present", found, "get(${parts[0]})")
        }
    }

    @Test
    fun `setting and removing keys match the Python`() {
        val save = parseFile(bytes("mutations", "input.sav")).save
        val ops = mutableListOf<String>()

        fun setAndRecord(name: String, type: TypeName, value: Any?) {
            val wasNew = save.get(name) == null
            save.set(name, type, value)
            ops.add("set $name new=$wasNew")
        }

        setAndRecord("LandonNewBool", TypeName("BoolProperty"), true)
        setAndRecord("MouseSensitivityX", TypeName("FloatProperty"), 0.02)
        setAndRecord("LandonText", TypeName("StrProperty"), "Grüße")
        setAndRecord("LandonEmpty", TypeName("StrProperty"), "")
        setAndRecord("LandonWideName", TypeName("NameProperty"), FStr("日本語", true))
        ops.add("remove VoiceChat ${save.remove("VoiceChat")}")
        ops.add("remove NotThere ${save.remove("NotThere")}")

        assertEquals(text("mutations", "ops.txt").trim(), ops.joinToString("\n"))
        val written = dumpSave(save)
        assertArrayEquals(bytes("mutations", "expected.sav"), written, "bytes after the changes")
        // Compare the file as it reads back, which is what the game sees.
        val reread = parseSave(written)
        assertEquals(text("mutations", "expected_dump.txt"), Describe.dump(reread), "values after the changes")
        assertEquals(text("mutations", "expected_walk.txt"), Describe.walkText(reread), "paths after the changes")
    }
}
