"""Edit Fortnite's own settings (ClientSettings.Sav) from inside the Android app.

This is FA11y's settings editor, ported to run in the app's Python backend:

* ``fa11y_settings.client_settings`` reads and writes the file exactly as Fortnite
  stores it (a zlib-wrapped Unreal save, byte-for-byte on a round trip).
* ``fa11y_settings.client_settings_catalog`` turns it into the game's own tabs,
  sections and names, and changes one setting at a time.
* ``fa11y_settings.data`` (JSON) holds the settings types and the game's defaults.

The app downloads the file from Epic's cloud storage, calls ``open_settings`` with
the bytes, changes settings with ``apply_setting``, and uploads what
``build_file`` returns. Fortnite saves only values that differ from its defaults,
so choosing the game default removes the setting from the file again.

Every function returns a JSON string, except ``build_file`` (bytes) and the small
flags, so the Kotlin side needs no Python knowledge.
"""

from __future__ import annotations

import json
import threading
from typing import Any, Dict, Optional

from fa11y_settings.client_settings import SettingsFileError, parse_file
from fa11y_settings.client_settings_catalog import NUMBER_TYPES, SettingsView

_lock = threading.RLock()
_session: Optional[Dict[str, Any]] = None


def _reading_error(error: BaseException) -> str:
    if isinstance(error, SettingsFileError):
        return f"Could not read the settings file: {error}"
    return ("Could not read the settings file. A Fortnite update may have changed its "
            "format.")


def _status(view: SettingsView) -> str:
    changes = view.changes()
    if not changes:
        return "No unsaved changes."
    names = ", ".join(changes[:5]) + (f", and {len(changes) - 5} more" if len(changes) > 5 else "")
    return (f"{len(changes)} unsaved change{'s' if len(changes) != 1 else ''}: {names}.")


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


def _snapshot(view: SettingsView) -> Dict[str, Any]:
    changes = view.changes()
    tabs = view.schema()
    for tab in tabs:
        for group in tab["groups"]:
            group["settings"] = [_number_entry(s, view) for s in group["settings"]]
    return {
        "ok": True,
        "tabs": tabs,
        "changes": changes,
        "status": _status(view),
    }


def _error(message: str) -> str:
    return json.dumps({"ok": False, "error": message})


def _require() -> Dict[str, Any]:
    if _session is None:
        raise ValueError("Open your Fortnite settings first.")
    return _session


# Settings that are read from and written to the cloud file -----------------------------

def open_settings(data: bytes) -> str:
    """Start editing a ClientSettings.Sav downloaded from cloud storage."""
    global _session
    with _lock:
        raw = bytes(data)
        try:
            original = parse_file(raw)
            draft = parse_file(raw)
        except Exception as error:  # noqa: BLE001 - the user gets a sentence, not a traceback
            _session = None
            return _error(_reading_error(error))
        view = SettingsView(draft.save, original.save)
        try:
            snapshot = _snapshot(view)
        except Exception:  # noqa: BLE001
            _session = None
            return _error("Could not list the settings in this file.")
        _session = {"raw": raw, "original": original, "draft": draft, "view": view}
        return json.dumps(snapshot)


def has_settings() -> bool:
    return _session is not None


def close_settings() -> None:
    global _session
    with _lock:
        _session = None


def state_json() -> str:
    """The current draft: every tab and setting, plus what has changed."""
    with _lock:
        try:
            return json.dumps(_snapshot(_require()["view"]))
        except ValueError as error:
            return _error(str(error))
        except Exception:  # noqa: BLE001
            return _error("Could not list the settings in this file.")


def apply_setting(setting_id: str, value: str) -> str:
    """Set one setting. ``setting_id`` is '<section>/<key>' from the setting's schema entry.

    ``value`` is what the control holds: 'on'/'off', 'default', an enum value such as
    'EFortRarity::Item::Rare', a number as text, or '' for the game's default.
    """
    with _lock:
        try:
            view = _require()["view"]
        except ValueError as error:
            return _error(str(error))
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
            payload = _snapshot(view)
        except Exception:  # noqa: BLE001
            return _error("Could not list the settings in this file.")
        payload["value"] = shown
        return json.dumps(payload)


def discard_changes() -> str:
    """Throw the draft away and start again from the file as it was downloaded."""
    global _session
    with _lock:
        try:
            session = _require()
        except ValueError as error:
            return _error(str(error))
        raw = session["raw"]
        try:
            original = parse_file(raw)
            draft = parse_file(raw)
            view = SettingsView(draft.save, original.save)
            snapshot = _snapshot(view)
        except Exception:  # noqa: BLE001
            return _error("Could not read the settings file again.")
        _session = {"raw": raw, "original": original, "draft": draft, "view": view}
        return json.dumps(snapshot)


def changed_count() -> int:
    with _lock:
        if _session is None:
            return 0
        try:
            return len(_session["view"].changes())
        except Exception:  # noqa: BLE001
            return 0


def build_file() -> bytes:
    """The edited file, ready to upload to Epic's cloud storage."""
    with _lock:
        session = _require()
        try:
            return session["draft"].to_bytes()
        except Exception as error:  # noqa: BLE001
            raise ValueError(f"Could not build the settings file: {error}") from None
