#!/usr/bin/env python3
"""Extract HTTP endpoint claims from external public repositories.

Static only: reads local clones under ./sources. No network (except nothing), no endpoint calls.
Writes data/external_candidates.json with normalized candidates and dedupe results.
"""
import json
import os
import re
import subprocess
import sys
from collections import Counter, OrderedDict
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
SRC = BASE / "sources"
sys.path.insert(0, str(BASE / "tools"))
import parse_repo as P  # reuse category + access helpers

MAIN_REPO = "LeleDerGrasshalmi/FortniteEndpointsDocumentation"

SOURCES = [
    {"dir": "MixV2_EpicResearch", "repo": "MixV2/EpicResearch", "kind": "docs",
     "what": "Research notes on Epic's undocumented HTTP APIs, including the MCP profile request format and MCP service list.",
     "parser": "docs_generic"},
    {"dir": "dippyshere_battle-breakers-documentation", "repo": "dippyshere/battle-breakers-documentation", "kind": "docs",
     "what": "Battle Breakers API docs, built in the same page style as our main repo (request block, headers, response).",
     "parser": "docs_bb"},
    {"dir": "fnbrjs_fnbr.js", "repo": "fnbrjs/fnbr.js", "kind": "library",
     "what": "TypeScript client for the Fortnite HTTP and XMPP services; one endpoint table plus typed service classes.",
     "parser": "generic"},
    {"dir": "xMistt_rebootpy", "repo": "xMistt/rebootpy", "kind": "library",
     "what": "Maintained Python fork of fortnitepy: async HTTP client for Epic auth, friends, parties and MCP operations.",
     "parser": "generic"},
    {"dir": "Squiddleton_Epic", "repo": "Squiddleton/Epic", "kind": "library",
     "what": "TypeScript wrapper for Epic's own API: auth, friends, parties, MCP operations, timeline.",
     "parser": "generic"},
    {"dir": "legendary-gl_legendary", "repo": "legendary-gl/legendary", "kind": "library",
     "what": "Epic Games Launcher replacement in Python: OAuth, entitlements, catalog, library, asset install URLs.",
     "parser": "generic"},
    {"dir": "AchetaGames_egs-api-rs", "repo": "AchetaGames/egs-api-rs", "kind": "library",
     "what": "Rust crate for Epic Games Store/account APIs: OAuth grants, entitlements, catalog, assets, cloud saves.",
     "parser": "generic"},
    {"dir": "jryd_fortnite", "repo": "jryd/fortnite", "kind": "library",
     "what": "Small Go client with an endpoints.go file of hard-coded Epic URLs.",
     "parser": "generic"},
    {"dir": "RobertoGraham_fortnite-2", "repo": "RobertoGraham/fortnite-2", "kind": "library",
     "what": "Java client for the Fortnite HTTP APIs (account, friends, presence, status).",
     "parser": "java"},
    {"dir": "gist_PsychoPast", "repo": "gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd", "kind": "gist",
     "what": "Gist with Retrofit interfaces that hard-code Epic service paths and methods.",
     "parser": "retrofit"},
    {"dir": "Lawin0129_LawinServerV2", "repo": "Lawin0129/LawinServerV2", "kind": "emulator",
     "what": "Fortnite private-server backend. Reimplements Fortnite routes; routes may be reconstructed, not copied from Epic.",
     "parser": "express"},
    {"dir": "Project-Reload_Reload-Backend", "repo": "Project-Reload/Reload-Backend", "kind": "emulator",
     "what": "Modified fork of the Lawin backend by Project-Reload. Adds routes for newer seasons and services.",
     "parser": "express"},
    {"dir": "Aorux01_Neodyme", "repo": "Aorux01/Neodyme", "kind": "emulator",
     "what": "TypeScript private-server backend with versioned route folders for auth, MCP, matchmaking and shop.",
     "parser": "express"},
    {"dir": "zinx28_FortServer", "repo": "zinx28/FortServer", "kind": "emulator",
     "what": "C# FortBackend private server (backend, matchmaker, launcher) with ASP.NET route attributes.",
     "parser": "csharp"},
    {"dir": "WorkingRobot_EGL3", "repo": "WorkingRobot/EGL3", "kind": "library",
     "what": "C++ Epic Games launcher clone. Hosts and API paths are hard-coded in the source.",
     "parser": "generic"},
]

