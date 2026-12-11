# What makes one member's mode selection win

Static research only. No login, no call to Epic, no credentials, no test on his account. No cloned repo was edited.
Evidence: files in `sources/` (already in this workspace; line numbers match those copies) and public GitHub / forum files fetched to `/tmp`. Files outside `sources/` are cited as repo path + line + URL, because this branch adds only this one file.

`FORUM_HUNT.md` is **not** in this project on any branch (I checked every local branch and `origin/*`), and the other chat does not open for me. This file stands on `MODE_SELECTION_RESEARCH.md`, `sources/`, and new public sources found now.

Confidence: **HIGH** = several independent public sources agree. **MEDIUM** = one good source, or inference that fits all sources. **LOW** = weak or single source. **INFERENCE** = my reasoning, not a quoted fact.

---

## Short answer

1. The party has no "current mode" field. The mode is **the member `islandSelection` with the largest `timestamp`**. rebootpy computes exactly that:
   `max(..., key=lambda data: data['timestamp'])` — `sources/reboot_party.py:3829-3835`. **[HIGH]** for the library; **[MEDIUM]** that the client does the same (no client code is public).
2. The winning write is **his own member meta**, one key, `Default:MatchmakingInfo_j`, **whole value replaced**, with the party `revision`. His live test already proved this route holds for 60 s. **[HIGH]**
3. **No service compares timestamps.** Public docs and both libraries treat `timestamp` as an opaque number that the writer sets from its own clock. The comparison happens in whoever reads the party (a library, or the client). **[HIGH]** that no public source normalises it; **[INFERENCE, MEDIUM]** that it is therefore the writer's clock.
4. **Nothing public rejects a future timestamp.** I found no validation on either route, in any library or doc. So a future stamp wins every `max()` until someone writes a bigger one. **[INFERENCE, MEDIUM]** — and that is a trap: a stamp far in the future can freeze the party's choice. Use **now + 120 s**, not now + 1 year.
5. His write probably lost because the client did not see a **change**, not because it out-raced him: the client diffs member info by `matchmakingId`, and his write is likely to keep the old id. The log line is `diff of updated matchmaking info from: … Id: 346C1F57… to: … Id: D483706D…`. **[MEDIUM]** for the log; **[INFERENCE, MEDIUM]** that a new selection needs a new `matchmakingId`.
6. Next request: **member meta, `timestamp` = now + 120, fresh `islandSelection.matchmakingId`, a known-good mnemonic, `MatchmakingSettingsV2` that match the mode.** Exact body at the end. **[MEDIUM]**

---

## 1. The fields, with type and meaning

`Default:MatchmakingInfo_j` is a **string**. Its content is JSON. Inside it, `islandSelection.island` is **also a string**, with JSON inside. Two levels of stringification. **[HIGH]** — three independent repos do it, and his own read-back shows a string.

