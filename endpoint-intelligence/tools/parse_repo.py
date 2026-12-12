#!/usr/bin/env python3
"""Static parser for the FortniteEndpointsDocumentation markdown repo.

Reads only files inside ./repo. Writes endpoint_catalog.json and ENDPOINT_CATALOG.md.
No network calls, no endpoint execution.
"""
import json
import os
import re
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
REPO = BASE / "repo"
OUT_JSON = BASE / "endpoint_catalog.json"
OUT_MD = BASE / "ENDPOINT_CATALOG.md"
OUT_STATS = BASE / "data" / "parse_stats.json"

SERVICE_NAMES = {
    "AccountService": "Account Service",
    "AffiliateService": "Affiliate Service",
    "ArtifactDeliveryService": "Artifact Delivery Service",
    "CalderaService": "Caldera Service",
    "DataAssetDirectoryService": "Data Asset Directory Service",
    "EGSPlatformService": "EGS Platform Service",
    "EmeraldService": "Emerald Service",
    "EntitlementService": "Entitlement Service",
    "EventsService": "Events Service",
    "FN-Content": "FN - Content API",
    "FN-Discovery-Search-Service": "FN - Discovery Search Service",
    "FN-Discovery-Service": "FN - Discovery Service",
    "FN-Habanero-Service": "FN - Habanero Service",
    "FN-Hotconfig": "FN Hotconfig",
    "FN-Service": "FN Service (Fortnite MCP)",
    "FriendsService": "Friends Service",
    "FulfillmentService": "Fulfillment Service",
    "GlobalService": "Global Service",
    "GraphQL": "GraphQL",
    "IPDataService": "IP Data Service",
    "InteractionsService": "Interactions Service",
    "KWS": "KWS",
    "LauncherService": "Launcher Service",
    "LibraryService": "Library Service",
    "LightswitchService": "Lightswitch Service",
    "LinksService": "Links Service",
    "NellyService": "Nelly Service",
    "PRMDialogService": "PRM Dialog Service",
    "PartyService": "Party Service",
    "PersonaService": "Persona Service",
    "PopsService": "Player Overview Page Service (pops)",
    "PresenceService": "Presence Service",
    "PublicKeyService": "Public Key Service",
    "StatsProxyService": "Stats Proxy Service",
    "TagManagementService": "Tag Management Service",
    "UserSearchService": "User Search Service",
    "WaitingRoomService": "Waiting Room Service",
    "WaspService": "Wasp Service",
    "Web": "Web APIs",
    "WexService": "Wex Service",
    "EpicGamesStore": "Epic Games Store",
    "PlaystationStore": "PlayStation Store",
    "EpicGames": "Epic Games",
}

WEB_SUBSERVICE = {
    "Fortnite": "Web - Fortnite website",
    "Id": "Web - Id",
    "UE": "Web - UE",
    "Affiliate": "Web - Affiliate (SAC)",
    "Redeem": "Web - Redeem",
}

CATEGORY_RULES = [
    # (category, regex on lowercased service + title + path + filename, path parameters removed)
    ("affiliate", r"affiliat|creator-code|support-a-creator|\bsac\b"),
    ("marketplace", r"marketplace|review reply|seller"),
    ("save-the-world", r"\bstw\b|save the world|homebase|world/info|mission alert|collectionbook|outpost|theater|survivor|defender|hero loadout"),
    ("service-infrastructure", r"healthcheck|health check|\btask\b|/v1/report|enabled_features|allowed-name-chars|version-probe|clientfeaturekeys|entitlementcheck"),
    ("assets-build", r"dataasset|data-asset|\bdad\b|artifact|gamefile|changelist|assets?/|manifest"),
    ("media-upload", r"emerald|upload|video-clip|cosplay|screenshot|\bclips?\b"),
    ("music-tracks", r"\btracks?\b|spark|radio|music|\bhub\b"),
    ("messaging-motd", r"\bmotd\b|dialogue|\bprm\b|push|notification|channel"),
    ("authentication", r"oauth|/auth|token|grant|device_auth|mfa|login|jwt|\bkws\b|publickey|public-key|externalauth|exchange_code|devicecode"),
    ("account", r"account|identity|persona|/users?/|userid|epicid|email|consent|corrections|displayname|country|/id/api"),
    ("player-overview", r"\bpops\b|player overview|player-page|/page/v1"),
    ("party", r"party|parties"),
    ("matchmaking", r"matchmak|/match|\bsession\b|queues?/|lobby|\bregion\b"),
    ("creative-discovery", r"creative|island|discovery|playlist|\bugc\b|mapcode|featured|linkcode|\bsurface"),
    ("store-commerce", r"catalog|\bstore\b|storefront|offer|price|purchase|receipt|\bgift|entitlement|fulfillment|keychain|currency|\bmtx\b|coupon|subscription|redeem|\bcodes?\b"),
    ("competitive-stats", r"\bstats?\b|statsproxy|leaderboard|tournament|competition|competitive|\bevents?\b|ranking|\bscore"),
    ("social", r"\bfriends?\b|presence|social|\bchats?\b|interaction|blocklist|\binvites?\b|\brequests?\b|persona"),
    ("cloud-save", r"cloudstorage|cloud-storage|cloudsave|cloud_save"),
    ("content-config", r"content|\bcms\b|hotconfig|hotfix|\bconfig\b|links?/|lightswitch|\btags?\b|blog|news|calendar|versioncheck|\bversions?/|\blocale\b|ipdata|\bgeo\b"),
    ("settings-privacy", r"privacy|settings?|options|preference|parental|blocklist"),
    ("inventory-progression", r"profile|inventory|\bitems?\b|\bquests?\b|challenge|reward|\blevels?\b|\bxp\b|battlepass|battle-pass|locker|cosmetic|loadout|collection|expedition|upgrade|craft|consumable|teamperk|archetype"),
    ("platform", r"launcher|librar|egsplatform|egs-platform|/platform|install|manifest|fulfillment|sandbox"),
    ("telemetry-analytics", r"wasp|telemetry|analytic|metric|statsproxy|ipdata"),
    ("web-page", r"www\.fortnite\.com|www\.epicgames\.com|accountinfo|website|/fortnite/competitive|/:locale/"),
    ("playstation-store", r"playstation|psn"),
    ("epic-games-store", r"epicgames\.com/store|epicgamesstore|storefront|promotion|freegames|productmapping|\begs\b|/egs/|publisher-index|critic-review"),
]

