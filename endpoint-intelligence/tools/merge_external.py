#!/usr/bin/env python3
"""Merge external-source endpoint candidates into the catalog and write NEW_SOURCES_ENDPOINTS.md.

Reads data/external_candidates.json (from tools/collect_external.py) and endpoint_catalog.json.
Appends only; existing entries are never modified.
"""
import hashlib
import json
import re
import subprocess
import sys
from collections import Counter, OrderedDict
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE / "tools"))
import parse_repo as P
import collect_external as C

MAIN_REPO = "LeleDerGrasshalmi/FortniteEndpointsDocumentation"

CONFLICT_NOTES = {
    ("POST", "/id/api/redirect"): (
        "The main repo documents a GET redirect on `/id/api/redirect`; EpicResearch shows a POST to the same path "
        "as the step where the authorization code is exchanged. These are probably two different steps that share "
        "a path, not a rename. The main repo page carries request/response detail, so it looks the better source "
        "for the GET form; the EpicResearch note is the only evidence for the POST form."),
    ("GET", "/party/api/v1/Fortnite/parties/:var"): (
        "rebootpy calls GET on the party path; the main repo documents PATCH on the same path. A party read and a "
        "party update normally share the path, so the catalog is probably incomplete rather than wrong. rebootpy's "
        "last commit (2026-09) is much newer than the main repo snapshot, and the call is in live client code, so "
        "the GET form looks current."),
    ("GET", "/friends/api/public/blocklist/:var/:var"): (
        "The gist (2019) issues GET on a single blocklist entry. The main repo documents POST and DELETE on the same "
        "shape. A GET is plausible, but the gist has no request or response body and is older than the catalog page, "
        "so the catalog looks better supported."),
    ("PUT", "/friends/api/v1/:var/settings"): (
        "The gist (2019) uses PUT; the main repo documents GET and PATCH with a body. Epic's friends settings call "
        "is normally a PATCH with the changed keys, so the catalog version looks newer and better evidenced; PUT is "
        "probably a legacy or guessed form."),
    ("GET", "/api/v1/events/:var/:var/:var/history"): (
        "The gist issues GET for event history; the main repo documents POST with a query body. The catalog page has "
        "a documented body, and the events service uses POST for history queries, so the gist method looks wrong or "
        "out of date."),
    ("POST", "/account/api/oauth/exchange"): (
        "Neodyme accepts POST on the exchange path, but Epic's documented exchange is a GET with `exchangeCode` in the "
        "query. The emulator adds POST for its own client. The main repo form looks correct; the emulator form is a "
        "local convenience and should not be used against Epic."),
    ("GET", "/fortnite/api/storeaccess/v1/request_access/:var"): (
        "FortServer answers GET on request_access; the main repo documents POST. Requesting store access creates a "
        "grant, so POST is the expected verb. The FortServer route looks like a shortcut added for its launcher."),
}

SCOPE = {
    "MixV2/EpicResearch": "Fortnite + general Epic",
    "dippyshere/battle-breakers-documentation": "Battle Breakers and Epic account, not Fortnite",
    "fnbrjs/fnbr.js": "Fortnite-specific",
    "xMistt/rebootpy": "Fortnite-specific (some Epic account and EOS)",
    "Squiddleton/Epic": "Fortnite-specific",
    "legendary-gl/legendary": "Epic Games Store and launcher, not Fortnite",
    "AchetaGames/egs-api-rs": "Epic Games Store and account, not Fortnite",
    "jryd/fortnite": "Fortnite-specific",
    "RobertoGraham/fortnite-2": "Fortnite-specific",
    "gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd": "Fortnite-specific",
    "Lawin0129/LawinServerV2": "Fortnite private server",
    "Project-Reload/Reload-Backend": "Fortnite private server",
    "Aorux01/Neodyme": "Fortnite private server",
    "zinx28/FortServer": "Fortnite private server",
    "WorkingRobot/EGL3": "Epic launcher, with Fortnite web paths",
}

