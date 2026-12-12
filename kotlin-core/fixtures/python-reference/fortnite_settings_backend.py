"""Edit Fortnite's own settings (ClientSettings.Sav) from inside the Android app.

This is FA11y's settings editor, ported to run in the app's Python backend:

* ``fa11y_settings.client_settings`` reads and writes the file exactly as Fortnite
  stores it (a zlib-wrapped Unreal save, byte-for-byte on a round trip).
* ``fa11y_settings.client_settings_catalog`` turns it into the game's own tabs,
  sections and names, and changes one setting at a time.
* ``data/`` (JSON) holds the settings types and the game's defaults.

The app downloads the file from Epic's cloud storage, calls ``open_settings`` with
the bytes, changes settings with ``apply_setting``, and uploads what
``build_file`` returns. Fortnite saves only values that differ from its defaults,
so choosing the game default removes the setting from the file again.

Keeping it cheap on a phone: the editor state is built once in ``open_settings`` and
kept here, the settings catalog is read from disk once per process, and
``apply_setting`` sends back only the settings whose value changed (usually one small
entry) plus the short status line. It used to send the whole tree again: about 72 KB
of JSON per tap, which the app then parsed and rebuilt 400 rows from. Every answer
carries ``ms``, the time this side took.
"""

from __future__ import annotations

import json
import threading
import time
from typing import Any, Dict, List, Optional

from fa11y_settings.client_settings import SettingsFileError, parse_file
from fa11y_settings.client_settings_catalog import NUMBER_TYPES, SettingsView

_lock = threading.RLock()
_session: Optional[Dict[str, Any]] = None


def _reading_error(error: BaseException) -> str:
    if isinstance(error, SettingsFileError):
        return f"Could not read the settings file: {error}"
    return ("Could not read the settings file. A Fortnite update may have changed its "
            "format.")


def _error(message: str) -> str:
    return json.dumps({"ok": False, "error": message})


def _require() -> Dict[str, Any]:
    if _session is None:
        raise ValueError("Open your Fortnite settings first.")
    return _session


# The editor state -------------------------------------------------------------------

def _number_entry(entry: Dict[str, Any], view: SettingsView) -> Dict[str, Any]:
    """A number that the file does not have yet: FA11y shows an empty text box, but a phone has
    a number field, so give it one. The game default stays beside it in ``default``."""
    if entry.get("kind") != "text" or entry.get("section") != "record" or entry.get("value") != "":
        return entry
    spec = view.specs.get(entry.get("key"))
    if not spec or spec.get("type") not in NUMBER_TYPES:
        return entry
    integer = NUMBER_TYPES[spec["type"]]
    out = dict(entry)
    out.update(kind="number", value="", min=-1e9, max=1e9,
               step=1 if integer else 0.01, decimals=0 if integer else 4)
    return out


def _entries(view: SettingsView) -> List[Dict[str, Any]]:
    """Every setting as a flat list. Each one remembers its tab and group."""
    out: List[Dict[str, Any]] = []
    for tab in view.schema():
        for group in tab["groups"]:
            for setting in group["settings"]:
                setting = _number_entry(setting, view)
                setting["tab"] = tab["name"]
                setting["group"] = group["heading"]
                out.append(setting)
    return out


def _values(entries: List[Dict[str, Any]]) -> Dict[str, Any]:
    return {entry["id"]: entry["value"] for entry in entries}


def _status(changes: List[str]) -> str:
    if not changes:
        return "No unsaved changes."
    names = ", ".join(changes[:5]) + (f", and {len(changes) - 5} more" if len(changes) > 5 else "")
    return f"{len(changes)} unsaved change{'s' if len(changes) != 1 else ''}: {names}."


def _changed_labels(entries: List[Dict[str, Any]], values: Dict[str, Any],
                    initial: Dict[str, Any]) -> List[str]:
    """Labels of the settings whose value differs from the file as it was loaded."""
    return [entry["label"] for entry in entries
            if entry["id"] in initial and values.get(entry["id"]) != initial[entry["id"]]]