QUERY_VERBS = r"query|search|get|list|check|validat|lookup|resolve|calculat|verify|find|read|status|info|fetch|describe|preview|evaluate|count|batch"
MUTATE_VERBS = r"create|update|delete|set|add|remove|claim|purchase|send|join|leave|invit|kick|promot|apply|grant|accept|decline|redeem|equip|slot|assign|upgrade|activate|abandon|reroll|mark|put|post|patch|enable|disable|link|unlink|report|vote|track|refresh|revoke|put|clear|buy|transfer|request"


def read_text(p: Path) -> str:
    return p.read_text(encoding="utf-8", errors="replace").replace("\r\n", "\n").replace("\r", "\n")


def slugify(s: str) -> str:
    s = s.lower()
    s = re.sub(r"[^a-z0-9]+", "-", s)
    return s.strip("-")


def service_for(rel: Path) -> str:
    parts = rel.parts
    if parts[0] == "EpicGames" and len(parts) > 2 and parts[1] == "Web":
        return WEB_SUBSERVICE.get(parts[2], "Web - " + parts[2])
    if parts[0] == "EpicGames" and len(parts) > 1:
        return SERVICE_NAMES.get(parts[1], parts[1])
    return SERVICE_NAMES.get(parts[0], parts[0])


def split_sections(lines, start_idx):
    """Return list of (heading, start_line, end_line) for '## ' headings after start_idx."""
    heads = []
    for i in range(start_idx, len(lines)):
        m = re.match(r"^##\s+(.+?)\s*$", lines[i])
        if m and not m.group(1).startswith("[h2]"):
            heads.append((m.group(1).strip(), i))
    out = []
    for n, (h, i) in enumerate(heads):
        end = heads[n + 1][1] if n + 1 < len(heads) else len(lines)
        out.append((h, i, end))
    return out


def parse_kv_lines(block_lines):
    """Parse `name`: description lines and table rows."""
    items = []
    for raw in block_lines:
        line = raw.strip()
        m = re.match(r"^`([^`]+)`\s*:\s*(.*)$", line)
        if m:
            items.append({"name": m.group(1).strip(), "description": clean(m.group(2))})
            continue
        if line.startswith("|") and line.count("|") >= 2:
            cells = [c.strip() for c in line.strip("|").split("|")]
            if not cells or set("".join(cells)) <= set("-: "):
                continue
            if cells[0].lower() in ("name", "parameter", "param", "key", "header", "environment", "profileid", "profile"):
                continue
            items.append({"name": cells[0].strip("`"), "description": clean(" | ".join(c for c in cells[1:] if c))})
    # de-duplicate consecutive repeats caused by wrapped tables
    dedup = []
    for it in items:
        if dedup and dedup[-1] == it:
            continue
        dedup.append(it)
    return dedup


def clean(s: str) -> str:
    s = s.replace("<br/>", " ").replace("<br>", " ").replace("\\", " ")
    s = re.sub(r"\s+", " ", s)
    return s.strip()


def extract_code_blocks(lines):
    blocks = []
    i = 0
    while i < len(lines):
        m = re.match(r"^\s*```(\w*)\s*$", lines[i])
        if m:
            lang = m.group(1)
            start = i
            i += 1
            body = []
            while i < len(lines) and not re.match(r"^\s*```\s*$", lines[i]):
                body.append(lines[i])
                i += 1
            label = ""
            for j in range(start - 1, max(-1, start - 6), -1):
                t = lines[j].strip()
                if t:
                    label = clean(t).strip("*_ ")
                    break
            blocks.append({"lang": lang, "start": start, "label": label, "body": "\n".join(body)})
        i += 1
    return blocks


def top_level_keys(raw: str):
    """Best effort top-level JSON keys from an example block."""
    try:
        obj = json.loads(raw)
        if isinstance(obj, dict):
            return list(obj.keys())
        if isinstance(obj, list) and obj and isinstance(obj[0], dict):
            return ["[] " + k for k in obj[0].keys()]
        return []
    except Exception:
        pass
    keys = []
    depth = 0
    in_str = False
    esc = False
    cur = []
    i = 0
    token_start = -1
    while i < len(raw):
        ch = raw[i]
        if in_str:
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == '"':
                in_str = False
                token = "".join(cur)
                rest = raw[i + 1: i + 40].lstrip()
                if depth == 1 and token and rest.startswith(":") and token not in keys:
                    keys.append(token)
                cur = []
        else:
            if ch == '"':
                in_str = True
                cur = []
            elif ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
        i += 1
    return keys