NOTE_RULES = [
    (("/id/api/redirect",), CONFLICT_NOTES[("POST", "/id/api/redirect")]),
    (("/parties/",), CONFLICT_NOTES[("GET", "/party/api/v1/Fortnite/parties/:var")]),
    (("/events/", "/history"), CONFLICT_NOTES[("GET", "/api/v1/events/:var/:var/:var/history")]),
    (("/blocklist/",), CONFLICT_NOTES[("GET", "/friends/api/public/blocklist/:var/:var")]),
    (("/friends/", "settings"), CONFLICT_NOTES[("PUT", "/friends/api/v1/:var/settings")]),
    (("/oauth/exchange",), CONFLICT_NOTES[("POST", "/account/api/oauth/exchange")]),
    (("request_access",), CONFLICT_NOTES[("GET", "/fortnite/api/storeaccess/v1/request_access/:var")]),
]

GENERIC_PURPOSE = {
    "documented url", "operation request", "url literal in client code", "path literal in client code",
    "documented request line", "list of mcps", "request builder call", "url only", "catalog items",
}


def sha(s):
    return hashlib.sha1(s.encode("utf-8")).hexdigest()[:8]


def slug(s):
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def read_head(file_rel):
    try:
        return (BASE / file_rel).read_text(encoding="utf-8", errors="replace")
    except OSError:
        return ""


def entry_md(e, with_repo=True):
    cats = ", ".join("`%s`" % c for c in e["categories"])
    access = "read-only" if e["readOnly"] else ("state-changing" if e["stateChanging"] else "unknown")
    L = []
    A = L.append
    A("### `%s` %s\n" % (e["method"], e["path"]))
    A("| field | value |")
    A("|---|---|")
    A("| id | `%s` |" % e["id"])
    A("| title | %s |" % e["title"].replace("|", "\\|"))
    A("| service | %s |" % e["service"])
    A("| method | `%s` |" % e["method"])
    A("| URL | `%s` |" % e["url"])
    A("| host | `%s` |" % (e["host"] or "not stated"))
    A("| categories | %s |" % cats)
    A("| access | %s |" % access)
    A("| confidence | **%s** |" % e["confidence"])
    A("| auth | Not stated by this source; `authRequired` defaults to true |")
    A("| source | `%s#L%s` |" % (e["source"]["file"], e["source"]["line"]))
    if with_repo:
        A("| source repo | `%s` (%s) |" % (e["source"]["repo"], e["sourceKind"]))
    A("| kind | `http` |")
    A("")
    A("**Description:** %s _(from the source %s)_\n" % (
        e["description"] or "_not stated_",
        "heading" if e["sourceKind"] == "docs" else "comment or call context"))
    if e["pathParams"]:
        A("**Path parameters:**\n")
        for p in e["pathParams"]:
            A("- `%s`" % p["name"])
        A("")
    if e.get("alsoIn"):
        A("**Also in:** " + ", ".join("`%s`" % a["repo"] for a in e["alsoIn"]) + "\n")
    if e.get("conflictWith"):
        A("**Conflict:** the main catalog documents %s on this path. See the Conflicts section." % ", ".join(
            "`%s`" % x for x in e["conflictWith"]) + "\n")
    A("**Evidence:** %s\n" % e["evidence"])
    A("---\n")
    return "\n".join(L)


