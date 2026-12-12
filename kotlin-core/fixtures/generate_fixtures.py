#!/usr/bin/env python3
"""Write the Kotlin port's test fixtures with the Python module itself.

Run this from anywhere:

    python3 kotlin-core/fixtures/generate_fixtures.py

It imports `fa11y_settings.client_settings` from `kotlin-core/fixtures/python-reference` (the
app's Python code as it was before the Kotlin port), builds a set of settings
files, parses and writes each one with the Python module, and writes to
`kotlin-core/settings-core/src/test/resources/fixtures/<case>/`:

* `input.sav`        the settings file the test reads
* `expected.sav`     `parse_file(input).to_bytes()`, the bytes the Kotlin port must write
* `expected_dump.txt` every top-level property, its type, flags and value, as Python read it
* `expected_walk.txt` every leaf path `walk()` gives, in order

The whole-file case keeps only the walk and the bytes: its walk file already lists every key and
value, and its dump would be one very long line.

The Kotlin test makes the same text from the same input and compares it. The text format is
defined once here and mirrored in `Describe.kt` in the test sources.

The whole-file case uses real setting names, types and default values from
`kotlin-core/fixtures/python-reference/data/client_settings_schema_4230.json` and
`kotlin-core/fixtures/python-reference/data/client_settings_defaults.json` (the first 120 of
them), plus hand-built
values of every shape the module can read: nested structs, arrays of structs, sets, maps, a save
nested in a byte array, native structs, unknown keys and wide strings. It is not a real
ClientSettings.Sav from a player's cloud storage, because none is in the repository.
"""
from __future__ import annotations

import json
import pathlib
import struct
import sys

REPO = pathlib.Path(__file__).resolve().parents[2]
PYTHON = REPO / "kotlin-core" / "fixtures" / "python-reference"
sys.path.insert(0, str(PYTHON))

from fa11y_settings.client_settings import (  # noqa: E402
    Array,
    BOOL_TRUE,
    FStr,
    HAS_ARRAY_INDEX,
    MapValue,
    NATIVE_SERIALIZE,
    Prop,
    Raw,
    SAVE_MAGIC,
    Save,
    SettingsFile,
    Struct,
    TypeName,
    dump_save,
    parse_file,
    walk,
)

RESOURCES = REPO / "kotlin-core" / "settings-core" / "src" / "test" / "resources" / "fixtures"
CLOUD_TAG, CLOUD_VERSION = 0xF619, 1
FG = TypeName("/Script/FortniteGame")


# A canonical text form for a parsed save -------------------------------------------------------

def quote(text: str) -> str:
    """Quote a string by its UTF-16 code units, so both languages produce the same text."""
    raw = text.encode("utf-16-le", "surrogatepass")
    units = [raw[i] | (raw[i + 1] << 8) for i in range(0, len(raw), 2)]
    out = []
    for unit in units:
        if unit == 0x22:
            out.append('\\"')
        elif unit == 0x5C:
            out.append("\\\\")
        elif 0x20 <= unit < 0x7F:
            out.append(chr(unit))
        else:
            out.append("\\u%04x" % unit)
    return '"' + "".join(out) + '"'


def describe_fstr(value: FStr) -> str:
    wide = "?" if value.wide is None else ("w" if value.wide else "n")
    return "fs" + wide + ("z" if value.empty_zero else "") + ":" + quote(str(value))


def describe_value(value) -> str:
    if isinstance(value, Raw):
        return "raw:" + value.data.hex()
    if isinstance(value, Save):
        return "save{" + describe_save_body(value) + "}"
    if isinstance(value, Struct):
        body = describe_value(value.props) if isinstance(value.props, Raw) else (
            "props{" + " ".join(describe_prop(p) for p in value.props) + "}")
        return "struct:" + value.name + ":" + body
    if isinstance(value, Array):
        head = "arr" if value.removed is None else "set[" + ",".join(describe_value(v) for v in value.removed) + "]"
        return head + "[" + ",".join(describe_value(v) for v in value.items) + "]"
    if isinstance(value, MapValue):
        return ("map[" + ",".join(describe_value(v) for v in value.removed) + "]{"
                + ";".join(describe_value(k) + "=>" + describe_value(v) for k, v in value.items) + "}")
    if isinstance(value, FStr):
        return describe_fstr(value)
    if isinstance(value, bool):
        return "bool:" + ("true" if value else "false")
    if isinstance(value, int):
        return "int:" + str(value)
    if isinstance(value, float):
        return "double:" + struct.pack(">d", value).hex()
    if isinstance(value, (bytes, bytearray)):
        return "bytes:" + bytes(value).hex()
    return "other:" + repr(value)