SKIP_DIRS = {".git", "node_modules", "dist", "build", "bin", "obj", "vendor", "target", ".github", "libs", "vcpkg", "extras"}
TEXT_EXT = {".py", ".ts", ".js", ".tsx", ".jsx", ".go", ".rs", ".java", ".cs", ".cpp", ".cc", ".c", ".h", ".hpp", ".md", ".json", ".yml", ".yaml", ".txt", ".kt"}
MAX_FILE = 1_200_000

URL_RE = re.compile(r"https?://[^\s\"'`<>)\]]+")
METHOD_CALL = re.compile(r"\.(get|post|put|patch|delete|head)\s*\(", re.I)
SERVICE_PREFIXES = (
    "/fortnite/", "/party/", "/friends/", "/account/", "/launcher/", "/presence/", "/persona",
    "/statsproxy/", "/stats/", "/lightswitch/", "/entitlement", "/catalog/", "/social/", "/eos/",
    "/kws", "/events/", "/discovery/", "/links/", "/wasp/", "/library/", "/fulfillment/",
    "/affiliate/", "/data-asset", "/artifact", "/cloudstorage/", "/chat/", "/matchmaking/",
    "/session/", "/wex/", "/ut/", "/oak/", "/priceengine/", "/store/", "/sale/", "/storefront/",
    "/epic/", "/id/api/", "/admin/", "/region/", "/tags", "/telemetry", "/caldera/", "/emerald/",
    "/ipdata/", "/nelly/", "/pops/", "/interactions/", "/magpie/", "/locker/", "/inventory/",
    "/quest/", "/avatar/", "/blocklist/", "/intents/", "/redirect/", "/presence",
)

DENY_PATH = re.compile(r"(/Builds/|/temp/|/admin/|/dashboard|/static/|/favicon|\.js$|\.css$|\.png$|\.ico$|\.map$|\.manifest$|\.chunk$|\.ini$|\.txt$|^/Content/|^/assets/)", re.I)
EPIC_HOST = re.compile(r"(epicgames\.com|epicgames\.dev|fortnite\.com|on\.epicgames\.com|kws\.epicgames\.dev|eos\.epicgames\.dev)", re.I)

HOST_SERVICE = [
    ("party-service", "Party Service"),
    ("friends-public-service", "Friends Service"),
    ("account-public-service", "Account Service"),
    ("presence-public-service", "Presence Service"),
    ("persona-public-service", "Persona Service"),
    ("lightswitch-public-service", "Lightswitch Service"),
    ("statsproxy", "Stats Proxy Service"),
    ("launcher-public-service", "Launcher Service"),
    ("entitlement-public-service", "Entitlement Service"),
    ("catalog-public-service", "Catalog Service"),
    ("fulfillment-public-service", "Fulfillment Service"),
    ("library-service", "Library Service"),
    ("events-public-service", "Events Service"),
    ("fn-service-discovery", "FN - Discovery Service"),
    ("fn-service-habanero", "FN - Habanero Service"),
    ("wasp-service", "Wasp Service"),
    ("wex-public-service", "Wex Service"),
    ("api.kws", "KWS"),
    ("data-asset-directory", "Data Asset Directory Service"),
    ("links-public-service", "Links Service"),
    ("tag-management", "Tag Management Service"),
    ("affiliate-public-service", "Affiliate Service"),
    ("artifact-delivery", "Artifact Delivery Service"),
    ("user-search-service", "User Search Service"),
    ("prm-dialogue", "PRM Dialog Service"),
    ("ip-data-service", "IP Data Service"),
    ("publickey-service", "Public Key Service"),
    ("emerald-service", "Emerald Service"),
    ("caldera-service", "Caldera Service"),
    ("nelly-service", "Nelly Service"),
    ("interactions-service", "Interactions Service"),
    ("pops-api", "Player Overview Page Service (pops)"),
    ("fngw-mcp", "FN Service (Fortnite MCP)"),
    ("fngw-svc", "FN EOS gateway"),
    ("fortnitecontent", "FN Content"),
    ("api.epicgames.dev", "EOS"),
    ("epicgames.dev", "EOS"),
    ("ut-public-service", "Ut Service"),
    ("oak-public-service", "Oak Service"),
    ("fortnite-public-service", "FN Service (Fortnite MCP)"),
    ("www.epicgames.com/fortnite", "Fortnite Website"),
    ("www.fortnite.com", "Fortnite Website"),
    ("store-content", "Epic Games Store"),
]


