#!/usr/bin/env python3
"""Merge the EOS/account agent batch into the catalog (static only).

Rows are shared Epic/EOS infrastructure. De-duplication uses method +
normalized path against the real catalog, the same rule as the first merge.
"""
import hashlib
import json
import re
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE / "tools"))
from collect_external import norm_path  # noqa: E402

RAW = r"""
[
{"m":"POST","p":"/account/api/oauth/token","h":"egp-idsoc-proxy-prod.ol.epicgames.com","s":"Account","c":"HIGH","r":"3ddelano/epic-online-services-godot","f":0,"u":"Dev Auth grants: authorization_code, refresh_token, exchange_code, token_type eg1"},
{"m":"GET","p":"/account/api/oauth/exchange","h":"egp-idsoc-proxy-prod.ol.epicgames.com","s":"Account","c":"HIGH","r":"3ddelano/epic-online-services-godot","f":0,"u":"Turns a bearer token into a single-use exchange code"},
{"m":"DELETE","p":"/account/api/oauth/sessions/kill/{access_token}","h":"egp-idsoc-proxy-prod.ol.epicgames.com","s":"Account","c":"HIGH","r":"3ddelano/epic-online-services-godot","f":0,"u":"Ends one session"},
{"m":"GET","p":"/id/login?client_id={client}&response_type=code","h":"www.epicgames.com","s":"Epic web login","c":"HIGH","r":"3ddelano/epic-online-services-godot","f":0,"u":"Web login that starts the Dev Auth flow"},
{"m":"GET","p":"/{name}/exchange_code","h":"127.0.0.1:4545","s":"Dev Auth Tool (local)","c":"HIGH","r":"3ddelano/epic-online-services-godot","f":0,"u":"Local contract the SDK expects for Developer login"},
{"m":"POST","p":"/epic/oauth/v2/token","h":"api.epicgames.dev","s":"EOS app auth","c":"MEDIUM","r":"leolobato/playden","f":0,"u":"Token endpoint for EOS applications"},
{"m":"POST","p":"/epic/oauth/v2/deviceAuthorization","h":"api.epicgames.dev","s":"EOS app auth","c":"MEDIUM","r":"leolobato/playden","f":0,"u":"Device-code start for EOS applications"},
{"m":"GET","p":"/epic/ecom/v3/identities/{identityId}/entitlements","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Lists entitlements of one identity"},
{"m":"PUT","p":"/epic/ecom/v3/identities/{identityId}/entitlements/redeem","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Redeems entitlements for one identity"},
{"m":"GET","p":"/epic/ecom/v3/platforms/EPIC/identities/{accountId}/ownership","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Ownership check by catalogue item"},
{"m":"POST","p":"/epic/ecom/v3/platforms/{platform}/identities/{identityId}/ownershipToken","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Mints a signed ownership token"},
{"m":"POST","p":"/ecommerceintegration/api/public/platforms/EPIC/identities/{accountId}/ownershipToken","h":"ecommerceintegration-public-service-ecomprod02.ol.epicgames.com","s":"Ecommerce","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Mints ownership token on the store ecommerce host"},
{"m":"GET","p":"/ecommerceintegration/api/public/publickeys/{keyId}","h":"ecommerceintegration-public-service-ecomprod02.ol.epicgames.com","s":"Ecommerce","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Public key that verifies ownership tokens"},
{"m":"GET","p":"/epic/ecom/v3/namespace/{namespace}/entitlements/clawbacks","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Lists entitlement clawbacks after a date"},
{"m":"GET","p":"/epic/ecom/v3/identities/{identityId}/namespaces/{sandboxId}/offers","h":"api.epicgames.dev","s":"Ecom","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Offer catalogue for one sandbox"},
{"m":"GET","p":"/api/v1/access/egstore/savesync/{accountId}/{appName}","h":"datastorage-public-service-liveegs.live.use1a.on.epicgames.com","s":"Data storage","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Lists cloud-save files"},
{"m":"POST","p":"/api/v1/access/egstore/savesync/{accountId}/{appName}","h":"datastorage-public-service-liveegs.live.use1a.on.epicgames.com","s":"Data storage","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Requests download URLs for named save files"},
{"m":"DELETE","p":"/api/v1/data/egstore/{path}","h":"datastorage-public-service-liveegs.live.use1a.on.epicgames.com","s":"Data storage","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Deletes one cloud-save file"},
{"m":"POST","p":"/artifact-service/api/public/v1/dependency/sandbox/{sandboxId}/artifact/{artifactId}/ticket","h":"artifact-public-service-prod.beee.live.use1a.on.epicgames.com","s":"Artifact","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Mints a signed ticket for one build"},
{"m":"POST","p":"/catalog/api/shared/namespace/{namespace}/bulk/items","h":"catalog-public-service-prod06.ol.epicgames.com","s":"Catalog","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Bulk catalogue item metadata"},
{"m":"POST","p":"/graphql","h":"launcher.store.epicgames.com","s":"Store GraphQL","c":"HIGH","r":"legendary-gl/legendary","f":0,"u":"Store GraphQL: achievements, code claim and redeem"},
{"m":"GET","p":"/user/v1/accounts","h":"api.epicgames.dev","s":"Connect","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Finds external accounts for product user ids"},
{"m":"GET","p":"/user/v1/product-users","h":"api.epicgames.dev","s":"Connect","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Finds product user ids for Epic accounts"},
{"m":"GET","p":"/anticheat/v1/{deploymentId}/status","h":"api.epicgames.dev","s":"Anti-Cheat","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Anti-Cheat service status for a deployment"},
{"m":"POST","p":"/rtc/v1/{deploymentId}/room/{roomId}","h":"api.epicgames.dev","s":"RTC voice","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Creates room tokens for a voice room"},
{"m":"POST","p":"/rtc/v1/{deploymentId}/room/{roomId}/participants/{productUserId}","h":"api.epicgames.dev","s":"RTC voice","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Modifies one voice participant"},
{"m":"DELETE","p":"/rtc/v1/{deploymentId}/room/{roomId}/participants/{productUserId}","h":"api.epicgames.dev","s":"RTC voice","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Removes one voice participant"},
{"m":"POST","p":"/player-reports/v1/report","h":"api.epicgames.dev","s":"Player reports","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Sends one player report"},
{"m":"GET","p":"/player-reports/v1/report/{deploymentId}","h":"api.epicgames.dev","s":"Player reports","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Finds player reports by filter"},
{"m":"GET","p":"/player-reports/v1/report/reason/definition","h":"api.epicgames.dev","s":"Player reports","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Report reason definitions"},
{"m":"POST","p":"/sanctions/v1/{deploymentId}/sanctions","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Creates a batch of sanctions"},
{"m":"GET","p":"/sanctions/v1/{deploymentId}/sanctions","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Lists sanctions with limit and offset"},
{"m":"PATCH","p":"/sanctions/v1/{deploymentId}/sanctions","h":"api.epicgames.dev","s":"Sanctions","c":"MEDIUM","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Updates sanctions, target ids in body"},
{"m":"DELETE","p":"/sanctions/v1/{deploymentId}/sanctions","h":"api.epicgames.dev","s":"Sanctions","c":"MEDIUM","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Removes sanctions, target ids in body"},
{"m":"PATCH","p":"/sanctions/v1/{deploymentId}/sanctions/pending/approve","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Approves pending sanctions"},
{"m":"GET","p":"/sanctions/v1/{deploymentId}/active-sanctions","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Bulk query of active sanctions"},
{"m":"GET","p":"/sanctions/v1/{deploymentId}/users/{productUserId}","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"All sanctions for one player"},
{"m":"GET","p":"/sanctions/v1/productUser/{productUserId}/active","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Active sanctions for one player"},
{"m":"GET","p":"/sanctions/v1/{deploymentId}/appeals","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Lists sanction appeals"},
{"m":"POST","p":"/sanctions/v1/{deploymentId}/appeals","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Creates sanction appeals"},
{"m":"POST","p":"/sanctions/v1/{deploymentId}/productUser/{productUserId}/appeals","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Appeal sent by the sanctioned player"},
{"m":"GET","p":"/sanctions/v1/sync","h":"api.epicgames.dev","s":"Sanctions","c":"MEDIUM","r":"betidestudio/EOSIntegrationKit","f":0,"u":"Pulls sanctions to an external service"},
{"m":"GET","p":"/sdk/v1/default?platformId=WIN","h":"api.epicgames.dev","s":"EOS SDK config","c":"HIGH","r":"SleepTheGod/Writeups","f":0,"u":"Serves SDK config: service URLs, sockets, rate limits"},
{"m":"WSS","p":"/lobby/v1/{deploymentId}/lobbies/connect","h":"api.epicgames.dev","s":"Lobby","c":"HIGH","r":"SleepTheGod/Writeups","f":0,"u":"Lobby update socket"},
{"m":"WSS","p":"/notifications/v1/{deploymentId}/connect","h":"api.epicgames.dev","s":"Notifications","c":"HIGH","r":"SleepTheGod/Writeups","f":0,"u":"Notification socket for invites"},
{"m":"WSS","p":"/v2","h":"connect.epicgames.dev","s":"Connect messaging","c":"HIGH","r":"SleepTheGod/Writeups","f":0,"u":"Connect messaging socket, version 2"},
{"m":"WSS","p":"/","h":"connect.epicgames.dev","s":"Connect messaging","c":"HIGH","r":"SleepTheGod/Writeups","f":0,"u":"Connect messaging socket, version 1"},
{"m":"GET","p":"/ecom/payment/v1/purchase","h":"www.epicgames.com","s":"Ecom web","c":"MEDIUM","r":"SleepTheGod/Writeups","f":0,"u":"Ecom purchase page used by the SDK"},
{"m":"GET","p":"/ecom/payment/v2/purchase","h":"www.epicgames.com","s":"Ecom web","c":"MEDIUM","r":"SleepTheGod/Writeups","f":0,"u":"Ecom purchase page for mobile layouts"},
{"m":"GET","p":"/purchase","h":"launcher-website-prod07.ol.epicgames.com","s":"Launcher web","c":"MEDIUM","r":"SleepTheGod/Writeups","f":0,"u":"Purchase page for non-Epic-ID flows"},
{"m":"GET","p":"/user/v1/accounts","h":"api.epicgames.dev","s":"Connect","c":"HIGH","r":"EntexInteractive/EOS-Web-API","f":0,"u":"Second source for external account lookup"},
{"m":"POST","p":"/player-reports/v1/report","h":"api.epicgames.dev","s":"Player reports","c":"HIGH","r":"EntexInteractive/EOS-Web-API","f":0,"u":"Second source for sending one report"},
{"m":"GET","p":"/sanctions/v1/productUser/{productUserId}/active","h":"api.epicgames.dev","s":"Sanctions","c":"HIGH","r":"EntexInteractive/EOS-Web-API","f":0,"u":"Second source for active player sanctions"},
{"m":"POST","p":"/account/api/oauth/token","h":"account-public-service-prod03.ol.epicgames.com","s":"Account","c":"HIGH","r":"ThisNils/node-epicgames-client-deviceauth-adapter","f":0,"u":"device_auth grant with account_id, device_id, secret"}
]
"""