def trim(s: str, n: int) -> str:
    if len(s) <= n:
        return s
    return s[:n].rstrip() + "\n... [truncated, see source file]"


def detect_read_state(method: str, path: str, title: str):
    words = [w for w in re.split(r"[^a-z0-9]+", (path + " " + title).lower()) if w]
    methods_read = {"GET", "HEAD", "OPTIONS"}
    methods_write = {"PUT", "PATCH", "DELETE"}
    if method in methods_read:
        return True, False, False, "HTTP %s is a read method." % method
    if method in methods_write:
        return False, True, False, "HTTP %s changes server-side state." % method
    if method == "POST":
        is_query = any(re.search(r"^(?:query|search|get|list|check|validat|lookup|resolve|calculat|verify|find|read|status|info|fetch|describe|preview|evaluate|count|batch)", w) for w in words)
        is_mutate = any(re.search(r"^(?:create|update|delete|set|add|remove|claim|purchase|send|join|leave|invit|kick|promot|apply|grant|accept|decline|redeem|equip|slot|assign|upgrade|activate|abandon|reroll|mark|enable|disable|link|unlink|report|vote|track|refresh|revoke|clear|buy|transfer|request|block|unblock|log|logout|heal|cancel|register|lock|submit|save|write|upload|generate|complete|init|start|stop|reset|change|modify|edit|rename|move|copy|merge|push|publish|archive|restore|confirm|approve|reject|deny|finish|finalize|commit|issue|invalidate)", w) for w in words)
        if is_mutate:
            return False, True, False, "HTTP POST; the name/path reads as an action or mutation."
        if is_query:
            return False, False, True, ("HTTP POST, but the name/path reads as a query "
                                        "(%s); the documentation does not state side effects." % title)
        return False, True, False, "HTTP POST; the documentation describes a mutation or an action."
    return False, False, True, "Method not in a known class."


def category_list(service: str, path: str, title: str, filename: str):
    clean_path = re.sub(r":[A-Za-z]+\??", "", path)
    hay = " ".join([service, clean_path, title, filename]).lower()
    cats = []
    for cat, rx in CATEGORY_RULES:
        if re.search(rx, hay):
            cats.append(cat)
    if not cats:
        cats = ["uncategorized"]
    return cats