def rel(p: Path) -> str:
    return p.relative_to(BASE).as_posix()


def norm_path(path: str) -> str:
    p = path.split("#")[0]
    p = p.split("?")[0]
    p = re.sub(r"^https?://[^/]+", "", p)
    p = re.sub(r"//+", "/", p).rstrip(".,;:)")
    p = re.sub(r"^\*+", "", p)
    for suf in ("/*", "*"):
        if p.endswith(suf):
            p = p[: -len(suf)]
    if not p.startswith("/"):
        p = "/" + p
    segs = []
    for s in p.split("/"):
        low = s.lower()
        if not s:
            continue
        s = s.rstrip("*")
        if not s or s.startswith(":") or (s.startswith("{") and s.endswith("}")) or s.startswith("*"):
            segs.append(":var")
        elif re.fullmatch(r"%[sd]", s):
            segs.append(":var")
        elif re.fullmatch(r"\{[^}]+\}", s):
            segs.append(":var")
        elif re.fullmatch(r"[0-9a-fA-F]{16,}", s):
            segs.append(":var")
        elif re.fullmatch(r"\d+", s):
            segs.append(":var")
        else:
            segs.append(s)
    return "/" + "/".join(segs)


def disp_path(path: str) -> str:
    """Readable path: keep :params from the source, collapse ids to :id."""
    p = re.sub(r"^https?://[^/]+", "", path).split("?")[0].split("#")[0]
    p = re.sub(r"//+", "/", p)
    if not p.startswith("/"):
        p = "/" + p
    out = []
    for s in p.split("/"):
        if not s:
            continue
        if s.startswith("*"):
            out.append(":var")
        elif re.fullmatch(r"%[sd]", s):
            out.append(":var")
        elif s.startswith(":") or (s.startswith("{") and s.endswith("}")):
            out.append(":var" if s.startswith("{") else re.sub(r"^\{(.+)\}$", r":\1", s))
        elif re.fullmatch(r"[0-9a-fA-F]{16,}", s):
            out.append(":id")
        elif re.fullmatch(r"\d+", s):
            out.append(":n")
        else:
            out.append(s)
    return "/" + "/".join(out)


def host_of(url: str) -> str:
    m = re.match(r"https?://([^/]+)", url)
    return m.group(1) if m else ""


def service_for(host: str, path: str) -> str:
    h = (host or "").lower()
    for frag, name in HOST_SERVICE:
        if frag in h:
            return name
    p = path.lower()
    if p.startswith("/fortnite/api") or "/mcp" in p:
        return "FN Service (Fortnite MCP)"
    if p.startswith("/wex"):
        return "Wex Service"
    if p.startswith("/party"):
        return "Party Service"
    if p.startswith("/friends"):
        return "Friends Service"
    if p.startswith("/account"):
        return "Account Service"
    if p.startswith("/launcher"):
        return "Launcher Service"
    if p.startswith("/id/api") or p.startswith("/epic/oauth"):
        return "Epic Account (id) API"
    if p.startswith("/content/api"):
        return "FN Content"
    if p.startswith("/links/"):
        return "Links Service"
    if p.startswith("/statsproxy"):
        return "Stats Proxy Service"
    if p.startswith("/catalog/"):
        return "Catalog Service"
    if p.startswith("/api/v1/events") or p.startswith("/api/v2/events"):
        return "Events Service"
    if p.startswith("/matchmaking/") or p.startswith("/session/"):
        return "Matchmaking Service"
    if p.startswith("/eos/") or p.startswith("/connect/") or p.startswith("/lobby/") or p.startswith("/epic/"):
        return "EOS"
    if p.startswith("/presence/"):
        return "Presence Service"
    if p.startswith("/datarouter/"):
        return "Data Router Service"
    if p.startswith("/priceengine/"):
        return "Price Engine Service"
    if p.startswith("/eulatracking/"):
        return "EULA Tracking Service"
    if p.startswith("/orderprocessor/"):
        return "Order Processor Service"
    if p.startswith("/artifact-service/") or p.startswith("/artifact-delivery/"):
        return "Artifact Delivery Service"
    if p.startswith("/ecommerceintegration/"):
        return "Ecommerce Integration Service"
    if p.startswith("/api/v1/access/"):
        return "FN - Discovery Service"
    if p.startswith("/id/link"):
        return "Epic Account (id) API"
    return "Unknown service"


