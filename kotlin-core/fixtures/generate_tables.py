#!/usr/bin/env python3
"""Write the Kotlin port's table fixtures with the real Python modules.

Run this from anywhere:

    python3 kotlin-core/fixtures/generate_tables.py

It imports `fa11y_settings.client_settings_catalog`, `client_settings_binds`,
`client_settings_gamepad` and `client_settings_turning` from
`kotlin-core/fixtures/python-reference`, asks them for
every table, row, label, value and change the settings editor shows, and writes the answers to
`kotlin-core/settings-core/src/test/resources/tables/`. The Kotlin test asks its port the same
questions and compares the text byte for byte. Running this again changes nothing.

Run this before `generate_offsets.py`: both scripts write to the same folder, and this one clears
it first (except the folder note, `README.md`).

The text is a JSON array with one record per line, written by Python's `json` with
`ensure_ascii=True`, so ASCII only and one record per line. `Tables.kt` in the test sources writes
the same form.
"""
from __future__ import annotations

import gzip
import hashlib
import json
import pathlib
import sys

REPO = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "kotlin-core" / "fixtures" / "python-reference"))
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))

import generate_fixtures as base  # noqa: E402
from fa11y_settings import client_settings_binds as binds  # noqa: E402
from fa11y_settings import client_settings_catalog as catalog  # noqa: E402
from fa11y_settings import client_settings_gamepad as pad  # noqa: E402
from fa11y_settings import client_settings_turning as turning  # noqa: E402
from fa11y_settings.client_settings import FStr, MapValue, Prop, Raw, Struct, TypeName, dump_save, parse_file  # noqa: E402

RES = REPO / "kotlin-core" / "settings-core" / "src" / "test" / "resources" / "tables"
prop = base.prop
struct_type = base.struct_type
enum_type = base.enum_type
array_type = base.array_type
make_header = base.make_header


def line(value) -> str:
    return json.dumps(value, ensure_ascii=True, separators=(",", ":"), allow_nan=False)


def write(name: str, records) -> None:
    """Write one fixture: a JSON array with one record per line, gzipped with no timestamp so
    running the generator again gives the same bytes."""
    RES.mkdir(parents=True, exist_ok=True)
    data = ("[\n" + ",\n".join(line(r) for r in records) + "\n]\n").encode("utf-8")
    (RES / (name + ".gz")).write_bytes(gzip.compress(data, mtime=0))


# The settings file the fixtures describe --------------------------------------------------------

def key_mapping(action, group, key1, key2, scale, axis=False):
    keys = lambda name: Struct("FortKeyMapping", [prop("KeyName", TypeName("NameProperty"), FStr(name, False))])  # noqa: E731
    return Struct("FortActionKeyMapping", [
        prop("ActionName", TypeName("NameProperty"), FStr(action, False)),
        prop("ActionGroup", TypeName("NameProperty"), FStr(group, False)),
        prop("InputScale", TypeName("FloatProperty"), scale),
        prop("KeyBind1", struct_type("FortKeyMapping"), keys(key1)),
        prop("KeyBind2", struct_type("FortKeyMapping"), keys(key2)),
        prop("bIsAxisMapping", TypeName("BoolProperty"), axis),
        prop("bIsGamepadMapping", TypeName("BoolProperty"), False),
    ])


ATHENA = [
    ("MoveForward", "Movement", "W", "None", 1.0, True),
    ("MoveForward", "Movement", "S", "None", -1.0, True),
    ("MoveRight", "Movement", "D", "None", 1.0, True),
    ("MoveRight", "Movement", "A", "None", -1.0, True),
    ("Jump", "Movement", "SpaceBar", "None", 1.0, False),
    ("Fire", "Combat", "LeftMouseButton", "None", 1.0, False),
    ("Target", "Combat", "RightMouseButton", "None", 1.0, False),
    ("Reload", "Combat", "R", "None", 1.0, False),
    ("GamepadResetCamera", "Camera", "None", "None", 1.0, False),
    ("GamepadGyroModifier", "Movement", "None", "None", 1.0, False),
]