| Field | Type | Meaning | Evidence | Conf. |
|---|---|---|---|---|
| `Default:MatchmakingInfo_j` | string (JSON) | the whole member matchmaking record | `sources/reboot_party.py:588-709`; `sources/fnbr_defaultMeta.ts:130-179`; `sources/docs_UpdatePartyMember.md:7-12` | HIGH |
| `MatchmakingInfo.islandSelection` | object | **the lobby pick** (not the match) | forum log prints it as `Selected Island`; `prod.api-fortnite.com` swagger says `playlistSource` is "the match being played (currentIsland) or only the lobby selection (islandSelection)" | HIGH |
| `…islandSelection.island` | string (JSON) | the selected island record | `sources/reboot_party.py:1471` `data['islandSelection']['island'] = json.dumps(island)` | HIGH |
| `…island.LinkId` | string | Links mnemonic: `playlist_defaultsolo`, `playlist_nobuildbr_habanero_solo`, `experience_br`, or an island code `1832-0431-4852` | `sources/reboot_party.py:1456-1458`; FNLB `Playlist` table; `GameUserSettings.ini` captures | HIGH |
| `…island.MatchmakingSettingsV2` | object, string→string | mode settings: `TeamSize`, `BuildMode`, `SquadFill`, `Ranked`, `Region` | `sources/fnbr_defaultMeta.ts:152-166`; `sources/reboot_party.py:609-614` | HIGH |
| `…island.Session.iD` / `.joinInfo` | string / object | join info for an island; empty in the lobby | `sources/reboot_party.py:596-605`; forum log `Session Id [None]` | HIGH |
| `…islandSelection.timestamp` | int, unix **seconds** | when this member picked. `0` = never | `sources/reboot_party.py:1472-1475`; `sources/cmb_party.py:580`; log `Unix timestamp: 0` | HIGH |
| `…islandSelection.matchmakingId` | string, 32 hex upper | id of this matchmaking record; the client diffs on it | `sources/reboot_party.py:594`; log `Id: D483706D…` / `Id: 37A658F0…` | HIGH |
| `…islandSelection.bUsingGracefulUpgrade` | bool | always `true` in every capture | `sources/reboot_party.py:593`; log `Using graceful upgrade: True` | HIGH |
| `MatchmakingInfo.playlistVersion` | int | playlist version. `-1` = latest (library default), `0` = version 0 | `sources/reboot_party.py:4866-4869`; log `Playlist version: 0` | HIGH |
| `MatchmakingInfo.readyStatus` | string | `NotReady`, `Ready`, `SittingOut` | `sources/fnbr_defaultMeta.ts:175-177`; `fnbr.js/src/structures/party/ClientPartyMember.ts:86-118` | HIGH |
| `MatchmakingInfo.bHasOwnerStartedMM` | bool | the party owner pressed Play | `sources/reboot_party.py:587`; log `bOwnerStartedMatchmaking: false` | HIGH |
| `MatchmakingInfo.bIsEligible` | bool | this member may matchmake | log `Is eligible: True`; `sources/reboot_party.py:589` | HIGH |
| `MatchmakingInfo.currentIsland` | object | **the match in progress**, not the pick | forum log `Current Island` with empty LinkId; swagger note above | HIGH |
| `MatchmakingInfo.maxMatchmakingDelay`, `flags`, `priority`, `stayTogetherHash`, `travelId`, `worldSessionId`, `result`, `readyStatusMMId` | mixed | filler / state; no selection meaning found | `sources/reboot_party.py:621-634`; `sources/fnbr_defaultMeta.ts:168-178` | MEDIUM |
| **`revision`** | int | **not inside** `islandSelection`. It is the party's revision, sent in the PATCH body only | `sources/docs_UpdatePartyMember.md:3-12,26-38` | HIGH |
| `Default:PlatformData_j` | string (JSON) | platform of the member: `name: WIN`, `crossplayPool: DESKTOP`, `uniqueId: INVALID` | `sources/fnbr_defaultMeta.ts:114-128`; rustfn `party_member_meta.rs:360-378` | HIGH |
| `Default:SelectedIsland_j` | **party** meta, object `{SelectedIsland:{linkId:{mnemonic,version}}}` | older/parallel way to set the pick; fnbr.js and rustfn still write it | `fnbr.js/src/structures/party/ClientParty.ts:466-490`; rustfn `src/party/party_meta.rs:107,494-525` | HIGH |

There is **no** `revision` and **no** per-key version inside `islandSelection`. **[HIGH]** Read back any member meta and the only ordinal is `timestamp`.

**Region is his value, not a template.** `MatchmakingSettingsV2['/Fortnite.com/Matchmaking:Region']` must be **his** region: `NAE`. Every `EU` in the sources is the **source's own example**, not his value — `sources/reboot_party.py:612`, `sources/fnbr_defaultMeta.ts:156`, and the client log in §3 all print `EU` because those writers ran in Europe. His party region is `NAE`. **[HIGH]** that the field is a plain region string; **[HIGH]** that his value is `NAE` (his live party state). Take the region from a fresh `GET` of his own member meta, never from an example body.

---

## 2. What makes one member win

The resolution rule, as public code implements it (`sources/reboot_party.py:3829-3837`):

```python
island = max(
    (
        json.loads(m.meta.schema['Default:MatchmakingInfo_j'])
        ['MatchmakingInfo']['islandSelection'] for m in self.members
    ),
    key=lambda data: data['timestamp']
)
playlist_id = json.loads(island['island'])['LinkId']
```

So a member wins when **its `timestamp` is the largest of all members' `timestamp`**, and the winner's `island.LinkId` becomes the party playlist. **[HIGH]** for this library. **[MEDIUM]** for the client.

Three consequences that matter for a write from outside:

