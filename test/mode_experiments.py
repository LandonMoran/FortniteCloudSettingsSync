#!/usr/bin/env python3
"""Live experiments on the party mode channel. One write per command, then reads.

Commands:
    snapshot                 save the original member and party meta, print a summary
    set-mode                 write MatchmakingInfo (optionally the two local data slots)
    party-selected-island    add Default:SelectedIsland_j in the party meta
    party-matchmaking-info   set PartyMatchmakingInfo playlistName + playlistRevision
    restore                  put the saved values back, delete the key this tool added

Every write is followed by reads at once, +5s, +15s and +45s, so a client
revert shows its timing. The access token is never printed.
"""

import argparse
import copy
import json
import os
import secrets
import sys
import time
import urllib.error
import urllib.request

BASE = "https://party-service-prod.ol.epicgames.com"
INFO = "Default:MatchmakingInfo_j"
DATA = ("Default:MatchmakingData1_j", "Default:MatchmakingData2_j")
SELECTED = "Default:SelectedIsland_j"
PMI = "Default:PartyMatchmakingInfo_j"
REGION = "Default:RegionId_s"
SESSION_ENV = "MODE_LAUNCH_SESSION"
DEFAULT_SESSION = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                               "mode-launch", ".session", "session.json")
SAVE = "/tmp/mode-experiment-originals.json"
V2 = "/Fortnite.com/"


def load_session():
    path = os.environ.get(SESSION_ENV) or DEFAULT_SESSION
    with open(path) as handle:
        data = json.load(handle)
    if not data.get("access_token") or not data.get("account_id"):
        raise SystemExit("session has no access_token/account_id")
    return data


def call(token, method, path, body=None):
    data = None if body is None else json.dumps(body).encode()
    headers = {"Authorization": "Bearer " + token, "Accept": "application/json"}
    if data is not None:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.status, resp.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as exc:
        return exc.code, exc.read().decode("utf-8", "replace")


def decode(value):
    if isinstance(value, str):
        try:
            return json.loads(value)
        except ValueError:
            return value
    return value


def get_party(token, account_id):
    status, text = call(token, "GET", f"/party/api/v1/Fortnite/user/{account_id}")
    if status != 200:
        raise SystemExit(f"GET user -> HTTP {status}: {text[:300]}")
    for party in json.loads(text).get("current") or []:
        if any(m.get("account_id") == account_id for m in party.get("members") or []):
            return party
    raise SystemExit("no party for this account")


def my_member(party, account_id):
    for member in party.get("members") or []:
        if member.get("account_id") == account_id:
            return member
    raise SystemExit("not a member of the party")


def mode_of(raw):
    """(LinkId, timestamp, matchmakingId, settings) from a MatchmakingInfo value."""
    if not raw:
        return None
    try:
        sel = decode(raw)["MatchmakingInfo"]["islandSelection"]
    except (KeyError, TypeError):
        return None
    island = decode(sel.get("island")) or {}
    settings = island.get("MatchmakingSettingsV2") or island.get("MatchmakingSettingsV1") or {}
    return (island.get("LinkId"), sel.get("timestamp"), sel.get("matchmakingId"),
            {k.split(":")[-1]: v for k, v in settings.items() if isinstance(settings, dict)})


def slot_of(raw):
    """Same, for a MatchmakingDataN value (islandSelection is one level up)."""
    if not raw:
        return None
    try:
        sel = decode(raw)["MatchmakingData1" if False else list(decode(raw))[0]]["islandSelection"]
    except (KeyError, TypeError, IndexError):
        return None
    island = decode(sel.get("island")) or {}
    return (island.get("LinkId"), sel.get("timestamp"), sel.get("matchmakingId"))


def print_state(token, account_id, label):
    party = get_party(token, account_id)
    member = my_member(party, account_id)
    meta = member.get("meta") or {}
    print(f"  [{label}] member rev {member.get('revision')} party rev {party.get('revision')}")
    info = mode_of(meta.get(INFO))
    if info:
        print(f"    MatchmakingInfo   link={info[0]!r} ts={info[1]} id={info[2]}")
        print(f"                      settings={json.dumps(info[3], sort_keys=True)}")
    pmi = decode((party.get("meta") or {}).get(PMI)) or {}
    entry = pmi.get("PartyMatchmakingInfo") or {}
    print(f"    PartyMatchmaking  playlistName={entry.get('playlistName')!r} "
          f"revision={entry.get('playlistRevision')} region={entry.get('regionId')!r}")
    print(f"    SelectedIsland_j  {'present' if SELECTED in (party.get('meta') or {}) else 'absent'}")
    for key in DATA:
        print(f"    {key.split(':')[1]:<22}{slot_of(meta.get(key))}")
    return party, member