def bindings_prop(items, shared_items):
    def sub(items_):
        return Struct("FortSubGameBindings", [
            prop("Bindings", array_type(struct_type("FortActionKeyMapping")), base.Array(items_)),
        ])
    return prop("UserBindingsPerSubGame",
                TypeName("MapProperty", [enum_type("ESubGame"), struct_type("FortSubGameBindings")]),
                MapValue([(FStr("ESubGame::Athena", False), sub(items)),
                          (FStr("ESubGame::Invalid", False), sub(shared_items))], []))


def gamepad_struct(part, name, fields):
    return Struct(name, [prop(n, t, v) for n, t, v in fields])


def built_save():
    schema = catalog.load_schema()["settings"]
    follow = schema["ThirdPersonAutoFollowMode"]["enum"]
    follow_values = catalog.load_schema()["enums"][follow]
    zoom = catalog.load_schema()["enums"]["EMouseZoomScalingMode"]
    user_options = Struct("FortGamepadUserOptions", [
        prop("Basic", struct_type("FortGamepadBasicOptions"), gamepad_struct("Basic", "FortGamepadBasicOptions", [
            ("LookSensitivityPreset", enum_type(pad.SENSITIVITY_ENUM), FStr(f"{pad.SENSITIVITY_ENUM}::NormalPlus", False)),
            ("bUseAdvancedOptions", TypeName("BoolProperty"), True),
        ])),
        prop("Advanced", struct_type("FortGamepadAdvancedOptions"), gamepad_struct(
            "Advanced", "FortGamepadAdvancedOptions", [
                ("LookHorizontalSpeed", TypeName("UInt32Property"), 120),
                ("LookEaseTime", TypeName("FloatProperty"), 0.0),
                ("LookInputCurve", enum_type(pad.CURVE_ENUM), FStr(f"{pad.CURVE_ENUM}::Exponential", False)),
            ])),
    ])
    local_options = Struct("FortGamepadUserOptions", [
        prop("Basic", struct_type("FortGamepadBasicOptions"), gamepad_struct("Basic", "FortGamepadBasicOptions", [
            ("LookSensitivityPreset", enum_type(pad.SENSITIVITY_ENUM), FStr(f"{pad.SENSITIVITY_ENUM}::Slow", False)),
        ])),
    ])
    pad_items = [
        key_mapping("GamepadJump", "Movement", "Gamepad_FaceButton_Bottom", "None", 1.0),
        key_mapping("Fire", "Combat", "Gamepad_RightTrigger", "None", 1.0),
        key_mapping("GamepadResetCamera", "Camera", "Gamepad_RightThumbstick", "None", 1.0),
    ]
    volumes = MapValue([
        (FStr("CB_Slider_Main", False), 0.575),
        (FStr("CB_Slider_Music", False), 1.0),
        (FStr("CB_Slider_SFX", False), 1.5),
        (FStr("CB_Slider_Custom", False), 0.25),
        (FStr("CB_Slider_NotNumber", False), 5),
    ], [])
    return base.Save(make_header(), [
        prop("bToggleSprint", TypeName("BoolProperty"), True),
        prop("bMovingTurnsCamera", TypeName("BoolProperty"), Raw(b"")),
        prop("ThirdPersonAutoFollowMode", enum_type(follow), FStr(f"{follow}::{follow_values[1]}", False)),
        prop("MouseZoomScaling", enum_type("EMouseZoomScalingMode"), FStr(f"EMouseZoomScalingMode::{zoom[2]}", False)),
        prop("FirstPersonFOV", TypeName("FloatProperty"), 90.5),
        prop("BuildingMultiplier", TypeName("FloatProperty"), 1.25),
        prop("VoiceChatMethodNoMute", enum_type("EFortVoiceChatMethod"), FStr("EFortVoiceChatMethod::OpenMic", False)),
        prop("VoiceChatMethod", enum_type("EFortVoiceChatMethod"), FStr("EFortVoiceChatMethod::OpenMic", False)),
        prop("VoiceChatOpenMicSelfMuted", TypeName("BoolProperty"), True),
        prop("BusNameVolumesMap", TypeName("MapProperty", [TypeName("NameProperty"), TypeName("FloatProperty")]), volumes),
        prop("GamepadUserOptions", struct_type("FortGamepadUserOptions"), user_options),
        prop("LocalGamepadUserOptions", struct_type("FortGamepadUserOptions"), local_options),
        prop(pad.PRESET, TypeName("StrProperty"), FStr("ConfigE_Athena", False)),
        prop("CustomGamepadActionBindings", array_type(struct_type("FortActionKeyMapping")), base.Array(pad_items)),
        bindings_prop([key_mapping(*item) for item in ATHENA],
                      [key_mapping("Jump", "Movement", "SpaceBar", "None", 1.0),
                       key_mapping("MoveForward", "Movement", "W", "None", 1.0, True)]),
    ], b"")