def parse_http_file(rel: Path):
    lines = read_text(REPO / rel).split("\n")
    url_idx = [i for i, l in enumerate(lines) if re.match(r"^\**URL\**\s*:\s*\S", l)]
    entries = []
    for n, ui in enumerate(url_idx):
        url = re.sub(r"^\**URL\**\s*:\s*", "", lines[ui]).replace("<br/>", "").replace("<br>", "").strip()
        url = url.split()[0].strip("`")
        method = ""
        for j in range(ui + 1, min(len(lines), ui + 6)):
            m = re.match(r"^\**Method\**\s*:\s*`?([A-Za-z]+)`?", lines[j].strip())
            if m:
                method = m.group(1).upper()
                break
        if not method:
            for j in range(max(0, ui - 5), ui):
                m = re.match(r"^\**Method\**\s*:\s*`?([A-Za-z]+)`?", lines[j].strip())
                if m:
                    method = m.group(1).upper()
                    break
        auth = ""
        for j in range(ui + 1, min(len(lines), ui + 8)):
            m = re.match(r"^\**Auth Required\**\s*:\s*(.*)$", lines[j].strip())
            if m:
                auth = clean(m.group(1))
                break
        title = ""
        title_idx = 0
        for j in range(ui, -1, -1):
            if re.match(r"^#{1,3}\s+\S", lines[j]):
                title = clean(re.sub(r"^#{1,3}\s+", "", lines[j]))
                title_idx = j
                break
        if title.lower() in ("request", "body", "parameters", "path parameters", "query parameters", "headers", "example request"):
            for j, l in enumerate(lines):
                if re.match(r"^#\s+\S", l):
                    title = clean(re.sub(r"^#\s+", "", l))
                    title_idx = j
                    break
        if not title:
            title = rel.stem
        if len(url_idx) > 1:
            title = "%s (endpoint %d of %d)" % (title, n + 1, len(url_idx))

        # description: non-empty lines between title and URL, excluding metadata lines
        desc_lines = []
        for j in range(title_idx + 1, ui):
            t = lines[j].strip()
            if not t:
                continue
            if re.match(r"^\**URL\**\s*:", t) or re.match(r"^\**Method\**\s*:", t) or re.match(r"^\**Auth Required\**\s*:", t):
                continue
            desc_lines.append(t)
        desc = clean(" ".join(desc_lines))
        title_desc = title
        if re.search(r"\s[-\u2013]\s", title_desc):
            segs = [s for s in re.split(r"\s[-\u2013]\s", title_desc) if s.strip()]
            title_desc = segs[-1] if segs and len(segs[-1].strip()) > 3 else " ".join(segs[1:] if len(segs) > 1 else segs)
        if ": " in title_desc:
            title_desc = title_desc.split(": ", 1)[1]
        title_desc = title_desc.strip()
        if desc:
            desc_source = "prose"
        elif title_desc and len(title_desc) > 3 and title_desc.lower() not in ("readme", "hosts"):
            desc = title_desc
            desc_source = "title"
        else:
            desc_source = "none"

        sections = split_sections(lines, ui)
        path_params, params, query_params, headers, other_sections = [], [], [], [], []
        for h, s, e in sections:
            body_lines = lines[s + 1:e]
            hl = h.lower()
            if "path parameter" in hl:
                path_params += parse_kv_lines(body_lines)
            elif "query parameter" in hl:
                query_params += parse_kv_lines(body_lines)
            elif hl.startswith("parameter") or hl == "parameters":
                params += parse_kv_lines(body_lines)
            elif hl.startswith("header"):
                headers += parse_kv_lines(body_lines)
            else:
                text = clean(" ".join(body_lines))
                other_sections.append({"heading": h, "text": trim(text, 2000)})

        blocks = extract_code_blocks(lines)
        first_rule = next((i for i, l in enumerate(lines) if l.strip() == "---"), None)
        request_body = None
        request_example = None
        responses = []
        for b in blocks:
            if b["start"] < ui:
                continue
            label = b["label"].lower()
            under_body = any(h.lower() in ("body", "request") and s < b["start"] < e for h, s, e in sections)
            if re.search(r"example (request|body)|request example", label):
                if request_example is None:
                    request_example = {"label": b["label"], "raw": b["body"], "lang": b["lang"]}
                    continue
            if re.search(r"example|response", label):
                responses.append({"label": b["label"], "raw": b["body"], "lang": b["lang"]})
                continue
            if under_body or (first_rule is not None and b["start"] < first_rule and request_body is None):
                if request_body is None:
                    request_body = {"raw": b["body"], "lang": b["lang"], "label": b["label"]}
                    continue
            if first_rule is not None and b["start"] > first_rule:
                responses.append({"label": b["label"], "raw": b["body"], "lang": b["lang"]})
            elif request_body is None:
                request_body = {"raw": b["body"], "lang": b["lang"], "label": b["label"]}

        response_shape = []
        for r in responses:
            for k in top_level_keys(r["raw"]):
                if k not in response_shape:
                    response_shape.append(k)
        # documented field notes: only lines after the first example-response block
        resp_starts = [b["start"] for b in blocks
                       if b["start"] > ui and re.search(r"example|response", b["label"], re.I)]
        resp_notes = []
        if resp_starts:
            for j in range(min(resp_starts), len(lines)):
                m = re.match(r"^`([^`]+)`\s*:\s*(.+)$", lines[j].strip())
                if m:
                    resp_notes.append({"name": m.group(1), "description": clean(m.group(2))})

        links = re.findall(r"\]\((\.{1,2}/[^)]+\.md[^)]*)\)", "\n".join(lines))
        related = []
        for l in links:
            target = os.path.normpath(os.path.join(str(rel.parent), l))
            if target not in related:
                related.append(target)

        split = url.split("://", 1)
        host = split[0] if len(split) == 1 else split[0]
        rest = split[1] if len(split) > 1 else url
        host = rest.split("/")[0]
        path = "/" + "/".join(rest.split("/")[1:]) if "/" in rest else "/"
        path = path.split("#")[0]

        # status-only example responses, e.g. '*Example Response*: Status 204'
        for j, l in enumerate(lines):
            m = re.match(r"^\*+Example Response([^*]*)\*+\s*:?\s*(.*)$", l.strip())
            if m and j > ui:
                note = clean(m.group(1) + " " + m.group(2))
                if note and (re.search(r"\b[1-5]\d\d\b", note) or re.search(r"status", note, re.I)):
                    responses.append({"label": "Example Response", "raw": "", "lang": "", "statusNote": note})
        has_desc = bool(desc)
        has_params = bool(path_params or params or query_params)
        has_body = request_body is not None
        has_req_example = request_example is not None
        has_resp_example = any(r["raw"].strip() or r.get("statusNote") for r in responses)
        has_auth = bool(auth)
        score = (1.0 if desc_source == "prose" else 0.5 if desc_source == "title" else 0.0)
        score += sum([1.0 if (has_params or has_body) else 0.0, 1.0 if has_resp_example else 0.0,
                      0.5 if has_auth else 0.0])
        if score >= 3.0:
            conf = "HIGH"
        elif score >= 1.5:
            conf = "MEDIUM"
        elif score > 0:
            conf = "LOW"
        else:
            conf = "UNKNOWN"

        ro, sc, unk, why = detect_read_state(method, path, title)
        evidence_parts = ["Parsed from %s line %d (URL and Method lines)." % (rel.as_posix(), ui + 1)]
        if desc_source == "prose":
            evidence_parts.append("File has a prose description.")
        elif desc_source == "title":
            evidence_parts.append("No prose description; the intended purpose is the page title.")
        else:
            evidence_parts.append("No description at all.")
        if has_resp_example:
            evidence_parts.append("Example response present.")
        else:
            evidence_parts.append("No example response.")
        if has_params or has_body:
            evidence_parts.append("Request input documented.")
        else:
            evidence_parts.append("No request parameters or body documented.")
        if not has_auth:
            evidence_parts.append("Auth requirement not documented.")

        entries.append({
            "id": slugify(rel.as_posix()) + ("-m%d" % (n + 1) if len(url_idx) > 1 else ""),
            "kind": "http",
            "title": title,
            "service": service_for(rel),
            "method": method,
            "url": url,
            "host": host,
            "path": path,
            "categories": category_list(service_for(rel), path, title, rel.name),
            "readOnly": ro,
            "stateChanging": sc,
            "unknown": unk,
            "confidence": conf,
            "evidence": " ".join(evidence_parts),
            "source": {"file": rel.as_posix(), "line": ui + 1},
            "description": desc,
            "descriptionSource": desc_source,
            "auth": {"required": auth.lower().startswith("yes"), "documented": has_auth, "text": auth},
            "authRequired": auth.strip().lower() != "no",
            "pathParams": path_params,
            "queryParams": query_params,
            "parameters": params,
            "headers": headers,
            "requestBody": ({"raw": trim(request_body["raw"], 8000), "lang": request_body["lang"],
                             "shape": top_level_keys(request_body["raw"])} if request_body else None),
            "requestExample": ({"label": request_example["label"], "raw": trim(request_example["raw"], 8000)} if request_example else None),
            "responses": [{"label": r["label"], "raw": trim(r["raw"], 8000)} for r in responses][:6],
            "responseShape": response_shape,
            "responseNotes": resp_notes[:25],
            "otherSections": other_sections,
            "relatedDocs": related,
            "schemaReference": ("Inline JSON examples in the page only; the repository has no shared schema/model files. "
                                + ("Links: " + ", ".join(related[:5]) if related else "")),
            "coverage": {"description": has_desc, "proseDescription": desc_source == "prose",
                         "requestInput": has_params or has_body, "requestBody": has_body,
                         "requestExample": has_req_example, "responseExample": has_resp_example,
                         "auth": has_auth, "schema": bool(response_shape or path_params or params or query_params)},
            "functionality": " ".join([title, path, " ".join(category_list(service_for(rel), path, title, rel.name))]).lower(),
        })
    return entries