def describe_prop(prop: Prop) -> str:
    return ("prop{name=" + describe_fstr(prop.name) + " type=" + str(prop.type)
            + " flags=0x%02x" % prop.flags + " idx=" + str(prop.array_index)
            + " guid=" + prop.guid.hex() + " ext=" + prop.ext.hex()
            + " value=" + describe_value(prop.value) + "}")


def describe_save_body(save: Save) -> str:
    return ("header=" + save.header.hex() + " props["
            + " ".join(describe_prop(p) for p in save.props) + "] tail=" + save.tail.hex())


def dump_text(save: Save) -> str:
    lines = ["header " + save.header.hex()]
    for i, prop in enumerate(save.props):
        lines.append("prop[%d] %s" % (i, describe_prop(prop)))
    lines.append("tail " + save.tail.hex())
    return "\n".join(lines) + "\n"


def walk_text(save: Save) -> str:
    lines = ["%s\t%s\t%s\t%s" % (path, prop.type, describe_fstr(prop.name), describe_value(prop.value))
             for path, prop in walk(save.props)]
    return "\n".join(lines) + "\n"


# Building files --------------------------------------------------------------------------------

def fstring_bytes(text: str) -> bytes:
    raw = text.encode("latin-1") + b"\0"
    return struct.pack("<i", len(raw)) + raw


def make_header(branch: str = "++Fortnite+Release-42.40-CL-59343437") -> bytes:
    """The 18 bytes after the magic, the branch, the custom-version table and its count."""
    out = SAVE_MAGIC
    out += struct.pack("<i", 1)            # save game file version
    out += struct.pack("<HH", 522, 1009)   # package file version
    out += struct.pack("<i", 0)            # changelist
    out += struct.pack("<H", 1)            # licensee version
    out += struct.pack("<i", 0)            # custom version count? (read as part of the 18)
    out += fstring_bytes(branch)
    out += struct.pack("<i", 0) + b"\x00\x00"   # custom version format
    out += struct.pack("<i", 0)            # custom versions
    out += b"\x00"
    return out


def prop(name, type_name, value, flags=0, array_index=0, guid=b"", ext=b""):
    return Prop(FStr(name, False), type_name, flags, value, array_index, guid, ext)


def struct_type(name, package="/Script/FortniteGame"):
    return TypeName("StructProperty", [TypeName(name, [TypeName(package)])])


def enum_type(name, package="/Script/FortniteGame", inner="ByteProperty"):
    return TypeName("EnumProperty", [TypeName(name, [TypeName(package)]), TypeName(inner)])


def array_type(item):
    return TypeName("ArrayProperty", [item])


# The whole-file case: real names, types and defaults, plus every shape of value ----------------

CATALOG_KEYS = 120


def catalog_props():
    """Real setting names, types and defaults from the game's data files, in order."""
    schema = json.loads((PYTHON / "data" / "client_settings_schema_4230.json").read_text())["settings"]
    defaults = json.loads((PYTHON / "data" / "client_settings_defaults.json").read_text())["values"]
    props = []
    for name, spec in list(schema.items())[:CATALOG_KEYS]:
        if name not in defaults:
            continue
        kind, default = spec["type"], defaults[name]
        if kind == "EnumProperty":
            type_name, value = enum_type(spec["enum"]), FStr(str(default), False)
        elif kind in ("StrProperty", "NameProperty"):
            text = str(default)
            type_name, value = TypeName(kind), FStr(text, any(ord(c) > 255 for c in text))
        elif kind == "BoolProperty":
            type_name, value = TypeName(kind), bool(default)
        elif kind in ("FloatProperty", "DoubleProperty"):
            type_name, value = TypeName(kind), float(default)
        elif kind == "ByteProperty":
            type_name, value = TypeName(kind), int(default) & 0xFF
        elif kind == "IntProperty":
            number = int(default)
            if not -2 ** 31 <= number < 2 ** 31:
                continue
            type_name, value = TypeName(kind), number
        else:
            raise SystemExit("unhandled catalog type %s for %s" % (kind, name))
        props.append(prop(name, type_name, value))
    return props