def _tabs(entries: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
    """The tab/group tree the screen shows, built from the flat list."""
    tabs: List[Dict[str, Any]] = []
    by_name: Dict[str, Dict[str, Any]] = {}
    groups: Dict[tuple, Dict[str, Any]] = {}
    for entry in entries:
        item = {k: v for k, v in entry.items() if k not in ("tab", "group")}
        name = entry.get("tab", "")
        tab = by_name.get(name)
        if tab is None:
            tab = {"name": name, "groups": []}
            by_name[name] = tab
            tabs.append(tab)
        heading = entry.get("group", "")
        key = (name, heading)
        group = groups.get(key)
        if group is None:
            group = {"heading": heading, "settings": []}
            groups[key] = group
            tab["groups"].append(group)
        group["settings"].append(item)
    return tabs


def _start(raw: bytes) -> Dict[str, Any]:
    """Parse the file and build the editor state once."""
    original = parse_file(raw)
    draft = parse_file(raw)
    view = SettingsView(draft.save, original.save)
    entries = _entries(view)
    values = _values(entries)
    return {"raw": raw, "original": original, "draft": draft, "view": view,
            "entries": entries, "values": values, "initial": dict(values)}


def _full(state: Dict[str, Any]) -> Dict[str, Any]:
    changes = _changed_labels(state["entries"], state["values"], state["initial"])
    return {"ok": True, "tabs": _tabs(state["entries"]), "changes": changes,
            "status": _status(changes)}


# Settings that are read from and written to the cloud file -----------------------------

def open_settings(data: bytes) -> str:
    """Start editing a ClientSettings.Sav downloaded from cloud storage."""
    global _session
    started = time.perf_counter()
    with _lock:
        raw = bytes(data)
        try:
            state = _start(raw)
        except Exception as error:  # noqa: BLE001 - the user gets a sentence, not a traceback
            _session = None
            return _error(_reading_error(error))
        try:
            payload = _full(state)
        except Exception:  # noqa: BLE001
            _session = None
            return _error("Could not list the settings in this file.")
        _session = state
        payload["ms"] = round((time.perf_counter() - started) * 1000, 1)
        return json.dumps(payload)


def has_settings() -> bool:
    return _session is not None


def close_settings() -> bool:
    """Throw the draft away. Returns True, never None: a None comes back through
    the Java bridge as a null value and fails the caller's null check."""
    global _session
    with _lock:
        _session = None
    return True


def state_json() -> str:
    """The whole draft again: every setting, plus what has changed. Rarely needed."""
    with _lock:
        try:
            return json.dumps(_full(_require()))
        except ValueError as error:
            return _error(str(error))
        except Exception:  # noqa: BLE001
            return _error("Could not list the settings in this file.")


def apply_setting(setting_id: str, value: str) -> str:
    """Set one setting. ``setting_id`` is '<section>/<key>' from the setting's schema entry.

    ``value`` is what the control holds: 'on'/'off', 'default', an enum value such as
    'EFortRarity::Item::Rare', a number as text, or '' for the game's default.

    The answer lists only the settings that changed, so a tap costs one small message.
    """
    started = time.perf_counter()
    with _lock:
        try:
            state = _require()
        except ValueError as error:
            return _error(str(error))
        view: SettingsView = state["view"]
        section, _, key = str(setting_id).partition("/")
        if not section or not key:
            return _error("Unknown setting.")
        text = "" if value is None else str(value)
        try:
            shown = view.apply(section, key, text)
        except ValueError as error:
            return _error(str(error))
        except Exception:  # noqa: BLE001
            return _error("Could not change that setting.")
        try:
            entries = _entries(view)
        except Exception:  # noqa: BLE001
            return _error("Could not list the settings in this file.")
        values = _values(entries)
        before = state["values"]
        changed = [entry for entry in entries
                   if before.get(entry["id"]) != values.get(entry["id"])]
        state["entries"], state["values"] = entries, values
        changes = _changed_labels(entries, values, state["initial"])
        return json.dumps({"ok": True, "id": str(setting_id), "value": shown,
                           "tabs": _tabs(changed), "changes": changes,
                           "status": _status(changes),
                           "ms": round((time.perf_counter() - started) * 1000, 1)})


def discard_changes() -> str:
    """Throw the draft away and start again from the file as it was downloaded."""
    global _session
    started = time.perf_counter()
    with _lock:
        try:
            raw = _require()["raw"]
        except ValueError as error:
            return _error(str(error))
        try:
            state = _start(raw)
            payload = _full(state)
        except Exception:  # noqa: BLE001
            return _error("Could not read the settings file again.")
        _session = state
        payload["ms"] = round((time.perf_counter() - started) * 1000, 1)
        return json.dumps(payload)


def changed_count() -> int:
    with _lock:
        if _session is None:
            return 0
        state = _session
        return len(_changed_labels(state["entries"], state["values"], state["initial"]))


def build_file() -> bytes:
    """The edited file, ready to upload to Epic's cloud storage."""
    with _lock:
        session = _require()
        try:
            return session["draft"].to_bytes()
        except Exception as error:  # noqa: BLE001
            raise ValueError(f"Could not build the settings file: {error}") from None
