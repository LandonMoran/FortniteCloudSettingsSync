# fa11y_settings — where these files come from

These files are a copy of FA11y's settings code, so the app edits Fortnite's
`ClientSettings.Sav` with the same code the desktop tool uses:

| Here | In FA11y |
| --- | --- |
| `client_settings.py` | `lib/utilities/client_settings.py` — reads and writes the file |
| `client_settings_catalog.py` | `lib/utilities/client_settings_catalog.py` — Fortnite's tabs, sections, names |
| `client_settings_binds.py` | `lib/utilities/client_settings_binds.py` — keybinds and mouse sensitivity |
| `client_settings_gamepad.py` | `lib/utilities/client_settings_gamepad.py` — controller look options and binds |
| `client_settings_turning.py` | `lib/utilities/client_settings_turning.py` — turn keys |
| `../data/client_settings_schema_4230.json` | `lib/data/client_settings_schema_4230.json` — setting types, from the game files |
| `../data/client_settings_defaults.json` | `lib/data/client_settings_defaults.json` — the game's defaults |

Source: https://github.com/LandonMoran/FA11y (upstream: GreenBeanGravy/FA11y),
branch `main`, copied after the `overhaul` merge (FA11y 19.0.0-beta.7).

The only change is the import lines: `lib.utilities.X` becomes `fa11y_settings.X`.
`fortnite_settings_backend.py` (one level up) is the new glue between these modules
and the Kotlin app.

When FA11y's settings code changes, copy these files again and re-apply the import
change.

FA11y is licensed under the GNU AGPL-3.0. These files stay under that licence, so
the app as a whole must follow it too.