def parse_operation_file(rel: Path, service_label: str, profile_kind: str):
    lines = read_text(REPO / rel).split("\n")
    title = rel.stem
    title_idx = 0
    for i, l in enumerate(lines):
        if re.match(r"^#\s+\S", l):
            title = clean(re.sub(r"^#\s+", "", l))
            title_idx = i
            break
    desc = ""
    profiles = ""
    for l in lines:
        m = re.match(r"^\**Description\**\s*:\s*(.+)$", l.strip())
        if m and not desc:
            desc = clean(m.group(1))
        m = re.match(r"^\**Profiles\**\s*:\s*(.+)$", l.strip())
        if m and not profiles:
            profiles = clean(m.group(1))
    blocks = extract_code_blocks(lines)
    body = None
    examples = []
    for b in blocks:
        if body is None:
            body = b
        else:
            examples.append(b)
    req_body = None
    if body:
        req_body = {"raw": trim(body["body"], 8000), "lang": body["lang"], "shape": top_level_keys(body["body"])}
    resp = [{"label": b["label"], "raw": trim(b["body"], 6000)} for b in examples][:3]
    has_desc = bool(desc)
    has_body = req_body is not None
    score = sum([has_desc, has_body, bool(profiles)])
    conf = "HIGH" if score >= 3 else ("MEDIUM" if score == 2 else "LOW")
    template = ("https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/game/v2/profile/:accountId/:route/"
                + title) if profile_kind == "fn" else ("https://wex-public-service-live-prod.ol.epicgames.com/wex/api/game/v2/profile/:accountId/"
                                                      + title)
    cats = [c for c in category_list(service_label, title, desc, rel.name)]
    if cats == ["uncategorized"]:
        cats = []
    cats = list(dict.fromkeys(cats + ["profile-operation"]))
    return {
        "id": slugify(rel.as_posix()),
        "kind": "profile-operation",
        "title": title,
        "service": service_label,
        "method": "POST",
        "url": template,
        "host": "fngw-mcp-gc-livefn.ol.epicgames.com" if profile_kind == "fn" else "wex-public-service-live-prod.ol.epicgames.com",
        "path": ("/fortnite/api/game/v2/profile/:accountId/:route/" + title) if profile_kind == "fn" else ("/wex/api/game/v2/profile/:accountId/" + title),
        "categories": cats,
        "readOnly": False,
        "stateChanging": True,
        "unknown": False,
        "confidence": conf,
        "evidence": ("Parsed from %s line %d (operation heading, Description, Profiles, Body). "
                     "The repo documents this as a profile operation sent to the MCP profile endpoint, "
                     "not as its own HTTP route." % (rel.as_posix(), title_idx + 1)),
        "source": {"file": rel.as_posix(), "line": title_idx + 1},
        "description": desc,
        "descriptionSource": "prose" if desc else "none",
        "auth": {"required": True, "documented": False,
                 "text": "Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md)"},
        "authRequired": True,
        "pathParams": [{"name": "accountId", "description": "Account id (documented on the profile endpoint page)"},
                       {"name": "route", "description": "Route, normally 'client'"},
                       {"name": "operation", "description": title}],
        "queryParams": [{"name": "profileId", "description": "Profile id; documented default common_core"}] if profile_kind == "fn" else [],
        "parameters": [],
        "headers": [],
        "requestBody": req_body,
        "requestExample": None,
        "responses": resp,
        "responseShape": [],
        "responseNotes": [],
        "otherSections": [{"heading": "Profiles", "text": profiles}] if profiles else [],
        "relatedDocs": [rel.parent.as_posix() + "/README.md"] if (rel.parent / "README.md").exists() else [],
        "schemaReference": ("MCP profile envelope documented at %s; this operation changes profile data (%s)."
                            % (("EpicGames/FN-Service/Game/Profile/README.md" if profile_kind == "fn"
                                else "EpicGames/WexService/Game/Profile/README.md"), profiles or "profile not stated")),
        "coverage": {"description": has_desc, "requestInput": has_body, "requestExample": has_body,
                     "responseExample": bool(resp), "auth": False, "schema": bool(req_body and req_body["shape"])},
        "profile": profiles,
        "functionality": " ".join([title, desc, " ".join(cats)]).lower(),
    }