def method_on_line(line: str):
    m = re.search(r"\b(GET|POST|PUT|PATCH|DELETE|HEAD)\b", line)
    if m:
        return m.group(1)
    m = re.search(r"@(GET|POST|PUT|PATCH|DELETE|HEAD)\s*\(", line)
    if m:
        return m.group(1)
    m = METHOD_CALL.search(line)
    if m:
        return m.group(1).upper()
    m = re.search(r"\[Http(Get|Post|Put|Patch|Delete)\]", line)
    if m:
        return m.group(1).upper()
    return ""


def method_near(lines, idx, window=2):
    for d in (0, -1, 1, -2, 2):
        j = idx + d
        if 0 <= j < len(lines):
            m = method_on_line(lines[j])
            if m:
                return m
    return ""


def context_of(lines, idx):
    for j in range(idx, max(-1, idx - 25), -1):
        s = lines[j].strip()
        m = re.match(r"^(?:async\s+)?def\s+(\w+)", s)
        if m:
            return m.group(1)
        m = re.match(r"^(?:export\s+)?(?:async\s+)?function\s+(\w+)", s)
        if m:
            return m.group(1)
        m = re.match(r"^(?:public|private|protected|internal)\s+(?:static\s+)?(?:async\s+)?[\w<>\[\],\s]+\s+(\w+)\s*\(", s)
        if m:
            return m.group(1)
        m = re.match(r"^(?:pub\s+)?(?:async\s+)?fn\s+(\w+)", s)
        if m:
            return m.group(1)
        if s.startswith("//") or s.startswith("*") or s.startswith("#"):
            t = s.lstrip("/*# ").strip()
            if len(t) > 8 and not t.lower().startswith(("todo", "@", "license", "copyright")):
                return t[:140]
    return ""


def iter_files(root: Path):
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS]
        for fn in filenames:
            p = Path(dirpath) / fn
            if p.suffix.lower() not in TEXT_EXT:
                continue
            if ".min." in fn or fn.endswith(".lock"):
                continue
            try:
                if p.stat().st_size > MAX_FILE:
                    continue
                yield p
            except OSError:
                continue


def clean_purpose(s):
    s = re.sub(r"\s+", " ", (s or "")).strip(" */#-")
    bad = ("return ", "StatusCode", "[Http", "if (", "function", "const ", "var ", "{", "}", "//", "await ", "resp.", "res.", "=>", "this.")
    if len(s) < 4 or len(s) > 120 or any(b in s for b in bad):
        return ""
    if s.islower() and len(s.split()) > 6:
        return ""
    return s


def purpose_from_path(path):
    segs = [x for x in path.strip("/").split("/") if x and not x.startswith((":", "{", "*")) and not re.fullmatch(r"v\d+|api\d*|[A-Z]{2,}", x)]
    tail = segs[-2:] if len(segs) >= 2 else segs
    words = re.sub(r"([a-z0-9])([A-Z])", r"\1 \2", " ".join(tail))
    words = words.replace("-", " ").replace("_", " ")
    return words.strip().title()[:90]


