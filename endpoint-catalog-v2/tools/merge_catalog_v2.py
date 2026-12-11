"""Build the canonical v2 catalogue from the v1 catalogue plus new findings.

Usage:
    python3 tools/merge_catalog_v2.py <v1 endpoint_catalog.json> <out.json> <new file> [<new file> ...]

The v1 file lives on branch `endpoint-intelligence` at
`endpoint-intelligence/endpoint_catalog.json` (1024 entries). Nothing in it is
dropped: every entry keeps its id, gets `catalogVersion: 2` and a `status`.

`status` values:
    tested_works   a call to Epic was made from this project and it worked
    tested_fails   a call was made and Epic refused or ignored it
    blocked_scope  the token does not carry the scope the route needs
    needs_client   the route needs the real game client, its signature or a
                   checksum the server will accept
    untested       no call has been made

The lists below are this project's field log. They are the only place a status
other than `untested` comes from for a v1 entry. Add to them when a new call is
made. New-entry files carry their own `status`; a status there must name the
same kind of evidence.

Evidence for each entry in TESTED_WORKS / TESTED_FAILS comes from the READMEs of
this repository: `mode-launch/README.md` (launch link, link check, party meta),
`voice-read/README.md` (friends, presence, party read, storefront, timeline),
`README.md` and `FORTNITE_CLOUD_STORAGE_RESEARCH.md` (cloud storage, token,
account lookup), and `endpoint-leader/LEADER_README.md` (party create, invite,
meta writes, leave, revoke).
"""

import json
import re
import sys

# --- field log ------------------------------------------------------------

TESTED_WORKS = {
    ("POST", "/account/api/oauth/token"),
    ("GET", "/account/api/public/account"),
    ("GET", "/account/api/public/account/*"),
    ("GET", "/links/api/*/mnemonic/*"),
    ("GET", "/party/api/v1/fortnite/user/*"),
    ("PATCH", "/party/api/v1/fortnite/parties/*"),
    ("PATCH", "/party/api/v1/fortnite/parties/*/members/*/meta"),
    ("DELETE", "/party/api/v1/fortnite/parties/*/members/*"),
    ("GET", "/friends/api/v1/*/friends"),
    ("GET", "/presence/api/v1/_/*/presence"),
    ("GET", "/fortnite/api/storefront/v2/catalog"),
    ("GET", "/fortnite/api/calendar/v1/timeline"),
    ("GET", "/fortnite/api/cloudstorage/storage/*/info"),
    ("GET", "/fortnite/api/cloudstorage/system"),
    ("POST", "/fortnite/api/cloudstorage/system"),
    ("GET", "/fortnite/api/cloudstorage/system/*"),
    ("PUT", "/fortnite/api/cloudstorage/system/*"),
    ("DELETE", "/fortnite/api/cloudstorage/system/*"),
    ("GET", "/fortnite/api/cloudstorage/user/*"),
    ("GET", "/fortnite/api/cloudstorage/user/*/*"),
    ("PUT", "/fortnite/api/cloudstorage/user/*/*"),
}

TESTED_FAILS = {
    ("POST", "/fortnite/api/matchmaking/session/matchmakingrequest"),
    ("POST", "/fortnite/api/matchmaking/session"),
    ("GET", "/api/v1/links/queue/*"),
    ("POST", "/api/v1/links/queue/*/*"),
    ("PATCH", "/v1/epic-settings/public/users/*"),
    ("PATCH", "/v1/epic-settings/public/users/*/*"),
}

BLOCKED_SCOPE = {
    ("POST", "/links/api/*/author/*"),
    ("POST", "/links/api/*/author/*/bulk"),
    ("PUT", "/links/api/*/author/*/*/*/activate"),
    ("POST", "/links/api/*/mnemonic"),
}

NOTES_BY_ID = {
    # The ticket route answers for a normal account token: every lobby bot in
    # `new_endpoints_2.json` calls it and gets a signed ticket back. The socket
    # it leads to is the part that needs the signature and checksum.
    "ext-lawinserverv2-413fac05":
        "Lobby bots call this from one normal account and get back "
        "{ticketType, payload, signature, serviceUrl}. The full query shape is "
        "recorded on `v2-mms-socket`. Not a mode control by itself.",
    "ext-xboxemulat-00814ed0":
        "Console emulator route. Not reachable with an Epic account token; kept "
        "for the record.",
}

# Xbox and console routes. The field log says the console path is not reachable
# with an Epic account token.
CONSOLE_SOURCE_IDS = {
    "ext-xboxemulat-00814ed0",
    "ext-xboxemulat-50e4d683",
    "ext-xboxemulat-341db02f",
    "ext-xboxemulat-568ed121",
    "ext-xboxemulat-2c1191cc",
    "ext-xboxemulat-1822c101",
    "ext-xboxemulat-0579f223",
    "ext-xboxemulat-954777bc",
}