def parse_notification_file(rel: Path):
    lines = read_text(REPO / rel).split("\n")
    title = rel.stem
    title_idx = 0
    for i, l in enumerate(lines):
        if re.match(r"^#\s+\S", l):
            title = clean(re.sub(r"^#\s+", "", l))
            title_idx = i
            break
    desc = ""
    ops = []
    for l in lines:
        m = re.match(r"^\**Description\**\s*:\s*(.+)$", l.strip())
        if m and not desc:
            desc = clean(m.group(1))
        m = re.match(r"^\**Operations\**\s*:\s*(.+)$", l.strip())
        if m:
            ops += re.findall(r"\[([^\]]+)\]\(([^)]+)\)", l)
    blocks = extract_code_blocks(lines)
    body = blocks[0] if blocks else None
    return {
        "id": slugify(rel.as_posix()),
        "kind": "notification",
        "title": title,
        "service": "FN Service (Fortnite MCP)",
        "method": "N/A",
        "url": "",
        "host": "",
        "path": "",
        "categories": ["profile-notification"] + category_list("FN Service", title, desc, rel.name),
        "readOnly": False, "stateChanging": False, "unknown": True,
        "confidence": "HIGH" if desc else "LOW",
        "evidence": "Notification payload documented in %s line %d; it is returned inside profile operation responses, not called by the client." % (rel.as_posix(), title_idx + 1),
        "source": {"file": rel.as_posix(), "line": title_idx + 1},
        "description": desc,
        "auth": {"required": False, "documented": False, "text": "Not an endpoint; no auth applies."},
        "pathParams": [], "queryParams": [], "parameters": [], "headers": [],
        "requestBody": None, "requestExample": None,
        "responses": [{"label": "Notification payload", "raw": trim(body["body"], 6000)}] if body else [],
        "responseShape": top_level_keys(body["body"]) if body else [],
        "responseNotes": [],
        "otherSections": [{"heading": "Operations", "text": "; ".join(a for a, b in ops)}] if ops else [],
        "relatedDocs": [os.path.normpath(os.path.join(rel.parent.as_posix(), b)) for a, b in ops],
        "coverage": {"description": bool(desc), "requestInput": False, "requestExample": False,
                     "responseExample": bool(body), "auth": False, "schema": bool(body)},
        "functionality": " ".join([title, desc, "notification"]).lower(),
    }


def main():
    files = sorted(p for p in REPO.rglob("*.md")
                   if ".git" not in p.parts and p.relative_to(REPO).parts[0] in ("EpicGames", "EpicGamesStore", "PlaystationStore"))
    endpoints, ops, notifs, other_docs = [], [], [], []
    for p in files:
        rel = p.relative_to(REPO)
        text = read_text(p)
        if re.search(r"^\**URL\**\s*:\s*\S", text, re.M) and re.search(r"^\**Method\**\s*:", text, re.M):
            endpoints += parse_http_file(rel)
        elif rel.parts[:1] == ("EpicGames",) and "Operations" in rel.parts and rel.name != "README.md":
            svc = "FN Service (Fortnite MCP)" if rel.parts[1] == "FN-Service" else SERVICE_NAMES.get(rel.parts[1], rel.parts[1])
            kind = "fn" if rel.parts[1] == "FN-Service" else "wex"
            ops.append(parse_operation_file(rel, svc, kind))
        elif rel.parts[:1] == ("EpicGames",) and "operations" in rel.parts and rel.name != "README.md":
            svc = SERVICE_NAMES.get(rel.parts[1], rel.parts[1])
            ops.append(parse_operation_file(rel, svc, "wex"))
        elif rel.parts[:1] == ("EpicGames",) and "Notifications" in rel.parts and rel.name != "README.md":
            notifs.append(parse_notification_file(rel))
        else:
            first = ""
            for l in text.split("\n"):
                if l.strip():
                    first = clean(l)
                    break
            other_docs.append({"file": rel.as_posix(), "title": first})

    catalog = endpoints + ops
    catalog.sort(key=lambda e: (e["service"], e["path"], e["method"], e["title"]))
    payload = {
        "generated_from": "https://github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation",
        "repo_commit_note": "shallow clone HEAD at parse time",
        "counts": {"http_endpoints": len(endpoints), "profile_operations": len(ops), "catalog_total": len(catalog),
                   "notifications": len(notifs), "other_docs": len(other_docs)},
        "endpoints": catalog,
        "notifications": notifs,
        "other_docs": other_docs,
    }
    OUT_JSON.parent.mkdir(parents=True, exist_ok=True)
    OUT_JSON.write_text(json.dumps(payload, indent=1, ensure_ascii=False), encoding="utf-8")
    (BASE / "data").mkdir(exist_ok=True)
    OUT_STATS.write_text(json.dumps(summarize(catalog, notifs, other_docs, files), indent=1), encoding="utf-8")
    write_markdown(payload)
    print(json.dumps(payload["counts"], indent=1))