CATEGORY = {
    "Account": "account", "Epic web login": "account", "Dev Auth Tool (local)": "account",
    "EOS app auth": "account",
    "Ecom": "ecommerce-entitlements", "Ecommerce": "ecommerce-entitlements",
    "Ecom web": "ecommerce-entitlements", "Launcher web": "ecommerce-entitlements",
    "Store GraphQL": "ecommerce-entitlements",
    "Data storage": "data-storage", "Artifact": "data-storage",
    "Catalog": "catalog",
    "Connect": "eos-services", "RTC voice": "eos-services", "Anti-Cheat": "eos-services",
    "Lobby": "eos-services", "Notifications": "eos-services",
    "Connect messaging": "eos-services", "EOS SDK config": "eos-services",
    "Player reports": "sanctions-reporting", "Sanctions": "sanctions-reporting",
}

KIND = {
    "3ddelano/epic-online-services-godot": "library",
    "leolobato/playden": "library",
    "betidestudio/EOSIntegrationKit": "library",
    "legendary-gl/legendary": "library",
    "SleepTheGod/Writeups": "docs",
    "EntexInteractive/EOS-Web-API": "library",
    "ThisNils/node-epicgames-client-deviceauth-adapter": "library",
}


def slug(repo: str) -> str:
    return re.sub(r"[^a-z0-9]+", "", repo.split("/")[-1].lower())[:10] or "src"