def add(cands, source, method, raw_path, line_no, file_rel, purpose="", conf_note="", kind=None):
    path = norm_path(raw_path)
    if not path or path == "/" or len(path) < 4:
        return
    if "://" in path or ("{" in path and "}" in path):
        return
    if DENY_PATH.search(path) or path.count("/") < 3:
        return
    host = host_of(raw_path) if raw_path.startswith("http") else ""
    if host and not EPIC_HOST.search(host):
        return
    if host.lower().startswith("www.") and "/api/" not in path:
        return
    if path.startswith("/Epic/") or path.startswith("/home/") or path.startswith("/en-US/"):
        return
    svc = service_for(host, path)
    k = kind or source["kind"]
    if svc == "Unknown service" and k in ("emulator", "gist"):
        return
    if k == "emulator" and path.rstrip("/").split("/")[-1] in (":var", ":operation", ":command"):
        return
    method = (method or "UNKNOWN").upper()
    if method in ("ANY", "ALL"):
        method = "UNKNOWN"
    cands.append({
        "method": method,
        "raw_path": raw_path,
        "path": disp_path(raw_path),
        "norm": path,
        "host": host,
        "service": svc,
        "purpose": (clean_purpose(purpose) or purpose_from_path(path))[:200],
        "confidence_note": conf_note,
        "source": {"repo": source["repo"], "file": file_rel, "line": line_no},
        "kind": k,
    })


def parse_docs_bb(source, root, cands):
    for p in iter_files(root):
        if p.suffix.lower() != ".md":
            continue
        text = p.read_text(encoding="utf-8", errors="replace").replace("\r", "")
        lines = text.split("\n")
        title = next((l.lstrip("# ").strip() for l in lines if l.startswith("#")), p.stem)
        url = ""
        for i, l in enumerate(lines):
            s = l.strip().strip("*")
            if s.startswith("http"):
                url = s.strip("*` ")
                break
        method = ""
        for i, l in enumerate(lines):
            m = re.match(r"^\s*(GET|POST|PUT|PATCH|DELETE|HEAD)\s+(/\S+)\s+HTTP/", l)
            if m:
                method, url = m.group(1), m.group(2)
                add(cands, source, method, url, i + 1, rel(p), title, "documented request line", kind="docs")
                break
        if not method and url:
            add(cands, source, method_near(lines, 0, 6), url, 1, rel(p), title, "URL only", kind="docs")


def parse_docs_generic(source, root, cands):
    for p in iter_files(root):
        if p.suffix.lower() not in (".md", ".yml", ".yaml", ".json", ".txt"):
            continue
        lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        title = next((l.lstrip("# ").strip() for l in lines if l.startswith("#")), p.stem)
        for i, l in enumerate(lines):
            for m in URL_RE.finditer(l):
                url = m.group(0).rstrip(".,;:)*")
                if not EPIC_HOST.search(host_of(url)):
                    continue
                meth = method_near(lines, i)
                add(cands, source, meth, url, i + 1, rel(p), title, "documented URL", kind="docs")


def parse_express(source, root, cands):
    rx = re.compile(r"\b(?:app|router|server)\s*\.\s*(get|post|put|patch|delete|all)\s*\(\s*(['\"`])([^'\"`]+)\2")
    for p in iter_files(root):
        if p.suffix.lower() not in (".js", ".ts"):
            continue
        lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        for i, l in enumerate(lines):
            for m in rx.finditer(l):
                path = m.group(3).strip()
                if not path.startswith("/"):
                    continue
                if not any(path.lower().startswith(x) for x in SERVICE_PREFIXES):
                    continue
                meth = m.group(1).upper()
                add(cands, source, meth, path, i + 1, rel(p), context_of(lines, i),
                    "route declaration in a private-server backend", kind="emulator")


