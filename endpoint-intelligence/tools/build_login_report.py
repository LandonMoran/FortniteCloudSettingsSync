#!/usr/bin/env python3
"""Add the authRequired flag to endpoint_catalog.json and write LOGIN_REQUIRED_ENDPOINTS.md.

Reads only the local JSON. No endpoint is called and no credential is used or printed.
"""
import json
import re
from collections import Counter, OrderedDict

from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
JSON_PATH = BASE / "endpoint_catalog.json"
OUT = BASE / "LOGIN_REQUIRED_ENDPOINTS.md"

SCOPE_ALIASES = {
    "no perm required": "Account token, no specific permission",
    "no special perm": "Account token, no specific permission",
    "no special permission required": "Account token, no specific permission",
    "account auth": "Account token, no specific permission",
    "any": "Account token, no specific permission",
}


def classify(e):
    """Return (bucket, group, why). bucket: user | app | none."""
    if e["kind"] == "profile-operation":
        return ("user",
                "Fortnite MCP profile operations (Fortnite account token)",
                "The operation runs on your account profile. The token tells the service which account to change, "
                "and the profile endpoint page documents the profile permissions.")
    t = (e.get("auth", {}).get("text") or "").strip()
    low = t.lower()
    if not t:
        return ("user", "MCP profile endpoint pages (no Auth line on the page)",
                "The page documents the MCP profile endpoint without an auth line. Every operation on that endpoint "
                "is account-scoped, so treat it as login-required.")
    if low == "unknown":
        return ("user", "Auth state documented as unknown",
                "The page records the auth state as unknown. It is counted as login-required to stay on the safe side.")
    if low.startswith("no") and "perm" not in low:
        return ("none", "", "")
    if low.startswith("no"):
        return ("user", "Account token, no specific permission",
                "The page says an authenticated account is enough and names no permission.")
    m = re.match(r"^yes\s*\((.*)\)\s*$", t, re.I)
    inner = m.group(1).strip() if m else ""
    if not inner:
        return ("user", "Account token, scope not documented",
                "The page says auth is required but does not name the scope or permission.")
    il = inner.lower()
    if "client_credentials" in il or il.startswith("basic authentication"):
        return ("app", "App/client token (client credentials), no user login",
                "The page asks for a client-credentials token built from a client id and secret. "
                "No user sign-in is involved.")
    if il in SCOPE_ALIASES:
        return ("user", SCOPE_ALIASES[il],
                "The page says an authenticated account is enough and names no permission.")
    if "eg1" in il:
        return ("user", "Account token, `eg1` JWT required",
                "The page asks for an `eg1` (JWT) account token, not the plain access token.")
    bt = re.findall(r"`([^`]+)`", inner)
    scope = (bt[-1] if bt else inner).strip().strip("`").strip()
    return ("user", "Scope `" + scope + "`",
            "The page lists this permission. The service checks it on the access token.")


