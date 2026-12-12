# Fortnite endpoint intelligence

A static catalog of Fortnite, Epic and EOS HTTP routes, built from public documentation and public client code. No request is sent to Epic at any point. Every entry names the source repo, file and line.

## Files

| file | what it is |
|---|---|
| `endpoint_catalog.json` | the catalog: 1024 entries (807 HTTP routes + 217 profile operations) |
| `ENDPOINT_CATALOG.md` | the same catalog as a readable document |
| `index.html` | search and filter page; open it in a browser, it reads the JSON next to it |
| `ENDPOINT_STATISTICS.md` | counts, per-source breakdown, coverage and gaps |
| `PRIORITY_ENDPOINTS.md` | what can and cannot be done from outside the game client |
| `CONFLICTS.md` | routes where two sources disagree; both versions recorded |
| `UNKNOWN_ENDPOINTS.md` | entries with thin evidence |
| `LOGIN_REQUIRED_ENDPOINTS.md` | entries that need an account token |
| `NEW_SOURCES_ENDPOINTS.md` | the 258 entries merged from 15 other repositories |
| `FINAL_REPORT.md` | summary of the first build |
| `tools/` | the parsers that build the catalog from the sources |
| `sources.txt` | the public repositories the parsers read |

## How the catalog is built

`tools/parse_repo.py` reads the markdown of LeleDerGrasshalmi/FortniteEndpointsDocumentation. `tools/collect_external.py` reads the other repositories listed in `sources.txt`. `tools/merge_external.py`, `tools/merge_agents.py` and `tools/merge_eos_batch.py` merge the results and keep the ids unique. `tools/build_reports.py` and `tools/build_login_report.py` write the reports.

All parsers are offline: they read local clones and write local files.

## Rebuilding

    git clone --depth 1 https://github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation.git repo
    # clone each URL in sources.txt into sources/<owner>_<name>
    python tools/parse_repo.py
    python tools/collect_external.py
    python tools/merge_external.py
    python tools/merge_agents.py
    python tools/merge_eos_batch.py
    python tools/build_login_report.py

The workflow `.github/workflows/endpoint-catalog.yml` does these steps on the `endpoint-intelligence` branch and commits the generated files back. It runs only on that branch and never touches `main`.

## Scope

Most rows are shared Epic or EOS infrastructure, not Fortnite-only routes. Entries merged from the EOS pass carry `fortniteOnly: false`. Confidence is the source's own rating (`verified: "static"` means the row was read in code, not exercised).

No credentials, tokens or account data are in this folder.