def empty_save() -> base.Save:
    return base.Save(make_header(), [], b"")


# Fixtures ----------------------------------------------------------------------------------------

def catalog_records():
    schema = catalog.load_schema()
    records = []
    records.append({"table": "CURATED", "entries": [[c for c in item] for item in catalog.CURATED]})
    records.append({"table": "BOOL_LABELS", "entries": [[k, list(v)] for k, v in catalog.BOOL_LABELS.items()]})
    records.append({"table": "VOLUMES", "entries": [list(v) for v in catalog.VOLUMES]})
    records.append({"table": "CHOICE_LABELS", "entries": [
        [k, [list(p) for p in v]] for k, v in catalog.CHOICE_LABELS.items()]})
    records.append({"table": "PROPERTY_CHOICES", "entries": [
        [k, [list(p) for p in v]] for k, v in catalog.PROPERTY_CHOICES.items()]})
    records.append({"table": "NOT_CHOICES", "entries": sorted(catalog.NOT_CHOICES)})
    records.append({"table": "TABS", "entries": list(catalog.TABS)})
    records.append({"table": "NUMBER_TYPES", "entries": [[k, v] for k, v in catalog.NUMBER_TYPES.items()]})
    records.append({"table": "CONSTANTS", "entries": [
        ["RECORD", catalog.RECORD], ["VOLUME", catalog.VOLUME], ["DEFAULT", catalog.DEFAULT],
        ["ENUM_PACKAGE", catalog.ENUM_PACKAGE], ["VOLUME_MAP", catalog.VOLUME_MAP],
        ["LOOK_HEADING", catalog.LOOK_HEADING], ["VOICE_METHOD", catalog.VOICE_METHOD],
        ["VOICE_LEGACY", catalog.VOICE_LEGACY], ["VOICE_SELF_MUTED", catalog.VOICE_SELF_MUTED],
        ["NOT_SHOWN", catalog.NOT_SHOWN]]})
    names = [item[2] for item in catalog.CURATED] + [
        "bAutoOpenDoorsNonMobile", "chat", "x", "b", "", "GP", "Gamepad_FaceButton_Bottom", "A_B_C"]
    records.append({"table": "split_words", "entries": sorted({n: catalog.split_words(n) for n in names}.items())})
    known = [item[2] for item in catalog.CURATED] + [pad.USER_OPTIONS]
    records.append({"table": "default_value", "entries": [[n, catalog.default_value(n)] for n in known]})
    records.append({"table": "type_name", "entries": [
        [n, str(catalog._type_name(schema["settings"][n], None))] for n in known if n in schema["settings"]
    ]})
    numbers = [0, 1, -1, 7, 0.5, 1.0, 90.5, 0.25, 0.0001, 1234.5678, 1e7, -2.5, 2147483647, 0.1 + 0.2]
    records.append({"table": "number_text", "entries": [[n, catalog._number_text(n)] for n in numbers]})
    return records


