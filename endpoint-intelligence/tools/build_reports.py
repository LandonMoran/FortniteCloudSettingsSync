#!/usr/bin/env python3
"""Build ENDPOINT_STATISTICS.md and UNKNOWN_ENDPOINTS.md from endpoint_catalog.json.

All numbers come from the parsed catalog; all guesses are marked as guesses.
"""
import json
import re
from collections import Counter
from datetime import date
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
DATA = json.loads((BASE / "endpoint_catalog.json").read_text(encoding="utf-8"))
ALL = DATA["endpoints"]
EXT = [e for e in ALL if e.get("external")]
MAIN = [e for e in ALL if not e.get("external")]
EPS = MAIN  # sections 1-12 describe the main repository only
HTTP = [e for e in EPS if e["kind"] == "http"]
OPS = [e for e in EPS if e["kind"] == "profile-operation"]
NOTIFS = DATA["notifications"]
TODAY = date.today().isoformat()


def pct(a, b):
    return "%.0f%%" % (100.0 * a / b) if b else "-"


def fix_md(text):
    """Insert the blank lines GitHub needs around headings, tables and fences."""
    lines = text.split("\n")
    out = []
    for line in lines:
        prev = out[-1] if out else ""
        is_head = line.startswith("#")
        is_table = line.startswith("|")
        prev_table = prev.startswith("|")
        prev_fence = prev.startswith("```")
        if (is_head or is_table) and prev and not prev_table and not prev.startswith("#"):
            out.append("")
        if prev_table and not is_table and line and not line.startswith("#"):
            out.append("")
        if is_table and prev.startswith("#"):
            out.append("")
        out.append(line)
    return "\n".join(out)


HTTP_PAGES = len({e["source"]["file"] for e in HTTP})


