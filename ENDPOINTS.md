# Fortnite endpoint catalogue, version 2

One file: [`endpoint-catalog-v2/endpoint_catalog.json`](endpoint-catalog-v2/endpoint_catalog.json).
It holds **1056 entries**: the 1024 entries from branch `endpoint-intelligence`
plus **32 new entries** found in this pass. No old entry was dropped.

No request went to Epic to build this. Every entry names a public source: a docs
page, or a file and line in public code.

## Files

| file | what it is |
|---|---|
| `endpoint-catalog-v2/endpoint_catalog.json` | the one canonical catalogue: 1056 entries |
| `endpoint-catalog-v2/new_endpoints.json` | 16 new entries: content service, data assets, worlds, content controls, SOCS, LFG |
| `endpoint-catalog-v2/new_endpoints_2.json` | 16 new entries: the 5 websocket transports, EOS, Fortnite Data API |
| `endpoint-catalog-v2/tools/merge_catalog_v2.py` | rebuilds the catalogue from v1 plus the two new files; the status field log is at the top |
| `.github/workflows/endpoint-catalog-v2.yml` | rebuilds the 2.6 MB JSON in CI and commits it back |

The JSON is generated, so the branch tracks the inputs and CI writes the output.

## What an entry holds

| field | meaning |
|---|---|
| `id` | stable id. Old ids are unchanged; new ids start `v2-` |
| `method`, `url`, `host`, `path` | the call. `:name` is a path parameter |
| `kind` | `http`, `socket` (websocket) or `profile-operation` (a value of the MCP `:operation` parameter) |
| `auth` | `required`, `type` (`bearer-account-token`, `eos-access-token`, `epic-signed-ticket`, `none`) and `scope` |
| `status` | see below |
| `origin` | `v1` (already there) or `v2` (added now) |
| `duplicateOf` | set on an old entry that repeats another old entry; both are kept |
| `source` / `source.url` / `source.locator` | the proof, with file and line for code |
| `purpose` | what the route is for (new entries; old entries use `description`) |
| `usableFromNormalAccount` | `yes` / `no` / `unknown` for a normal Fortnite account token |
| `v2Note` | a correction or a proven body shape on an old entry |

## Status values

| status | count | meaning |
|---|---|---|
| `tested_works` | 23 | this project called it and it worked |
| `tested_fails` | 13 | called; Epic refused, pruned or ignored it |
| `blocked_scope` | 4 | the token lacks the scope the route needs |
| `needs_client` | 1 | needs the game client's signature or a checksum the server accepts |
| `untested` | 1015 | no call has been made |

`untested` is the default. It does not mean the route is wrong: it means nobody
here has tried it. A read-only profile operation is still `untested`, because
this project has never called the MCP gateway.

## How to rebuild

```bash
git show endpoint-intelligence:endpoint-intelligence/endpoint_catalog.json > /tmp/v1.json
python3 endpoint-catalog-v2/tools/merge_catalog_v2.py /tmp/v1.json \
    endpoint-catalog-v2/endpoint_catalog.json \
    endpoint-catalog-v2/new_endpoints.json endpoint-catalog-v2/new_endpoints_2.json
```

## What this pass ruled out

These were checked and cannot work as a way to change the mode from outside the
game. Each has a source.

* **The settings service.** `PATCH /v1/epic-settings/public/users/:accountId`
  (KWS host) answers, but the write is pruned. The same for SOCS settings
  writes. Settings do not select a playlist.
* **Xbox and console routes.** The 8 `ext-xboxemulat-*` entries are a console
  emulator's routes, not the Epic web API. An Epic account token does not reach
  them.
* **`matchMakingRequest`.** `POST /fortnite/api/matchmaking/session/matchMakingRequest`
  does not create a session for this account. The real body is
  `{"criteria":[],"openPlayersRequired":1,"buildUniqueId":"","maxResults":1}`
  (fn-matchmaker `matchmaker.py:43`), so one retry with that body is worth it.
* **Session create.** `POST /fortnite/api/matchmaking/session` returns 403. It is
  a game-server registration route, not a client route.
* **Discovery queue.** `GET` and `POST /api/v1/links/queue/...` return 404; the
  client-side queue is not a server-side mode control.
* **Link create.** `POST /links/api/:namespace/author/:accountId` needs a scope
  this token does not have, so a custom link cannot be minted.
* **A profile or MCP mode write does not exist.** EpicResearch lists about 85 MCP
  operations; none sets a playlist or a game mode. The only matchmaking-shaped
  operation, `StartMatchmaking`, is `wex` only (Battle Breakers), not Fortnite.
  `https://github.com/MixV2/EpicResearch/tree/master/docs/mcp/profile/operations`
* **EOS Sessions and Matchmaking are internal.** Epic says so on the record
  (knowledge base, 15 Aug 2024, updated 18 Nov 2026) and will not document them:
  `https://eoshelp.epicgames.com/s/article/Can-you-use-the-Sessions-Matchmaking-Web-APIs`.
  The hosts answer, but they need an EOS deployment token, not a Fortnite `eg1~`
  token.
* **The ticket is not the wall.** A normal account token does get a signed ticket
  back from `/matchmakingservice/ticket/player/{accountId}`; lobby bots do it
  today. The wall is the matchmaker socket and its `Epic-Signed` checksum, and
  that checksum can be computed locally (fn-matchmaker does exactly that). So it
  is a code problem, not a permission problem.