- **Ties are not ordered.** Python's `max` returns the first maximum in member order, and member order is the party's member list order. Two equal `timestamp` values, and the winner depends on join order. **[HIGH]** for the library. Write a strictly larger number, not an equal one.
- **Every member must have the key.** The list comprehension indexes `MatchmakingInfo_j` on every member. A member without it breaks the read. **[HIGH]** (library). Do not delete the key, only replace its value.
- **The timestamp is written by the writer, not by the server.** rebootpy: `data['islandSelection']['timestamp'] = int(datetime.datetime.now(datetime.timezone.utc).timestamp())` (`sources/reboot_party.py:1472-1475`). Matchmaking-Bot: same, `sources/cmb_party.py:580`. Defaults are `0` (`sources/fnbr_defaultMeta.ts:150`). The client log prints the field as a date **and** a unix number, and prints `1970.01.01-00.00.00 Unix timestamp: 0` for a zero. **[HIGH]** for the writes, **[INFERENCE, MEDIUM]** that the party service stores whatever number arrives.

**Future timestamps.** No public source validates the value. The party service docs show only two rejections: bad revision (`51018 stale_revision`) and bad auth (`sources/docs_UpdatePartyMember.md:26-38`). Neither library, private-server nor doc checks the stamp against a clock. **[MEDIUM]** (absence across every source I read). **INFERENCE:** a future stamp is accepted and wins until a bigger one arrives. **Do not** use a big value: a party can then refuse to change mode for a long time, and only a bigger write fixes it.

---

## 3. The exact call order the client uses

### Step 1 — get the party and the current revision

```
GET /party/api/v1/Fortnite/user/{accountId}
```
Response has `current[].id`, `current[].revision`, `current[].members[].meta`. `sources/reboot_http.py:1629`. **[HIGH]**

### Step 2 — patch your **own** member meta, whole key

```
PATCH /party/api/v1/Fortnite/parties/{partyId}/members/{myAccountId}/meta
```
Documented route and body: `sources/docs_UpdatePartyMember.md:3` and `:7-12`. Envelope built at `sources/reboot_http.py:1679-1698`:

```python
payload = {'delete': deleted_meta, 'revision': revision, 'update': updated_meta}
```

rebootpy builds the value like this (`sources/reboot_party.py:1452-1475`):

```python
key = 'Default:MatchmakingInfo_j'
data = (self.get_prop('Default:MatchmakingInfo_j'))['MatchmakingInfo']
island = json.loads(data['islandSelection']['island'])
if playlist:
    island['LinkId'] = playlist
    ... TeamSize from "solo"/"duo"/"trio"/"squad" in the name ...
if version:
    data['playlistVersion'] = version
data['islandSelection']['island'] = json.dumps(island)
data['islandSelection']['timestamp'] = int(datetime.datetime.now(datetime.timezone.utc).timestamp())
final = {'MatchmakingInfo': data}
return {key: self.set_prop(key, final)}
```

Note what it does **not** do: it does not touch `islandSelection.matchmakingId`. The id is made once when the meta object is created (`sources/reboot_party.py:594`). **[HIGH]**

### Step 3 — the readers pick the newest

The party's "current playlist" is the `max(timestamp)` above. The client does the same job in native code; its log line (`forums.unrealengine.com/t/matchmaking-pop-up-when-new-player-joins-the-server/2722064`, post 10, 2026-05-15) prints the parsed record:

```
MatchmakingLog: [2cbf] Jimbohalo10 has updated matchmaking info:
        Selected Island:
                LinkId [Mnemonic=[] Version=[latest]]
                MatchmakingSettings (V2) [ /Fortnite.com/Matchmaking:Region [EU]]
                Timestamp: 1970.01.01-00.00.00 Unix timestamp: 0
                Using graceful upgrade: True
                Id: 37A658F0475A6CE72C4F44AE6BAF9526
        Playlist version: 0
        Ready status (): NotReady
        bOwnerStartedMatchmaking: false
```

That gives the read order of the fields: **island → settings → timestamp → graceful upgrade → id → playlistVersion → readyStatus → result → bOwnerStartedMatchmaking → stayTogetherHash**. **[MEDIUM]** (one real log, current build).

This log is from a European player. `Region [EU]` here is that player's value and the example in the sources. Do not copy it: his region is `NAE`.

### Step 4 — Play (not mode selection)

