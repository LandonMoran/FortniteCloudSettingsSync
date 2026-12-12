# Python reference

This folder holds the app's Python code as it was at commit `f07eba2`, before the app moved to
Kotlin. It is **reference only**.

- The app does not build it and does not run it. No app code imports it.
- The fixture generators in `kotlin-core/fixtures/` import it. They write the fixtures the Kotlin
  tests compare against, so the Kotlin port can be re-checked against Python at any time.

## What is here

- `fa11y_settings/` — FA11y's ClientSettings reader and writer, the settings catalogue, and the
  binds, gamepad and turning tables (AGPL-3.0).
- `fa11y_epic/epic_redirect.py` and `epic_signin_backend.py` — FA11y's Epic sign-in page handling.
- `fortnite_settings_backend.py` and `fortnite_cloud_sync_backend.py` — the JSON answers the app
  used to get from Python.
- `data/` — the game's settings schema and defaults, which the catalogue reads.
- `requirements.txt` — what Python needed to run this code.

## Who reads it

| Generator | Imports |
| --- | --- |
| `generate_fixtures.py` | `fa11y_settings.client_settings`, `data/*.json` |
| `generate_tables.py` | `fa11y_settings.client_settings_{catalog,binds,gamepad,turning}` |
| `generate_offsets.py` | `fa11y_settings.client_settings`, `fa11y_settings_catalog` |
| `generate_cloudsync_fixtures.py` | `fortnite_cloud_sync_backend` |

Run them from the repository root, for example:

    python3 kotlin-core/fixtures/generate_tables.py

`generate_cloudsync_fixtures.py` needs a Python with `requests` installed.

Nothing in this folder changes the app. Delete it and the app still builds and runs; only the
fixture generators stop working.
