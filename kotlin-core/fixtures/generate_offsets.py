#!/usr/bin/env python3
"""Write the offset-walk fixtures with the real Python reader.

Run this from anywhere:

    python3 kotlin-core/fixtures/generate_offsets.py

Run `generate_tables.py` first: both scripts write to `src/test/resources/tables/`, and the
tables script clears that folder before it writes.

It walks `built.sav` and `empty.sav` with `offset_walk.py`, checks each walk against
`client_settings.parse_save`, and writes the walks to
`kotlin-core/settings-core/src/test/resources/tables/`. The Kotlin test walks the same files with
its own reader and compares the text byte for byte.

It also wraps `built.sav` in the `ECFD` container and checks the walk is unchanged, because a file
from the game or from cloud storage is the container, not a bare save.

The real file is optional. Put it at `kotlin-core/fixtures/real/ClientSettingsXSX.Sav` (the folder
is in `.gitignore`) and this script also writes `offsets_real.json.gz` and `hidden_real.json.gz`,
which hold offsets and hashes only, never the account id or display name. Without the file those
two fixtures are left out and the Kotlin test skips them.
"""
from __future__ import annotations

import gzip
import json
import pathlib
import struct
import sys
import zlib

REPO = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "kotlin-core" / "fixtures" / "python-reference"))
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))

import offset_walk  # noqa: E402
from fa11y_settings import client_settings as cs  # noqa: E402
from fa11y_settings import client_settings_catalog as catalog  # noqa: E402

RES = REPO / "kotlin-core" / "settings-core" / "src" / "test" / "resources" / "tables"
REAL = pathlib.Path(__file__).resolve().parent / "real" / "ClientSettingsXSX.Sav"


def line(value) -> str:
    return json.dumps(value, ensure_ascii=True, separators=(",", ":"), allow_nan=False)


def write(name: str, records) -> None:
    """One fixture: a JSON array with one record per line, gzipped with no timestamp."""
    data = ("[\n" + ",\n".join(line(r) for r in records) + "\n]\n").encode("utf-8")
    (RES / (name + ".gz")).write_bytes(gzip.compress(data, mtime=0))


def hidden_records(data: bytes):
    """The settings the catalogue shows, the ones it hides, and the hidden keys still in the file."""
    save = cs.parse_file(data).save
    view = catalog.SettingsView(save, save, controller=True)
    visible = [entry["id"] for tab in view.schema() for group in tab["groups"] for entry in group["settings"]]
    shown = {item.split("/", 1)[1] for item in visible if item.startswith("record/")}
    hidden = [item[2] for item in catalog.CURATED if item[2] not in shown]
    present = [name for name in hidden if save.get(name) is not None]
    return [
        {"what": "visible", "ids": visible},
        {"what": "hidden", "names": hidden},
        {"what": "hidden_present", "names": present},
        {"what": "not_choices", "names": sorted(catalog.NOT_CHOICES)},
        {"what": "not_shown", "message": catalog.NOT_SHOWN},
    ]


def container(data: bytes) -> bytes:
    """Wrap a bare save the way the game and cloud storage do: an ECFD header, then zlib."""
    return struct.pack("<4sIII", cs.CLOUD_MAGIC, 0xF619, 1, len(data)) + zlib.compress(data, 9)


def main() -> None:
    # A file from the game is the container, so the container path must give the same walk.
    bare = (RES / "built.sav").read_bytes()
    wrapped = container(bare)
    offset_walk.check(wrapped)
    if offset_walk.walk_records(wrapped) != offset_walk.walk_records(bare):
        raise AssertionError("the walk of the container differs from the walk of the bare save")
    if len(offset_walk.walk_records(wrapped)) != 173:
        raise AssertionError("the container walk does not have 173 entries")
    for name in ("built", "empty"):
        data = (RES / (name + ".sav")).read_bytes()
        offset_walk.check(data)
        write("offsets_" + name + ".json", offset_walk.walk_records(data))
        write("hidden_" + name + ".json", hidden_records(data))
    if REAL.exists():
        data = REAL.read_bytes()
        offset_walk.check(data)
        write("offsets_real.json", offset_walk.walk_records(data))
        write("hidden_real.json", hidden_records(data))
        print("walked the real file: %d entries" % len(offset_walk.walk_records(data)))
    else:
        print("no real file at %s, so the real-file fixtures were left out" % REAL)
    total = sum(p.stat().st_size for p in RES.glob("*.gz"))
    print("wrote %d gzipped fixtures, %d bytes" % (sum(1 for _ in RES.glob("*.gz")), total))


if __name__ == "__main__":
    main()