def bind_mapping(action, group, key1, key2, scale):
    return Struct("FortActionKeyMapping", [
        prop("ActionName", TypeName("NameProperty"), FStr(action, False)),
        prop("ActionGroup", TypeName("NameProperty"), FStr(group, False)),
        prop("InputScale", TypeName("FloatProperty"), scale),
        prop("KeyBind1", struct_type("FortKeyMapping"), Struct("FortKeyMapping", [
            prop("KeyName", TypeName("NameProperty"), FStr(key1, False))])),
        prop("KeyBind2", struct_type("FortKeyMapping"), Struct("FortKeyMapping", [
            prop("KeyName", TypeName("NameProperty"), FStr(key2, False))])),
    ])


def nested_partition_save() -> Save:
    return Save(make_header(), [
        prop("PartitionKey", TypeName("NameProperty"), FStr("Playlist_DefaultSolo", False)),
        prop("bEnabled", TypeName("BoolProperty"), True),
        prop("PartitionVersion", TypeName("IntProperty"), 7),
    ], b"")


def hand_built_props():
    gamepad = Struct("FortGamepadUserOptions", [
        prop("Advanced.LookSensitivityPreset", enum_type("EFortGamepadSensitivity"),
             FStr("EFortGamepadSensitivity::Normal", False)),
        prop("Advanced.LookHorizontalSpeed", TypeName("FloatProperty"), 16.0),
        prop("Basic.bUseAdvancedOptions", TypeName("BoolProperty"), True),
        prop("Advanced.bInstantBoostWhenBuilding", TypeName("BoolProperty"), False),
    ])
    bindings = []
    for action, group, key1, key2, scale in (
        ("MoveForward", "Movement", "W", "None", 1.0),
        ("MoveForward", "Movement", "S", "None", -1.0),
        ("Jump", "Movement", "SpaceBar", "None", 1.0),
        ("GamepadResetCamera", "Camera", "None", "None", 1.0),
    ):
        bindings.append(bind_mapping(action, group, key1, key2, scale))
    sub_game = Struct("FortSubGameBindings", [
        prop("Bindings", array_type(struct_type("FortActionKeyMapping")), Array(bindings)),
    ])
    return [
        prop("GamepadUserOptions", struct_type("FortGamepadUserOptions"), gamepad),
        prop("LastLocation", struct_type("Vector", "/Script/CoreUObject"), Raw(bytes(range(24))),
             flags=NATIVE_SERIALIZE),
        prop("LastGuid", struct_type("Guid", "/Script/CoreUObject"), Struct("Guid", Raw(bytes(range(16, 32))))),
        prop("LandonIntArray", array_type(TypeName("IntProperty")), Array([1, 2, 3])),
        prop("LandonBoolArray", array_type(TypeName("BoolProperty")), Array([True, False, True])),
        prop("LandonStructArray", array_type(struct_type("FortActionKeyMapping")), Array(bindings[:2])),
        prop("LandonSet", TypeName("SetProperty", [TypeName("StrProperty")]),
             Array([FStr("Kept", False)], [FStr("Gone", False)])),
        prop("LandonMap", TypeName("MapProperty", [TypeName("StrProperty"), TypeName("IntProperty")]),
             MapValue([(FStr("One", False), 1), (FStr("Two", False), 2)], [FStr("Zero", False)])),
        prop("UserBindingsPerSubGame",
             TypeName("MapProperty", [enum_type("ESubGame"), struct_type("FortSubGameBindings")]),
             MapValue([(FStr("ESubGame::Athena", False), sub_game)], [])),
        prop("SettingRecordPartitionSchemas", array_type(TypeName("ByteProperty")), nested_partition_save()),
        prop("LandonBytes", array_type(TypeName("ByteProperty")), b"\x01\x02\x03\xff"),
        prop("bLandonTrue", TypeName("BoolProperty"), True),
        prop("bLandonFalse", TypeName("BoolProperty"), False),
        prop("LandonGuid", TypeName("IntProperty"), 7, flags=0x02, guid=bytes(range(32, 48))),
        prop("LandonExtension", TypeName("IntProperty"), 8, flags=0x04, ext=b"\x03\xaa\xbb"),
        prop("LandonWideText", TypeName("StrProperty"), FStr("Grüße \U0001F600", True)),
        prop("LandonEmptyZero", TypeName("StrProperty"), FStr("", False, True)),
        prop("LandonEmptyOne", TypeName("StrProperty"), FStr("", False, False)),
        prop("LandonWideName", TypeName("NameProperty"), FStr("日本語", True)),
        # An unknown key, an unknown nested struct and an unknown enum, all kept as they are.
        prop("LandonCustomSetting", TypeName("StrProperty"), FStr("keep me", False)),
        prop("LandonCustomStruct", struct_type("LandonStruct"), Struct("LandonStruct", [
            prop("Inner", TypeName("BoolProperty"), True),
            prop("Deeper", struct_type("LandonInner"), Struct("LandonInner", [
                prop("Value", TypeName("FloatProperty"), 0.5)])),
        ])),
        prop("LandonCustomEnum", enum_type("ELandonThing"), FStr("ELandonThing::Second", False)),
        prop("LandonIndexed", TypeName("IntProperty"), 99, flags=HAS_ARRAY_INDEX, array_index=1),
        prop("LandonIndexed", TypeName("IntProperty"), 1),
    ]