def binds_records():
    return [
        {"table": "CONSTANTS", "entries": [
            ["BIND", binds.BIND], ["SENS", binds.SENS], ["BINDINGS", binds.BINDINGS],
            ["MENU_LIST", binds.MENU_LIST], ["SHARED_LIST", binds.SHARED_LIST], ["UNBOUND", binds.UNBOUND],
            ["CAMERA_HEADING", binds.CAMERA_HEADING], ["GYRO_HEADING", binds.GYRO_HEADING],
            ["GYRO_NOTE", binds.GYRO_NOTE]]},
        {"table": "SENSITIVITY", "entries": [list(s) for s in binds.SENSITIVITY]},
        {"table": "SENS_DESCRIPTIONS", "entries": [[k, v] for k, v in binds.SENS_DESCRIPTIONS.items()]},
        {"table": "KEYS", "entries": [list(k) for k in binds.KEYS]},
        {"table": "KEY_LABELS", "entries": [[k, v] for k, v in binds.KEY_LABELS.items()]},
        {"table": "CAMERA", "entries": [[k, v] for k, v in binds.CAMERA.items()]},
        {"table": "GYRO", "entries": [[k, v] for k, v in binds.GYRO.items()]},
        {"table": "LEFT_OUT", "entries": sorted(binds.LEFT_OUT)},
        {"table": "NOTES", "entries": [[k, v] for k, v in binds.NOTES.items()]},
        {"table": "GROUPS", "entries": [list(g) for g in binds.GROUPS]},
        {"table": "LABELS", "entries": [
            [list(k) if isinstance(k, tuple) else k, v] for k, v in binds.LABELS.items()]},
        {"table": "SENS_PROPERTIES", "entries": sorted(binds.SENS_PROPERTIES)},
    ]


def gamepad_records():
    return [
        {"table": "CONSTANTS", "entries": [
            ["LOOK", pad.LOOK], ["PAD_BIND", pad.PAD_BIND], ["PAD_PRESET", pad.PAD_PRESET],
            ["USER_OPTIONS", pad.USER_OPTIONS], ["LOCAL_OPTIONS", pad.LOCAL_OPTIONS],
            ["PAD_BINDINGS", pad.PAD_BINDINGS], ["PRESET", pad.PRESET], ["CUSTOM_PRESET", pad.CUSTOM_PRESET],
            ["FG", pad.FG], ["DEFAULT", pad.DEFAULT], ["SENSITIVITY_ENUM", pad.SENSITIVITY_ENUM],
            ["CURVE_ENUM", pad.CURVE_ENUM], ["UINT_HIGH", pad.UINT_HIGH]]},
        {"table": "LOOK_OPTIONS", "entries": [list(o) for o in pad.LOOK_OPTIONS]},
        {"table": "SENSITIVITY_PRESETS", "entries": list(pad.SENSITIVITY_PRESETS)},
        {"table": "ENUM_CHOICES", "entries": [[k, list(v)] for k, v in pad.ENUM_CHOICES.items()]},
        {"table": "PAD_KEYS", "entries": [list(k) for k in pad.PAD_KEYS]},
        {"table": "PAD_KEY_LABELS", "entries": [[k, v] for k, v in pad.PAD_KEY_LABELS.items()]},
        {"table": "PAD_LABELS", "entries": [[k, v] for k, v in pad.PAD_LABELS.items()]},
        {"table": "PAD_NOTES", "entries": [[k, v] for k, v in pad.PAD_NOTES.items()]},
        {"table": "PRESETS", "entries": [list(p) for p in pad.PRESETS]},
    ]


def turning_records():
    return [
        {"table": "CONSTANTS", "entries": [
            ["TURN", turning.TURN], ["DEFAULT_SPEED", turning.DEFAULT_SPEED],
            ["SPEED_LOW", turning.SPEED_LOW], ["SPEED_HIGH", turning.SPEED_HIGH]]},
        {"table": "DIRECTIONS", "entries": [list(d) for d in turning.DIRECTIONS]},
        {"table": "SPEEDS", "entries": [list(s) for s in turning.SPEEDS]},
        {"table": "AXES", "entries": sorted(turning.AXES)},
    ]


def composition_records(save):
    """The tabs, the sections in them and the settings in each section, in order."""
    view = catalog.SettingsView(save, save, controller=True)
    records = []
    for tab in view.schema():
        for group in tab["groups"]:
            records.append({"tab": tab["name"], "group": group["heading"],
                            "ids": [entry["id"] for entry in group["settings"]]})
    return records