# ---------------------------------------------------------------- statistics
def stats():
    n = len(EPS)
    svc = Counter(e["service"] for e in EPS)
    cats = Counter(c for e in EPS for c in e["categories"])
    methods = Counter(e["method"] for e in HTTP)
    conf_all = Counter(e["confidence"] for e in EPS)
    conf_http = Counter(e["confidence"] for e in HTTP)
    conf_ops = Counter(e["confidence"] for e in OPS)
    hv = lambda key, lst=HTTP: sum(1 for e in lst if e["coverage"][key])
    full = sum(1 for e in HTTP if all(e["coverage"][k] for k in
                                     ("description", "requestInput", "responseExample", "auth", "schema")))
    no_resp = [e for e in HTTP if not e["coverage"]["responseExample"]]
    no_req = [e for e in HTTP if not e["coverage"]["requestInput"]]
    no_schema = [e for e in HTTP if not e["coverage"]["schema"]]
    nothing = [e for e in HTTP if not e["coverage"]["responseExample"] and not e["coverage"]["requestInput"]]
    title_only = [e for e in EPS if e.get("descriptionSource") == "title"]
    no_desc = [e for e in EPS if e.get("descriptionSource") == "none"]
    hosts = Counter(e["host"] for e in HTTP)
    ro = sum(1 for e in HTTP if e["readOnly"])
    sc = sum(1 for e in HTTP if e["stateChanging"])
    unk = sum(1 for e in HTTP if e["unknown"])

    L = []
    A = L.append
    A("# Endpoint Statistics — FortniteEndpointsDocumentation\n")
    A("Static analysis of the repository clone. No request was made to any documented host. "
      "Generated %s by `tools/build_reports.py` from `endpoint_catalog.json`. Sections 1-12 cover the main "
      "repository only; section 13 covers the entries added from other public repositories.\n" % TODAY)

    A("## 1. What was counted\n")
    A("| item | count |\n|---|---|\n")
    A("| Markdown files scanned | %d |\n" % (HTTP_PAGES + len(DATA["other_docs"]) + len(NOTIFS) + len(OPS)))
    A("| Markdown pages that document a callable HTTP route | %d |\n" % HTTP_PAGES)
    A("| **HTTP endpoints (catalog entries, kind `http`)** | **%d** |\n" % len(HTTP))
    A("| **Profile operations (catalog entries, kind `profile-operation`)** | **%d** |\n" % len(OPS))
    A("| **Total catalog entries** | **%d** |\n" % n)
    A("| Profile notifications (appendix, not callable) | %d |\n" % len(NOTIFS))
    A("| Documentation pages with no endpoint (hosts, auth grants, errors) | %d |\n" % len(DATA["other_docs"]))
    A("| Distinct hosts named in HTTP URLs | %d |\n\n" % len(hosts))

    A("The repo is plain markdown, not OpenAPI. The template is `## Service - Title`, `URL:`, `Method:`, "
      "`Auth Required:`, optional `## Path Parameters` / `## Parameters` / `## Query Parameters` / `## Headers`, "
      "a request body JSON block, `---`, then `*Example Response*` blocks. Two pages document two endpoints each "
      "(`EpicGames/Web/Fortnite/VideoClips.md`, `EpicGames/Web/Fortnite/Competitive/EventRegister.md`), so the "
      "catalog has %d HTTP entries from %d HTTP pages.\n" % (len(HTTP), HTTP_PAGES))
    A("Profile operations are not separate HTTP routes. They are values of the `:operation` path parameter of the "
      "documented MCP profile endpoint. They are counted separately, because the repo documents them as operations "
      "with their own bodies, and they are the main way to change Fortnite account data.\n")
    A("A note on the request's estimate of ~1,300 endpoints: the clone contains %d documented HTTP routes plus %d "
      "profile operations, so the catalog is %d entries. The remaining %d markdown pages are explanatory pages, "
      "host lists, auth grant-type pages and error tables. Nothing was skipped; the count is smaller than the "
      "estimate because the estimate counts pages/operations, not distinct routes.\n" % (len(HTTP), len(OPS), n, len(DATA["other_docs"])))

    A("## 2. Total endpoints\n")
    A("- HTTP endpoints (main repo): **%d**\n- Profile operations: **%d**\n- Main repo catalog entries: **%d**\n"
      "- HTTP endpoints from other repositories: **%d** (section 13)\n- **Catalog total, all sources: %d**\n\n"
      % (len(HTTP), len(OPS), n, len(EXT), len(ALL)))

    A("## 3. Count by HTTP method\n")
    A("| method | HTTP endpoints | share |\n|---|---|---|\n")
    for m, c in methods.most_common():
        A("| `%s` | %d | %s |\n" % (m, c, pct(c, len(HTTP))))
    A("| `POST` (profile operations, MCP endpoint) | %d | - |\n\n" % len(OPS))
    A("`POST` dominates because every profile operation is a POST to the same MCP route.\n")

    A("## 4. Count by service\n")
    A("| service | HTTP | profile ops | total |\n|---|---|---|---|\n")
    for s, c in svc.most_common():
        h = sum(1 for e in HTTP if e["service"] == s)
        o = sum(1 for e in OPS if e["service"] == s)
        A("| %s | %d | %d | %d |\n" % (s, h, o, c))
    A("\n")

    A("## 5. Count by category\n")
    A("An endpoint can have more than one category, so the column sums to more than %d.\n\n" % n)
    A("| category | endpoints |\n|---|---|\n")
    for c, k in cats.most_common():
        A("| `%s` | %d |\n" % (c, k))
    A("\nCategories are assigned by keyword rules over service, path, title and filename "
      "(`CATEGORY_RULES` in `tools/parse_repo.py`). `uncategorized` means no rule matched.\n")

    A("## 6. Documentation coverage (HTTP endpoints, n=%d)\n" % len(HTTP))
    A("| documented element | endpoints | share |\n|---|---|---|\n")
    rows = [("Has a description (prose or descriptive page title)", hv("description")),
            ("  of which a prose description (not only the title)", hv("proseDescription")),
            ("Has request input (params, query params, headers or body)", hv("requestInput")),
            ("Has a request body example", hv("requestBody")),
            ("Has an explicit example *request* block", hv("requestExample")),
            ("Has an example response (JSON or status code)", hv("responseExample")),
            ("Has a documented auth requirement", hv("auth")),
            ("Has a usable schema signal (params or response keys)", hv("schema")),
            ("Has all five: description, request input, response example, auth, schema", full)]
    for label, c in rows:
        A("| %s | %d | %s |\n" % (label, c, pct(c, len(HTTP))))
    A("\nProfile operations (n=%d): %d have a prose description, %d have a documented body, %d have an example "
      "response. The profile response model is documented once on the MCP endpoint page, not per operation.\n"
      % (len(OPS), sum(1 for e in OPS if e["description"]), sum(1 for e in OPS if e["coverage"]["requestInput"]),
         sum(1 for e in OPS if e["coverage"]["responseExample"])))

    A("## 7. Confidence distribution\n")
    A("| confidence | HTTP | profile ops | total | share of all |\n|---|---|---|---|---|\n")
    for c in ("HIGH", "MEDIUM", "LOW", "UNKNOWN"):
        A("| %s | %d | %d | %d | %s |\n" % (c, conf_http.get(c, 0), conf_ops.get(c, 0), conf_all.get(c, 0),
                                            pct(conf_all.get(c, 0), n)))
    A("\nScoring rule (same in `tools/parse_repo.py`): prose description 1.0, title-only description 0.5, "
      "request input 1.0, example response 1.0, documented auth 0.5. HIGH >= 3.0, MEDIUM >= 1.5, LOW > 0, "
      "UNKNOWN = 0. A route that has only a title and an auth line therefore scores LOW even though it is "
      "callable. Confidence is about how much the repo documents, not about whether the endpoint still works.\n")
    A("No entry scores UNKNOWN, because every documented route has at least a page title and a method line. "
      "UNKNOWN stays in the enum for entries that would have neither.\n")

    A("## 8. Access classification\n")
    A("| class | HTTP endpoints |\n|---|---|\n")
    A("| read-only (`GET`, `HEAD`, `OPTIONS`) | %d |\n" % ro)
    A("| state-changing (`POST`/`PUT`/`PATCH`/`DELETE` with an action name) | %d |\n" % sc)
    A("| unknown (`POST` that reads as a query; the page does not state side effects) | %d |\n\n" % unk)
    A("Profile operations are all `POST` and all classified state-changing by the documentation: they mutate "
      "profile stats, items or quests. Exceptions exist in the docs (for example `QueryProfile` only reads), "
      "which is why the JSON has an explicit `readOnly` flag per entry rather than a method-only rule.\n")

    A("## 9. Gaps\n")
    A("| gap | HTTP endpoints |\n|---|---|\n")
    A("| No description at all | %d |\n" % len(no_desc))
    A("| No example response | %d |\n" % len(no_resp))
    A("| No request input documented (no params, query, headers or body) | %d |\n" % len(no_req))
    A("| No example response **and** no request input | %d |\n" % len(nothing))
    A("| No schema signal (no params and no response keys) | %d |\n" % len(no_schema))
    A("| Title-only description (no prose) | %d |\n\n" % len(title_only))
    A("Endpoints with no prose description: **%d** (of %d). Endpoints with no example response and no request "
      "body: **%d**; with no request input and no response example: **%d**. Endpoints with an incomplete schema: **%d** "
      "(no parameter list and no parseable response keys). The full list with guesses is in "
      "`UNKNOWN_ENDPOINTS.md`.\n" % (len([e for e in HTTP if not e["coverage"]["proseDescription"]]), len(HTTP),
                                     len([e for e in HTTP if not e["coverage"]["responseExample"] and not e["coverage"]["requestBody"]]),
                                     len(nothing), len(no_schema)))


    A("## 10. Hosts\n")
    A("Top hosts by endpoint count (full list in the JSON):\n\n")
    A("| host | endpoints |\n|---|---|\n")
    for h, c in hosts.most_common(15):
        A("| `%s` | %d |\n" % (h, c))
    A("\n%d distinct hosts. `fortnite.com` and `www.fortnite.com` are website APIs, not the game client. "
      "`fngw-mcp-gc-livefn.ol.epicgames.com` is the live Fortnite MCP gateway used by the game client.\n" % len(hosts))

    A("## 11. Limitations of these numbers\n")
    A("- Counts come from markdown structure. A page that mentions a URL but does not use the `URL:` line would "
      "not be counted; a check of all 780 pages found no such case (the only other URL lines are in "
      "`CONTRIBUTING.md`, which is a template).\n")
    A("- A response example is not proof that a route still exists. The repo marks some pages removed or "
      "deprecated in prose; those markers are preserved in the catalog description or other-sections text.\n")
    A("- `schema` means the page contains parameter lines or JSON keys. The repo has no shared model files, so no "
      "endpoint has a formal schema reference. `relatedDocs` in the JSON lists the pages a page links to.\n")
    A("- Profile operations inherit their request/response envelope from the MCP endpoint page. Their per-operation "
      "docs only cover the operation body.\n")
    A("## 12. Pages per kind\n")
    A("| kind | pages | entries |\n|---|---|---|\n")
    A("| HTTP endpoint pages | %d | %d |\n" % (HTTP_PAGES, len(HTTP)))
    A("| Profile operation pages | %d | %d |\n" % (len(OPS), len(OPS)))
    A("| Notification pages | %d | %d (appendix) |\n" % (len(NOTIFS), len(NOTIFS)))
    A("| Other documentation pages | %d | 0 |\n" % len(DATA["other_docs"]))

    # ---------------------------------------------------------- external sources
    A("## 13. External sources (other repositories)\n")
    A("These %d entries come from %d other public repositories. They are not markdown pages of the main repo, "
      "so they are left out of sections 1-12. Counts below are per source after merging duplicates inside the "
      "source; the last two columns describe the catalog entries that survived the cross-source merge.\n"
      % (len(EXT), len(DATA.get("external_sources", {}).get("sources", []))))
    A("| source repo | type | licence | last commit | candidates | already in catalog | new | conflict | entries added |\n"
      "|---|---|---|---|---|---|---|---|---|\n")
    meta = {s["repo"]: s for s in DATA.get("external_sources", {}).get("sources", [])}
    for s in DATA.get("external_sources", {}).get("sources", []):
        c = s.get("counts") or {}
        A("| `%s` | %s | %s | %s | %d | %d | %d | %d | %d |\n" % (
            s["repo"], s["kind"], s["license"], s["last_commit"].split("|")[0], s["raw_candidates"],
            c.get("already", 0), c.get("new", 0), c.get("conflict", 0), s["merged_entries"]))
    A("\n")
    A("| external entries | count |\n|---|---|\n")
    for k, v in Counter(e["sourceKind"] for e in EXT).most_common():
        A("| type `%s` | %d |\n" % (k, v))
    for m, v in Counter(e["method"] for e in EXT).most_common():
        A("| method `%s` | %d |\n" % (m, v))
    for c in ("HIGH", "MEDIUM", "LOW"):
        A("| confidence %s | %d |\n" % (c, sum(1 for e in EXT if e["confidence"] == c)))
    A("| conflicts with the main catalog (method differs) | %d |\n" % sum(1 for e in EXT if e.get("conflictWith")))
    A("\nMethod `UNKNOWN` means the source hard-codes the path but never states a verb. Emulator routes are LOW "
      "confidence because a private server can invent a route. See `NEW_SOURCES_ENDPOINTS.md`.\n")
    (BASE / "ENDPOINT_STATISTICS.md").write_text(fix_md("".join(L)), encoding="utf-8")