def main() -> None:
    rows = json.loads(RAW)
    data = json.loads((BASE / "endpoint_catalog.json").read_text(encoding="utf-8"))
    eps = data["endpoints"]
    by_key, by_path = {}, {}
    for e in eps:
        by_key.setdefault((e.get("method", "").upper(), norm_path(e.get("path", ""))), []).append(e)
        by_path.setdefault(norm_path(e.get("path", "")), []).append(e)

    seen = {}
    stats = {"rows": len(rows), "known": 0, "near": 0, "new": 0, "in_batch_dupes": 0}
    rejected, near, added = [], [], []
    for row in rows:
        method, path, host = row["m"].upper(), row["p"], row["h"]
        key = (method, norm_path(path))
        if key in seen:
            stats["in_batch_dupes"] += 1
            first = seen[key]
            first.setdefault("alsoIn", []).append(row["r"])
            rejected.append({"method": method, "path": path, "repo": row["r"],
                             "reason": "repeat inside this batch; merged into the %s row" % first["source"]["repo"]})
            continue
        hit = by_key.get(key)
        if hit:
            stats["known"] += 1
            rejected.append({"method": method, "path": path, "repo": row["r"],
                             "reason": "already in catalog as " + hit[0]["id"]})
            continue
        others = by_path.get(norm_path(path), [])
        if others:
            stats["near"] += 1
            near.append({"method": method, "path": path, "repo": row["r"],
                         "why": "catalog has %s on this path" % others[0]["method"]})
            continue

        cat = CATEGORY.get(row["s"], "other")
        eid = "ext-%s-%s" % (slug(row["r"]), hashlib.sha1((method + " " + norm_path(path)).encode()).hexdigest()[:8])
        while any(e["id"] == eid for e in eps):
            eid += "x"
        params = []
        for seg in path.split("/"):
            if seg.startswith("{") and seg.endswith("}"):
                name = seg[1:-1]
                if name not in params:
                    params.append(name)
        entry = {
            "id": eid, "kind": "http", "title": row["u"], "service": row["s"],
            "method": method, "url": "https://%s%s" % (host, path), "host": host, "path": path,
            "categories": [cat], "readOnly": method == "GET",
            "stateChanging": method in ("POST", "PUT", "PATCH", "DELETE"),
            "unknown": False, "confidence": row["c"],
            "evidence": "%s %s at %s; host %s. Shared Epic/EOS infrastructure, not Fortnite only."
                        % (row["r"], method, row["r"], host),
            "source": {"file": "sources/%s" % row["r"].replace("/", "_"), "line": 0, "repo": row["r"]},
            "description": row["u"], "descriptionSource": "agent-export",
            "auth": {"required": True, "documented": False,
                     "text": "Not stated by this source; authRequired defaults to true."},
            "authRequired": True, "pathParams": params, "queryParams": [], "parameters": [],
            "headers": [], "requestBody": None, "requestExample": None, "responses": [],
            "responseShape": [], "responseNotes": [], "otherSections": [], "relatedDocs": [],
            "schemaReference": "No schema in this source.",
            "coverage": {"description": True, "proseDescription": False, "requestInput": False,
                         "requestBody": False, "requestExample": False, "responseExample": False,
                         "auth": False, "schema": False},
            "functionality": "", "external": True, "sourceKind": KIND.get(row["r"], "library"),
            "verified": "static", "alsoIn": [], "fortniteOnly": False,
            "scopeNote": "Shared Epic or EOS infrastructure used by other games too; not a Fortnite-only route.",
        }
        if method == "WSS":
            entry["readOnly"] = False
            entry["stateChanging"] = False
        eps.append(entry)
        seen[key] = entry
        added.append(entry)

    data["counts"]["http_endpoints"] = sum(1 for e in eps if e["kind"] == "http")
    data["counts"]["catalog_total"] = len(eps)
    prior = data.get("agent_merge", {})
    data["agent_merge"] = {
        "note": prior.get("note", "") + " The EOS/account batch was merged in a second pass.",
        "matching": prior.get("matching", ""),
        "stats": prior.get("stats", {}),
        "rejected_as_duplicate": prior.get("rejected_as_duplicate", []),
        "near_matches": prior.get("near_matches", []),
        "added": prior.get("added", []),
        "verified": "static",
        "eos_batch": {
            "note": "Every row is shared Epic or EOS infrastructure (f=0), not Fortnite only.",
            "stats": stats, "rejected_as_duplicate": rejected, "near_matches": near,
            "added": [{"id": e["id"], "method": e["method"], "path": e["path"], "repo": e["source"]["repo"]}
                      for e in added],
        },
    }
    tmp = BASE / "endpoint_catalog.json.tmp"
    tmp.write_text(json.dumps(data, indent=1, ensure_ascii=False), encoding="utf-8")
    json.loads(tmp.read_text(encoding="utf-8"))
    tmp.replace(BASE / "endpoint_catalog.json")

    md = BASE / "ENDPOINT_CATALOG.md"
    text = md.read_text(encoding="utf-8")
    marker = "## Merged EOS/account findings (shared Epic and EOS infrastructure)"
    if marker not in text:
        out = ["\n---\n", marker + "\n",
               "These %d entries come from the EOS/account research pass. **Every row is shared Epic or EOS "
               "infrastructure, not a Fortnite-only route** (`fortniteOnly: false`; the export marks every row "
               "`f: 0`). They are useful for account auth, entitlements, cloud saves, catalogue data, EOS "
               "sanctions, reports and voice, and for other games on the same services. `verified: \"static\"` "
               "means the row was read in source code, not exercised. Confidence is the source's own rating.\n"
               % len(added)]
        cur = None
        for e in added:
            if e["source"]["repo"] != cur:
                cur = e["source"]["repo"]
                out.append("\n### %s\n" % cur)
            out.append("- `%s %s` — %s — %s. Category: `%s`. Not Fortnite only: shared Epic/EOS infrastructure. "
                       "Confidence %s.\n" % (e["method"], e["path"], e["host"], e["description"],
                                             e["categories"][0], e["confidence"]))
        md.write_text(text.rstrip("\n") + "\n" + "".join(out), encoding="utf-8")

    print(json.dumps(stats, indent=1))
    print("added", len(added), "total", data["counts"]["catalog_total"])
    for r in rejected:
        print("DUP ", r["method"], r["path"], "|", r["reason"])
    for n in near:
        print("NEAR", n["method"], n["path"], "|", n["why"])
    for e in added:
        print("NEW ", e["method"], e["path"], e["categories"][0])


if __name__ == "__main__":
    main()
