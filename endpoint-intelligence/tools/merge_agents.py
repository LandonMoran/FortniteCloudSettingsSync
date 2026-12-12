#!/usr/bin/env python3
"""Merge agent findings (party/social, mobile/game) into the catalog.

Static only: reads local findings data, never sends a request.
Re-runs the de-duplication against endpoint_catalog.json, appends only new
rows, and appends one section to ENDPOINT_CATALOG.md.
"""
import hashlib
import json
import re
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE / "tools"))
from collect_external import norm_path  # noqa: E402

# (method, path, service, purpose, confidence, repo, file, line, kind, extra)
ROWS = [
    # ---- party / social: fnbr.js
    ("POST", "/epic/chat/v1/public/:scope/conversations", "EOS Chat", "Creates or fetches a conversation, including the party conversation (conversation id = party id)", "MEDIUM", "fnbrjs/fnbr.js", "sources/fnbrjs_fnbr.js/src/managers/ChatManager.ts", 138, "library", {}),
    ("GET", "/epic/chat/v1/public/:scope/conversations/:conversationId/messages", "EOS Chat", "Reads messages in a conversation; supports fromAccountId", "MEDIUM", "fnbrjs/fnbr.js", "sources/fnbrjs_fnbr.js/src/structures/party/PartyChat.ts", 44, "library", {}),
    ("POST", "/epic/chat/v1/public/:scope/conversations/:conversationId/messages", "EOS Chat", "Sends a party chat message", "MEDIUM", "fnbrjs/fnbr.js", "sources/fnbrjs_fnbr.js/src/structures/party/PartyChat.ts", 44, "library", {}),
    ("GET", "/v1/avatar/fortnite/ids", "Avatar Service", "Bulk Fortnite avatar ids for a list of account ids (accountIds query)", "HIGH", "fnbrjs/fnbr.js", "sources/fnbrjs_fnbr.js/resources/Endpoints.ts", 71, "library", {}),
    # ---- party / social: fortnitepy
    ("POST", "/party/api/v1/Fortnite/parties", "Party Service", "Creates a party with config, join_info and urn:epic:cfg meta", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1639, "library", {}),
    ("GET", "/party/api/v1/Fortnite/parties/:partyId", "Party Service", "Reads one party object (meta, members, config)", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1620, "library", {}),
    ("POST", "/party/api/v1/Fortnite/parties/:partyId/invites/:accountId/decline", "Party Service", "Declines a received invite without leaving the party", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1498, "library", {}),
    ("POST", "/party/api/v1/Fortnite/parties/:partyId/members/:accountId/confirm", "Party Service", "Confirms a join request (leader)", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1507, "library", {}),
    ("POST", "/party/api/v1/Fortnite/parties/:partyId/members/:accountId/reject", "Party Service", "Rejects a join request (leader)", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1516, "library", {}),
    ("POST", "/party/api/v1/Fortnite/parties/:partyId/members/:accountId/disconnect", "Party Service", "Marks a member as disconnected on the winning connection", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1440, "library", {}),
    ("POST", "/party/api/v1/Fortnite/user/:accountId/pings/:pingerAccountId", "Party Service", "Sends a ping (invite push) to a user", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1482, "library", {}),
    ("DELETE", "/party/api/v1/Fortnite/user/:accountId/pings/:pingerAccountId", "Party Service", "Removes a ping", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1490, "library", {}),
    ("GET", "/presence/api/v1/_/:accountId/last-online", "Presence Service", "Last-online time for an account, literal namespace _", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 1371, "library", {}),
    ("GET", "/socialban/api/public/v1/:accountId", "Social Ban Service", "Social ban and warning state (bans, warnings)", "MEDIUM", "Terbau/fortnitepy", "sources/Terbau_fortnitepy/fortnitepy/http.py", 184, "library", {}),
    # ---- party / social: rebootpy
    ("POST", "/party/api/v1/Fortnite/epic-parties/:epicPartyId/lobbies/:lobbyId/members/:accountId/join", "Party Service", "Joins an EOS-backed party lobby through the Fortnite party service", "MEDIUM", "xMistt/rebootpy", "sources/xMistt_rebootpy/rebootpy/http.py", 1899, "library", {}),
    ("GET", "/epic/chat/v1/public/:scope/conversations/:conversationId", "EOS Chat", "Reads conversation members, title and metadata", "MEDIUM", "xMistt/rebootpy", "sources/xMistt_rebootpy/rebootpy/http.py", 2103, "library", {}),
    # ---- party / social: FortniteDotNet
    ("GET", "/friends/api/v1/:accountId/recent/fortnite", "Friends Service", "Recent Fortnite players (the Recently played list)", "HIGH", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/FriendsService.cs", 308, "library", {}),
    ("PUT", "/friends/api/v1/:accountId/settings", "Friends Service", "Writes friend and privacy settings (catalog has PATCH on this path)", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/FriendsService.cs", 546, "library", {"conflict": True}),
    ("GET", "/friends/api/public/blocklist/:accountId", "Friends Service", "Legacy blocklist for an account", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/FriendsService.cs", 91, "library", {}),
    ("GET", "/friends/api/v1/:accountId/friends/:friendId", "Friends Service", "One friend record", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/FriendsService.cs", 329, "library", {}),
    ("GET", "/party/api/v1/Fortnite/user/:accountId/current", "Party Service", "The account's current party object", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/PartyService.cs", 108, "library", {}),
    ("POST", "/party/api/v1/Fortnite/user/:accountId/pings/:pingerAccountId/join", "Party Service", "Accepts a ping by joining the sender's party", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/PartyService.cs", 171, "library", {}),
    ("POST", "/party/api/v1/Fortnite/parties/:partyId/join", "Party Service", "Joins an open party by id without an invite", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/PartyService.cs", 298, "library", {}),
    ("DELETE", "/party/api/v1/Fortnite/parties/:partyId/invites/:inviterId", "Party Service", "Revokes or declines an invite by inviter id", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/PartyService.cs", 457, "library", {"conflict": True}),
    ("DELETE", "/party/api/v1/Fortnite/parties/:partyId", "Party Service", "Disbands a party (leader)", "MEDIUM", "callumboynton/FortniteDotNet", "sources/callumboynton_FortniteDotNet/FortniteDotNet/Services/PartyService.cs", 258, "library", {"conflict": True}),
    # ---- party / social: private-server route tables
    ("POST", "/fortnite/api/game/v2/chat/:accountId/:accountId2/:accountId3/pc", "FN Service (Fortnite MCP)", "Global chat rooms for the client (GlobalChatRooms)", "MEDIUM", "Project-Reload/Reload-Backend", "sources/Project-Reload_Reload-Backend/routes/main.js", 12, "emulator", {}),
    ("POST", "/fortnite/api/game/v2/chat/:accountId/recommendGeneralChatRooms/pc", "FN Service (Fortnite MCP)", "Recommended general chat rooms shown in the lobby", "MEDIUM", "Project-Reload/Reload-Backend", "sources/Project-Reload_Reload-Backend/routes/main.js", 205, "emulator", {}),
    ("GET", "/presence/api/v1/_/:accountId/settings/subscriptions", "Presence Service", "Presence subscription settings", "LOW", "HybridFNBR/Neonite", "sources/HybridFNBR_Neonite/config/apiRoutes.js", 34, "emulator", {}),
    ("GET", "/socialban/api/public/v1/:accountId", "Social Ban Service", "Social ban and warning state (second independent table)", "MEDIUM", "Project-Reload/Reload-Backend", "sources/Project-Reload_Reload-Backend/routes/main.js", 103, "emulator", {}),
    # ---- mobile / core game service
    ("GET", "/fortnite/api/matchmaking/session/:sessionId", "FN Service (Fortnite MCP)", "One session: serverAddress, serverPort, attributes, players, buildUniqueId", "MEDIUM", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 361, "library", {}),
    ("PUT", "/fortnite/api/matchmaking/session/:sessionId", "FN Service (Fortnite MCP)", "Updates a hosted session; body carries attributes (PLAYLISTNAME_s) and started", "MEDIUM", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 336, "library", {}),
    ("DELETE", "/fortnite/api/matchmaking/session/:sessionId", "FN Service (Fortnite MCP)", "Removes a session (204)", "LOW", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 351, "library", {}),
    ("POST", "/fortnite/api/matchmaking/session/:sessionId/heartbeat", "FN Service (Fortnite MCP)", "Keeps a hosted session alive", "LOW", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 340, "library", {}),
    ("POST", "/fortnite/api/matchmaking/session/:sessionId/start", "FN Service (Fortnite MCP)", "Marks a hosted session as started", "LOW", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 340, "library", {}),
    ("POST", "/fortnite/api/matchmaking/session/:sessionId/stop", "FN Service (Fortnite MCP)", "Marks a hosted session as stopped", "LOW", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 340, "library", {}),
    ("POST", "/fortnite/api/matchmaking/session/:sessionId/invite", "FN Service (Fortnite MCP)", "Invite hook on a hosted session (204 in the emulator)", "LOW", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 344, "library", {}),
    ("GET", "/fortnite/api/game/v2/matchmaking/account/:accountId/session/:sessionId", "FN Service (Fortnite MCP)", "Returns {accountId, sessionId, key} when the account is in the session", "MEDIUM", "omonkeyz/xbox-emulator", "sources/omonkeyz_xbox-emulator/crates/compat/compat-common/src/online/fortnite/session.rs", 365, "library", {}),
    ("POST", "/fortnite/api/accesscontrol/status", "FN Service (Fortnite MCP)", "Returns {play, isBanned} for the current account", "LOW", "gist:Amrsatrio/20d2174583354ae4f0a24cf63764049f", "sources/gist_Amrsatrio/FortniteService.java", 95, "gist", {}),
    ("UNKNOWN", "/fortnite/api/v2/versioncheck", "FN Service (Fortnite MCP)", "Version check URL; the client source gives no verb", "LOW", "SzymonLisowiec/node-epicgames-fortnite-client", "sources/SzymonLisowiec_node-epicgames-fortnite-client/resources/Endpoint.js", 4, "library", {}),
]


def slug(repo: str) -> str:
    return re.sub(r"[^a-z0-9]+", "", repo.split("/")[-1].lower())[:10] or "src"


def main() -> None:
    data = json.loads((BASE / "endpoint_catalog.json").read_text(encoding="utf-8"))
    eps = data["endpoints"]
    by_key = {}
    by_path = {}
    for e in eps:
        k = (e.get("method", "").upper(), norm_path(e.get("path", "")))
        by_key.setdefault(k, []).append(e)
        by_path.setdefault(norm_path(e.get("path", "")), []).append(e)

    seen = set()
    stats = {"candidates": len(ROWS), "known": 0, "near": 0, "new": 0, "conflict": 0, "in_source_dupes": 0}
    rejected, near, added = [], [], []
    for method, path, service, purpose, conf, repo, file, line, kind, extra in ROWS:
        key = (method.upper(), norm_path(path))
        if key in seen:
            stats["in_source_dupes"] += 1
            rejected.append({"method": method, "path": path, "repo": repo, "reason": "repeat inside the merged set"})
            continue
        seen.add(key)
        hit = by_key.get(key)
        if hit:
            stats["known"] += 1
            rejected.append({"method": method, "path": path, "repo": repo,
                             "reason": "already in catalog as " + hit[0]["id"]})
            continue
        others = by_path.get(norm_path(path), [])
        if others and any(o["method"] == "UNKNOWN" for o in others):
            stats["near"] += 1
            near.append((method, path, repo, "catalog has this path with no method; this source confirms " + method))
            continue
        if others:
            stats["near"] += 1
            if extra.get("conflict"):
                stats["conflict"] += 1
            near.append((method, path, repo, "catalog has " + others[0]["method"] + " on this path"))
            continue
        if extra.get("conflict"):
            stats["conflict"] += 1

        eid = "ext-%s-%s" % (slug(repo), hashlib.sha1((method + " " + norm_path(path)).encode()).hexdigest()[:8])
        while any(e["id"] == eid for e in eps):
            eid += "x"
        params = []
        for seg in path.split("/"):
            if seg.startswith(":") and seg[1:] not in params:
                params.append(seg[1:])
        entry = {
            "id": eid, "kind": "http", "title": purpose, "service": service,
            "method": method.upper(), "url": "", "host": "", "path": path,
            "categories": [], "readOnly": method.upper() in ("GET", "HEAD"),
            "stateChanging": method.upper() in ("POST", "PUT", "PATCH", "DELETE"),
            "unknown": method.upper() == "UNKNOWN",
            "confidence": conf,
            "evidence": "%s %s at %s line %d." % (repo, method, file, line),
            "source": {"file": file, "line": line, "repo": repo},
            "description": purpose, "descriptionSource": "code-context",
            "auth": {"required": True, "documented": False,
                     "text": "Not stated by this source; authRequired defaults to true."},
            "authRequired": True, "pathParams": params, "queryParams": [], "parameters": [],
            "headers": [], "requestBody": None, "requestExample": None, "responses": [],
            "responseShape": [], "responseNotes": [], "otherSections": [], "relatedDocs": [],
            "schemaReference": "No schema in this source.",
            "coverage": {"description": True, "proseDescription": False, "requestInput": False,
                         "requestBody": False, "requestExample": False, "responseExample": False,
                         "auth": False, "schema": False},
            "functionality": "", "external": True, "sourceKind": kind,
            "verified": "static", "alsoIn": [],
        }
        if method.upper() == "UNKNOWN":
            entry["readOnly"] = False
            entry["stateChanging"] = False
        if extra.get("conflict") and others:
            entry["conflictWith"] = ["%s %s" % (x["method"], x["path"]) for x in others]
            entry["conflictEntryIds"] = [x["id"] for x in others]
        eps.append(entry)
        added.append(entry)

    data["counts"]["http_endpoints"] = sum(1 for e in eps if e["kind"] == "http")
    data["counts"]["catalog_total"] = len(eps)
    data["agent_merge"] = {
        "note": "Rows merged from four parallel agent findings files. Only the party/social and mobile/game sets were "
                "reachable; the EOS/account and servers/wrappers chat folders were not mounted.",
        "matching": "same method + normalized path; a known path with another method is a near-match, not a new row",
        "stats": stats,
        "rejected_as_duplicate": rejected,
        "near_matches": [{"method": m, "path": p, "repo": r, "why": w} for m, p, r, w in near],
        "added": [{"id": e["id"], "method": e["method"], "path": e["path"], "repo": e["source"]["repo"]} for e in added],
        "verified": "static",
    }
    tmp = BASE / "endpoint_catalog.json.tmp"
    tmp.write_text(json.dumps(data, indent=1, ensure_ascii=False), encoding="utf-8")
    json.loads(tmp.read_text(encoding="utf-8"))
    tmp.replace(BASE / "endpoint_catalog.json")

    # ---- append one section to the catalog markdown
    cat = BASE / "ENDPOINT_CATALOG.md"
    text = cat.read_text(encoding="utf-8")
    marker = "## Merged agent findings (party/social, mobile/game)"
    if marker not in text:
        lines = ["\n---\n", marker + "\n",
                 "These %d entries come from two parallel research passes and were re-checked against this catalog "
                 "on method + normalized path. Every row below was absent before this merge. `verified: \"static\"` "
                 "means the row was read from source code, not exercised. Party routes were found by the party/social "
                 "pass; matchmaking session and version routes by the mobile/game pass. Rows already present, and "
                 "near-matches, are listed in `CONFLICTS.md` and in `agent_merge` inside the JSON.\n" % len(added)]
        cur = None
        for e in added:
            if e["source"]["repo"] != cur:
                cur = e["source"]["repo"]
                lines.append("\n### %s\n" % cur)
            lines.append("- `%s %s` — %s — %s — confidence %s — `%s` line %d\n" % (
                e["method"], e["path"], e["service"], e["description"], e["confidence"],
                e["source"]["file"], e["source"]["line"]))
        text = text.rstrip("\n") + "\n" + "".join(lines)
        cat.write_text(text, encoding="utf-8")

    print(json.dumps(stats, indent=1))
    print("added", len(added), "catalog_total", data["counts"]["catalog_total"])
    for r in rejected:
        print("DUP ", r["method"], r["path"], "|", r["reason"])
    for m, p, r, w in near:
        print("NEAR", m, p, "|", w)
    for e in added:
        print("NEW ", e["method"], e["path"])


if __name__ == "__main__":
    main()