```
GET /fortnite/api/game/v2/matchmakingservice/ticket/player/{accountId}?bucketId=…&partyPlayerIds=…
```
The playlist travels in `bucketId`, not in the body. The response is a signed `payload` + `signature` on live Epic. **[MEDIUM]**

---

## 4. Does the client re-assert its own choice?

What the sources actually show:

- The client logs a **diff** of member matchmaking info, and the diff is expressed in `matchmakingId` values: `from: … Id: 346C1F574AC56E3CA37655A939DC59E2 … Selected Island: … Id: 2B50C32B4FD8801611849594F9FC2A1D` → `to: … Id: D483706D… / Id: 37A658F0…`. **[HIGH]** that the log compares by id. **INFERENCE, [MEDIUM]:** a new pick is recognised by a new id, so a write that keeps the old id may be seen as "same record, no change".
- At party join the client **wrote its own record once**: `has updated matchmaking info` at `19.14.53:823`, before any user action, with `Timestamp: 0`. **[MEDIUM]**
- In his own live test, a member-meta write **held for a full minute** with the client in the party. So the client did **not** rewrite its record in that window. **[HIGH]** as an observation from his test; cause unknown.
- **No public source shows the client comparing timestamps before it writes.** There is no client code in public. Any claim that it compares `timestamp` or `revision` is **INFERENCE, [LOW]**.
- `revision` is the only ordering value the service enforces: a wrong revision gets `errors.com.epicgames.social.party.stale_revision` / `51018` with the real number in `messageVars[1]` (`sources/docs_UpdatePartyMember.md:26-38`). Both libraries read that number and retry (`sources/reboot_party.py:409-418`, `fnbr.js/src/structures/party/ClientPartyMember.ts:67-81`). **[HIGH]**

Practical reading: the client is not racing him every second. It writes when the player picks, when the party is created or joined, and when its own lobby state changes. The write must be **newer than the client's last write**, and it must **look like a change**.

---

## 5. Where to aim: member meta, party meta, or both?

| Aim | What happens | Evidence | Conf. |
|---|---|---|---|
| **(a) his own member meta** `Default:MatchmakingInfo_j` | accepted, sticks; the value is per member and survives a party update | his live test (held 60 s); `sources/docs_UpdatePartyMember.md`; `sources/reboot_party.py:1452` | HIGH |
| **(b) party meta** `Default:PartyMatchmakingInfo_j` | accepted, sticks, **no mode change** | his live test | HIGH |
| **(b2) party meta** `Default:SelectedIsland_j` | **dropped by the client** | his live test. Public libraries still write it (`fnbr.js ClientParty.ts:466-490`, rustfn `party_meta.rs:494-525`) — so the key exists, but on a current client a party-meta write of it does not survive | HIGH (test) / MEDIUM (why) |
| **(c) both** | possible, but they share **one** revision counter, so the second PATCH must use the new revision | `sources/docs_UpdatePartyMember.md`; `sources/reboot_http.py:1679-1721` | HIGH |

**Order for (c):** `GET` (revision N) → member PATCH (revision N) → `GET` again (revision N+1) → party PATCH (revision N+1). Never send both with N. His earlier attempt that ended in `51018` is exactly this mistake. **[HIGH]**

**Prune rules, per route:**

- Member route: `update` replaces whole keys; `delete` removes keys (`sources/reboot_http.py:1679-1698`; fnbr sends `delete: []` at `ClientPartyMember.ts:73`).
- Party route: `meta: {"delete": [...], "update": {...}}`, `revision`, optional `config` (`sources/reboot_http.py:1706-1721`; `sources/docs_UpdateParty.md`).
- Client side, deletes arrive as `member_state_removed` / `party_state_removed` and are applied per key; updates that arrive before the roster exists are buffered for 10 s (`fnbr.js/src/structures/party/PartyMember.ts:231-256`, `fnbr.js/src/xmpp/XMPPMetadataStore.ts:6,17-46`; rustfn queues and sorts them by revision, `src/xmpp/metadata_store.rs:77-99`). **[HIGH]**
- The client keeping a member key but dropping a party key fits "member schema is owned by each member, party schema is owned by the leader's client". **[INFERENCE, MEDIUM]**

---

## 6. The fields the client reads when it decides