def main():
    data = json.loads((BASE / "endpoint_catalog.json").read_text(encoding="utf-8"))
    # idempotent: drop a previous merge before adding the current candidate set
    if any(e.get("external") for e in data["endpoints"]):
        data["endpoints"] = [e for e in data["endpoints"] if not e.get("external")]
        data.pop("external_sources", None)
        data["counts"]["http_endpoints"] = sum(1 for e in data["endpoints"] if e["kind"] == "http")
        data["counts"]["catalog_total"] = len(data["endpoints"])
    ext = json.loads((BASE / "data" / "external_candidates.json").read_text(encoding="utf-8"))
    existing_ids = {e["id"] for e in data["endpoints"]}
    cands = ext["candidates"]

    try:
        main_commit = subprocess.run(["git", "-C", str(BASE / "repo"), "log", "-1", "--format=%ad", "--date=short"],
                                     capture_output=True, text=True).stdout.strip()
    except OSError:
        main_commit = "unknown"

    src_by_repo = {s["repo"]: s for s in ext["sources"]}
    entries = []
    for c in cands:
        method = c["method"]
        path = c["path"]
        svc = c["service"]
        purpose = c["purpose"].strip()
        if purpose.lower() in GENERIC_PURPOSE:
            purpose = C.purpose_from_path(path)
        title = "%s - %s" % (svc, purpose if purpose else method + " " + path)
        title = title[:120]
        host = c["host"]
        url = ("https://" + host + path) if host else path

        if method in ("GET", "HEAD"):
            ro, sc, unk = True, False, False
        elif method in ("PUT", "PATCH", "DELETE"):
            ro, sc, unk = False, True, False
        elif method == "POST":
            ro, sc, unk, _ = P.detect_read_state(method, path, title)
        else:
            ro, sc, unk = False, False, True

        text = read_head(c["source"]["file"])
        has_example = ("Example Response" in text or "Example response" in text or "\n## Response" in text)
        if method == "UNKNOWN" or c["kind"] == "emulator":
            conf = "LOW"
        elif c["kind"] == "docs":
            conf = "HIGH" if has_example else "MEDIUM"
        else:
            conf = "MEDIUM"
        if "unsure" in (c.get("confidence_note", "") + text[:400]).lower() and c["kind"] != "docs":
            conf = "LOW"

        kind_note = {
            "docs": "Documented in",
            "library": "Hard-coded in",
            "gist": "Hard-coded in",
            "emulator": "Implemented by",
        }[c["kind"]]
        evidence = "%s %s at %s line %d (%s)." % (
            kind_note, c["source"]["repo"], c["source"]["file"], c["source"]["line"], c["confidence_note"])
        if c["kind"] == "emulator":
            evidence += (" Private-server backend route: it may be reconstructed or invented. Treat it as a lead, "
                         "not as proof that Epic serves it.")
        elif c["kind"] == "library":
            evidence += " Client code shows the route the client calls, not Epic's response contract."
        elif c["kind"] == "gist":
            evidence += " Gist code, no prose; method comes from the annotation."
        if method == "UNKNOWN":
            evidence += " The source does not state a method, so the method is recorded as UNKNOWN."
        if c["status"] == "conflict-method":
            evidence += " Method differs from the main catalog entry for this path."

        repo_slug = c["source"]["repo"].split("/")[-1]
        if c["source"]["repo"].startswith("gist:"):
            repo_slug = "gist-psychopast"
        eid = "ext-%s-%s" % (slug(repo_slug)[:24], sha(method + " " + c["norm"].lower()))
        while eid in existing_ids:
            eid += "x"
        existing_ids.add(eid)

        params = []
        for seg in path.split("/"):
            if seg.startswith(":") and len(seg) > 1:
                name = seg[1:]
                params.append({"name": name, "description": "Value from the source path."})

        e = OrderedDict([
            ("id", eid),
            ("kind", "http"),
            ("title", title),
            ("service", svc),
            ("method", method),
            ("url", url),
            ("host", host or ""),
            ("path", path),
            ("categories", P.category_list(svc, path, title, Path(c["source"]["file"]).name)),
            ("readOnly", ro),
            ("stateChanging", sc),
            ("unknown", unk),
            ("confidence", conf),
            ("evidence", evidence),
            ("source", {"file": c["source"]["file"], "line": c["source"]["line"], "repo": c["source"]["repo"]}),
            ("description", purpose),
            ("descriptionSource", "source-heading" if c["kind"] == "docs" else "code-context"),
            ("auth", {"required": True, "documented": False,
                      "text": "Not stated by this source; authRequired defaults to true."}),
            ("authRequired", True),
            ("pathParams", params),
            ("queryParams", []),
            ("parameters", []),
            ("headers", []),
            ("requestBody", None),
            ("requestExample", None),
            ("responses", []),
            ("responseShape", []),
            ("responseNotes", []),
            ("otherSections", []),
            ("relatedDocs", []),
            ("schemaReference", "No schema in this source."),
            ("coverage", {"description": bool(purpose), "proseDescription": False, "requestInput": False,
                          "requestBody": False, "requestExample": False, "responseExample": has_example
                          if c["kind"] == "docs" else False, "auth": False, "schema": False}),
            ("functionality", ""),
            ("external", True),
            ("sourceKind", c["kind"]),
            ("alsoIn", c.get("also_in", [])),
        ])
        if c["status"] == "conflict-method":
            e["conflictWith"] = ["%s %s" % (x["method"], x["path"]) for x in c["existing"]]
            e["conflictEntryIds"] = [x["id"] for x in c["existing"]]
        entries.append(e)

    # group by repo for the documents, keep the source order
    order = [s["repo"] for s in ext["sources"]]
    entries.sort(key=lambda e: (order.index(e["source"]["repo"]), e["service"], e["path"]))

    # ---- write JSON
    data["endpoints"].extend(entries)
    data["counts"]["http_endpoints"] = sum(1 for e in data["endpoints"] if e["kind"] == "http")
    data["counts"]["catalog_total"] = len(data["endpoints"])
    per_source = []
    for s in ext["sources"]:
        got = [e for e in entries if e["source"]["repo"] == s["repo"]]
        per_source.append({**{k: s[k] for k in ("repo", "kind", "license", "last_commit", "what", "raw_candidates",
                                                "unique_candidates", "counts", "url")},
                           "merged_entries": len(got)})
    data["external_sources"] = {
        "note": "Entries appended from other public repositories. Method and path are as the source states them. "
                "Server-emulator routes are LOW confidence and may not exist on Epic's services.",
        "main_repo_commit": main_commit,
        "candidate_routes": ext["stats"],
        "sources": per_source,
    }
    tmp = BASE / "endpoint_catalog.json.tmp"
    tmp.write_text(json.dumps(data, indent=1, ensure_ascii=False), encoding="utf-8")
    json.loads(tmp.read_text(encoding="utf-8"))
    tmp.replace(BASE / "endpoint_catalog.json")

    # ---- append to ENDPOINT_CATALOG.md
    cat = BASE / "ENDPOINT_CATALOG.md"
    text = cat.read_text(encoding="utf-8")
    if "## External sources (other repositories)" in text:
        print("ENDPOINT_CATALOG.md already has the external section; not appending again")
    text = text.replace("`http` = a documented HTTP route (486).",
                        "`http` = a documented HTTP route (%d in the main repo, plus %d from other repositories in "
                        "the last section)." % (data["counts"]["http_endpoints"] - len(entries), len(entries)))
    text = text.replace("- [Wex Service](#wex-service) — 83 entries",
                        "- [Wex Service](#wex-service) — 83 entries\n- [External sources (other repositories)]"
                        "(#external-sources-other-repositories) — %d entries" % len(entries))
    chunk = ["\n---\n\n## External sources (other repositories)\n",
             "These %d entries come from %d other public repositories (see `NEW_SOURCES_ENDPOINTS.md` for the source "
             "table, the conflicts and the shortlist). Paths are normalised the same way as the rest of the catalog: "
             "`:param` and `{param}` stay as parameters, ids become `:var` in the matching key but the display path "
             "keeps the source form. `authRequired` defaults to true because these sources do not state auth. "
             "Server-emulator entries are LOW confidence: a private server can invent a route.\n"
             % (len(entries), len(per_source))]
    cur = None
    for e in entries:
        if e["source"]["repo"] != cur:
            cur = e["source"]["repo"]
            s = src_by_repo[cur]
            chunk.append("\n### %s\n" % cur)
            chunk.append("_%s_ License: %s. Last commit: %s. %d entries added.\n" % (
                s["what"], s["license"], s["last_commit"].split("|")[0], s["merged_entries"] if "merged_entries" in s else
                sum(1 for x in entries if x["source"]["repo"] == cur)))
        chunk.append(entry_md(e))
    cat.write_text(text, encoding="utf-8")
    if "## External sources (other repositories)" not in text:
        with cat.open("a", encoding="utf-8") as f:
            f.write("\n".join(chunk))

    # ---- NEW_SOURCES_ENDPOINTS.md
    total_unique = len(entries)
    st = ext["stats"]
    L = []
    A = L.append
    A("# New Endpoints From Other Public Repositories\n")
    A("Static analysis only. Every route below was read from a local clone of a public repository. No account was "
      "used, no request was sent to Epic or to any documented host, and no cloned repository was edited. "
      "Main catalog: %d entries (last commit %s).\n" % (data["counts"]["catalog_total"] - total_unique,
                                                       main_commit))
    A("## Summary\n")
    A("| number | value |\n|---|---|\n")
    A("| Sources read | %d |\n" % len(per_source))
    A("| Candidate routes pulled from those sources (raw matches) | %d |\n" % sum(s["raw_candidates"] for s in per_source))
    A("| Unique candidates after removing repeats inside a source | %d |\n" % sum(s["unique_candidates"] for s in per_source))
    A("| Candidate routes already in the catalog (same method and path) | %d |\n" % st.get("already", 0))
    A("| Candidate routes that are new | %d |\n" % st.get("new", 0))
    A("| Candidate routes that conflict (same path, different method) | %d |\n" % st.get("conflict", 0))
    A("| Distinct new entries after merging duplicates across sources | **%d** |\n" % total_unique)
    A("| Final catalog size | **%d** |\n" % data["counts"]["catalog_total"])
    A("")
    A("Matching rule: lowercase path, `:param`/`{param}` -> `:var`, GUID/hex/number segments -> `:var`, query "
      "string ignored. A route counts as already present when the same method and path exist in the catalog. It "
      "counts as a conflict when the path exists with a different method; both versions are kept and listed below.\n")

    A("## Sources\n")
    A("| repo | what it is | licence | last commit | scope | new | already | conflict |\n"
      "|---|---|---|---|---|---|---|---|\n")
    for s in per_source:
        cnt = s.get("counts", {})
        scope = SCOPE.get(s["repo"], {"docs": "Fortnite/EOS docs", "library": "Fortnite or EGS client",
                                              "gist": "Fortnite client", "emulator": "Fortnite server emulator"}[s["kind"]])
        A("| [`%s`](%s) | %s | %s | %s | %s | %d | %d | %d |\n" % (
            s["repo"], s["url"], s["what"].replace("|", "\\|"), s["license"], s["last_commit"].split("|")[0],
            scope, cnt.get("new", 0), cnt.get("already", 0), cnt.get("conflict", 0)))
    A("")
    A("`api-evangelist/epic-games` was checked and dropped: the repository now contains only a README, no "
      "`apis.yml` and no endpoint list. `Paperego68/FortniteEndpointsDocumentation` is a mirror of the main repo and "
      "was not counted as a separate source. `Terbau/fortnitepy` is the archived upstream of rebootpy; its routes "
      "are in rebootpy, so only rebootpy is counted.\n")

    A("## Which sources added the most\n")
    ranked = sorted(per_source, key=lambda s: -s.get("merged_entries", 0))
    A("| rank | repo | distinct new entries | why it is useful |\n|---|---|---|---|\n")
    for i, s in enumerate(ranked[:6], 1):
        A("| %d | `%s` | %d | %s |\n" % (i, s["repo"], s.get("merged_entries", 0), s["what"]))
    A("")
    A("The emulator backends add the largest number of routes, but they are the weakest evidence: a private server "
      "can invent a path or accept a method Epic does not. The client libraries (fnbr.js, rebootpy, legendary, "
      "egs-api-rs) are fewer routes but better evidence, because each one is a call the client actually makes. The "
      "docs sources (EpicResearch, Battle Breakers) are the only ones with request and response text.\n")

    A("## Most promising new endpoints\n")
    A("Picked for controlling Fortnite from outside the client, not for count. Confidence uses the same scale as the "
      "catalog: HIGH = the source shows a request and a response, MEDIUM = a client call or annotation, LOW = an "
      "emulator route or no method.\n")
    picks = [
        ("POST", "/fortnite/api/matchmaking/session/matchMakingRequest", "Ask the matchmaker for a session; the call the client makes before a match."),
        ("POST", "/party/api/v1/Fortnite/parties", "Create a Fortnite party from outside the client."),
        ("GET", "/party/api/v1/Fortnite/parties/:var", "Read a party, its members and its meta."),
        ("GET", "/presence/api/v1/_/:var/last-online", "Read when an account was last online."),
        ("POST", "/fortnite/api/game/v2/profile/:id/client/SetMtxPlatform", "Switch the purchase platform on the profile; changes store behaviour."),
        ("POST", "/fortnite/api/game/v2/grant_access", "Grant a client access to the Fortnite game service."),
        ("POST", "/fortnite/api/game/v2/events/v2/processPendingRewards/:var", "Collect pending event rewards for an account."),
        ("GET", "/fortnite/api/game/v2/tryPlayOnPlatform/account/:var", "Check whether an account may play on a platform."),
        ("GET", "/fortnite/api/receipts/v1/account/:var/receipts", "Read the purchase receipts for an account."),
        ("GET", "/fortnite/api/game/v2/leaderboards/cohort", "Read leaderboard cohorts."),
        ("POST", "/fortnite/api/statsv2/query", "Query player stats in bulk."),
        ("GET", "/fortnite/api/game/v2/creative/history/:var", "Read the Creative island play history for an account."),
        ("PUT", "/fortnite/api/game/v2/creative/favorites/:var/:var", "Set a Creative island as a favourite."),
        ("GET", "/fortnite/api/game/v2/creative/favorites/:var", "Read the Creative favourites of an account."),
        ("GET", "/friends/api/public/list/:var/:var/recentPlayers", "Read recent players for an account."),
        ("GET", "/links/api/fn/mnemonic/:var", "Resolve a Fortnite mnemonic link."),
        ("POST", "/id/api/login/mfa", "Second step of an Epic web login with a multi-factor code."),
        ("GET", "/id/api/csrf", "Get the CSRF token for the Epic account website."),
        ("GET", "/launcher/api/public/accounts/:var/wallet", "Read the Epic wallet balance for an account."),
        ("POST", "/epic/party/internal/v2/parties", "EOS party create (internal host form)."),
        ("GET", "/eulatracking/api/public/agreements/fn/account", "Read the Fortnite EULA state for an account."),
    ]
    A("| method | path | why it matters | confidence |\n|---|---|---|---|\n")
    seen_pick = set()
    for m, p, why in picks:
        hit = next((e for e in entries if e["method"] == m and e["path"].lower() == p.lower()), None)
        if not hit or hit["id"] in seen_pick:
            continue
        seen_pick.add(hit["id"])
        A("| `%s` | `%s` | %s | **%s** |\n" % (hit["method"], hit["path"], why, hit["confidence"]))
    A("")
    high = sum(1 for e in entries if e["confidence"] == "HIGH")
    A("%d external entries are HIGH: the Battle Breakers pages show a full request and a response body. The rest "
      "are MEDIUM (a call in client code or a single doc line) or LOW (an emulator route or a path with no method).\n"
      % high)

    A("## Conflicts\n")
    A("Both versions are kept. No winner is picked in the catalog; the note only says which looks newer and why. "
      "Main repo last commit: %s.\n" % main_commit)
    conflicts = [e for e in entries if e.get("conflictWith")]
    for e in conflicts:
        A("### `%s` %s\n" % (e["method"], e["path"]))
        A("- **Main catalog:** %s on this path.\n" % ", ".join("`%s`" % c for c in e["conflictWith"]))
        A("- **Source:** `%s` at `%s#L%d` (last commit %s).\n" % (
            e["source"]["repo"], e["source"]["file"], e["source"]["line"],
            src_by_repo[e["source"]["repo"]]["last_commit"].split("|")[0]))
        note = None
        pth = e["path"].lower()
        for (keys, text) in NOTE_RULES:
            if all(k in pth for k in keys):
                note = text
                break
        A("- **Which looks newer:** %s\n" % (note or "The dates alone do not settle it; the source gives no request or response text."))
    A("")

    A("## New endpoints by source\n")
    cur = None
    for e in entries:
        if e["source"]["repo"] != cur:
            cur = e["source"]["repo"]
            s = src_by_repo[cur]
            A("## %s\n" % cur)
            A("_%s_  \nLicence: %s. Last commit: %s. Source: %s\n" % (
                s["what"], s["license"], s["last_commit"].split("|")[0], s["url"]))
            if s["kind"] == "emulator":
                A("**Caution:** this is a private-server backend. It reimplements Fortnite routes and can add routes "
                  "that Epic does not serve. All entries from this source are LOW confidence.\n")
            elif s["kind"] == "docs":
                A("**Type:** documentation. Entries with an example response are HIGH confidence; the rest are MEDIUM.\n")
            elif s["kind"] == "gist":
                A("**Type:** gist with client interfaces. Methods come from Retrofit annotations; no prose, no responses.\n")
            else:
                A("**Type:** client library. Each route is one the library calls; method comes from the call site or "
                  "annotation. MEDIUM confidence.\n")
        A(entry_md(e, with_repo=False))

    out = BASE / "NEW_SOURCES_ENDPOINTS.md"
    out.write_text("".join(L), encoding="utf-8")

    print(json.dumps({"added": total_unique, "sources": len(per_source),
                      "catalog_total": data["counts"]["catalog_total"],
                      "http": data["counts"]["http_endpoints"],
                      "profile_ops": data["counts"]["profile_operations"],
                      "conflicts": len(conflicts)}, indent=1))


if __name__ == "__main__":
    main()