def watch(token, account_id, label, waits=(0, 5, 15, 45)):
    for wait in waits:
        if wait:
            time.sleep(wait)
        print_state(token, account_id, f"{label} +{wait}s" if wait else label)


def patch(token, url, body):
    status, text = call(token, "PATCH", url, body)
    print(f"  PATCH -> HTTP {status}")
    if status not in (200, 204):
        print("  refusal:", text[:400])
        return False
    return True


def member_url(party, account_id):
    return f"/party/api/v1/Fortnite/parties/{party['id']}/members/{account_id}/meta"


def settings_block(build, team, fill, ranked, matchfill, region):
    return {
        V2 + "BattleRoyale/Matchmaking:BuildMode": build,
        V2 + "BattleRoyale/Matchmaking:TeamSize": team,
        V2 + "Matchmaking:Ranked": ranked,
        V2 + "Matchmaking:SquadFill": fill,
        V2 + "Matchmaking:MatchFill": matchfill,
        V2 + "Matchmaking:Region": region,
    }


def island_value(link, settings):
    return json.dumps({
        "LinkId": link,
        "Session": {"iD": "", "joinInfo": {"joinability": "CanNotBeJoinedOrWatched", "sessionKey": ""}},
        "MatchmakingSettingsV2": settings,
    })


def cmd_snapshot(session):
    token, account_id = session["access_token"], session["account_id"]
    party = get_party(token, account_id)
    member = my_member(party, account_id)
    save = {
        "party_id": party["id"],
        "taken": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "member_meta": member.get("meta") or {},
        "party_meta": party.get("meta") or {},
    }
    with open(SAVE, "w") as handle:
        json.dump(save, handle, indent=1, sort_keys=True)
    os.chmod(SAVE, 0o600)
    print(f"saved originals to {SAVE} (party {party['id']})")
    print_state(token, account_id, "now")
    return 0


def cmd_set_mode(args, session):
    token, account_id = session["access_token"], session["account_id"]
    party = get_party(token, account_id)
    member = my_member(party, account_id)
    meta = member.get("meta") or {}
    if INFO not in meta:
        raise SystemExit("MatchmakingInfo is not in the member meta")

    record = decode(meta[INFO])
    sel = record["MatchmakingInfo"]["islandSelection"]
    settings = settings_block(args.build, args.team, args.fill, args.ranked,
                              args.matchfill, args.region)
    matchmaking_id = secrets.token_hex(16).upper()
    stamp = int(time.time()) + args.lead
    sel["island"] = island_value(args.link, settings)
    sel["timestamp"] = stamp
    sel["matchmakingId"] = matchmaking_id

    update = {INFO: json.dumps(record, separators=(",", ":"))}
    if args.mirror_data:
        for key in DATA:
            if key not in meta:
                continue
            slot = decode(meta[key])
            name = list(slot)[0]
            slot[name]["islandSelection"] = copy.deepcopy(sel)
            slot[name]["groupMemberData"]["iD"] = matchmaking_id
            update[key] = json.dumps(slot, separators=(",", ":"))

    print(f"target: link={args.link!r} build={args.build} team={args.team} "
          f"fill={args.fill} matchfill={args.matchfill} ts={stamp} keys={sorted(update)}")
    print_state(token, account_id, "before")
    if not args.live:
        print("dry run, nothing sent")
        return 0

    url = member_url(party, account_id)
    if not patch(token, url, {"delete": [], "revision": member.get("revision"), "update": update}):
        return 1
    watch(token, account_id, "after")
    return 0


def cmd_party_selected(args, session):
    token, account_id = session["access_token"], session["account_id"]
    party = get_party(token, account_id)
    meta = party.get("meta") or {}
    if SELECTED in meta and not args.overwrite:
        raise SystemExit(f"{SELECTED} is already present; refusing to guess")
    value = json.dumps({"SelectedIsland": {"linkId": {"mnemonic": args.link, "version": -1}}},
                       separators=(",", ":"))
    update = {SELECTED: value}
    print(f"add {SELECTED} = {value}")
    print(f"region stays {meta.get(REGION)!r}")
    print_state(token, account_id, "before")
    if not args.live:
        print("dry run, nothing sent")
        return 0
    url = f"/party/api/v1/Fortnite/parties/{party['id']}"
    if not patch(token, url, {"revision": party.get("revision"), "meta": {"update": update}}):
        return 1
    watch(token, account_id, "after", waits=(0, 5, 15, 45))
    return 0