def record_records(save):
    """Whole catalogue rows: labels, kinds, defaults and choice lists."""
    view = catalog.SettingsView(save, save)
    schema = catalog.load_schema()["settings"]
    limits = {"BoolProperty": 6, "EnumProperty": 99, "FloatProperty": 6}
    counts = {}
    records = []
    for item in catalog.CURATED:
        name = item[2]
        spec = schema.get(name)
        if spec is None:
            continue
        kind = spec["type"]
        counts[kind] = counts.get(kind, 0) + 1
        if counts[kind] > limits.get(kind, 99):
            continue
        entry = view.entry(name, item[3], item[4])
        entry.pop("description", None)
        entry.pop("show_description", None)
        records.append({"name": name, "entry": entry})
    return records


def slim(row):
    return {k: v for k, v in row.items() if k not in ("description", "show_description")}


def row_records(save, name):
    records = []
    for heading, entries in binds.bind_groups(save):
        for entry in entries:
            records.append({"what": "bind", "heading": heading, "row": slim(entry)})
    for entry in binds.sens_entries(save):
        records.append({"what": "sens", "row": slim(entry)})
    for heading, entries in pad.look_entries(save):
        for entry in entries:
            records.append({"what": "look", "heading": heading, "row": slim(entry)})
    for heading, entries in pad.pad_groups(save):
        for entry in entries:
            records.append({"what": "pad", "heading": heading, "row": slim(entry)})
    for entry in turning.rows(save):
        records.append({"what": "turn", "row": slim(entry)})
    for key, value in binds.bind_values(save).items():
        records.append({"what": "bind_value", "key": key, "value": value})
    for key, value in pad.look_values(save).items():
        records.append({"what": "look_value", "key": key, "value": value})
    for key, value in pad.pad_values(save).items():
        records.append({"what": "pad_value", "key": key, "value": value})
    for key, value in turning.values(save).items():
        records.append({"what": "turn_value", "key": key, "value": value})
    for entry in catalog.SettingsView(save, save)._volume_entries():
        records.append({"what": "volume", "row": slim(entry)})
    records.append({"what": "preset", "value": pad.preset(save)})
    return records


def empty_summary(save):
    """What an empty settings file shows: no keys, no buttons."""
    return [{"what": "empty", "bind_rows": sum(len(e) for _h, e in binds.bind_groups(save)),
             "pad_headings": [h for h, _e in pad.pad_groups(save)],
             "turn": [e["value"] for e in turning.rows(save)], "preset": pad.preset(save),
             "volumes": len(catalog.SettingsView(save, save)._volume_entries()),
             "sens": len(binds.sens_entries(save))}]


def label_records(save, keys):
    view = catalog.SettingsView(save, save, controller=True)
    return [{"section": s, "key": k, "label": view.label(s, k)} for s, k in keys]


OPS = [
    ("record", "bToggleSprint", "on"),
    ("record", "bToggleSprint", "off"),
    ("record", "bToggleSprint", "default"),
    ("record", "ThirdPersonAutoFollowMode", None),
    ("record", "ThirdPersonAutoFollowMode", "EThirdPersonAutoFollowMode::Lazy"),
    ("record", "ThirdPersonAutoFollowMode", "EThirdPersonAutoFollowMode::Wrong"),
    ("record", "FirstPersonFOV", "95"),
    ("record", "FirstPersonFOV", "90.5"),
    ("record", "FirstPersonFOV", "abc"),
    ("record", "FirstPersonFOV", ""),
    ("record", "VoiceChatMethodNoMute", "Mute"),
    ("record", "VoiceChatMethodNoMute", "EFortVoiceChatMethod::PTT"),
    ("record", "VoiceChatMethodNoMute", "default"),
    ("record", "bShowFps", "on"),
    ("volume", "CB_Slider_Main", "57.5"),
    ("volume", "CB_Slider_Main", "150"),
    ("volume", "CB_Slider_Main", "abc"),
    ("volume", "CB_Slider_Unknown", "10"),
    ("bind", "Jump@1#1", "F"),
    ("bind", "Jump@1#1", "NotAKey"),
    ("bind", "Nope@1#1", "F"),
    ("sens", "x", "50"),
    ("sens", "x", "0"),
    ("look", "Basic.LookSensitivityPreset", "EFortGamepadSensitivity::Fast"),
    ("look", "Basic.LookSensitivityPreset", "default"),
    ("look", "Basic.bUseAdvancedOptions", "off"),
    ("look", "Advanced.LookHorizontalSpeed", "120"),
    ("look", "Advanced.LookHorizontalSpeed", "12.5"),
    ("look", "Advanced.LookHorizontalSpeed", "10001"),
    ("look", "Advanced.LookHorizontalSpeed", ""),
    ("look", "Advanced.LookInputCurve", "EFortGamepadLookInputCurve::Exponential"),
    ("turn", "left#1", "Left"),
    ("turn", "left#1", ""),
    ("turn", "speed:Turn", "55.5"),
    ("turn", "speed:Turn", ""),
    ("turn", "speed:Nope", "50"),
    ("padbind", "GamepadJump@1#1", "Gamepad_FaceButton_Top"),
    ("padbind", "GamepadJump@1#1", "NotAButton"),
    ("padbind", "Nope@1#1", "Gamepad_FaceButton_Top"),
    ("padpreset", "InputPresetNameForAthena", "ConfigG_Athena"),
    ("padpreset", "InputPresetNameForAthena", "Bogus"),
]