def summarize(catalog, notifs, other_docs, files):
    from collections import Counter
    cats = Counter()
    for e in catalog:
        for c in e["categories"]:
            cats[c] += 1
    svc = Counter(e["service"] for e in catalog)
    meth = Counter(e["method"] for e in catalog)
    conf = Counter(e["confidence"] for e in catalog)
    http = [e for e in catalog if e["kind"] == "http"]
    ops = [e for e in catalog if e["kind"] == "profile-operation"]
    def cov(lst, key):
        return sum(1 for e in lst if e["coverage"][key])
    return {
        "repo_files_scanned": len(files),
        "http_endpoints": len(http),
        "profile_operations": len(ops),
        "catalog_total": len(catalog),
        "notifications": len(notifs),
        "methods": dict(meth),
        "services": dict(svc.most_common()),
        "categories": dict(cats.most_common()),
        "confidence": dict(conf),
        "readOnly": sum(1 for e in catalog if e["readOnly"]),
        "stateChanging": sum(1 for e in catalog if e["stateChanging"]),
        "unknown": sum(1 for e in catalog if e["unknown"]),
        "http_coverage": {
            "description": cov(http, "description"),
            "proseDescription": cov(http, "proseDescription"),
            "requestInput": cov(http, "requestInput"),
            "requestBody": cov(http, "requestBody"),
            "requestExample": cov(http, "requestExample"),
            "responseExample": cov(http, "responseExample"),
            "auth": cov(http, "auth"),
            "schema": cov(http, "schema"),
        },
        "op_coverage": {
            "description": cov(ops, "description"),
            "requestInput": cov(ops, "requestInput"),
            "responseExample": cov(ops, "responseExample"),
        },
        "no_description": sum(1 for e in catalog if not e["description"]),
        "title_only_description": sum(1 for e in catalog if e.get("descriptionSource") == "title"),
        "no_examples": sum(1 for e in catalog if not e["coverage"]["responseExample"] and not e["coverage"]["requestExample"]),
        "incomplete_schema": sum(1 for e in catalog if not e["coverage"]["schema"]),
        "hosts": dict(Counter(e["host"] for e in http).most_common()),
        "other_docs": len(other_docs),
    }