def cmd_party_matchmaking(args, session):
    token, account_id = session["access_token"], session["account_id"]
    party = get_party(token, account_id)
    meta = party.get("meta") or {}
    if PMI not in meta:
        raise SystemExit(f"{PMI} is not in the party")
    entry = decode(meta[PMI])
    info = entry["PartyMatchmakingInfo"]
    print(f"before: playlistName={info.get('playlistName')!r} revision={info.get('playlistRevision')} "
          f"region={info.get('regionId')!r} linkCode={info.get('linkCode')!r}")
    info["playlistName"] = args.link
    info["playlistRevision"] = int(info.get("playlistRevision") or 0) + 1
    info["regionId"] = args.region
    info["linkCode"] = args.link
    value = json.dumps(entry, separators=(",", ":"))
    print(f"after : {value}")
    print_state(token, account_id, "before")
    if not args.live:
        print("dry run, nothing sent")
        return 0
    url = f"/party/api/v1/Fortnite/parties/{party['id']}"
    if not patch(token, url, {"revision": party.get("revision"), "meta": {"update": {PMI: value}}}):
        return 1
    watch(token, account_id, "after", waits=(0, 5, 15, 45))
    return 0


def cmd_restore(session, args):
    token, account_id = session["access_token"], session["account_id"]
    with open(SAVE) as handle:
        save = json.load(handle)
    party = get_party(token, account_id)
    if party["id"] != save["party_id"]:
        raise SystemExit(f"the party changed ({save['party_id']} -> {party['id']}); not restoring")
    member = my_member(party, account_id)
    update = {k: v for k, v in save["member_meta"].items() if k in (INFO,) + DATA}
    print(f"restore {sorted(update)} -> one member PATCH")
    if not patch(token, member_url(party, account_id),
                 {"delete": [], "revision": member.get("revision"), "update": update}):
        return 1
    old_party = save["party_meta"]
    current = party.get("meta") or {}
    party_update, party_delete = {}, []
    for key in (SELECTED, PMI):
        if key in old_party:
            if current.get(key) != old_party[key]:
                party_update[key] = old_party[key]
        elif key in current:
            party_delete.append(key)
    if party_update or party_delete:
        body = {"revision": party.get("revision"),
                "meta": {"update": party_update, "delete": party_delete}}
        print(f"restore party update={sorted(party_update)} delete={party_delete}")
        if not patch(token, f"/party/api/v1/Fortnite/parties/{party['id']}", body):
            return 1
    watch(token, account_id, "restored", waits=(0, 5))
    return 0


def parse_args(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    sub.add_parser("snapshot")
    setp = sub.add_parser("set-mode")
    setp.add_argument("--link", default="experience_br")
    setp.add_argument("--build", default="Zero")
    setp.add_argument("--team", default="Solo")
    setp.add_argument("--fill", default="NoFill")
    setp.add_argument("--ranked", default="Unranked")
    setp.add_argument("--matchfill", default="Public")
    setp.add_argument("--region", default="NA")
    setp.add_argument("--lead", type=int, default=2)
    setp.add_argument("--mirror-data", action="store_true")
    sel = sub.add_parser("party-selected-island")
    sel.add_argument("--link", required=True)
    sel.add_argument("--overwrite", action="store_true")
    pmi = sub.add_parser("party-matchmaking-info")
    pmi.add_argument("--link", required=True)
    pmi.add_argument("--region", default="NA")
    sub.add_parser("restore")
    for name in ("set-mode", "party-selected-island", "party-matchmaking-info", "restore"):
        sub.choices[name].add_argument("--live", action="store_true")
    return parser.parse_args(argv)


def main(argv=None):
    args = parse_args(argv)
    session = load_session()
    handlers = {
        "snapshot": lambda: cmd_snapshot(session),
        "set-mode": lambda: cmd_set_mode(args, session),
        "party-selected-island": lambda: cmd_party_selected(args, session),
        "party-matchmaking-info": lambda: cmd_party_matchmaking(args, session),
        "restore": lambda: cmd_restore(session, args),
    }
    return handlers[args.command]()


if __name__ == "__main__":
    sys.exit(main())
