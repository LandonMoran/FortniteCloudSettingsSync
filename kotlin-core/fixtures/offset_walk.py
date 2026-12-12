"""Test-only offset walker for the settings reader.

`client_settings.py` reads every value but does not say where each one sits in the file. This
module walks the same bytes with the reader's own primitives (`_Reader`, `_read_typename`,
`_read_value`, `_read_header`, `NATIVE_STRUCTS`, `_enum_param`) and records, for every tagged
property, the path, the type tag, and the exact byte offset and length it starts and ends at.
With `keep_raw=True` it also records a hash of the raw bytes and the raw bytes themselves.

A file from the game or from cloud storage is the `ECFD` container, not a bare save, so the walk
inflates it first and stays on the inflated bytes. That is what the Kotlin test walks too.

It does not change the reader. `check()` proves the walk follows the same path as `parse_save`:
the same top-level properties in the same order, and the spans tile the file with no gap and no
overlap. `generate_offsets.py` calls it before it writes anything.
"""
from __future__ import annotations

import struct
import hashlib
import zlib

from fa11y_settings import client_settings as cs


def raw_save(data):
    """The save inside a file: inflate the ECFD container when the file is inside one."""
    if data[:4] != cs.CLOUD_MAGIC:
        return data
    if len(data) < 16:
        raise cs.SettingsFileError("the settings file is cut short")
    _, _tag, _version, size = struct.unpack_from("<4sIII", data)
    try:
        raw = zlib.decompress(data[16:])
    except zlib.error as e:
        raise cs.SettingsFileError("the settings file could not be decompressed") from e
    if len(raw) != size:
        raise cs.SettingsFileError("the settings file size does not match its header")
    return raw


def _entry(path, type_name, start, end, raw, keep_raw):
    record = {
        "path": path,
        "type": str(type_name),
        "start": start,
        "end": end,
        "length": end - start,
    }
    if keep_raw:
        record["sha256"] = hashlib.sha256(raw).hexdigest()
        record["raw"] = raw.hex()
    return record


def _walk_props(r, base, prefix, out, keep_raw):
    """Walk the properties in `r`, whose first byte sits at `base` in the whole file."""
    while True:
        start = r.pos
        name = r.fstring()
        if name == "None":
            return
        t = cs._read_typename(r)
        size = r.i32()
        flags = r.u8()
        index = 0
        if flags & cs.HAS_ARRAY_INDEX:
            index = r.i32()
        if flags & cs.HAS_GUID:
            r.take(16)
        if flags & cs.HAS_EXTENSIONS:
            ext = r.u8()
            if ext & 0x02:
                r.take(2)
        body_start = r.pos
        body = r.take(size)
        path = prefix + name + (f"#{index}" if index else "")
        out.append(_entry(path, t, base + start, base + r.pos, r.data[start:r.pos], keep_raw))
        _walk_body(body, t, flags, base + body_start, path, out, keep_raw)


def _walk_body(body, t, flags, base, path, out, keep_raw):
    """Walk what a property's value holds, when it holds more tagged properties."""
    kind = t.name
    if kind == "StructProperty":
        struct_name = t.params[0].name if t.params else ""
        if flags & cs.NATIVE_SERIALIZE or struct_name in cs.NATIVE_STRUCTS:
            return
        _walk_props(cs._Reader(body), base, path + "/", out, keep_raw)
    elif kind == "ArrayProperty":
        item = t.params[0]
        inner = cs._Reader(body)
        count = inner.i32()
        if item.name == "ByteProperty" and not cs._enum_param(item):
            data = inner.take(count)
            if data[:4] == cs.SAVE_MAGIC:
                _walk_save(data, base + 4, path + "/", out, keep_raw)
            return
        for i in range(max(count, 0)):
            _walk_item(inner, item, base, f"{path}[{i}]", out, keep_raw)
    elif kind == "SetProperty":
        item = t.params[0]
        inner = cs._Reader(body)
        for i in range(max(inner.i32(), 0)):
            _walk_item(inner, item, base, f"{path}-removed[{i}]", out, keep_raw)
        for i in range(max(inner.i32(), 0)):
            _walk_item(inner, item, base, f"{path}[{i}]", out, keep_raw)
    elif kind == "MapProperty":
        key_type, value_type = t.params
        inner = cs._Reader(body)
        for i in range(max(inner.i32(), 0)):
            _walk_item(inner, key_type, base, f"{path}-removed[{i}]", out, keep_raw)
        for i in range(max(inner.i32(), 0)):
            _walk_item(inner, key_type, base, f"{path}{{{i}}}.key", out, keep_raw)
            _walk_item(inner, value_type, base, f"{path}{{{i}}}.value", out, keep_raw)


def _walk_item(r, t, base, path, out, keep_raw):
    """Walk one array, set or map item. Items carry no tag of their own."""
    start = r.pos
    if t.name == "StructProperty":
        struct_name = t.params[0].name if t.params else ""
        if struct_name in cs.NATIVE_STRUCTS:
            r.take(cs.NATIVE_STRUCTS[struct_name])
            return
        _walk_props(r, base, path + "/", out, keep_raw)
        return
    cs._read_value(r, t)
    out.append(_entry(path, t, base + start, base + r.pos, r.data[start:r.pos], keep_raw))


def _walk_save(data, base, prefix, out, keep_raw):
    r = cs._Reader(data)
    cs._read_header(r)
    _walk_props(r, base, prefix, out, keep_raw)


def walk_records(data, keep_raw=False):
    """Every tagged property in the save, in the order the reader meets them."""
    data = raw_save(data)
    out = []
    _walk_save(data, 0, "", out, keep_raw)
    return out


def check(data):
    """Prove the walk reads the same bytes, in the same order, as `parse_save`."""
    data = raw_save(data)
    save = cs.parse_save(data)
    records = walk_records(data)
    top = [r for r in records if "/" not in r["path"] and "[" not in r["path"] and "{" not in r["path"]]
    if len(top) != len(save.props):
        raise AssertionError(f"walk found {len(top)} top-level entries, parse_save found {len(save.props)}")
    for record, prop in zip(top, save.props):
        if record["path"] != prop.name or record["type"] != str(prop.type):
            raise AssertionError(f"walk has {record['path']} {record['type']}, parse_save has {prop.name} {prop.type}")
    header = cs._Reader(data)
    cs._read_header(header)
    if top and top[0]["start"] != header.pos:
        raise AssertionError(f"first entry starts at {top[0]['start']}, header ends at {header.pos}")
    for before, after in zip(top, top[1:]):
        if before["end"] != after["start"]:
            raise AssertionError(f"gap between {before['path']} and {after['path']}")
    # The properties end with the "None" terminator: a length of 5 and "None\0", 9 bytes.
    real = cs._Reader(data)
    cs._read_header(real)
    cs._read_props(real)
    if top and top[-1]["end"] + 9 != real.pos:
        raise AssertionError(f"last entry ends at {top[-1]['end']}, the None terminator ends at {real.pos}")
    if real.pos != len(data) - len(save.tail):
        raise AssertionError(f"the walk ends at {real.pos}, parse_save ends at {len(data) - len(save.tail)}")
    return records
