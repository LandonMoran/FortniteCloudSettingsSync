# Finding a mode by name: the Epic endpoints

Written 2026-12-11 for the `feat/discover-search` branch. This note records the four Epic calls a
blind player needs to browse and search Fortnite modes, and says how each one was proven.

**How this was proven.** No live call was made from the chat that wrote this. The requests come
from three sources, all public:

1. [LeleDerGrasshalmi/FortniteEndpointsDocumentation](https://github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation)
   — `FN-Discovery-Service/Discovery/V2/`, `FN-Discovery-Search-Service/`,
   `FN-Service/Game/Creative/DiscoveryAccessToken.md`, `LinksService/Mnemonic/Info.md`.
2. Captured client traffic in
   [discussion #59](https://github.com/LeleDerGrasshalmi/FortniteEndpointsDocumentation/discussions/59)
   (V27.00) and a public response dumper (`PRO100KatYT/FortniteResponseDumper`).
3. `docs/LIVE_MODE_LAUNCHLINK.md` on the `live-mode-launchlink` branch, where the mode codes below
   were sent to a live Xbox client in the lobby on 2026-12-11. The client accepted each one and
   the lobby changed.

Nothing here was guessed. Where a source disagrees, both versions are written down.

## 0. The token every discovery call needs

The surface call wants an extra header, `X-Epic-Access-Token`. The game gets it from the MCP
service with the player's own access token:

```
GET https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/discovery/accessToken/{branch}
Authorization: bearer <access token>
```

- `branch` is the front part of the build id, percent-encoded: `++Fortnite+Release-37.00` becomes
  `%2B%2BFortnite%2BRelease-37.00`.
- Scope needed: `fortnite:discovery:fortnite READ`.
- Reply:

```json
{ "branchName": "++Fortnite+Release-37.00", "appId": "Fortnite", "token": "6liJ9OTYJpwtx0+jApUc/OYtq2eHDXFHTIp4nfJgduc=" }
```

The token belongs to one build. A new Fortnite release needs a new token, so the app must fetch it
at the start of a session instead of shipping one. No token is stored in this repository.

## 1. The discovery surface

```
POST https://fn-service-discovery-live-public.ogs.live.on.epicgames.com/api/v2/discovery/surface/{surfaceName}?appId=Fortnite&stream=%2B%2BFortnite%2BRelease-37.00
Authorization: bearer <access token>
X-Epic-Access-Token: <token from step 0>
Content-Type: application/json
```

Scope: `discovery:surface:query READ`.

Body, in this field order:

```json
{
  "playerId": "94b1569506b04f9f8557af611e8c5e47",
  "partyMemberIds": ["94b1569506b04f9f8557af611e8c5e47"],
  "accountLevel": 4238,
  "battlepassLevel": 108,
  "locale": "en",
  "matchmakingRegion": "EU",
  "platform": "Windows",
  "isCabined": false,
  "ratingAuthority": "USK",
  "rating": "USK_AGE_12",
  "numLocalPlayers": 1
}
```

- `playerId` is the account id; `partyMemberIds` holds the party, or an empty array.
- `accountLevel` and `battlepassLevel` come from the athena profile. Wrong values do not fail the
  request; they only change the ranking Epic returns.
- `locale`, `matchmakingRegion` and `platform` set the language and the regional rows. Use the
  player's real values: `Android` is a valid platform string for this app.
- An empty body still answers, but it answers with the anonymous ranking.

Surfaces (from `Discovery/README.md`):

| Name | Meaning |
| --- | --- |
| `CreativeDiscoverySurface_Frontend` | the first page a player sees |
| `CreativeDiscoverySurface_Browse` | the Browse page |
| `CreativeDiscoverySurface_Library` | the player's own library |
| `CreativeDiscoverySurface_DelMar_TrackAndExperience` | Rocket Racing |
| `CreativeDiscoverySurface_EpicPage` / `_CreatorPage` | Epic's page and creator pages |

Reply (shortened to the parts the app uses):

```json
{
  "testVariantName": "Baseline",
  "panels": [
    {
      "panelName": "Featured_EpicPage",
      "panelDisplayName": "Featured",
      "panelType": "CuratedList",
      "firstPage": {
        "results": [
          { "linkCode": "playlist_juno", "globalCCU": 56152, "lockStatus": "UNLOCKED", "isVisible": true }
        ],
        "hasMore": false
      }
    }
  ]
}
```

A panel holds link codes and player counts, **not titles**. More rows come from
`POST .../surface/{surfaceName}/page` with `testVariantName`, `panelName` and `pageIndex`.

## 2. The search service

Two hosts answer this call; both routes appear in public sources.

| Source | Request |
| --- | --- |
| The documentation repo, `FN-Discovery-Search-Service/SearchLinks.md` | `POST https://fngw-svc-gc-livefn.ol.epicgames.com/api/island-search/v1/search?accountId={accountId}` |
| Captured client traffic, V27.00 (discussion #59) | `POST https://fn-service-discovery-search-live-public.ogs.live.on.epicgames.com/api/v1/search?accountId={accountId}` |

The module uses the documented `fngw-svc-gc-livefn` route. It is the one the documentation lists
with a scope, and the one the code sends. Treat the second row as the fallback if the first
answers 404.

```
POST https://fngw-svc-gc-livefn.ol.epicgames.com/api/island-search/v1/search?accountId={accountId}
Authorization: bearer <access token>
Content-Type: application/json
```

Scope: `discovery:search:{accountId} READ`.

Body, in this field order (the captured client sends exactly this):

```json
{
  "namespace": "fortnite",
  "context": [],
  "locale": "en-US-POSIX",
  "search": "blitz royale",
  "orderBy": "globalCCU",
  "ratingAuthority": "",
  "rating": "",
  "page": 0
}
```

- `search` is the text the player typed. The service matches words and meaning, so "blitz" finds
  "Blitz Royale" and "zb" finds Zero Build islands.
- `orderBy` can be `globalCCU`; `page` starts at 0.
- `ratingAuthority` and `rating` stay empty to disable the age filter; fill them to filter.

Reply:

```json
{
  "results": [
    {
      "linkCode": "playlist_forbiddenfruitnobuildbrsolo",
      "globalCCU": 4000,
      "score": 2.3827636,
      "lockStatus": "UNLOCKED",
      "lockStatusReason": "RATING_THRESHOLD",
      "isVisible": true
    }
  ]
}
```

**The reply has no title and no team size.** It gives a code and a player count. That is why the
next call is needed for every hit.

## 3. The link record

```
GET https://links-public-service-live.ol.epicgames.com/links/api/fn/mnemonic/{code}
Authorization: bearer <access token>
```

Scope: `links:fn READ`. Optional query parameters: `type` (for example `BR:Playlist`) and `v`.

Reply, shortened to the fields the app reads:

```json
{
  "namespace": "fn",
  "accountId": "epic",
  "creatorName": "Epic",
  "mnemonic": "playlist_forbiddenfruitnobuildbrsolo",
  "linkType": "BR:Playlist",
  "metadata": {
    "title": "Blitz Royale",
    "matchmakingV2": {
      "maxTeamSize": 1,
      "maxPlayers": 32,
      "allowSquadFillOption": true
    }
  },
  "version": 12,
  "active": true,
  "disabled": false
}
```

- `metadata.title` is the name to say. Some records only have `metadata.alt_title.<locale>`.
- `creatorName` is "Epic" for Epic modes and the island owner for a Creative code.
- `matchmakingV2.maxTeamSize` is players per team and `matchmakingV2.maxPlayers` is players in a
  match. `allowSquadFillOption` says whether the mode fills an open team.
- `globalCCU` is not in this record. It comes from the search hit, or from the link-entries call
  below.

## 4. Player counts for a known code

```
POST https://fn-service-discovery-live-public.ogs.live.on.epicgames.com/api/v2/discovery/link-entries
Authorization: bearer <access token>
X-Epic-Access-Token: <token from step 0>
Content-Type: application/json

{"linkCodes":["playlist_forbiddenfruitnobuildbrsolo"]}
```

Scope: `discovery:surface:query READ`. Reply:

```json
{ "playlist_forbiddenfruitnobuildbrsolo": { "globalCCU": 4000, "lockStatus": "UNLOCKED", "isVisible": true } }
```

This is how a code typed by hand, and a code from a surface panel, both get a player count.

## The mode codes

Sent to a live Xbox client on 2026-12-11 and accepted (see `LIVE_MODE_LAUNCHLINK.md`):

| Mode | Code |
| --- | --- |
| Battle Royale | `experience_br` |
| Zero Build solo / duo / squad | `playlist_nobuildbr_solo` / `playlist_nobuildbr_duo` / `playlist_nobuildbr_squad` |
| Reload | `experience_reload` |
| Blitz Royale solo / duo / squad | `playlist_forbiddenfruitnobuildbrsolo` / `playlist_forbiddenfruitnobuildbrduo` / `playlist_forbiddenfruitnobuildbrsquad` |
| Blitz Royale experience | `experience_blitz` |

The Blitz duo and squad codes look like "shorthand + duo" in short form; the real codes add `br`
before the team word, as the table shows. Public island records agree: FCHQ lists
`playlist_forbiddenfruitnobuildbrsolo` as
[Blitz Royale Solo](https://fchq.io/map/playlist_forbiddenfruitnobuildbrsolo/solo), up to 32
players, creator Epic, link type `BR:Playlist`.

`experience_br` and `experience_reload` are mode sets: the team size belongs to the variant under
them, so the app must not print a team word for those two.

## What is not proven, and what does not work

- The search service answers with codes only. There is no title in its reply. Any design that
  wants names must pair it with the links call.
- The documentation does not say the search call needs `X-Epic-Access-Token`. Only the discovery
  service documents it. The module sends the header on discovery calls only.
- The discovery token is tied to the build. A stale token gives `401` on the surface and
  link-entries calls. A stale branch in `?stream=` can also make the surface answer rows for an
  old build, so fetch the branch with the token.
- The search text is not a link code. A typed code goes straight to the links call instead.
- Nothing here was run against Epic from the chat. The module is tested with a fake transport;
  the first real call must be watched on a device.

## The Kotlin side

`kotlin-core/discovery` holds `ModeSearch`:

| Call | Network | Result |
| --- | --- | --- |
| `modes()` | no | the fixed table above |
| `searchLocal(query)` | no | the table filtered by name, also `zb`, `nobuild`, `blitz` |
| `search(query)` | yes | search hits, each read through the links record, local modes first |
| `lookup(code)` | yes | one code to one result, with the live player count |
| `surface(name, context)` | yes | the panels of a surface, as code and player count |
| `fetchDiscoveryAccessToken(branch)` | yes | the `X-Epic-Access-Token` value |

Every result speaks itself: `ModeResult.speakable` gives one line, for example
`Blitz Royale, solo, 32 players, 4 thousand playing now`.