def write_markdown(payload):
    out = []
    out.append("# Endpoint Catalog — FortniteEndpointsDocumentation\n")
    out.append("Generated by `tools/parse_repo.py` from a static clone of "
               "[FortniteEndpointsDocumentation](https://github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation). "
               "Every entry below comes from a markdown file in the clone; the `source` line gives the file and the "
               "line of the `URL:` (or operation heading) line. No request was sent to any host.\n")
    c = payload["counts"]
    out.append("## How to read this catalog\n")
    out.append("- **Format found**: plain markdown pages, one operation per page, using a fixed template: "
               "`## Service - Title`, then `URL:`, `Method:`, `Auth Required:`, optional `## Path Parameters`, "
               "`## Parameters`, `## Query Parameters`, `## Headers`, a request body JSON block, `---`, and "
               "`*Example Response*` JSON blocks. There are no OpenAPI/Swagger files in the repo "
               "(the only `.yml` files are GitHub issue templates).\n")
    out.append("- **Entry types**: `http` = a documented HTTP route (%d). `profile-operation` = an operation sent to "
               "the Fortnite MCP profile endpoint `POST /fortnite/api/game/v2/profile/:accountId/:route/:operation` "
               "(%d). Notifications are listed in the appendix; they are response payloads, not callable endpoints.\n"
               % (c["http_endpoints"], c["profile_operations"]))
    out.append("- **readOnly / stateChanging / unknown**: derived from the HTTP method, with POST entries that read as "
               "queries marked `unknown` when the docs do not state side effects. This is a documentation-based "
               "classification, not a runtime observation.\n")
    out.append("- **confidence**: HIGH = description + (request input or params) + example response + auth, "
               "MEDIUM = two of those, LOW = one or none. `UNKNOWN` when nothing is documented.\n")
    out.append("- `-` means the documentation does not give the value. Nothing was invented.\n\n")

    services = {}
    for e in payload["endpoints"]:
        services.setdefault(e["service"], []).append(e)
    out.append("## Contents\n")
    for s in sorted(services):
        out.append("- [%s](#%s) — %d entries\n" % (s, slugify(s), len(services[s])))
    out.append("\n---\n\n")

    for s in sorted(services):
        out.append("## %s\n" % s)
        out.append("%d entries. Service path in repo: `%s`.\n" % (
            len(services[s]), os.path.commonpath([e["source"]["file"] for e in services[s]])))
        for e in services[s]:
            out.append("### `%s` %s\n" % (e["method"], e["path"]))
            out.append("| field | value |\n|---|---|\n")
            out.append("| id | `%s` |\n" % e["id"])
            out.append("| title | %s |\n" % md_e(e["title"]))
            out.append("| service | %s |\n" % md_e(e["service"]))
            out.append("| method | `%s` |\n" % e["method"])
            out.append("| URL | `%s` |\n" % e["url"])
            out.append("| host | `%s` |\n" % (e["host"] or "-"))
            out.append("| categories | %s |\n" % (", ".join("`%s`" % x for x in e["categories"])))
            out.append("| access | %s |\n" % ("read-only" if e["readOnly"] else ("state-changing" if e["stateChanging"] else "unknown")))
            out.append("| confidence | **%s** |\n" % e["confidence"])
            out.append("| auth | %s |\n" % (md_e(e["auth"]["text"]) if e["auth"]["documented"] or e["kind"] == "profile-operation" else "not documented"))
            out.append("| source | `%s#L%d` |\n" % (e["source"]["file"], e["source"]["line"]))
            out.append("| kind | `%s` |\n\n" % e["kind"])
            if e["description"]:
                out.append("**Description:** %s%s\n\n" % (
                    md_e(e["description"]),
                    " _(derived from the page title; the file has no prose description)_" if e.get("descriptionSource") == "title" else ""))
            else:
                out.append("**Description:** _Not documented. The title is the only text in the file._\n\n")
            if e.get("profile"):
                out.append("**Profiles:** `%s`\n\n" % e["profile"])
            if e["pathParams"]:
                out.append("**Path parameters:**\n\n")
                for p in e["pathParams"]:
                    out.append("- `%s`: %s\n" % (p["name"], md_e(p["description"]) or "-"))
                out.append("\n")
            if e["queryParams"]:
                out.append("**Query parameters:**\n\n")
                for p in e["queryParams"]:
                    out.append("- `%s`: %s\n" % (p["name"], md_e(p["description"]) or "-"))
                out.append("\n")
            if e["parameters"]:
                out.append("**Parameters / body fields:**\n\n")
                for p in e["parameters"]:
                    out.append("- `%s`: %s\n" % (p["name"], md_e(p["description"]) or "-"))
                out.append("\n")
            if e["headers"]:
                out.append("**Headers:**\n\n")
                for p in e["headers"]:
                    out.append("- `%s`: %s\n" % (p["name"], md_e(p["description"]) or "-"))
                out.append("\n")
            if e["requestBody"]:
                out.append("**Request body shape** (top-level keys): %s\n\n" % (
                    ", ".join("`%s`" % k for k in e["requestBody"]["shape"]) if e["requestBody"]["shape"] else "_not parseable as JSON_"))
                out.append("```json\n%s\n```\n\n" % trim(e["requestBody"]["raw"], 1200))
            elif e["kind"] == "http":
                out.append("**Request body:** _not documented._\n\n")
            if e["requestExample"]:
                out.append("**Example request** (%s):\n\n```json\n%s\n```\n\n" % (md_e(e["requestExample"]["label"]), trim(e["requestExample"]["raw"], 1200)))
            if e["responseShape"]:
                out.append("**Response shape** (top-level keys): %s\n\n" % ", ".join("`%s`" % k for k in e["responseShape"]))
            for r in e["responses"]:
                if r.get("statusNote"):
                    out.append("**Example response** (%s): %s\n\n" % (md_e(r["label"]) or "unlabelled", md_e(r["statusNote"])))
                else:
                    out.append("**Example response** (%s):\n\n```json\n%s\n```\n\n" % (md_e(r["label"]) or "unlabelled", trim(r["raw"], 1200)))
            if not e["responses"] and e["kind"] == "http":
                out.append("**Example response:** _not documented._\n\n")
            if e["responseNotes"]:
                out.append("**Documented response fields:**\n\n")
                for n in e["responseNotes"][:10]:
                    out.append("- `%s`: %s\n" % (n["name"], md_e(n["description"]) or "-"))
                out.append("\n")
            for o in e["otherSections"]:
                out.append("**%s:** %s\n\n" % (md_e(o["heading"]), md_e(o["text"])))
            out.append("**Shared schema/model:** %s\n\n" % schema_note(e))
            out.append("**Evidence:** %s\n\n" % md_e(e["evidence"]))
            out.append("---\n\n")

    out.append("## Appendix A — Profile notifications (%d)\n\n" % len(payload["notifications"]))
    out.append("These are payloads returned inside profile operation responses (`notifications` array). "
               "The client does not call them. They are listed here for completeness, not counted as endpoints.\n\n")
    out.append("| notification | description | source | shape |\n|---|---|---|---|\n")
    for n in payload["notifications"]:
        out.append("| `%s` | %s | `%s#L%d` | %s |\n" % (
            n["title"], md_e(n["description"]) or "-", n["source"]["file"], n["source"]["line"],
            ", ".join("`%s`" % k for k in n["responseShape"][:8]) or "-"))
    out.append("\n## Appendix B — Documentation pages with no endpoint (%d)\n\n" % len(payload["other_docs"]))
    out.append("Hosts pages, authentication grant-type pages, error-code tables and explanation pages. "
               "They contain context, not routes.\n\n| page | first line |\n|---|---|\n")
    for d in payload["other_docs"]:
        out.append("| `%s` | %s |\n" % (d["file"], md_e(d["title"])[:120]))
    OUT_MD.write_text(fix_blank("".join(out)), encoding="utf-8")


def fix_blank(text):
    """Insert a blank line around headings and tables so GitHub renders blocks."""
    lines = text.split("\n")
    res = []
    for line in lines:
        prev = res[-1] if res else ""
        is_head = line.startswith("#")
        is_table = line.startswith("|")
        prev_table = prev.startswith("|")
        if (is_head or is_table) and prev and not prev_table and not prev.startswith("#"):
            res.append("")
        if prev_table and not is_table and line and not line.startswith("#"):
            res.append("")
        if is_table and prev.startswith("#"):
            res.append("")
        res.append(line)
    return "\n".join(res)


def schema_note(e):
    if e["kind"] == "profile-operation":
        return ("The MCP profile endpoint returns the profile JSON template (see `EpicGames/FN-Service/Game/Profile/README.md`); "
                "this operation mutates profile stats/items. No separate model file exists in the repo.")
    if e.get("relatedDocs"):
        return "Referenced in the page: " + ", ".join("`%s`" % r for r in e["relatedDocs"][:5])
    if e["kind"] == "http":
        return "Inline JSON example only; the repo has no shared schema/model files for this route."
    return "-"


def md_e(s):
    if not s:
        return ""
    return str(s).replace("|", "\\|").replace("\n", " ")


if __name__ == "__main__":
    main()
