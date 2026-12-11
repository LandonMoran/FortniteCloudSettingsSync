"""Turn Epic's answers into plain data. No network calls here.

The shapes follow the endpoint catalog's example responses: friends list,
presence with ``perNs`` props, party info with member meta, storefront
``catalogEntries`` and calendar ``activeEvents``.
"""

from __future__ import annotations

import json
from datetime import datetime, timezone

_STATE_ORDER = {"in a lobby": 0, "in the menu": 1, "in a match": 2, "away": 3}
_PRIVACY = {
    "OPEN": "open to everyone",
    "FRIENDS": "open to friends",
    "INVITE_AND_FORMER": "invite only",
    "CLOSED": "closed",
}


# -- friends --------------------------------------------------------------

def friends(payload) -> dict:
    """The friends list: who is on it, and who is a favourite."""
    rows = payload if isinstance(payload, list) else []
    people = []
    for row in rows:
        if not isinstance(row, dict) or not row.get("accountId"):
            continue
        people.append({
            "account_id": str(row["accountId"]),
            "favourite": bool(row.get("favorite")),
            "alias": str(row.get("alias") or ""),
        })
    return {
        "count": len(people),
        "favourite_count": sum(1 for person in people if person["favourite"]),
        "friends": people,
    }


# -- presence -------------------------------------------------------------

def presence(payload) -> dict:
    """Who is online now and what each friend is doing."""
    found: dict[str, dict] = {}
    for entry in _presence_entries(payload):
        account_id = entry.get("accountId")
        if not account_id:
            continue
        status = str(entry.get("status") or "online").lower()
        if status in ("offline", ""):
            continue
        props = _props(entry)
        island = str(props.get("IslandCode") or "").strip()
        found[str(account_id)] = {
            "account_id": str(account_id),
            "status": status,
            "state": _state(status, props),
            "island": island,
        }
    online = sorted(found.values(), key=lambda row: (_STATE_ORDER.get(row["state"], 9),
                                                    row["account_id"]))
    return {"count": len(online), "online": online}


def _presence_entries(payload):
    items = payload if isinstance(payload, list) else [payload]
    for item in items:
        if not isinstance(item, dict):
            continue
        if isinstance(item.get("presences"), list):
            for entry in item["presences"]:
                if isinstance(entry, dict):
                    yield entry
        elif item.get("accountId"):
            yield item


def _props(entry: dict) -> dict:
    props = {}
    for namespace in entry.get("perNs") or []:
        if isinstance(namespace, dict) and isinstance(namespace.get("props"), dict):
            props.update(namespace["props"])
    return props


def _state(status: str, props: dict) -> str:
    if status in ("away", "dnd"):
        return "away"
    island = str(props.get("IslandCode") or "").strip()
    if _flag(props.get("InUnjoinableMatch")):
        return "in a match"
    if island and not _is_playlist(island) and island.lower() not in ("none", "empty"):
        return "in a match"
    if _is_playlist(island):
        return "in a lobby"
    return "in the menu"


def _flag(value) -> bool:
    if isinstance(value, bool):
        return value
    text = str(value or "").strip().lower()
    if text[:1] in ("b", "i"):
        text = text[1:]
    return text in ("true", "1")


def _is_playlist(island: str) -> bool:
    text = (island or "").strip().lower()
    return text.startswith(("playlist_", "ltm_", "default", "creative_"))


# -- party ----------------------------------------------------------------

def party(payload, me: str = "") -> dict:
    """His party: size, privacy and who is ready."""
    current = payload.get("current") if isinstance(payload, dict) else None
    if not isinstance(current, list) or not current or not isinstance(current[0], dict):
        return {"in_party": False, "size": 0, "max_size": 0, "privacy": "private",
                "joinability": "", "members": [], "ready_count": 0, "leader": "",
                "me": me}
    current_party = current[0]
    config = current_party.get("config") if isinstance(current_party.get("config"), dict) else {}
    members = []
    for member in current_party.get("members") or []:
        if not isinstance(member, dict) or not member.get("account_id"):
            continue
        meta = member.get("meta") if isinstance(member.get("meta"), dict) else {}
        members.append({
            "account_id": str(member["account_id"]),
            "ready": _ready(meta),
            "leader": _leader(member),
        })
    joinability = str(config.get("joinability") or "")
    return {
        "in_party": True,
        "party_id": str(current_party.get("id") or ""),
        "size": len(members),
        "max_size": _count(config.get("max_size")),
        "joinability": joinability,
        "privacy": _PRIVACY.get(joinability.upper(), "private"),
        "members": members,
        "ready_count": sum(1 for member in members if member["ready"] is True),
        "leader": next((member["account_id"] for member in members if member["leader"]), ""),
        "me": me,
    }