def file_status_note(e):
    """Many pages show only a status code. The parsed JSON kept the response but not the note,
    so read the note from the page itself."""
    p = BASE / "repo" / e["source"]["file"]
    try:
        lines = p.read_text(encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return ""
    for line in lines:
        s = line.strip()
        m = re.search(r"Example Response Status\s*:\s*(.+?)\**$", s, re.I)
        if m:
            return m.group(1).strip(" *")
        if re.search(r"^\*+Example Response\*+\s*:\s*(Status.+?)\*?$", s, re.I):
            return re.sub(r"^Status\s*:\s*", "Status ", s.split(":", 1)[1].strip(" *"))
    return ""


def status_phrase(note):
    note = (note or "").strip()
    if not note:
        return ""
    return note if re.match(r"^status", note, re.I) else "Status " + note


def returns_text(e):
    shape = e.get("responseShape") or []
    notes = [r.get("statusNote") for r in (e.get("responses") or []) if r.get("statusNote")]
    note = status_phrase(notes[0] if notes else file_status_note(e))
    parts = []
    if note:
        parts.append(note)
    if shape:
        keys = ", ".join(shape[:6])
        more = "" if len(shape) <= 6 else ", …"
        parts.append("JSON: " + keys + more)
    if parts:
        return "; ".join(parts)
    if e.get("responses"):
        return "Status only (no status text recorded)"
    if e["kind"] == "profile-operation":
        return "Changed profile data (profiles: " + (e.get("profile") or "not stated") + ")"
    return "Not documented"


def esc(s):
    return str(s).replace("|", "\\|").replace("\n", " ").strip()


def main():
    payload = json.loads(JSON_PATH.read_text(encoding="utf-8"))
    eps = payload["endpoints"]

    info = {}
    for e in eps:
        bucket, group, why = classify(e)
        e["authRequired"] = bucket != "none"
        info[e["id"]] = (bucket, group, why)

    # rewrite the JSON with the new field directly after "auth"
    for i, e in enumerate(eps):
        new = OrderedDict()
        for k, v in e.items():
            if k == "authRequired":
                continue
            new[k] = v
            if k == "auth":
                new["authRequired"] = e["authRequired"]
        eps[i] = new
    payload["endpoints"] = eps
    JSON_PATH.write_text(json.dumps(payload, indent=1, ensure_ascii=False), encoding="utf-8")

    need = [e for e in eps if e["authRequired"]]
    user = [e for e in need if info[e["id"]][0] == "user"]
    app = [e for e in need if info[e["id"]][0] == "app"]
    none = [e for e in eps if not e["authRequired"]]

    groups = {}
    for e in need:
        groups.setdefault(info[e["id"]][1], []).append(e)
    ordered = sorted(groups.items(), key=lambda kv: (-len(kv[1]), kv[0]))

    L = []
    A = L.append
    A("# Login-Required Endpoints\n")
    A("Static list built from `endpoint_catalog.json`. Nothing was called and no credential was read, requested or "
      "stored. The repository was not changed.\n")
    A("## Scope of this list\n")
    A("- Catalog entries: **%d**.\n" % len(eps))
    A("- Entries marked `authRequired: true`: **%d** (%.0f%%).\n" % (len(need), 100.0 * len(need) / len(eps)))
    A("- Entries that need a **user sign-in**: **%d**.\n" % len(user))
    A("- Entries that need an **app token** (client credentials, no user sign-in): **%d**.\n" % len(app))
    A("- Entries that need **no login**: **%d**.\n" % len(none))
    A("- Entries with a documented permission scope: **%d**, across **%d** distinct scope groups.\n"
      % (len([e for e in need if info[e['id']][1].startswith("Scope `")]),
         len([g for g in groups if g.startswith("Scope `")])))
    A("\nThe flag follows the page text: `Auth Required: Yes …` is true, `Auth Required: No` is false. One page "
      "says `Unknown` and two MCP endpoint pages have no auth line; those three are counted as login-required and "
      "grouped separately below, so you can see the difference. An app token is not a user login, so the "
      "`client_credentials` and Basic-auth entries are marked `authRequired: true` but sit in their own group.\n")

    A("## Which sign-in covers the most\n")
    top = ordered[0]
    A("One **Fortnite account sign-in** covers the most endpoints. %d catalog entries are Fortnite MCP profile "
      "operations on the same account token (`POST /fortnite/api/game/v2/profile/:accountId/:route/:operation`). "
      "The per-operation pages do not repeat the permission, but the MCP pages that do show it use "
      "`fortnite:profile:{accountId}:commands` (READ, UPDATE or ALL). One token from the Fortnite game client or "
      "launcher is meant to carry those permissions.\n" % len(top[1]))
    second = ordered[1]
    A("The second-largest group is **%s**, with %d entries. No single scope covers all %d entries: the list below "
      "has %d groups, because Epic checks a different permission per service.\n"
      % (second[0], len(second[1]), len(need), len(groups)))

    A("## Worth trying first once a login exists\n")
    A("All of these are reads. Each has a documented response, so a failure tells you something useful. "
      "The Global profiles call uses `PUT`, but its page describes a read that takes a list of account ids.\n")
    picks = [
        ("epicgames-fn-service-game-profile-operations-queryprofile-md",
         "Full profile read for one profile id. It is the base read for any tool that inspects an account."),
        ("epicgames-partyservice-party-partyinfo-md",
         "Returns the party, its members and the party `meta`. It is the only documented read with playlist and "
         "region hints."),
        ("epicgames-kws-settings-definitions-md",
         "Returns setting definitions and effective values for `game=fn`. It is the read side of the best documented "
         "settings writer."),
        ("epicgames-fn-service-game-privacysettings-getsettings-md",
         "Small, documented privacy read for your own account; confirms the MCP token works for a simple GET."),
        ("epicgames-globalservice-profile-profiles-md",
         "Bulk read of up to 100 accounts with battle pass, region and language. `PUT` only carries the account "
         "list; the page calls it Get Profiles. No permission beyond a login is named."),
        ("epicgames-fn-service-game-cloudstorage-user-list-md",
         "Lists the account's cloud files, including `ClientSettings.Sav`. Needed before any settings editor can "
         "read a settings file."),
    ]
    by_id = {e["id"]: e for e in eps}
    A("| endpoint | group | why first |\n|---|---|---|\n")
    for i, (eid, why) in enumerate(picks, 1):
        e = by_id.get(eid)
        if not e:
            continue
        A("| `%s` `%s` | %s | %s |\n" % (e["method"], e["path"], esc(info[eid][1]), why))
    A("\nAvoid the write endpoints on a first run: `PATCH` party meta, `POST` privacy settings, KWS `PATCH`, and the "
      "profile operations that change items or progress (all of them except `QueryProfile`). They change account or "
      "party state, and the docs do not describe how a bad value is handled.\n")

    A("## How to read the groups\n")
    A("A group is one documented scope string. Entries in the same group share the same permission, so one token "
      "with that scope covers all of them. Placeholders such as `{accountId}` stay as the repo writes them.\n")

    for name, items in ordered:
        items = sorted(items, key=lambda e: (e["service"], e["path"], e["method"]))
        A("## %s — %d endpoint%s\n" % (name, len(items), "" if len(items) == 1 else "s"))
        A("| id | method | path | service | auth as documented | what it returns | why a login is needed |\n"
          "|---|---|---|---|---|---|---|\n")
        for e in items:
            why = info[e["id"]][2]
            A("| `%s` | `%s` | `%s` | %s | %s | %s | %s |\n" % (
                e["id"], e["method"], esc(e["path"]), esc(e["service"]),
                esc(e["auth"]["text"]) if e["auth"]["text"] else "_no auth line_",
                esc(returns_text(e)), esc(why)))
        A("\n")

    A("## Entries with no login\n")
    A("%d entries document `Auth Required: No`. They are not in the groups above and they carry "
      "`authRequired: false` in the JSON. Examples: public website pages, store content, hotconfig, public keys, "
      "the PlayStation Store page.\n" % len(none))

    OUT.write_text("".join(L), encoding="utf-8")
    print(json.dumps({"total": len(eps), "authRequired": len(need), "user": len(user),
                      "app": len(app), "no_login": len(none), "groups": len(groups)}, indent=1))


if __name__ == "__main__":
    main()