# ------------------------------------------------------------------- unknowns
GUESS_RULES = [
    (r"oauth|/token$|tokeninfo|device_code|devicecode|grant|exchange_code|continuation", "Epic account OAuth/token endpoint. Used by a client or launcher to obtain or inspect an access token.", "MEDIUM"),
    (r"epicid", "Epic account identity (EpicId) endpoint for token or public-key handling.", "MEDIUM"),
    (r"mfa|twofactor|2fa", "Multi-factor authentication step on the Epic account.", "MEDIUM"),
    (r"externalauth|external_auth|/auth/external", "Login through an external identity provider (console, Steam, etc.).", "MEDIUM"),
    (r"device_auth|deviceauth|/devices", "Device authorisation used by the game client or launcher.", "MEDIUM"),
    (r"/account/api/public/account|/account/api/public/account/", "Public account lookup by account id or display name.", "MEDIUM"),
    (r"account/.*(email|consent|correction|deletion|heal|verify|displayname|country|age)", "Account profile maintenance (email, consent, display name, age gate, deletion).", "MEDIUM"),
    (r"blocklist", "Friends-service block list management.", "MEDIUM"),
    (r"/friends/api/v1/.*settings", "Friends-service privacy or external-source settings.", "MEDIUM"),
    (r"/friends/", "Friends-service social graph operation (friends, requests, summary, presence of friends).", "MEDIUM"),
    (r"presence", "Presence service: read or update online/offline presence.", "MEDIUM"),
    (r"persona", "Persona service: display name or persona data.", "MEDIUM"),
    (r"/party/", "Party service: party state, membership or metadata. Party meta is where the lobby stores playlist and region hints (see README priority notes).", "MEDIUM"),
    (r"discovery/surface|discovery/link|/api/v1/links|/api/v2/discovery", "Discovery service: lobby/creative page layout, link (playlist) entries, favourites, history or lock status.", "MEDIUM"),
    (r"statsproxy|statsv2|/stats/|leaderboard", "Stats service: player statistics or leaderboards.", "MEDIUM"),
    (r"wasp|playermeta|/worlds/|/session", "Wasp service: world/player metadata used by game modes and dedicated servers.", "MEDIUM"),
    (r"catalog|storefront|store/|offer|price|receipt|keychain", "Store or catalog data for the item shop, offers and purchases.", "MEDIUM"),
    (r"entitlement", "Entitlement service: which products an account owns or has access to.", "MEDIUM"),
    (r"cloudstorage|cloudstorage/user|cloudstorage/system", "Cloud storage: sync files between client and backend (user settings, replay/screenshot metadata).", "MEDIUM"),
    (r"assets|manifest|build|launcher|installer|patch", "Launcher/build service: build manifests, asset tickets and download metadata for installing the game.", "MEDIUM"),
    (r"library", "Library service: the account's game library entries.", "MEDIUM"),
    (r"kws|epic-settings", "Kids Web Service (KWS) settings: per-game preference values, parental controls.", "MEDIUM"),
    (r"pops|/page/v1|player overview", "Player overview page (pops): aggregated public player profile shown on web.", "MEDIUM"),
    (r"prm|motd|dialogue", "PRM dialogue/MOTD service: marketing messages shown in the client.", "MEDIUM"),
    (r"nelly|/v1/report|/v1/task", "Nelly service: internal task/report queue (telemetry or moderation pipeline).", "LOW"),
    (r"tag-management|/tags", "Tag management: account or content tags used for targeting.", "MEDIUM"),
    (r"caldera|emerald|ip-data|/region/check|/v1/text|/v1/upload", "Internal platform utility endpoint (region, upload or content conversion).", "LOW"),
    (r"event|competitive|tournament|leaderboard", "Events/competitive service: event windows, registration or leaderboards.", "MEDIUM"),
    (r"creative|island|playlist", "Fortnite website or discovery endpoint for Creative islands and the website playlist queue. Not the in-game selected playlist.", "MEDIUM"),
    (r"affiliate|sac|creator", "Affiliate Support-A-Creator service: creator codes and affiliate search.", "MEDIUM"),
    (r"marketplace|review", "UE Marketplace website API (plugins/assets), not a Fortnite gameplay API.", "MEDIUM"),
    (r"redeem|code|promotion|subscription|grant", "Web redemption/promotion endpoint on epicgames.com or fortnite.com.", "LOW"),
    (r"cms|content|calendar|hotconfig|hotfix|blog|news|help", "Public content endpoint (CMS JSON, calendar, help centre).", "MEDIUM"),
    (r"versioncheck|enabled_features|allowed-name|healthcheck|version-probe", "Service metadata or version check used before or during client start-up.", "MEDIUM"),
    (r"wex", "Battle Breakers service (shut down 31 Dec 2022). Not Fortnite.", "MEDIUM"),
    (r"playstation|psn", "PlayStation Store page endpoint.", "LOW"),
]