| Field | Read for | Must agree with the pick? | Value the client writes | Conf. |
|---|---|---|---|---|
| `islandSelection.island.LinkId` | the pick itself | **yes** — this is the mode | a mnemonic, e.g. `playlist_defaultsolo`; empty until a pick | HIGH |
| `islandSelection.island.MatchmakingSettingsV2` | mode settings shown by the tile | **yes, in practice**: `TeamSize`/`BuildMode` should describe the same mode as the mnemonic, or the lobby can show the island with the wrong size | `TeamSize: Solo/Duo/Trio/Squad`, `BuildMode: Build/NoBuild`, `SquadFill: Fill/NoFill`, `Ranked: Ranked/Unranked`, `Region: EU/NAE…` | HIGH (fields) / **[INFERENCE, MEDIUM]** (must agree) |
| `islandSelection.timestamp` | recency | **yes** — newest wins | now, unix seconds | HIGH (writers) / MEDIUM (client) |
| `islandSelection.matchmakingId` | change detection in the diff log | likely **yes** — new id = new record | fresh 32-hex GUID per write | MEDIUM / **[INFERENCE, MEDIUM]** |
| `matchmakingId` (both entries) | id shown in the diff | no | new id per update | MEDIUM |
| `playlistVersion` | playlist version | no; `0` and `-1` both appear | `0` in the lobby log; `-1` when a library asks for "latest" | HIGH |
| `readyStatus` | whether the member is ready | no — but `Ready` starts matchmaking, so keep `NotReady` | `NotReady` | HIGH |
| `bHasOwnerStartedMM` | whether the owner pressed Play | no — keep `false` | `false` | HIGH |
| `bIsEligible` | may this member matchmake | no — keep `true` | `true` | HIGH |
| `currentIsland` | the running match / join info | no — must stay empty in the lobby | empty `LinkId` | HIGH |
| `Default:PlatformData_j` | platform, crossplay pool, `uniqueId` | no; present in every default | `WIN` / `DESKTOP` / `INVALID` | HIGH |

---

## 7. The newer routes

| Route | Real? | Reachable from outside with his token? | What it would change | Conf. |
|---|---|---|---|---|
| `POST /fortnite/api/gamesession/v1/account/{accountId}/token/{sessionId}` → `{"token": "<JWT>"}` | **yes**, public API notes: `github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation/discussions/59` | yes, but it needs a `sessionId` from matchmaking | a join token for **that session**; nothing about the lobby | MEDIUM |
| matchmaker option `player.option.linkCode` | **not found** in any public source | — | would only reach the matchmaker, after a ticket | LOW |
| matchmaker options that do exist | `player.option.customKey`, `player.option.fillTeam`, `player.platform` (private-server and bot code, `Project-Reload/Reload-Backend routes/matchmaking.js`) | yes | nothing about the lobby pick | HIGH (that these exist) |
| discovery "select" route | **none found**; discovery is read-only (`sources/docs_DiscoveryV2Main.md`) | — | — | MEDIUM |
| party `PUT` (full update) | **none found**; the docs have only `PATCH` (`sources/docs_UpdateParty.md`, `docs_UpdatePartyMember.md`) | — | — | MEDIUM |

So none of the newer routes is a better lever than the member meta. **[MEDIUM]**

---

## 8. Ranked writes to try next

All are writes to his account: **get his OK first**, one change per test, then read back `GET /party/api/v1/Fortnite/user/{accountId}`.

1. **Member meta + a timestamp lead + a fresh `islandSelection.matchmakingId`.** The only new variables against his proven-holding write.
   Smallest test: the body at the end of this file; watch the lobby tile and the read-back `timestamp`. **[MEDIUM]**
2. **Control: same body, `timestamp` = now (no lead), fresh id.** If #1 moves the tile and #2 does not, the lead is the lever. If both fail, the lead is not the problem. **[MEDIUM]**
3. **Same body, known-good mnemonic with matching settings.** `playlist_nobuildbr_habanero_solo` with `BuildMode: NoBuild`, `TeamSize: Solo` — his lobby is normal Battle Royale, so a move is unmistakable. **[HIGH]** that the mnemonic is real (`GameUserSettings.ini` captures).
4. **Mirror into `Default:MatchmakingData1_j` / `2_j`.** Same `islandSelection` object and the same `timestamp`, as separate keys in the same PATCH (same revision, one request). Only if #1 fails on a build that reads the newer pair. `sources/reboot_party.py:629-706`. **[LOW-MEDIUM]**
5. **Party meta `Default:SelectedIsland_j` in the object shape** `{"SelectedIsland":{"linkId":{"mnemonic":"…","version":-1}}}` — a different shape from the one that was dropped (`fnbr.js ClientParty.ts:475-486`, rustfn `party_meta.rs:509-520`). **After** a member write, with the new revision. **[LOW]**
6. **Do not** repeat the party `PartyMatchmakingInfo_j` write. It sticks and changes nothing. **[HIGH]** (his test).