def op_records(save_bytes):
    save = parse_file(save_bytes).save
    original = parse_file(save_bytes).save
    view = catalog.SettingsView(save, original, controller=True)
    records = [{"op": [section, key, value]} for section, key, value in OPS]
    results = []
    for section, key, value in OPS:
        try:
            result = view.apply(section, key, value)
        except ValueError as error:
            results.append({"op": [section, key, value], "error": str(error),
                            "sha": hashlib.sha256(dump_save(save)).hexdigest()})
        else:
            results.append({"op": [section, key, value], "result": result,
                            "sha": hashlib.sha256(dump_save(save)).hexdigest()})
    changes = [{"what": "change", "label": label} for label in view.changes()]
    originals = []
    fresh = catalog.SettingsView(original, original, controller=True)
    for section, key in [(op[0], op[1]) for op in OPS]:
        try:
            value = fresh.original_value(section, key)
        except Exception:
            value = "error"
        originals.append({"section": section, "key": key, "value": value})
    return records, results, changes, originals


def main():
    built = built_save()
    empty = empty_save()
    built_bytes = dump_save(built)
    empty_bytes = dump_save(empty)
    if RES.exists():
        for path in sorted(RES.rglob("*"), reverse=True):
            # The folder note stays; everything else here is written again below.
            if path.is_file() and path.name != "README.md":
                path.unlink()
            elif path.is_dir():
                path.rmdir()
    RES.mkdir(parents=True, exist_ok=True)
    (RES / "built.sav").write_bytes(built_bytes)
    (RES / "empty.sav").write_bytes(empty_bytes)

    built_parsed = parse_file(built_bytes).save
    empty_parsed = parse_file(empty_bytes).save

    write("catalog_tables.json", catalog_records())
    write("binds_tables.json", binds_records())
    write("gamepad_tables.json", gamepad_records())
    write("turning_tables.json", turning_records())
    write("composition.json", composition_records(built_parsed))
    write("records.json", record_records(built_parsed))
    write("rows.json", row_records(built_parsed, "built") + empty_summary(empty_parsed))
    keys = [(binds.BIND, "Jump@1#1"), (binds.BIND, "Unknown@1#1"), (binds.SENS, "x"),
            (pad.LOOK, "Basic.LookSensitivityPreset"), (turning.TURN, "left#1"),
            (turning.TURN, "speed:Turn"), (pad.PAD_BIND, "GamepadJump@1#1"),
            (pad.PAD_PRESET, "InputPresetNameForAthena"), (catalog.VOLUME, "CB_Slider_Main"),
            (catalog.VOLUME, "CB_Slider_NotThere"), (catalog.RECORD, "NotASetting")]
    keys += [(catalog.RECORD, item[2]) for item in catalog.CURATED]
    write("labels.json", label_records(built_parsed, keys) + label_records(empty_parsed, keys))
    ops, results, changes, originals = op_records(built_bytes)
    write("ops.json", ops)
    write("ops_results.json", results)
    write("changes.json", changes)
    write("originals.json", originals)

    total = sum(p.stat().st_size for p in RES.rglob("*") if p.is_file())
    print("wrote %d files, %d bytes" % (sum(1 for p in RES.rglob("*") if p.is_file()), total))


if __name__ == "__main__":
    main()