def whole_save() -> Save:
    return Save(make_header(), catalog_props() + hand_built_props(), b"")


# The small cases -------------------------------------------------------------------------------

def unknown_key_save() -> Save:
    return Save(make_header(), [
        prop("LandonCustomSetting", TypeName("StrProperty"), FStr("keep me", False)),
        prop("LandonCustomInt", TypeName("IntProperty"), 1234),
        prop("LandonCustomStruct", struct_type("LandonStruct"), Struct("LandonStruct", [
            prop("Inner", TypeName("BoolProperty"), True),
            prop("Unknown", TypeName("NameProperty"), FStr("still here", False)),
        ])),
        prop("LandonCustomEnum", enum_type("ELandonThing"), FStr("ELandonThing::Second", False)),
        prop("LandonCustomArray", array_type(TypeName("StrProperty")),
             Array([FStr("a", False), FStr("", False, True)])),
        prop("LandonCustomMap", TypeName("MapProperty", [TypeName("NameProperty"), TypeName("BoolProperty")]),
             MapValue([(FStr("k", False), True)], [])),
    ], b"")


def missing_key_save() -> Save:
    return Save(make_header("++Fortnite+Release-42.40-CL-59343438"), [
        prop("PlayerName", TypeName("StrProperty"), FStr("Landon", False)),
        prop("Stats.Test", TypeName("IntProperty"), 99, flags=HAS_ARRAY_INDEX, array_index=1),
        prop("bShowFps", TypeName("BoolProperty"), True),
    ], b"")


def wrong_type_save() -> Save:
    return Save(make_header(), [
        prop("BadFloat", TypeName("FloatProperty"), Raw(b"\x01\x02\x03\x04\x05\x06\x07")),
        prop("Mystery", TypeName("MysteryProperty"), Raw(b"mystery!!")),
        prop("BadStruct", struct_type("FortGamepadUserOptions"), Raw(b"\x05\x00\x00\x00ABC")),
        prop("BadArray", array_type(TypeName("FloatProperty")),
             Raw(struct.pack("<i", 2) + b"\x00\x00\x00\x00")),
        prop("BadString", TypeName("StrProperty"), Raw(struct.pack("<i", 5) + b"ab")),
        prop("BadBool", TypeName("BoolProperty"), Raw(b"\x01")),
        prop("BadEnum", enum_type("ELandonThing"), Raw(struct.pack("<i", -3) + b"\x00")),
        prop("BadSave", array_type(TypeName("ByteProperty")), Raw(struct.pack("<i", 8) + SAVE_MAGIC + b"junk")),
        prop("EmptyArray", array_type(TypeName("IntProperty")), Array([])),
        prop("FlagTrue", TypeName("BoolProperty"), True, flags=BOOL_TRUE),
    ], b"")


def fstr_save() -> Save:
    props = [
        prop("WideText", TypeName("StrProperty"), FStr("Grüße \U0001F600", True)),
        prop("NarrowText", TypeName("StrProperty"), FStr("plain", False)),
        prop("EmptyZero", TypeName("StrProperty"), FStr("", False, True)),
        prop("EmptyOne", TypeName("StrProperty"), FStr("", False, False)),
        prop("LatinHigh", TypeName("NameProperty"), FStr("ÿþé", False)),
        prop("WideName", TypeName("NameProperty"), FStr("日本語", True)),
        Prop(FStr("Ünicode.Key", True), TypeName("IntProperty"), 0, 5),
    ]
    # Bytes after the last property are kept as they are.
    return Save(make_header(), props, b"\xde\xad\xbe\xef")


def mutation_input_save() -> Save:
    return Save(make_header(), [
        prop("VoiceChat", enum_type("EVoiceChatMethod"), FStr("EVoiceChatMethod::PushToTalk", False)),
        prop("MouseSensitivityX", TypeName("FloatProperty"), 0.0025),
        prop("PlayerName", TypeName("StrProperty"), FStr("Landon", False)),
        prop("bShowFps", TypeName("BoolProperty"), True),
        prop("LandonCustom", TypeName("IntProperty"), 42),
    ], b"")