---

## 9. Test plan for one live run

For a person who holds his token. **This chat must not run it** — no login, no call to Epic. One run, one change, and write down every read-back.

**Step 0 — baseline.** `GET /party/api/v1/Fortnite/user/{accountId}`.
Record: `partyId`, `revision`, and in his member entry `islandSelection.island.LinkId`, `islandSelection.timestamp`, `islandSelection.matchmakingId`, `playlistVersion`, and all five `MatchmakingSettingsV2` keys (region, `TeamSize`, `BuildMode`, `SquadFill`, `Ranked`).
Read after: nothing changes. This is the "before" picture. **[HIGH]**

**Step 1 — his own member meta.** `PATCH /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}/meta` with the body at the end of this file, built from step 0.
Expect `204`. A `51018` (`errors.com.epicgames.social.party.stale_revision`) means the revision moved: read the new number from the error, or `GET` again, then resend.
Read after: `GET` again. Expect `revision` + 1, his `timestamp` equal to the value you sent, the new `matchmakingId`, and the new `LinkId`. **[HIGH]** (route proven by his earlier test)

**Step 2 — party PATCH, same values.** `PATCH /party/api/v1/Fortnite/parties/{partyId}` with the **new** revision and the `Default:PartyMatchmakingInfo_j` object you read in step 0, unchanged. Do not send an empty `update`.
Expect `204`.
Read after: `revision` + 1 again; his member meta unchanged. This step adds no mode. It only makes the party emit an update to the other clients. **[MEDIUM]**

**Step 3 — drop his membership.** `DELETE /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}`.
Expect `204`.
Read after: `GET /parties/{partyId}` — the party must still exist without him. If the party is gone, stop: the sequence needs the party to survive. **[MEDIUM]**

**Step 4 — rejoin.** Let his game rejoin, or `POST /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}/join` with the same connection payload his client uses.
Read after: `GET /user/{accountId}` — he is in `current[0]` again, and his member meta is present. At this point the client reads the stored record **before** it writes its own, which is the whole point of the sequence. **[INFERENCE, MEDIUM]**

**Step 5 — two things to look at.**

| Result | What proves it |
|---|---|
| **The mode changed** | (a) his lobby shows Zero Build Solo, or the tile moved; (b) 60 s later the `GET` still shows **your** `LinkId`, `timestamp` and `matchmakingId`; (c) his client log prints `Selected Island: LinkId [Mnemonic=[playlist_nobuildbr_habanero_solo] …]` with `bOwnerStartedMatchmaking: false` |
| **The client overwrote it** | (a) the `GET` shows his old `LinkId` again, with a **different** `matchmakingId` and a `timestamp` that is not yours; (b) the log shows a second `has updated matchmaking info` naming the old island; (c) the tile did not move |

**What to do with each outcome:**

- **Overwritten** → the client re-asserted. Run the same body once more with `timestamp` = now + 600. A larger stamp is the only lever the public sources show (`sources/reboot_party.py:3829-3835`). **[INFERENCE, MEDIUM]**
- **Held, but the tile did not move** → the record is fine and the client ignores a foreign member's `islandSelection`. Then try item 5 in §8 (party `Default:SelectedIsland_j`, object shape). **[INFERENCE, MEDIUM]**
- **`51018` twice** → something else in the party is writing. Read the revision and his member meta within a second of the error to see who moved it.

---

## The single request to send next

```
PATCH https://party-service-prod.ol.epicgames.com/party/api/v1/Fortnite/parties/{partyId}/members/{hisAccountId}/meta
Content-Type: application/json
```

1. Run `GET /party/api/v1/Fortnite/user/{hisAccountId}` and take `current[0].revision` → `revision`.
2. Build the body from **his** read-back, not from this example. From that `GET` take `partyId`, `revision`, and from his own member meta: the region, `TeamSize`, `BuildMode`, `SquadFill`, `Ranked`, `playlistVersion`, and the current `currentIsland` string. Set `timestamp` to **his current unix time + 120**, and put a **new** 32-hex `matchmakingId` in `islandSelection`. The body below uses `NAE` and Zero Build Solo, which is his lobby; if his read-back differs, his read-back wins. `EU` appears in the sources only as their example.

