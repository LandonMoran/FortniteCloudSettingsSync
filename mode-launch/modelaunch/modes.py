"""The local mode list: ``modes.json`` and the names it holds.

The file is the only place a mode name lives. A name that is not in the file
cannot be set, so a wrong word says "there is no mode called that" instead of
pushing a code nobody checked.
"""

from __future__ import annotations

import json
import os
import re
from dataclasses import dataclass, field
from pathlib import Path

from .errors import ModeError

_DEFAULT_PATH = Path(__file__).resolve().parent.parent / "modes.json"
_NORMALISE = re.compile(r"[^a-z0-9]+")
# A raw playlist link, for a mode that is not in the list yet.
_CODE_SHAPE = re.compile(r"^[a-z0-9][a-z0-9_]*$")

CONFIRMED = "confirmed"
UNVERIFIED = "unverified"


def modes_file() -> Path:
    """Where the mode list lives. ``MODE_LAUNCH_MODES`` moves it."""
    chosen = os.environ.get("MODE_LAUNCH_MODES", "").strip()
    return Path(chosen).expanduser() if chosen else _DEFAULT_PATH


def normalise(text: str) -> str:
    """Make a name easy to match: lower case, single spaces, no punctuation."""
    return _NORMALISE.sub(" ", str(text).lower()).strip()


@dataclass
class Mode:
    name: str
    code: str
    status: str = UNVERIFIED
    aliases: list = field(default_factory=list)
    note: str = ""
    # The link the live switch writes. Empty means: use the code.
    island: str = ""

    @property
    def confirmed(self) -> bool:
        return self.status == CONFIRMED

    @property
    def island_code(self) -> str:
        """The link Fortnite holds in the member record for this mode."""
        return self.island or self.code

    def keys(self) -> set:
        """Every word that should find this mode."""
        return {normalise(self.name), normalise(self.code)} | {
            normalise(alias) for alias in self.aliases}


def load(path: Path | None = None) -> list:
    """Read the mode list. A broken file is refused, not guessed."""
    target = path or modes_file()
    try:
        raw = target.read_text(encoding="utf-8")
    except FileNotFoundError:
        raise ModeError(f"The mode file is missing: {target}") from None
    except OSError as err:
        raise ModeError(f"The mode file cannot be read: {err.strerror or err}") from None
    try:
        data = json.loads(raw)
    except ValueError:
        raise ModeError("The mode file is not valid JSON.") from None
    rows = data.get("modes") if isinstance(data, dict) else data
    if not isinstance(rows, list) or not rows:
        raise ModeError("The mode file has no modes in it.")
    modes = []
    for row in rows:
        if not isinstance(row, dict):
            raise ModeError("The mode file has an entry that is not an object.")
        name = str(row.get("name") or "").strip()
        code = str(row.get("code") or "").strip()
        if not name or not code:
            raise ModeError("A mode in the mode file has no name or no code.")
        status = str(row.get("status") or UNVERIFIED).strip().lower()
        if status not in (CONFIRMED, UNVERIFIED):
            status = UNVERIFIED
        aliases = row.get("aliases") or []
        if not isinstance(aliases, list):
            aliases = []
        modes.append(Mode(name=name, code=code, status=status,
                          aliases=[str(alias) for alias in aliases],
                          note=str(row.get("note") or ""),
                          island=str(row.get("island") or "").strip()))
    return modes


def resolve(text: str, modes=None) -> Mode:
    """Find one mode by name, alias or exact code."""
    modes = modes if modes is not None else load()
    wanted = normalise(text)
    if not wanted:
        raise ModeError("There is no mode name. Run mode list to hear the names.")
    found = [mode for mode in modes if wanted in mode.keys()]
    if not found:
        raw = str(text).strip()
        if _CODE_SHAPE.match(raw) and "_" in raw:
            # A raw playlist code works without an entry, like mode set always did.
            return Mode(name=raw, code=raw, status=UNVERIFIED)
        raise ModeError(f"There is no mode called {text.strip()}. "
                        "Run mode list to hear the names.")
    if len(found) > 1:
        raise ModeError(f"The name {text.strip()} fits more than one mode. "
                        "Say the full name from mode list.")
    return found[0]


def by_code(code: str, modes=None):
    """The mode for a link code, or ``None`` when the code is not in the list."""
    for mode in (modes if modes is not None else load()):
        if mode.code == code:
            return mode
    return None
