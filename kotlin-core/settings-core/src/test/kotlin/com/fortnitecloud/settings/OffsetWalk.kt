/**
 * Test-only offset walker for the settings reader.
 *
 * `ClientSettings.kt` reads every value but does not say where each one sits in the file. This
 * walks the same bytes with the reader's own primitives (`Reader`, `readTypeName`, `readValue`,
 * `readHeader`, `NATIVE_STRUCTS`, `enumParam`) and records, for every tagged property, the path,
 * the type tag, and the exact byte offset and length it starts and ends at. With `keepRaw` it also
 * records a hash of the raw bytes and the raw bytes themselves.
 *
 * It does not change the reader. `check()` proves the walk follows the same path as `parseSave`:
 * the same top-level properties in the same order, and the spans tile the file with no gap and no
 * overlap. `OffsetsTest` calls it before it compares anything.
 *
 * This mirrors `kotlin-core/fixtures/offset_walk.py` line for line, so both walks have the same
 * paths and the same offsets.
 */
package com.fortnitecloud.settings

import java.security.MessageDigest

/** One tagged property: where it sits, what it is, and its bytes. */
class WalkEntry(val path: String, val type: String, val start: Int, val end: Int, val raw: ByteArray)

object OffsetWalk {
    /** Every tagged property in the save, in the order the reader meets them. */
    fun entries(data: ByteArray): List<WalkEntry> {
        val out = mutableListOf<WalkEntry>()
        walkSave(data, 0, "", out)
        return out
    }

    /** The same walk as records, in the shape `Tables.text` writes. */
    fun records(data: ByteArray, keepRaw: Boolean = false): List<Any?> = entries(data).map { entry ->
        val record = linkedMapOf<String, Any?>(
            "path" to entry.path,
            "type" to entry.type,
            "start" to entry.start,
            "end" to entry.end,
            "length" to entry.end - entry.start,
        )
        if (keepRaw) {
            record["sha256"] = sha256(entry.raw)
            record["raw"] = hex(entry.raw)
        }
        record
    }

    /** Prove the walk reads the same bytes, in the same order, as `parseSave`. */
    fun check(data: ByteArray) {
        val save = parseSave(data)
        val records = entries(data)
        val top = records.filter { "/" !in it.path && "[" !in it.path && "{" !in it.path }
        if (top.size != save.props.size) {
            throw AssertionError("walk found ${top.size} top-level entries, parseSave found ${save.props.size}")
        }
        for ((entry, prop) in top.zip(save.props)) {
            if (entry.path != prop.name.text || entry.type != prop.type.toString()) {
                throw AssertionError("walk has ${entry.path} ${entry.type}, parseSave has ${prop.name} ${prop.type}")
            }
        }
        val end = data.size - save.tail.size
        val header = Reader(data)
        readHeader(header)
        if (top.isNotEmpty() && top.first().start != header.pos) {
            throw AssertionError("first entry starts at ${top.first().start}, header ends at ${header.pos}")
        }
        for ((before, after) in top.zip(top.drop(1))) {
            if (before.end != after.start) throw AssertionError("gap between ${before.path} and ${after.path}")
        }
        // The properties end with the "None" terminator: a length of 5 and "None\u0000", 9 bytes.
        val real = Reader(data)
        readHeader(real)
        readProps(real)
        if (top.isNotEmpty() && top.last().end + 9 != real.pos) {
            throw AssertionError("last entry ends at ${top.last().end}, the None terminator ends at ${real.pos}")
        }
        if (real.pos != end) throw AssertionError("the walk ends at ${real.pos}, parseSave ends at $end")
    }

    private fun walkSave(data: ByteArray, base: Int, prefix: String, out: MutableList<WalkEntry>) {
        val r = Reader(data)
        readHeader(r)
        walkProps(r, base, prefix, out)
    }

    private fun walkProps(r: Reader, base: Int, prefix: String, out: MutableList<WalkEntry>) {
        while (true) {
            val start = r.pos
            val name = r.fstring()
            if (name.text == "None") return
            val type = readTypeName(r)
            val size = r.i32()
            val flags = r.u8()
            var index = 0
            if (flags and HAS_ARRAY_INDEX != 0) index = r.i32()
            if (flags and HAS_GUID != 0) r.take(16)
            if (flags and HAS_EXTENSIONS != 0) {
                val ext = r.u8()
                if (ext and 0x02 != 0) r.take(2)
            }
            val bodyStart = r.pos
            val body = r.take(size)
            val path = prefix + name.text + if (index != 0) "#$index" else ""
            out.add(WalkEntry(path, type.toString(), base + start, base + r.pos, r.data.copyOfRange(start, r.pos)))
            walkBody(body, type, flags, base + bodyStart, path, out)
        }
    }

    private fun walkBody(body: ByteArray, t: TypeName, flags: Int, base: Int, path: String, out: MutableList<WalkEntry>) {
        when (t.name) {
            "StructProperty" -> {
                val structName = t.params.firstOrNull()?.name ?: ""
                if (flags and NATIVE_SERIALIZE != 0 || structName in NATIVE_STRUCTS) return
                walkProps(Reader(body), base, "$path/", out)
            }
            "ArrayProperty" -> {
                val item = t.params.firstOrNull() ?: return
                val inner = Reader(body)
                val count = inner.i32()
                if (item.name == "ByteProperty" && !enumParam(item)) {
                    val data = inner.take(count)
                    if (data.size >= 4 && data.copyOfRange(0, 4).contentEquals(SAVE_MAGIC)) {
                        walkSave(data, base + 4, "$path/", out)
                    }
                    return
                }
                repeat(count.coerceAtLeast(0)) { i -> walkItem(inner, item, base, "$path[$i]", out) }
            }
            "SetProperty" -> {
                val item = t.params.firstOrNull() ?: return
                val inner = Reader(body)
                repeat(inner.i32().coerceAtLeast(0)) { i -> walkItem(inner, item, base, "$path-removed[$i]", out) }
                repeat(inner.i32().coerceAtLeast(0)) { i -> walkItem(inner, item, base, "$path[$i]", out) }
            }
            "MapProperty" -> {
                val keyType = t.params.getOrNull(0) ?: return
                val valueType = t.params.getOrNull(1) ?: return
                val inner = Reader(body)
                repeat(inner.i32().coerceAtLeast(0)) { i -> walkItem(inner, keyType, base, "$path-removed[$i]", out) }
                repeat(inner.i32().coerceAtLeast(0)) { i ->
                    walkItem(inner, keyType, base, "$path{$i}.key", out)
                    walkItem(inner, valueType, base, "$path{$i}.value", out)
                }
            }
        }
    }

    /** One array, set or map item. Items carry no tag of their own. */
    private fun walkItem(r: Reader, t: TypeName, base: Int, path: String, out: MutableList<WalkEntry>) {
        val start = r.pos
        if (t.name == "StructProperty") {
            val structName = t.params.firstOrNull()?.name ?: ""
            if (structName in NATIVE_STRUCTS) {
                r.take(NATIVE_STRUCTS.getValue(structName))
                return
            }
            walkProps(r, base, "$path/", out)
            return
        }
        readValue(r, t)
        out.add(WalkEntry(path, t.toString(), base + start, base + r.pos, r.data.copyOfRange(start, r.pos)))
    }

    private fun sha256(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    private fun hex(data: ByteArray): String = data.joinToString("") { "%02x".format(it) }
}