def norm(path):
    p = path.split("?")[0].rstrip("/")
    p = re.sub(r":[A-Za-z_]+", "*", p)
    p = re.sub(r"%[svdid]|\{[a-zA-Z_.]+\}", "*", p)
    p = re.sub(r"/[0-9a-fA-F-]{16,}", "/*", p)
    p = re.sub(r"\*+", "*", p)
    return p.lower()


def status_for(entry):
    if entry.get("id") in CONSOLE_SOURCE_IDS:
        return "tested_fails"
    path = norm(entry.get("path") or "")
    method = (entry.get("method") or "").upper()
    key = (method, path)
    if entry.get("kind") == "profile-operation":
        # No profile operation has been called from this project. Reads are
        # marked readOnly in the entry itself; they are still untested.
        return "untested"
    if key in TESTED_WORKS:
        return "tested_works"
    if key in TESTED_FAILS:
        return "tested_fails"
    if key in BLOCKED_SCOPE:
        return "blocked_scope"
    return "untested"


def main():
    if len(sys.argv) < 4:
        print(__doc__)
        return 2
    v1_path, out_path, new_paths = sys.argv[1], sys.argv[2], sys.argv[3:]
    v1 = json.load(open(v1_path))
    new = []
    for path in new_paths:
        new.extend(json.load(open(path)))

    old_entries = v1["endpoints"]
    seen = {}          # (method, norm path, host) -> id of the first entry
    merged = []
    duplicates = 0
    for entry in old_entries:
        key = ((entry.get("method") or "").upper(),
               norm(entry.get("path") or ""),
               entry.get("host") or "")
        entry["catalogVersion"] = 2
        entry["status"] = status_for(entry)
        entry["origin"] = "v1"
        if entry.get("id") in NOTES_BY_ID:
            entry["v2Note"] = NOTES_BY_ID[entry["id"]]
        if key in seen:
            # Keep the entry, but point at the one that carries the canonical id.
            entry["duplicateOf"] = seen[key]
            duplicates += 1
        else:
            seen[key] = entry.get("id")
        merged.append(entry)

    added = 0
    for entry in new:
        host = re.sub(r"^https?://([^/]+).*", r"\1", entry["url"])
        path = re.sub(r"^https?://[^/]+", "", entry["url"])
        key = (entry["method"].upper(), norm(path), host)
        if key in seen:
            raise SystemExit("new entry duplicates %s: %s %s"
                             % (seen[key], entry["method"], entry["url"]))
        seen[key] = entry["id"]
        categories = entry.get("categories")
        entry.update({
            "kind": "http" if entry["method"] != "WSS" else "socket",
            "host": host,
            "path": path,
            "catalogVersion": 2,
            "origin": "v2",
            "external": True,
            "sourceKind": "code-or-community-doc",
            "confidence": entry.get("confidence", "MEDIUM"),
        })
        if not categories:
            entry["categories"] = [c for c in [entry.get("service", "").lower()] if c]
        merged.append(entry)
        added += 1

    statuses = {}
    for entry in merged:
        statuses[entry["status"]] = statuses.get(entry["status"], 0) + 1

    out = {
        "catalogVersion": 2,
        "generated_from": "endpoint-intelligence/endpoint_catalog.json (v1) + new_endpoints*.json",
        "counts": {
            "total": len(merged),
            "v1_entries": len(merged) - added,
            "v2_new_entries": added,
            "v1_marked_duplicate": duplicates,
            "http": sum(1 for e in merged if e.get("kind") == "http"),
            "profile_operations": sum(1 for e in merged if e.get("kind") == "profile-operation"),
            "sockets": sum(1 for e in merged if e.get("kind") == "socket"),
        },
        "statusCounts": statuses,
        "fieldLog": {
            "tested_works": sorted("%s %s" % k for k in TESTED_WORKS),
            "tested_fails": sorted("%s %s" % k for k in TESTED_FAILS),
            "blocked_scope": sorted("%s %s" % k for k in BLOCKED_SCOPE),
            "needs_client": "set per entry, from that entry's own evidence",
        },
        "endpoints": merged,
    }
    with open(out_path, "w") as fh:
        json.dump(out, fh, indent=1, ensure_ascii=False)
        fh.write("\n")
    print(json.dumps(out["counts"], indent=1))
    print(json.dumps(statuses, indent=1))
    return 0


if __name__ == "__main__":
    sys.exit(main())