* **`openevv` and `SapiDroid` are speech engines, not Fortnite clients.**
  `Mudb0y/openevv` is IBM ViaVoice/Eloquence rebuilt in C, and
  `LandonMoran/SapiDroid` is a Microsoft-voice TTS engine. Neither holds a
  Fortnite route. FA11y is the real Fortnite accessibility client, and its routes
  were almost all in v1 already. FA11y changes mode by screen automation, never
  by a server write: `lib/utilities/gamemode_selection.py` opens with
  "Screen-only, observed-state Discovery automation. Never starts matchmaking."

## What is proven to work

* Party reads, and the member meta `Default:MatchmakingInfo_j` and party meta
  `Default:PartyMatchmakingInfo_j` writes. The client keeps its own value unless
  the write timestamp is one second ahead of the one the client wrote.
* `POST /api/content/v2/launch/link/{code}` with `{}` plus
  `GET /api/content/v2/launch-data`: the launch record changes, and a playlist
  code there makes the client open that playlist on the next launch. `queued`
  (game closed) and `notified` (game running) both answer; only `queued` has been
  seen to change the game.
* Cloud storage, storefront, timeline, friends, presence, account lookup, token.

## Leads outside Epic

Third-party services are **not** in the catalogue. They are recorded because they
show a mechanism exists.

* `https://prod.api-fortnite.com` sells `POST /api/v1/custom-match/party-key` and
  `POST /api/v1/custom-match/initiate` with the player's own Epic token. That is a
  private-match key for a party you lead, not a playlist change, and its own docs
  say the player must be online, in Fortnite, and party leader. Swagger:
  `https://prod.api-fortnite.com/swagger/v1/swagger.json`
* `https://fortnite-api.com/v1/playlists` lists every playlist id with its
  gameplay tags and needs no auth. It cannot set one; it is the fastest way to
  check that a playlist code is real before a launch link is pushed.
* `https://fnlb.net` states that playlist, privacy, fill and size "require party
  leader", and runs its bots on a live Fortnite client inside a shard.

Two routes from a **single personal notes file** are named here rather than in
the catalogue, because no code confirms them:
`GET https://party-service-v2-prod.social.live.on.epicgames.com/party/api/v2/users/{accountId}`
and `POST https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/game/v2/matchmaking/custom/payload/{accountId}`
(body `{partyId, matchKey}`). Source: `https://github.com/esco1x/EpicGamesStuff/blob/main/EpicGamesStuff.txt`.
They are worth a look with a real token, but they are not evidence.

## Ranked short list: the most promising untested routes

The baseline is proven: `POST /api/content/v2/launch/link/{code}` plus
`GET /api/content/v2/launch-data` change the next launch. The open question is
how to change the mode of a game that is already running, from one normal
account. These five are the best untried answers, in order.

1. **`POST /api/content/v2/launch/link/{code}` while the game runs.**
   Entry `v2-content-launch-link-push` is `tested_works`, but only the `queued`
   answer has been seen to change the game. A push while Fortnite runs returns
   `notified`, and nobody here has watched the lobby move. One call, the write
   that already works, no second account. Try this first.
2. **`wss://fortnite-matchmaking-public-service-live-{region}.ol.epicgames.com`
   — `v2-mms-socket`.** The matchmaker itself. The ticket query carries
   `player.option.linkCode=<playlist>` and `bucketId=...:<playlist>`, so the
   playlist is chosen in this call, signed by Epic, and played. The checksum is
   computable offline. This is the only known way to choose the playlist at match
   time from one account, and every lobby bot does it.
3. **`wss://xmpp-service-prod.ol.epicgames.com` — `v2-xmpp-socket`.**
   Epic drops a party whose connection stops answering. That is the likely reason
   a party-meta write is replaced, and the reason a party made by a script dies
   within a minute. Holding this socket is the missing half of every party write
   this project has tried.
4. **`GET /api/v1/assets/Fortnite/{version}/{netcl}/FortPlaylistAthena/{playlistId}`
   — `v2-asset-fortplaylistathena`.** Read-only, but the only route that takes a
   playlist id in the path, so it proves which playlist ids this build knows
   before a launch code is guessed. A wrong code costs one failed push today.
5. **`GET .../worlds/world/{worldId}/attest/{accountId}` —
   `v2-worlds-world-attest`.** A matchmaking token route that is not the player
   ticket route, and the only other one found. If it mints an attestation for a
   chosen world, it may be a second path to a chosen mode.

Behind those: `POST /fortnite/api/game/v2/profileToken/verify/{token}` (a profile
 token would let one process act on a profile, but no route that mints one is
 known), `POST /epic/socs/v1/users/{accountId}/settings/query` (bulk read of
 settings documents), and `POST /fortnite/api/matchmaking/session/matchMakingRequest`
 with the proven body.

## Limits

* The catalogue is a map, not a test. Only 36 entries have been run, and 13 of
  those failed.
* Certificate pinning is on. A route that works from a script may still be
  refused by the client, and the other way round.
* Emulator sources (`Neonite`, `FortServer`, `LawinServerV2`) can invent a route.
  Their entries say `untested` and `MEDIUM` confidence for that reason. Sixteen of
  the new entries come from Neonite's route table and carry that mark.
* A `yes` in `usableFromNormalAccount` is a reading of source code, not an
  observed call.