```json
{
  "delete": [],
  "revision": 7,
  "update": {
    "Default:MatchmakingInfo_j": "{\"MatchmakingInfo\":{\"bHasOwnerStartedMM\":false,\"bIsEligible\":true,\"currentIsland\":{\"island\":\"{\\\"LinkId\\\":\\\"\\\",\\\"MatchmakingSettingsV2\\\":{\\\"/Fortnite.com/Matchmaking:Region\\\":\\\"NAE\\\"},\\\"Session\\\":{\\\"iD\\\":\\\"\\\",\\\"joinInfo\\\":{\\\"joinability\\\":\\\"CanNotBeJoinedOrWatched\\\",\\\"sessionKey\\\":\\\"\\\"}}}\",\"bUsingGracefulUpgrade\":true,\"matchmakingId\":\"D483706D41275561BE3DD494596E88CC\",\"timestamp\":0},\"islandSelection\":{\"island\":\"{\\\"LinkId\\\":\\\"playlist_nobuildbr_habanero_solo\\\",\\\"MatchmakingSettingsV2\\\":{\\\"/Fortnite.com/BattleRoyale/Matchmaking:BuildMode\\\":\\\"NoBuild\\\",\\\"/Fortnite.com/BattleRoyale/Matchmaking:TeamSize\\\":\\\"Solo\\\",\\\"/Fortnite.com/Matchmaking:Ranked\\\":\\\"Unranked\\\",\\\"/Fortnite.com/Matchmaking:Region\\\":\\\"NAE\\\",\\\"/Fortnite.com/Matchmaking:SquadFill\\\":\\\"NoFill\\\"},\\\"Session\\\":{\\\"iD\\\":\\\"\\\",\\\"joinInfo\\\":{\\\"joinability\\\":\\\"CanNotBeJoinedOrWatched\\\",\\\"sessionKey\\\":\\\"\\\"}}}\",\"bUsingGracefulUpgrade\":true,\"matchmakingId\":\"A1B2C3D4E5F60718293A4B5C6D7E8F90\",\"timestamp\":1797022044},\"maxMatchmakingDelay\":0,\"playlistVersion\":0,\"readyStatus\":\"NotReady\",\"readyStatusMMId\":\"\",\"result\":\"None\",\"stayTogetherHash\":0,\"travelId\":\"\",\"worldSessionId\":\"\"}}"
  }
}
```

**Why this one:**

- It is the **member route**, the only route his own test showed holds (`Default:MatchmakingInfo_j` survived 60 s), and the route every working public library uses for a pick (`sources/reboot_party.py:1452-1475`, `sources/cmb_party.py:574-582`).
- The party's winner is the **largest `timestamp`** (`sources/reboot_party.py:3829-3835`). A +120 s lead makes his record the newest even if the client writes its own record once more after him. That is the one thing his earlier write did not do: it used "now", so a client write in the same second could tie or beat it. Ties have no defined winner. **[INFERENCE, MEDIUM]**
- A **fresh `islandSelection.matchmakingId`** makes the record look new to the client's diff (`Id: … to: Id: …` in the log). Keeping the old id is the most likely reason a correct record was read as "no change". **[INFERENCE, MEDIUM]**
- It changes **one** thing (member meta) and keeps `readyStatus: NotReady`, `bHasOwnerStartedMM: false`, `bIsEligible: true`, and an empty `currentIsland`, so a move can only come from the pick.
- It uses a **known mnemonic** (`playlist_nobuildbr_habanero_solo`, from his own `GameUserSettings.ini` captures) and **matching settings** (`BuildMode: NoBuild`, `TeamSize: Solo`), so the test does not depend on the still-unconfirmed BlastBerry mnemonic.
- It does **not** include the party PATCH or the leave/rejoin. Those were needed to prove the route; now they only add variables. If the tile does not move, re-send the **same** body once after ~5 s with a new `timestamp` and a new id, then stop.

**What I could not check:** no client code is public, so "newest wins" is proven for the libraries and only inferred for the client; no public log shows a **non-zero** `islandSelection.timestamp`, so the client's own stamp value is unknown; and this recommendation is untested — no request was sent.