# Writing the fixtures --------------------------------------------------------------------------

def write_case(name: str, data: bytes, save: Save, ops=None, extra_files=None, dump=True):
    folder = RESOURCES / name
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "input.sav").write_bytes(data)
    if dump:
        (folder / "expected_dump.txt").write_text(dump_text(save), encoding="utf-8")
    (folder / "expected_walk.txt").write_text(walk_text(save), encoding="utf-8")
    if ops is not None:
        (folder / "ops.txt").write_text("\n".join(ops) + "\n", encoding="utf-8")
    for file_name, text in (extra_files or {}).items():
        (folder / file_name).write_text(text, encoding="utf-8")


def main():
    if RESOURCES.exists():
        for old in sorted(RESOURCES.iterdir()):
            for path in sorted(old.rglob("*")):
                if path.is_file():
                    path.unlink()
            for path in sorted(old.rglob("*"), reverse=True):
                if path.is_dir():
                    path.rmdir()
            old.rmdir()

    # A whole settings file, wrapped the way Epic's cloud storage has it.
    whole = whole_save()
    wrapped = SettingsFile(whole, (CLOUD_TAG, CLOUD_VERSION))
    data = wrapped.to_bytes()
    parsed = parse_file(data)
    assert parsed.wrapper == (CLOUD_TAG, CLOUD_VERSION)
    assert parsed.to_bytes() == data
    write_case("whole", data, parsed.save, dump=False)
    (RESOURCES / "whole" / "expected.sav").write_bytes(parsed.to_bytes())

    for name, save in (("unknown_key", unknown_key_save()),
                       ("missing_key", missing_key_save()),
                       ("wrong_type", wrong_type_save()),
                       ("fstr", fstr_save())):
        data = dump_save(save)
        parsed = parse_file(data)
        write_case(name, data, parsed.save)
        (RESOURCES / name / "expected.sav").write_bytes(parsed.to_bytes())

    missing = parse_file(dump_save(missing_key_save())).save
    missing_checks = []
    for key in ("VoiceChat", "MouseSensitivityX", "Stats.Test", "LandonCustomSetting"):
        missing_checks.append("%s %s" % (key, "present" if missing.get(key) is not None else "null"))
    missing_checks.append("%s %s" % ("PlayerName", "present" if missing.get("PlayerName") is not None else "null"))
    (RESOURCES / "missing_key" / "checks.txt").write_text("\n".join(missing_checks) + "\n", encoding="utf-8")

    # Changes the Kotlin test makes with set() and remove(), and what Python's answers are.
    mutation = mutation_input_save()
    data = dump_save(mutation)
    folder = RESOURCES / "mutations"
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "input.sav").write_bytes(data)
    draft = parse_file(data).save
    ops = []
    prop_one = draft.set("LandonNewBool", TypeName("BoolProperty"), True)
    ops.append("set LandonNewBool new=true")
    prop_two = draft.set("MouseSensitivityX", TypeName("FloatProperty"), 0.02)
    ops.append("set MouseSensitivityX new=false")
    draft.set("LandonText", TypeName("StrProperty"), "Grüße")
    ops.append("set LandonText new=true")
    draft.set("LandonEmpty", TypeName("StrProperty"), "")
    ops.append("set LandonEmpty new=true")
    draft.set("LandonWideName", TypeName("NameProperty"), FStr("日本語", True))
    ops.append("set LandonWideName new=true")
    ops.append("remove VoiceChat %s" % ("true" if draft.remove("VoiceChat") else "false"))
    ops.append("remove NotThere %s" % ("true" if draft.remove("NotThere") else "false"))
    assert prop_one.value is True and prop_two.value == 0.02
    expected = dump_save(draft)
    (folder / "expected.sav").write_bytes(expected)
    (folder / "ops.txt").write_text("\n".join(ops) + "\n", encoding="utf-8")
    # Describe the file as it reads back, which is what the game and the Kotlin port see.
    reread = parse_file(expected).save
    (folder / "expected_dump.txt").write_text(dump_text(reread), encoding="utf-8")
    (folder / "expected_walk.txt").write_text(walk_text(reread), encoding="utf-8")

    total = 0
    for case in sorted(RESOURCES.iterdir()):
        total += sum(1 for _ in case.rglob("*") if _.is_file())
    print("wrote %d fixture files in %d cases" % (total, len(list(RESOURCES.iterdir()))))


if __name__ == "__main__":
    main()