def _ready(meta: dict):
    """True, False, or None when the party does not say."""
    for value in meta.values():
        data = _json_value(value)
        if not isinstance(data, dict):
            continue
        for key in ("gameReadiness", "readyStatus"):
            found = _dig(data, key)
            if isinstance(found, str):
                lowered = found.strip().lower()
                if lowered in ("ready", "notready", "not ready"):
                    return lowered == "ready"
    return None


def _json_value(value):
    if isinstance(value, dict):
        return value
    if isinstance(value, str) and value.strip().startswith("{"):
        try:
            return json.loads(value)
        except ValueError:
            return None
    return None


def _dig(data: dict, key: str):
    if key in data:
        return data[key]
    for value in data.values():
        if isinstance(value, dict):
            found = _dig(value, key)
            if found is not None:
                return found
    return None


def _leader(member: dict) -> bool:
    if str(member.get("role") or "").upper() == "CAPTAIN":
        return True
    meta = member.get("meta") if isinstance(member.get("meta"), dict) else {}
    return _flag(meta.get("Default:PartyLeader_b"))


def _count(value) -> int:
    text = str(value or "").strip()
    if text[:1].lower() in ("i", "b"):
        text = text[1:]
    try:
        return int(text)
    except ValueError:
        return 0


# -- item shop ------------------------------------------------------------

def shop(payload, now: datetime | None = None) -> dict:
    """How many offers the shop holds and when it refreshes."""
    now = now or datetime.now(timezone.utc)
    sections = payload.get("storefronts") if isinstance(payload, dict) else None
    offers = {}
    filled_sections = 0
    for section in sections or []:
        if not isinstance(section, dict):
            continue
        entries = section.get("catalogEntries") or []
        if entries:
            filled_sections += 1
        for entry in entries:
            if isinstance(entry, dict) and entry.get("offerId"):
                offers[str(entry["offerId"])] = entry
    payload = payload if isinstance(payload, dict) else {}
    return {
        "items": len(offers),
        "sections": filled_sections,
        "expiration": str(payload.get("expiration") or ""),
        "refresh_hours": _count(payload.get("refreshIntervalHrs")),
        "expires_in_minutes": _minutes_left(str(payload.get("expiration") or ""), now),
    }


def _minutes_left(text: str, now: datetime):
    if not text:
        return None
    try:
        when = datetime.fromisoformat(text.replace("Z", "+00:00"))
    except ValueError:
        return None
    if when.tzinfo is None:
        when = when.replace(tzinfo=timezone.utc)
    return int((when - now).total_seconds() // 60)


# -- live calendar --------------------------------------------------------

def live(payload) -> dict:
    """The events that are running now."""
    payload = payload if isinstance(payload, dict) else {}
    channels = payload.get("channels")
    channel = channels.get("client-events") if isinstance(channels, dict) else None
    states = channel.get("states") if isinstance(channel, dict) else None
    events = []
    seen = set()
    for state in states or []:
        if not isinstance(state, dict):
            continue
        for event in state.get("activeEvents") or []:
            if not isinstance(event, dict):
                continue
            event_id = str(event.get("eventId") or "")
            if not event_id or event_id in seen:
                continue
            seen.add(event_id)
            events.append({"event_id": event_id, "name": event_name(event_id),
                           "begin": str(event.get("beginTime") or ""),
                           "end": str(event.get("endTime") or "")})
    return {"count": len(events), "events": events,
            "current_time": str(payload.get("currentTime") or "")}


def event_name(event_id: str) -> str:
    """``EventFlag.Winterfest_Challenges`` becomes ``Winterfest Challenges``."""
    name = event_id.split(".")[-1]
    name = name.replace("_", " ").replace("-", " ").strip()
    return " ".join(part for part in name.split() if part) or event_id