def parse_retrofit(source, root, cands):
    rxp = re.compile(r"@(GET|POST|PUT|PATCH|DELETE|HEAD)\s*\(\s*\"([^\"]+)\"")
    rxhttp = re.compile(r"@HTTP\s*\(\s*method\s*=\s*\"(\w+)\"\s*,\s*path\s*=\s*\"([^\"]+)\"")
    for p in iter_files(root):
        if p.suffix.lower() != ".java":
            continue
        lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        for i, l in enumerate(lines):
            for m in rxp.finditer(l):
                if m.group(2).startswith("http") or m.group(2).startswith("/"):
                    add(cands, source, m.group(1), m.group(2), i + 1, rel(p), context_of(lines, i), "Retrofit annotation", kind="gist")
            for m in rxhttp.finditer(l):
                add(cands, source, m.group(1), m.group(2), i + 1, rel(p), context_of(lines, i), "Retrofit @HTTP annotation", kind="gist")


def parse_java(source, root, cands):
    rxb = re.compile(r"RequestBuilder\s*\.\s*(get|post|put|patch|delete)\s*\(\s*(?:URI\.create\()?\s*\"([^\"]+)\"", re.I)
    rxuri = re.compile(r"\"(https?://[^\"]+)\"")
    for p in iter_files(root):
        if p.suffix.lower() != ".java" or "/test/" in p.as_posix():
            continue
        lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        for i, l in enumerate(lines):
            hit = False
            for m in rxb.finditer(l):
                add(cands, source, m.group(1).upper(), m.group(2), i + 1, rel(p), context_of(lines, i), "RequestBuilder call", kind="library")
                hit = True
            if not hit:
                for m in rxuri.finditer(l):
                    add(cands, source, method_near(lines, i), m.group(1), i + 1, rel(p), context_of(lines, i), "URL literal", kind="library")


def parse_csharp(source, root, cands):
    rxm = re.compile(r"\[Http(Get|Post|Put|Patch|Delete)\s*\(\s*\"([^\"]*)\"\s*\)\]")
    rxr = re.compile(r"\[Route\s*\(\s*\"([^\"]+)\"\s*\)\]")
    for p in iter_files(root):
        if p.suffix.lower() != ".cs":
            continue
        lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        prefix = ""
        for l in lines[:60]:
            m = rxr.search(l)
            if m:
                prefix = m.group(1).strip()
                break
        for i, l in enumerate(lines):
            for m in rxm.finditer(l):
                sub = m.group(2).strip()
                path = (prefix.rstrip("/") + "/" + sub.lstrip("/")).rstrip("/") if prefix else "/" + sub.lstrip("/")
                if not path.startswith("/"):
                    path = "/" + path
                add(cands, source, m.group(1).upper(), path, i + 1, rel(p), context_of(lines, i),
                    "ASP.NET route attribute (prefix %r)" % prefix, kind="emulator")