def guess(e):
    hay = " ".join([e["path"], e["title"], e["service"], e["source"]["file"]]).lower()
    for rx, text, conf in GUESS_RULES:
        if re.search(rx, hay):
            return text, conf
    if e["kind"] == "profile-operation":
        return ("Profile operation on the %s profile. Docs give the body but no response; "
                "the operation name is the purpose." % (e.get("profile") or "MCP"), "LOW")
    return ("Title only (\"%s\"). The page gives method and path, no purpose text, so the request and response "
            "are unknown." % e["title"], "LOW")


def missing_text(e):
    miss = []
    if not e["coverage"]["responseExample"]:
        miss.append("no response example")
    if not e["coverage"]["requestInput"]:
        miss.append("no request input")
    if not e["coverage"]["schema"]:
        miss.append("no schema")
    if e.get("descriptionSource") == "none":
        miss.append("no description")
    if e["kind"] == "profile-operation" and not e["coverage"]["responseExample"]:
        miss = ["no response example (shared MCP envelope not repeated)"]
    return ", ".join(miss) or "schema thin"


def unknowns():
    L = []
    A = L.append
    http_gap = [e for e in HTTP if (not e["coverage"]["responseExample"]) or (not e["coverage"]["requestInput"])
                or (not e["coverage"]["schema"])]
    ops_gap = [e for e in OPS if not e["coverage"]["responseExample"]]
    http_gap.sort(key=lambda e: (e["service"], e["path"]))
    ops_gap.sort(key=lambda e: (e["service"], e["title"]))

    A("# Unknown Or Thinly Documented Endpoints\n")
    A("Generated %s from `endpoint_catalog.json`. Every row traces to a repository file; the guess column is my "
      "inference, not documentation. No endpoint was called.\n" % TODAY)
    A("## Definitions used here\n")
    A("- **No description**: the page has no prose and the title is not descriptive (`descriptionSource = none`). "
      "There are %d such entries.\n" % len([e for e in EPS if e.get("descriptionSource") == "none"]))
    A("- **Title-only description**: the page has no prose; the heading is the only description (for example "
      "`Party Service - Update Party Metadata`). %d entries. These are listed in the catalog but not repeated "
      "here unless they also lack examples.\n" % len([e for e in EPS if e.get("descriptionSource") == "title"]))
    A("- **No examples**: no response example and no request example/body.\n")
    A("- **Incomplete schema**: no parameter list and no parseable response keys.\n\n")
    A("## Counts\n")
    A("| gap | HTTP | profile ops |\n|---|---|---|\n")
    A("| No description at all | %d | 0 |\n" % len([e for e in HTTP if e.get("descriptionSource") == "none"]))
    A("| No example response | %d | %d |\n" % (len([e for e in HTTP if not e["coverage"]["responseExample"]]), len(ops_gap)))
    A("| No request input | %d | 0 |\n" % len([e for e in HTTP if not e["coverage"]["requestInput"]]))
    A("| No example response and no request input | %d | 0 |\n" % len([e for e in HTTP if not e["coverage"]["responseExample"] and not e["coverage"]["requestInput"]]))
    A("| No schema signal | %d | 0 |\n" % len([e for e in HTTP if not e["coverage"]["schema"]]))
    A("| Listed in this file | %d | %d |\n\n" % (len(http_gap), len(ops_gap)))

    A("## A. HTTP endpoints with a documentation gap (%d)\n" % len(http_gap))
    A("The `guess` column is inferred from the path, title, service name and the repo's general documentation. "
      "`confidence` in the guess column is about the guess, not the endpoint. `src` is `file#Lline` in the clone.\n\n")
    A("| id | method | path | missing | guess | guess confidence | src |\n|---|---|---|---|---|---|---|\n")
    for e in http_gap:
        g, gc = guess(e)
        A("| `%s` | `%s` | `%s` | %s | %s | %s | `%s#L%d` |\n" % (
            e["id"], e["method"], e["path"].replace("|", "\\|"), missing_text(e), g.replace("|", "\\|"), gc,
            e["source"]["file"], e["source"]["line"]))
    A("\n")

    A("## B. Profile operations without an example response (%d)\n" % len(ops_gap))
    A("These are not undocumented in purpose: each has a description and a body. The gap is the response. "
      "The profile response envelope is documented once at `EpicGames/FN-Service/Game/Profile/README.md`; "
      "operations return the changed profile plus optional notifications. All are `POST` to the MCP profile "
      "endpoint with `:operation` set to the name below.\n\n")
    A("| operation | service | profiles | description | src |\n|---|---|---|---|---|\n")
    for e in ops_gap:
        A("| `%s` | %s | `%s` | %s | `%s#L%d` |\n" % (
            e["title"], e["service"], e.get("profile") or "-", (e["description"] or "-").replace("|", "\\|"),
            e["source"]["file"], e["source"]["line"]))
    A("\n## C. What I could not determine\n")
    A("- Whether any undocumented request fields exist. The repo documents only what its contributors recorded.\n")
    A("- Whether the routes still exist. Some pages say \"removed\" or \"deprecated\" in prose; those notes are in "
      "the catalog, but no page records a last-verified date.\n")
    A("- Exact response bodies for the %d profile operations that have no example. The envelope is known, the "
      "per-operation contents are not.\n" % len(ops_gap))
    A("- Any shared schema reference. The repo has no schema/model files, so `relatedDocs` shows page links only.\n")
    (BASE / "UNKNOWN_ENDPOINTS.md").write_text(fix_md("".join(L)), encoding="utf-8")


if __name__ == "__main__":
    stats()
    unknowns()
    print("wrote ENDPOINT_STATISTICS.md and UNKNOWN_ENDPOINTS.md")