def parse_generic(source, root, cands):
    files = [p for p in iter_files(root)]
    const_defs = {}
    for p in files:
        if p.suffix.lower() not in (".ts", ".js", ".go", ".py", ".rs", ".cpp", ".h", ".hpp"):
            continue
        try:
            txt = p.read_text(encoding="utf-8", errors="replace").replace("\r", "")
        except OSError:
            continue
        for i, l in enumerate(txt.split("\n")):
            m = re.match(r"^\s*(?:export\s+)?(?:const|let|var|pub\s+const)?\s*([A-Za-z_][A-Za-z0-9_]*)\s*[:=]\s*['\"`](https?://[^'\"`]+)['\"`]", l)
            if m:
                const_defs.setdefault(m.group(1), (m.group(2), p, i + 1))
            m = re.match(r"^\s*(?:export\s+)?(?:const|let|var)\s+([A-Za-z_][A-Za-z0-9_]*)\s*[:=]\s*['\"`](/[^'\"`]+)['\"`]", l)
            if m:
                const_defs.setdefault(m.group(1), (m.group(2), p, i + 1))

    usage = {}
    for p in files:
        if p.suffix.lower() not in (".ts", ".js", ".py", ".rs", ".go", ".cpp", ".h", ".hpp"):
            continue
        try:
            lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        except OSError:
            continue
        for i, l in enumerate(lines):
            for m in re.finditer(r"\b([A-Za-z_][A-Za-z0-9_]*)\b", l):
                name = m.group(1)
                if name in const_defs:
                    meth = method_on_line(l)
                    if meth:
                        usage.setdefault(name, Counter())[meth] += 1

    for p in files:
        ext = p.suffix.lower()
        if ext in (".md", ".json", ".yml", ".yaml", ".txt", ".lock"):
            continue
        try:
            lines = p.read_text(encoding="utf-8", errors="replace").replace("\r", "").split("\n")
        except OSError:
            continue
        for i, l in enumerate(lines):
            s = l.strip()
            if s.startswith("//") and "http" not in s:
                continue
            flat = re.sub(r"\$\{[^}]*\}", ":var", l)
            flat = re.sub(r"\{[^}]*\}", ":var", flat)
            # URL literals
            for m in URL_RE.finditer(flat):
                url = m.group(0).rstrip(".,;:)'`\"")
                if "{" in url:
                    continue
                meth = method_near(lines, i)
                # constant definition? use call-site method if known
                dm = re.match(r"^\s*(?:export\s+)?(?:const|let|var|pub\s+const)?\s*([A-Za-z_][A-Za-z0-9_]*)\s*[:=]\s*['\"`]", l)
                if dm and dm.group(1) in usage:
                    meth = usage[dm.group(1)].most_common(1)[0][0]
                elif not meth:
                    nm = re.search(r"\b([A-Za-z_][A-Za-z0-9_]{4,})\b", l)
                    if nm and nm.group(1) in usage:
                        meth = usage[nm.group(1)].most_common(1)[0][0]
                purpose = dm.group(1).replace("_", " ").title() if dm and not dm.group(1)[0].islower() else context_of(lines, i)
                note = "URL literal in client code"
                if dm and re.search(r"\b" + re.escape(dm.group(1)) + r"\b\s*\+", flat):
                    note += "; base path, call sites add segments"
                add(cands, source, meth, url, i + 1, rel(p), purpose, note, kind="library")
            # bare service paths
            for m in re.finditer(r"['\"`](/[A-Za-z0-9_:{}\-./]+)['\"`]", flat):
                path = m.group(1)
                if not any(path.lower().startswith(x) for x in SERVICE_PREFIXES):
                    continue
                if len(path) < 8:
                    continue
                meth = method_near(lines, i, 3)
                dm = re.match(r"^\s*(?:export\s+)?(?:const|let|var)?\s*([A-Za-z_][A-Za-z0-9_]*)\s*[:=]\s*['\"`]", l)
                if dm and dm.group(1) in usage:
                    meth = usage[dm.group(1)].most_common(1)[0][0]
                if not meth and re.search(r"\w+Service\s*\(", l):
                    for j in range(i + 1, min(len(lines), i + 16)):
                        mm = re.search(r"self\.(get|post|put|delete|patch)\s*\(", lines[j])
                        if mm:
                            meth = mm.group(1).upper()
                            break
                        if "await self." in lines[j] or "return await" in lines[j]:
                            mm2 = re.search(r"\b(get|post|put|delete|patch)\b", lines[j])
                            if mm2:
                                meth = mm2.group(1).upper()
                                break
                add(cands, source, meth, path, i + 1, rel(p), context_of(lines, i), "path literal in client code", kind="library")


PARSERS = {"docs_bb": parse_docs_bb, "docs_generic": parse_docs_generic, "express": parse_express,
           "retrofit": parse_retrofit, "java": parse_java, "csharp": parse_csharp, "generic": parse_generic}


def licenses():
    out = {}
    for s in SOURCES:
        d = SRC / s["dir"]
        lic = None
        for f in d.glob("*"):
            if f.is_file() and f.name.lower().startswith(("license", "copying")):
                head = f.read_text(encoding="utf-8", errors="replace")[:400].lower()
                if "gnu general public" in head:
                    lic = "GPL-3.0"
                elif "apache license" in head:
                    lic = "Apache-2.0"
                elif "mit license" in head or "permission is hereby granted" in head:
                    lic = "MIT"
                elif "bsd 3-clause" in head or "redistribution and use" in head and "3." in head:
                    lic = "BSD-3-Clause"
                else:
                    lic = f.name
                break
        if not lic:
            readme = d / "README.md"
            if readme.exists():
                t = readme.read_text(encoding="utf-8", errors="replace")[:4000].lower()
                if "mit license" in t or "license: mit" in t:
                    lic = "MIT (per README)"
                elif "gpl" in t:
                    lic = "GPL (per README)"
        out[s["repo"]] = lic or "No licence file found"
    return out


def main():
    payload = json.loads((BASE / "endpoint_catalog.json").read_text(encoding="utf-8"))
    existing = [e for e in payload["endpoints"] if not e.get("external")]
    by_path = {}
    for e in existing:
        by_path.setdefault(norm_path(e["path"]).lower(), []).append(e)

    lics = licenses()
    report = []
    all_c = []
    for s in SOURCES:
        d = SRC / s["dir"]
        if not d.exists():
            report.append({"repo": s["repo"], "error": "not cloned"})
            continue
        commit = subprocess.run(["git", "-C", str(d), "log", "-1", "--format=%ad|%s", "--date=short"],
                                capture_output=True, text=True).stdout.strip()
        cands = []
        PARSERS[s["parser"]](s, d, cands)
        # dedupe inside source
        seen = {}
        for c in cands:
            k = (c["method"], c["norm"].lower())
            if k in seen:
                continue
            seen[k] = 1
            c["source"]["repo"] = s["repo"]
            c["repo_kind"] = s["kind"]
            all_c.append(c)
        report.append({"repo": s["repo"], "dir": s["dir"], "kind": s["kind"], "license": lics[s["repo"]],
                       "last_commit": commit, "what": s["what"], "raw_candidates": len(cands),
                       "unique_candidates": len(seen), "url": "https://github.com/" + s["repo"] if not s["repo"].startswith("gist:") else "https://gist.github.com/" + s["repo"][5:]})

    # classify against existing catalog
    kept = []
    stats = Counter()
    per_src = {}
    for r in report:
        per_src[r["repo"]] = Counter()
    for c in all_c:
        key = c["norm"].lower()
        existing_same_path = by_path.get(key, [])
        if c["method"] == "UNKNOWN":
            if existing_same_path:
                c["status"] = "already"
                stats["already"] += 1
                per_src[c["source"]["repo"]]["already"] += 1
            else:
                c["status"] = "new"
                stats["new"] += 1
                per_src[c["source"]["repo"]]["new"] += 1
                kept.append(c)
            continue
        if any(e["method"] == c["method"] for e in existing_same_path):
            c["status"] = "already"
            stats["already"] += 1
            per_src[c["source"]["repo"]]["already"] += 1
        elif existing_same_path:
            c["status"] = "conflict-method"
            c["existing"] = [{"id": e["id"], "method": e["method"], "path": e["path"], "repo": MAIN_REPO} for e in existing_same_path]
            stats["conflict"] += 1
            per_src[c["source"]["repo"]]["conflict"] += 1
            kept.append(c)
        else:
            c["status"] = "new"
            stats["new"] += 1
            per_src[c["source"]["repo"]]["new"] += 1
            kept.append(c)

    # group same method+path across sources
    grouped = OrderedDict()
    for c in kept:
        k = (c["method"], c["norm"].lower())
        if k not in grouped:
            grouped[k] = dict(c)
            grouped[k]["also_in"] = []
        else:
            grouped[k]["also_in"].append(c["source"])

    for r in report:
        r["counts"] = dict(per_src.get(r["repo"], {}))
    out = {"sources": report, "stats": dict(stats), "candidates": list(grouped.values())}
    (BASE / "data").mkdir(exist_ok=True)
    (BASE / "data" / "external_candidates.json").write_text(json.dumps(out, indent=1, ensure_ascii=False), encoding="utf-8")
    print(json.dumps({"sources": len(report), "raw": len(all_c), "stats": dict(stats),
                      "kept": len(grouped)}, indent=1))
    for r in report:
        print("%-55s %-9s %-8s raw=%-5s uniq=%-5s %s" % (r["repo"], r.get("kind", ""), r.get("license", "")[:10],
                                                          r.get("raw_candidates", 0), r.get("unique_candidates", 0),
                                                          r.get("last_commit", "")))


if __name__ == "__main__":
    main()
