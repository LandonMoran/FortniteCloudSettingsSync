# New Endpoints From Other Public Repositories
Static analysis only. Every route below was read from a local clone of a public repository. No account was used, no request was sent to Epic or to any documented host, and no cloned repository was edited. Main catalog: 703 entries (last commit 2026-12-10).
## Summary
| number | value |
|---|---|
| Sources read | 15 |
| Candidate routes pulled from those sources (raw matches) | 752 |
| Unique candidates after removing repeats inside a source | 701 |
| Candidate routes already in the catalog (same method and path) | 335 |
| Candidate routes that are new | 360 |
| Candidate routes that conflict (same path, different method) | 6 |
| Distinct new entries after merging duplicates across sources | **258** |
| Final catalog size | **961** |
Matching rule: lowercase path, `:param`/`{param}` -> `:var`, GUID/hex/number segments -> `:var`, query string ignored. A route counts as already present when the same method and path exist in the catalog. It counts as a conflict when the path exists with a different method; both versions are kept and listed below.
## Sources
| repo | what it is | licence | last commit | scope | new | already | conflict |
|---|---|---|---|---|---|---|---|
| [`MixV2/EpicResearch`](https://github.com/MixV2/EpicResearch) | Research notes on Epic's undocumented HTTP APIs, including the MCP profile request format and MCP service list. | No licence file found | 2023-11-15 | Fortnite + general Epic | 4 | 24 | 1 |
| [`dippyshere/battle-breakers-documentation`](https://github.com/dippyshere/battle-breakers-documentation) | Battle Breakers API docs, built in the same page style as our main repo (request block, headers, response). | No licence file found | 2024-11-14 | Battle Breakers and Epic account, not Fortnite | 9 | 72 | 0 |
| [`fnbrjs/fnbr.js`](https://github.com/fnbrjs/fnbr.js) | TypeScript client for the Fortnite HTTP and XMPP services; one endpoint table plus typed service classes. | MIT | 2026-11-27 | Fortnite-specific | 33 | 13 | 0 |
| [`xMistt/rebootpy`](https://github.com/xMistt/rebootpy) | Maintained Python fork of fortnitepy: async HTTP client for Epic auth, friends, parties and MCP operations. | MIT | 2026-09-11 | Fortnite-specific (some Epic account and EOS) | 26 | 37 | 1 |
| [`Squiddleton/Epic`](https://github.com/Squiddleton/Epic) | TypeScript wrapper for Epic's own API: auth, friends, parties, MCP operations, timeline. | MIT | 2026-12-09 | Fortnite-specific | 5 | 26 | 0 |
| [`legendary-gl/legendary`](https://github.com/legendary-gl/legendary) | Epic Games Launcher replacement in Python: OAuth, entitlements, catalog, library, asset install URLs. | GPL-3.0 | 2026-11-04 | Epic Games Store and launcher, not Fortnite | 1 | 3 | 0 |
| [`AchetaGames/egs-api-rs`](https://github.com/AchetaGames/egs-api-rs) | Rust crate for Epic Games Store/account APIs: OAuth grants, entitlements, catalog, assets, cloud saves. | MIT | 2026-02-18 | Epic Games Store and account, not Fortnite | 15 | 22 | 0 |
| [`jryd/fortnite`](https://github.com/jryd/fortnite) | Small Go client with an endpoints.go file of hard-coded Epic URLs. | MIT | 2018-10-01 | Fortnite-specific | 3 | 7 | 0 |
| [`RobertoGraham/fortnite-2`](https://github.com/RobertoGraham/fortnite-2) | Java client for the Fortnite HTTP APIs (account, friends, presence, status). | MIT | 2019-09-23 | Fortnite-specific | 8 | 4 | 0 |
| [`gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd`](https://gist.github.com/PsychoPast/99e8907af938d71e934b2a9c7c3538fd) | Gist with Retrofit interfaces that hard-code Epic service paths and methods. | No licence file found | 2019-10-04 | Fortnite-specific | 14 | 39 | 3 |
| [`Lawin0129/LawinServerV2`](https://github.com/Lawin0129/LawinServerV2) | Fortnite private-server backend. Reimplements Fortnite routes; routes may be reconstructed, not copied from Epic. | GPL-3.0 | 2024-11-25 | Fortnite private server | 33 | 18 | 0 |
| [`Project-Reload/Reload-Backend`](https://github.com/Project-Reload/Reload-Backend) | Modified fork of the Lawin backend by Project-Reload. Adds routes for newer seasons and services. | BSD-3-Clause | 2026-01-23 | Fortnite private server | 61 | 23 | 0 |
| [`Aorux01/Neodyme`](https://github.com/Aorux01/Neodyme) | TypeScript private-server backend with versioned route folders for auth, MCP, matchmaking and shop. | MIT | 2026-10-28 | Fortnite private server | 120 | 25 | 1 |
| [`zinx28/FortServer`](https://github.com/zinx28/FortServer) | C# FortBackend private server (backend, matchmaker, launcher) with ASP.NET route attributes. | Apache-2.0 | 2025-12-15 | Fortnite private server | 27 | 21 | 0 |
| [`WorkingRobot/EGL3`](https://github.com/WorkingRobot/EGL3) | C++ Epic Games launcher clone. Hosts and API paths are hard-coded in the source. | GPL-3.0 | 2021-09-02 | Epic launcher, with Fortnite web paths | 1 | 1 | 0 |
`api-evangelist/epic-games` was checked and dropped: the repository now contains only a README, no `apis.yml` and no endpoint list. `Paperego68/FortniteEndpointsDocumentation` is a mirror of the main repo and was not counted as a separate source. `Terbau/fortnitepy` is the archived upstream of rebootpy; its routes are in rebootpy, so only rebootpy is counted.
## Which sources added the most
| rank | repo | distinct new entries | why it is useful |
|---|---|---|---|
| 1 | `Aorux01/Neodyme` | 69 | TypeScript private-server backend with versioned route folders for auth, MCP, matchmaking and shop. |
| 2 | `fnbrjs/fnbr.js` | 33 | TypeScript client for the Fortnite HTTP and XMPP services; one endpoint table plus typed service classes. |
| 3 | `Lawin0129/LawinServerV2` | 27 | Fortnite private-server backend. Reimplements Fortnite routes; routes may be reconstructed, not copied from Epic. |
| 4 | `xMistt/rebootpy` | 25 | Maintained Python fork of fortnitepy: async HTTP client for Epic auth, friends, parties and MCP operations. |
| 5 | `Project-Reload/Reload-Backend` | 25 | Modified fork of the Lawin backend by Project-Reload. Adds routes for newer seasons and services. |
| 6 | `zinx28/FortServer` | 18 | C# FortBackend private server (backend, matchmaker, launcher) with ASP.NET route attributes. |
The emulator backends add the largest number of routes, but they are the weakest evidence: a private server can invent a path or accept a method Epic does not. The client libraries (fnbr.js, rebootpy, legendary, egs-api-rs) are fewer routes but better evidence, because each one is a call the client actually makes. The docs sources (EpicResearch, Battle Breakers) are the only ones with request and response text.
## Most promising new endpoints
Picked for controlling Fortnite from outside the client, not for count. Confidence uses the same scale as the catalog: HIGH = the source shows a request and a response, MEDIUM = a client call or annotation, LOW = an emulator route or no method.
| method | path | why it matters | confidence |
|---|---|---|---|
| `POST` | `/fortnite/api/matchmaking/session/matchMakingRequest` | Ask the matchmaker for a session; the call the client makes before a match. | **MEDIUM** |
| `POST` | `/party/api/v1/Fortnite/parties` | Create a Fortnite party from outside the client. | **MEDIUM** |
| `GET` | `/party/api/v1/Fortnite/parties/:var` | Read a party, its members and its meta. | **MEDIUM** |
| `GET` | `/presence/api/v1/_/:var/last-online` | Read when an account was last online. | **MEDIUM** |
| `POST` | `/fortnite/api/game/v2/profile/:id/client/SetMtxPlatform` | Switch the purchase platform on the profile; changes store behaviour. | **MEDIUM** |
| `POST` | `/fortnite/api/game/v2/grant_access` | Grant a client access to the Fortnite game service. | **MEDIUM** |
| `POST` | `/fortnite/api/game/v2/events/v2/processPendingRewards/:var` | Collect pending event rewards for an account. | **MEDIUM** |
| `GET` | `/fortnite/api/game/v2/tryPlayOnPlatform/account/:var` | Check whether an account may play on a platform. | **MEDIUM** |
| `GET` | `/fortnite/api/receipts/v1/account/:var/receipts` | Read the purchase receipts for an account. | **MEDIUM** |
| `GET` | `/fortnite/api/game/v2/leaderboards/cohort` | Read leaderboard cohorts. | **MEDIUM** |
| `POST` | `/fortnite/api/statsv2/query` | Query player stats in bulk. | **MEDIUM** |
| `GET` | `/fortnite/api/game/v2/creative/history/:var` | Read the Creative island play history for an account. | **MEDIUM** |
| `PUT` | `/fortnite/api/game/v2/creative/favorites/:var/:var` | Set a Creative island as a favourite. | **MEDIUM** |
| `GET` | `/fortnite/api/game/v2/creative/favorites/:var` | Read the Creative favourites of an account. | **MEDIUM** |
| `GET` | `/friends/api/public/list/:var/:var/recentPlayers` | Read recent players for an account. | **MEDIUM** |
| `GET` | `/links/api/fn/mnemonic/:var` | Resolve a Fortnite mnemonic link. | **MEDIUM** |
| `POST` | `/id/api/login/mfa` | Second step of an Epic web login with a multi-factor code. | **MEDIUM** |
| `GET` | `/id/api/csrf` | Get the CSRF token for the Epic account website. | **MEDIUM** |
| `GET` | `/launcher/api/public/accounts/:var/wallet` | Read the Epic wallet balance for an account. | **MEDIUM** |
| `POST` | `/epic/party/internal/v2/parties` | EOS party create (internal host form). | **MEDIUM** |
| `GET` | `/eulatracking/api/public/agreements/fn/account` | Read the Fortnite EULA state for an account. | **MEDIUM** |
9 external entries are HIGH: the Battle Breakers pages show a full request and a response body. The rest are MEDIUM (a call in client code or a single doc line) or LOW (an emulator route or a path with no method).
## Conflicts
Both versions are kept. No winner is picked in the catalog; the note only says which looks newer and why. Main repo last commit: 2026-12-10.
### `POST` /id/api/redirect
- **Main catalog:** `GET /id/api/redirect` on this path.
- **Source:** `MixV2/EpicResearch` at `sources/MixV2_EpicResearch/docs/auth/grant_types/authorization_code.md#L7` (last commit 2023-11-15).
- **Which looks newer:** The main repo documents a GET redirect on `/id/api/redirect`; EpicResearch shows a POST to the same path as the step where the authorization code is exchanged. These are probably two different steps that share a path, not a rename. The main repo page carries request/response detail, so it looks the better source for the GET form; the EpicResearch note is the only evidence for the POST form.
### `GET` /party/api/v1/Fortnite/parties/:var
- **Main catalog:** `PATCH /party/api/v1/Fortnite/parties/:partyId` on this path.
- **Source:** `xMistt/rebootpy` at `sources/xMistt_rebootpy/rebootpy/http.py#L1624` (last commit 2026-09-11).
- **Which looks newer:** rebootpy calls GET on the party path; the main repo documents PATCH on the same path. A party read and a party update normally share the path, so the catalog is probably incomplete rather than wrong. rebootpy's last commit (2026-09) is much newer than the main repo snapshot, and the call is in live client code, so the GET form looks current.
### `GET` /api/v1/events/:var/:var/:var/history
- **Main catalog:** `POST /api/v1/events/:gameId/:eventId/:eventWindowId/history` on this path.
- **Source:** `gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd` at `sources/gist_PsychoPast/EventsPublicService.java#L44` (last commit 2019-10-04).
- **Which looks newer:** The gist issues GET for event history; the main repo documents POST with a query body. The catalog page has a documented body, and the events service uses POST for history queries, so the gist method looks wrong or out of date.
### `GET` /friends/api/public/blocklist/:var/:var
- **Main catalog:** `DELETE /friends/api/public/blocklist/:accountId/:userId`, `POST /friends/api/public/blocklist/:accountId/:userId` on this path.
- **Source:** `gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd` at `sources/gist_PsychoPast/FriendsPublicService.java#L31` (last commit 2019-10-04).
- **Which looks newer:** The gist (2019) issues GET on a single blocklist entry. The main repo documents POST and DELETE on the same shape. A GET is plausible, but the gist has no request or response body and is older than the catalog page, so the catalog looks better supported.
### `PUT` /friends/api/v1/:var/settings
- **Main catalog:** `GET /friends/api/v1/:accountId/settings`, `PATCH /friends/api/v1/:accountId/settings` on this path.
- **Source:** `gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd` at `sources/gist_PsychoPast/FriendsPublicService.java#L40` (last commit 2019-10-04).
- **Which looks newer:** The gist (2019) uses PUT; the main repo documents GET and PATCH with a body. Epic's friends settings call is normally a PATCH with the changed keys, so the catalog version looks newer and better evidenced; PUT is probably a legacy or guessed form.
### `POST` /account/api/oauth/exchange
- **Main catalog:** `GET /account/api/oauth/exchange` on this path.
- **Source:** `Aorux01/Neodyme` at `sources/Aorux01_Neodyme/api/account/oauth.js#L94` (last commit 2026-10-28).
- **Which looks newer:** Neodyme accepts POST on the exchange path, but Epic's documented exchange is a GET with `exchangeCode` in the query. The emulator adds POST for its own client. The main repo form looks correct; the emulator form is a local convenience and should not be used against Epic.
## New endpoints by source
## MixV2/EpicResearch
_Research notes on Epic's undocumented HTTP APIs, including the MCP profile request format and MCP service list._  
Licence: No licence file found. Last commit: 2023-11-15. Source: https://github.com/MixV2/EpicResearch
**Type:** documentation. Entries with an example response are HIGH confidence; the rest are MEDIUM.
### `GET` /account/api/version

| field | value |
|---|---|
| id | `ext-epicresearch-2a8218e7` |
| title | Account Service - Get Account Service Version |
| service | Account Service |
| method | `GET` |
| URL | `https://account-public-service-prod.ol.epicgames.com/account/api/version` |
| host | `account-public-service-prod.ol.epicgames.com` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/MixV2_EpicResearch/docs/account/endpoints/get_account_service_version.md#L7` |
| kind | `http` |

**Description:** Get Account Service Version _(from the source heading)_

**Evidence:** Documented in MixV2/EpicResearch at sources/MixV2_EpicResearch/docs/account/endpoints/get_account_service_version.md line 7 (documented URL).

---
### `POST` /id/api/redirect

| field | value |
|---|---|
| id | `ext-epicresearch-915d2b3a` |
| title | Epic Account (id) API - Authenticating by Authorization Code |
| service | Epic Account (id) API |
| method | `POST` |
| URL | `https://www.epicgames.com/id/api/redirect` |
| host | `www.epicgames.com` |
| categories | `account`, `store-commerce` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/MixV2_EpicResearch/docs/auth/grant_types/authorization_code.md#L7` |
| kind | `http` |

**Description:** Authenticating by Authorization Code _(from the source heading)_

**Conflict:** the main catalog documents `GET /id/api/redirect` on this path. See the Conflicts section.

**Evidence:** Documented in MixV2/EpicResearch at sources/MixV2_EpicResearch/docs/auth/grant_types/authorization_code.md line 7 (documented URL). Method differs from the main catalog entry for this path.

---
### `POST` /fortnite/api/game/v2/profile/:id/client/SetMtxPlatform

| field | value |
|---|---|
| id | `ext-epicresearch-727285f5` |
| title | FN Service (Fortnite MCP) - Client Set Mtx Platform |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/game/v2/profile/:id/client/SetMtxPlatform` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/MixV2_EpicResearch/docs/mcp/profile/operation_request.md#L16` |
| kind | `http` |

**Description:** Client Set Mtx Platform _(from the source heading)_

**Path parameters:**

- `id`

**Evidence:** Documented in MixV2/EpicResearch at sources/MixV2_EpicResearch/docs/mcp/profile/operation_request.md line 16 (documented URL).

---
### `UNKNOWN` /fortnite/api/version

| field | value |
|---|---|
| id | `ext-epicresearch-1b6cb9b2` |
| title | FN Service (Fortnite MCP) - Fortnite Version |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/version` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `uncategorized` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/MixV2_EpicResearch/docs/mcp/mcp_list.md#L16` |
| kind | `http` |

**Description:** Fortnite Version _(from the source heading)_

**Evidence:** Documented in MixV2/EpicResearch at sources/MixV2_EpicResearch/docs/mcp/mcp_list.md line 16 (documented URL). The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /lightswitch/api/service/fortnite/status

| field | value |
|---|---|
| id | `ext-epicresearch-0adb4875` |
| title | Lightswitch Service - Authenticating using client credentials |
| service | Lightswitch Service |
| method | `UNKNOWN` |
| URL | `https://lightswitch-public-service-prod.ol.epicgames.com/lightswitch/api/service/fortnite/status` |
| host | `lightswitch-public-service-prod.ol.epicgames.com` |
| categories | `content-config` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/MixV2_EpicResearch/docs/auth/grant_types/client_credentials.md#L3` |
| kind | `http` |

**Description:** Authenticating using client credentials _(from the source heading)_

**Evidence:** Documented in MixV2/EpicResearch at sources/MixV2_EpicResearch/docs/auth/grant_types/client_credentials.md line 3 (documented URL). The source does not state a method, so the method is recorded as UNKNOWN.

---
## dippyshere/battle-breakers-documentation
_Battle Breakers API docs, built in the same page style as our main repo (request block, headers, response)._  
Licence: No licence file found. Last commit: 2024-11-14. Source: https://github.com/dippyshere/battle-breakers-documentation
**Type:** documentation. Entries with an example response are HIGH confidence; the rest are MEDIUM.
### `GET` /catalog/api/shared/bulk/offers

| field | value |
|---|---|
| id | `ext-battle-breakers-document-27f9d434` |
| title | Catalog Service - Catalog Offers |
| service | Catalog Service |
| method | `GET` |
| URL | `/catalog/api/shared/bulk/offers` |
| host | `not stated` |
| categories | `store-commerce` |
| access | read-only |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Catalog Service/catalog/api/shared/bulk/offers.md#L12` |
| kind | `http` |

**Description:** Catalog Offers _(from the source heading)_

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Catalog Service/catalog/api/shared/bulk/offers.md line 12 (documented request line).

---
### `POST` /catalog/api/shared/namespace/wex/bulk/items

| field | value |
|---|---|
| id | `ext-battle-breakers-document-4c8e707d` |
| title | Catalog Service - Bulk Items |
| service | Catalog Service |
| method | `POST` |
| URL | `/catalog/api/shared/namespace/wex/bulk/items` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Catalog Service/catalog/api/shared/namespace/wex/bulk/items.md#L12` |
| kind | `http` |

**Description:** Bulk Items _(from the source heading)_

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Catalog Service/catalog/api/shared/namespace/wex/bulk/items.md line 12 (documented request line).

---
### `POST` /datarouter/api/v1/public/data

| field | value |
|---|---|
| id | `ext-battle-breakers-document-1e1f88c3` |
| title | Data Router Service - Data Telemetry |
| service | Data Router Service |
| method | `POST` |
| URL | `/datarouter/api/v1/public/data` |
| host | `not stated` |
| categories | `telemetry-analytics` |
| access | state-changing |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Data Router/datarouter/api/v1/public/data.md#L12` |
| kind | `http` |

**Description:** Data Telemetry _(from the source heading)_

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Data Router/datarouter/api/v1/public/data.md line 12 (documented request line).

---
### `GET` /eulatracking/api/public/agreements/egstore/account/:accountId

| field | value |
|---|---|
| id | `ext-battle-breakers-document-55646820` |
| title | EULA Tracking Service - EULA Tracking |
| service | EULA Tracking Service |
| method | `GET` |
| URL | `/eulatracking/api/public/agreements/egstore/account/:accountId` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/EULA Tracking Service/eulatracking/api/public/agreements/egstore/account/accountId.md#L12` |
| kind | `http` |

**Description:** EULA Tracking _(from the source heading)_

**Path parameters:**

- `accountId`

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/EULA Tracking Service/eulatracking/api/public/agreements/egstore/account/accountId.md line 12 (documented request line).

---
### `GET` /launcher/api/public/assets/Windows

| field | value |
|---|---|
| id | `ext-battle-breakers-document-6a007367` |
| title | Launcher Service - Windows |
| service | Launcher Service |
| method | `GET` |
| URL | `/launcher/api/public/assets/Windows` |
| host | `not stated` |
| categories | `assets-build`, `platform` |
| access | read-only |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Launcher Service/launcher/api/public/assets/Windows.md#L12` |
| kind | `http` |

**Description:** Windows _(from the source heading)_

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Launcher Service/launcher/api/public/assets/Windows.md line 12 (documented request line).

---
### `GET` /launcher/api/public/assets/v2/platform/Windows/namespace/wex/catalogItem/:id/app/WorldExplorersLive/label/Live

| field | value |
|---|---|
| id | `ext-battle-breakers-document-6dc0feaf` |
| title | Launcher Service - Live |
| service | Launcher Service |
| method | `GET` |
| URL | `/launcher/api/public/assets/v2/platform/Windows/namespace/wex/catalogItem/:id/app/WorldExplorersLive/label/Live` |
| host | `not stated` |
| categories | `assets-build`, `store-commerce`, `platform` |
| access | read-only |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Launcher Service/launcher/api/public/assets/v2/platform/Windows/namespace/wex/catalogItem/a53e821fbdc24181877243a8dbb63463/app/WorldExplorersLive/label/Live.md#L12` |
| kind | `http` |

**Description:** Live _(from the source heading)_

**Path parameters:**

- `id`

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Launcher Service/launcher/api/public/assets/v2/platform/Windows/namespace/wex/catalogItem/a53e821fbdc24181877243a8dbb63463/app/WorldExplorersLive/label/Live.md line 12 (documented request line).

---
### `POST` /priceengine/api/shared/offers/price

| field | value |
|---|---|
| id | `ext-battle-breakers-document-12b46c0e` |
| title | Price Engine Service - Price |
| service | Price Engine Service |
| method | `POST` |
| URL | `/priceengine/api/shared/offers/price` |
| host | `not stated` |
| categories | `store-commerce` |
| access | state-changing |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/Price Engine Service/priceengine/api/shared/offers/price.md#L12` |
| kind | `http` |

**Description:** Price _(from the source heading)_

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/Price Engine Service/priceengine/api/shared/offers/price.md line 12 (documented request line).

---
### `POST` /wex/api/game/v2/profile/:accountId/RollHammerChests

| field | value |
|---|---|
| id | `ext-battle-breakers-document-310770e8` |
| title | Wex Service - Roll Hammer Chests |
| service | Wex Service |
| method | `POST` |
| URL | `/wex/api/game/v2/profile/:accountId/RollHammerChests` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/World Explorers Service/wex/api/game/v2/profile/accountId/RollHammerChests.md#L12` |
| kind | `http` |

**Description:** Roll Hammer Chests _(from the source heading)_

**Path parameters:**

- `accountId`

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/World Explorers Service/wex/api/game/v2/profile/accountId/RollHammerChests.md line 12 (documented request line).

---
### `GET` /wex/api/v2/versioncheck/Windows

| field | value |
|---|---|
| id | `ext-battle-breakers-document-49499c4a` |
| title | Wex Service - Version Check |
| service | Wex Service |
| method | `GET` |
| URL | `/wex/api/v2/versioncheck/Windows` |
| host | `not stated` |
| categories | `content-config` |
| access | read-only |
| confidence | **HIGH** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/dippyshere_battle-breakers-documentation/docs/World Explorers Service/wex/api/v2/versioncheck/Windows.md#L12` |
| kind | `http` |

**Description:** Version Check _(from the source heading)_

**Evidence:** Documented in dippyshere/battle-breakers-documentation at sources/dippyshere_battle-breakers-documentation/docs/World Explorers Service/wex/api/v2/versioncheck/Windows.md line 12 (documented request line).

---
## fnbrjs/fnbr.js
_TypeScript client for the Fortnite HTTP and XMPP services; one endpoint table plus typed service classes._  
Licence: MIT. Last commit: 2026-11-27. Source: https://github.com/fnbrjs/fnbr.js
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `UNKNOWN` /account/api/public/account/displayName

| field | value |
|---|---|
| id | `ext-fnbr-js-dabc3ba4` |
| title | Account Service - Account Displayname |
| service | Account Service |
| method | `UNKNOWN` |
| URL | `https://account-public-service-prod.ol.epicgames.com/account/api/public/account/displayName` |
| host | `account-public-service-prod.ol.epicgames.com` |
| categories | `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L67` |
| kind | `http` |

**Description:** Account Displayname _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 67 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /account/api/public/account/email

| field | value |
|---|---|
| id | `ext-fnbr-js-c11369d8` |
| title | Account Service - Account Email |
| service | Account Service |
| method | `UNKNOWN` |
| URL | `https://account-public-service-prod.ol.epicgames.com/account/api/public/account/email` |
| host | `account-public-service-prod.ol.epicgames.com` |
| categories | `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L69` |
| kind | `http` |

**Description:** Account Email _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 69 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /affiliate/api/public/affiliates/slug

| field | value |
|---|---|
| id | `ext-fnbr-js-2698ae47` |
| title | Affiliate Service - Br Sac |
| service | Affiliate Service |
| method | `UNKNOWN` |
| URL | `https://affiliate-public-service-prod.ol.epicgames.com/affiliate/api/public/affiliates/slug` |
| host | `affiliate-public-service-prod.ol.epicgames.com` |
| categories | `affiliate` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L46` |
| kind | `http` |

**Description:** Br Sac _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 46 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /auth/v1/users

| field | value |
|---|---|
| id | `ext-fnbr-js-7b1223b9` |
| title | EOS - Eos Users |
| service | EOS |
| method | `UNKNOWN` |
| URL | `https://api.epicgames.dev/auth/v1/users` |
| host | `api.epicgames.dev` |
| categories | `authentication` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L35` |
| kind | `http` |

**Description:** Eos Users _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 35 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/oauth/v2/revoke

| field | value |
|---|---|
| id | `ext-fnbr-js-a6b63d11` |
| title | EOS - Eos Token Revoke |
| service | EOS |
| method | `UNKNOWN` |
| URL | `https://api.epicgames.dev/epic/oauth/v2/revoke` |
| host | `api.epicgames.dev` |
| categories | `authentication` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L30` |
| kind | `http` |

**Description:** Eos Token Revoke _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 30 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/oauth/v2/token

| field | value |
|---|---|
| id | `ext-fnbr-js-02e36d0a` |
| title | EOS - Eos Token |
| service | EOS |
| method | `UNKNOWN` |
| URL | `https://api.epicgames.dev/epic/oauth/v2/token` |
| host | `api.epicgames.dev` |
| categories | `authentication` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L28` |
| kind | `http` |

**Description:** Eos Token _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 28 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/oauth/v2/tokenInfo

| field | value |
|---|---|
| id | `ext-fnbr-js-bfe917c9` |
| title | EOS - Eos Token Info |
| service | EOS |
| method | `UNKNOWN` |
| URL | `https://api.epicgames.dev/epic/oauth/v2/tokenInfo` |
| host | `api.epicgames.dev` |
| categories | `authentication` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L29` |
| kind | `http` |

**Description:** Eos Token Info _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 29 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `POST` /epic/party/internal/v2

| field | value |
|---|---|
| id | `ext-fnbr-js-fe6f5392` |
| title | EOS - Eos Party Internal |
| service | EOS |
| method | `POST` |
| URL | `https://api.epicgames.dev/epic/party/internal/v2` |
| host | `api.epicgames.dev` |
| categories | `party` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L34` |
| kind | `http` |

**Description:** Eos Party Internal _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 34 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /epic/presence/v1

| field | value |
|---|---|
| id | `ext-fnbr-js-9330e7d3` |
| title | EOS - Eos Presence |
| service | EOS |
| method | `UNKNOWN` |
| URL | `https://api.epicgames.dev/epic/presence/v1` |
| host | `api.epicgames.dev` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L32` |
| kind | `http` |

**Description:** Eos Presence _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 32 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /eulatracking/api/public/agreements/fn

| field | value |
|---|---|
| id | `ext-fnbr-js-a608c183` |
| title | EULA Tracking Service - Init Eula |
| service | EULA Tracking Service |
| method | `UNKNOWN` |
| URL | `https://eulatracking-public-service-prod-m.ol.epicgames.com/eulatracking/api/public/agreements/fn` |
| host | `eulatracking-public-service-prod-m.ol.epicgames.com` |
| categories | `uncategorized` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L16` |
| kind | `http` |

**Description:** Init Eula _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 16 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /id/api/csrf

| field | value |
|---|---|
| id | `ext-fnbr-js-9e0ffd84` |
| title | Epic Account (id) API - Login Csrf |
| service | Epic Account (id) API |
| method | `UNKNOWN` |
| URL | `https://www.epicgames.com/id/api/csrf` |
| host | `www.epicgames.com` |
| categories | `authentication`, `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L4` |
| kind | `http` |

**Description:** Login Csrf _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 4 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /id/api/exchange

| field | value |
|---|---|
| id | `ext-fnbr-js-d31a51a2` |
| title | Epic Account (id) API - Login Exchange |
| service | Epic Account (id) API |
| method | `UNKNOWN` |
| URL | `https://www.epicgames.com/id/api/exchange` |
| host | `www.epicgames.com` |
| categories | `authentication`, `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L6` |
| kind | `http` |

**Description:** Login Exchange _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 6 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /id/api/reputation

| field | value |
|---|---|
| id | `ext-fnbr-js-409a7385` |
| title | Epic Account (id) API - Login Reputation |
| service | Epic Account (id) API |
| method | `UNKNOWN` |
| URL | `https://www.epicgames.com/id/api/reputation` |
| host | `www.epicgames.com` |
| categories | `authentication`, `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L3` |
| kind | `http` |

**Description:** Login Reputation _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 3 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/events/Fortnite/data

| field | value |
|---|---|
| id | `ext-fnbr-js-4247a0db` |
| title | Events Service - Br Tournaments |
| service | Events Service |
| method | `UNKNOWN` |
| URL | `https://events-public-service-live.ol.epicgames.com/api/v1/events/Fortnite/data` |
| host | `events-public-service-live.ol.epicgames.com` |
| categories | `competitive-stats` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L49` |
| kind | `http` |

**Description:** Br Tournaments _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 49 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/events/Fortnite/download

| field | value |
|---|---|
| id | `ext-fnbr-js-812df07d` |
| title | Events Service - Br Tournaments Download |
| service | Events Service |
| method | `UNKNOWN` |
| URL | `https://events-public-service-live.ol.epicgames.com/api/v1/events/Fortnite/download` |
| host | `events-public-service-live.ol.epicgames.com` |
| categories | `competitive-stats` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L50` |
| kind | `http` |

**Description:** Br Tournaments Download _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 50 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/leaderboards/Fortnite

| field | value |
|---|---|
| id | `ext-fnbr-js-d4a0d31b` |
| title | Events Service - Br Tournament Window |
| service | Events Service |
| method | `UNKNOWN` |
| URL | `https://events-public-service-live.ol.epicgames.com/api/v1/leaderboards/Fortnite` |
| host | `events-public-service-live.ol.epicgames.com` |
| categories | `competitive-stats` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L51` |
| kind | `http` |

**Description:** Br Tournament Window _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 51 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/players/Fortnite/tokens

| field | value |
|---|---|
| id | `ext-fnbr-js-be9a387f` |
| title | Events Service - Br Tournament Tokens |
| service | Events Service |
| method | `UNKNOWN` |
| URL | `https://events-public-service-live.ol.epicgames.com/api/v1/players/Fortnite/tokens` |
| host | `events-public-service-live.ol.epicgames.com` |
| categories | `authentication`, `competitive-stats` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L52` |
| kind | `http` |

**Description:** Br Tournament Tokens _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 52 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/access/fnreplays/public

| field | value |
|---|---|
| id | `ext-fnbr-js-d6be1a95` |
| title | FN - Discovery Service - Br Replay |
| service | FN - Discovery Service |
| method | `UNKNOWN` |
| URL | `https://datastorage-public-service-live.ol.epicgames.com/api/v1/access/fnreplays/public` |
| host | `datastorage-public-service-live.ol.epicgames.com` |
| categories | `creative-discovery` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L54` |
| kind | `http` |

**Description:** Br Replay _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 54 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/access/fnreplaysmetadata/public

| field | value |
|---|---|
| id | `ext-fnbr-js-fb993494` |
| title | FN - Discovery Service - Br Replay Metadata |
| service | FN - Discovery Service |
| method | `UNKNOWN` |
| URL | `https://datastorage-public-service-live.ol.epicgames.com/api/v1/access/fnreplaysmetadata/public` |
| host | `datastorage-public-service-live.ol.epicgames.com` |
| categories | `creative-discovery` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L55` |
| kind | `http` |

**Description:** Br Replay Metadata _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 55 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/discovery/surface

| field | value |
|---|---|
| id | `ext-fnbr-js-7a958917` |
| title | FN - Discovery Service - Creative Discovery |
| service | FN - Discovery Service |
| method | `UNKNOWN` |
| URL | `https://fn-service-discovery-live-public.ogs.live.on.epicgames.com/api/v1/discovery/surface` |
| host | `fn-service-discovery-live-public.ogs.live.on.epicgames.com` |
| categories | `creative-discovery` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L60` |
| kind | `http` |

**Description:** Creative Discovery _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 60 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/game/v2/profile

| field | value |
|---|---|
| id | `ext-fnbr-js-c085ff0f` |
| title | FN Service (Fortnite MCP) - Game Profile |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/game/v2/profile` |
| host | `fngw-mcp-gc-livefn.ol.epicgames.com` |
| categories | `inventory-progression` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L73` |
| kind | `http` |

**Description:** Game Profile _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 73 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/matchmaking/session/matchMakingRequest

| field | value |
|---|---|
| id | `ext-fnbr-js-9f50994c` |
| title | FN Service (Fortnite MCP) - Br Matchmaking Request |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/matchmaking/session/matchMakingRequest` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `matchmaking`, `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L48` |
| kind | `http` |

**Description:** Br Matchmaking Request _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 48 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/storeaccess/v1/request_access

| field | value |
|---|---|
| id | `ext-fnbr-js-76f1ed8e` |
| title | FN Service (Fortnite MCP) - Init Requestaccess |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/storeaccess/v1/request_access` |
| host | `fngw-mcp-gc-livefn.ol.epicgames.com` |
| categories | `uncategorized` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L17` |
| kind | `http` |

**Description:** Init Requestaccess _(from the source comment or call context)_

**Also in:** `xMistt/rebootpy`

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 17 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/storefront/v2/gift/check_eligibility

| field | value |
|---|---|
| id | `ext-fnbr-js-73d709b7` |
| title | FN Service (Fortnite MCP) - Br Gift Eligibility |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/storefront/v2/gift/check_eligibility` |
| host | `fngw-mcp-gc-livefn.ol.epicgames.com` |
| categories | `store-commerce`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L56` |
| kind | `http` |

**Description:** Br Gift Eligibility _(from the source comment or call context)_

**Also in:** `xMistt/rebootpy`

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 56 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /friends/api/public/blocklist

| field | value |
|---|---|
| id | `ext-fnbr-js-ea917e3d` |
| title | Friends Service - Friend Block |
| service | Friends Service |
| method | `UNKNOWN` |
| URL | `https://friends-public-service-prod.ol.epicgames.com/friends/api/public/blocklist` |
| host | `friends-public-service-prod.ol.epicgames.com` |
| categories | `social`, `settings-privacy` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L79` |
| kind | `http` |

**Description:** Friend Block _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 79 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /friends/api/public/friends

| field | value |
|---|---|
| id | `ext-fnbr-js-8c8254b0` |
| title | Friends Service - Friend Add |
| service | Friends Service |
| method | `UNKNOWN` |
| URL | `https://friends-public-service-prod.ol.epicgames.com/friends/api/public/friends` |
| host | `friends-public-service-prod.ol.epicgames.com` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L77` |
| kind | `http` |

**Description:** Friend Add _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 77 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /friends/api/v1

| field | value |
|---|---|
| id | `ext-fnbr-js-a3dfa88a` |
| title | Friends Service - Friends |
| service | Friends Service |
| method | `UNKNOWN` |
| URL | `https://friends-public-service-prod.ol.epicgames.com/friends/api/v1` |
| host | `friends-public-service-prod.ol.epicgames.com` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L76` |
| kind | `http` |

**Description:** Friends _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 76 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /links/api/fn/mnemonic

| field | value |
|---|---|
| id | `ext-fnbr-js-b0ba7a36` |
| title | Links Service - Creative Island Lookup |
| service | Links Service |
| method | `UNKNOWN` |
| URL | `https://links-public-service-live.ol.epicgames.com/links/api/fn/mnemonic` |
| host | `links-public-service-live.ol.epicgames.com` |
| categories | `creative-discovery`, `content-config` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L59` |
| kind | `http` |

**Description:** Creative Island Lookup _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 59 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/fortnite-br/channel/motd/target

| field | value |
|---|---|
| id | `ext-fnbr-js-e91c7dae` |
| title | PRM Dialog Service - Br News Motd |
| service | PRM Dialog Service |
| method | `UNKNOWN` |
| URL | `https://prm-dialogue-public-api-prod.edea.live.use1a.on.epicgames.com/api/v1/fortnite-br/channel/motd/target` |
| host | `prm-dialogue-public-api-prod.edea.live.use1a.on.epicgames.com` |
| categories | `messaging-motd`, `content-config` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L43` |
| kind | `http` |

**Description:** Br News Motd _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 43 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `DELETE` /party/api/v1/Fortnite

| field | value |
|---|---|
| id | `ext-fnbr-js-6b6e82a7` |
| title | Party Service - Br Party |
| service | Party Service |
| method | `DELETE` |
| URL | `https://party-service-prod.ol.epicgames.com/party/api/v1/Fortnite` |
| host | `party-service-prod.ol.epicgames.com` |
| categories | `party` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L47` |
| kind | `http` |

**Description:** Br Party _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 47 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `PATCH` /presence/internal/v1/_

| field | value |
|---|---|
| id | `ext-fnbr-js-c3b81fd5` |
| title | Presence Service - patchInternalPresence |
| service | Presence Service |
| method | `PATCH` |
| URL | `/presence/internal/v1/_` |
| host | `not stated` |
| categories | `social` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/src/stomp/STOMP.ts#L719` |
| kind | `http` |

**Description:** patchInternalPresence _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/src/stomp/STOMP.ts line 719 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /statsproxy/api/statsv2

| field | value |
|---|---|
| id | `ext-fnbr-js-51a7a658` |
| title | Stats Proxy Service - Br Stats V2 |
| service | Stats Proxy Service |
| method | `UNKNOWN` |
| URL | `https://statsproxy-public-service-live.ol.epicgames.com/statsproxy/api/statsv2` |
| host | `statsproxy-public-service-live.ol.epicgames.com` |
| categories | `competitive-stats`, `telemetry-analytics` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L38` |
| kind | `http` |

**Description:** Br Stats V2 _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 38 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/search

| field | value |
|---|---|
| id | `ext-fnbr-js-4a93736f` |
| title | User Search Service - Account Search |
| service | User Search Service |
| method | `UNKNOWN` |
| URL | `https://user-search-service-prod.ol.epicgames.com/api/v1/search` |
| host | `user-search-service-prod.ol.epicgames.com` |
| categories | `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/fnbrjs_fnbr.js/resources/Endpoints.ts#L70` |
| kind | `http` |

**Description:** Account Search _(from the source comment or call context)_

**Evidence:** Hard-coded in fnbrjs/fnbr.js at sources/fnbrjs_fnbr.js/resources/Endpoints.ts line 70 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
## xMistt/rebootpy
_Maintained Python fork of fortnitepy: async HTTP client for Epic auth, friends, parties and MCP operations._  
Licence: MIT. Last commit: 2026-09-11. Source: https://github.com/xMistt/rebootpy
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `UNKNOWN` /account/:var/accept

| field | value |
|---|---|
| id | `ext-rebootpy-1d7be3cc` |
| title | Account Service - kwargs: Any) -> Any: |
| service | Account Service |
| method | `UNKNOWN` |
| URL | `/account/:var/accept` |
| host | `not stated` |
| categories | `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1246` |
| kind | `http` |

**Description:** kwargs: Any) -> Any: _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1246 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/chat/v1/public/:var/conversations

| field | value |
|---|---|
| id | `ext-rebootpy-84da5176` |
| title | EOS - Public Conversations |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/chat/v1/public/:var/conversations` |
| host | `not stated` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L2252` |
| kind | `http` |

**Description:** Public Conversations _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 2252 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/chat/v1/public/_/conversations/:var

| field | value |
|---|---|
| id | `ext-rebootpy-0666e82d` |
| title | EOS - chat_get_previous_messages |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/chat/v1/public/_/conversations/:var` |
| host | `not stated` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L2124` |
| kind | `http` |

**Description:** chat_get_previous_messages _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 2124 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `POST` /epic/party/internal/v2/parties

| field | value |
|---|---|
| id | `ext-rebootpy-c06c3e94` |
| title | EOS - kwargs: Any) -> dict: |
| service | EOS |
| method | `POST` |
| URL | `/epic/party/internal/v2/parties` |
| host | `not stated` |
| categories | `party` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1741` |
| kind | `http` |

**Description:** kwargs: Any) -> dict: _(from the source comment or call context)_

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1741 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /epic/party/internal/v2/parties/:var

| field | value |
|---|---|
| id | `ext-rebootpy-396cf43d` |
| title | EOS - epic_party_set_config |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/party/internal/v2/parties/:var` |
| host | `not stated` |
| categories | `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1756` |
| kind | `http` |

**Description:** epic_party_set_config _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1756 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/party/internal/v2/parties/:var/members/:var

| field | value |
|---|---|
| id | `ext-rebootpy-4e7ff80c` |
| title | EOS - epic_party_leave |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/party/internal/v2/parties/:var/members/:var` |
| host | `not stated` |
| categories | `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1828` |
| kind | `http` |

**Description:** epic_party_leave _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1828 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/party/internal/v2/users/:var

| field | value |
|---|---|
| id | `ext-rebootpy-c39b9a53` |
| title | EOS - kwargs: Any) -> dict: |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/party/internal/v2/users/:var` |
| host | `not stated` |
| categories | `account`, `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1855` |
| kind | `http` |

**Description:** kwargs: Any) -> dict: _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1855 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/party/internal/v2/users/:var/invites/:var

| field | value |
|---|---|
| id | `ext-rebootpy-0c195e9e` |
| title | EOS - kwargs: Any) -> Any: |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/party/internal/v2/users/:var/invites/:var` |
| host | `not stated` |
| categories | `account`, `party`, `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1873` |
| kind | `http` |

**Description:** kwargs: Any) -> Any: _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1873 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/party/v2/:var/parties/:var

| field | value |
|---|---|
| id | `ext-rebootpy-7b20384c` |
| title | EOS - kwargs: Any) -> Any: |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/party/v2/:var/parties/:var` |
| host | `not stated` |
| categories | `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1773` |
| kind | `http` |

**Description:** kwargs: Any) -> Any: _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1773 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/presence/internal/v1/_/:var

| field | value |
|---|---|
| id | `ext-rebootpy-3955b680` |
| title | EOS - kwargs: Any) -> Any: |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/presence/internal/v1/_/:var` |
| host | `not stated` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1931` |
| kind | `http` |

**Description:** kwargs: Any) -> Any: _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1931 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /epic/presence/v1/:var/:var

| field | value |
|---|---|
| id | `ext-rebootpy-8ea45cb3` |
| title | EOS - kwargs: Any) -> Any: |
| service | EOS |
| method | `UNKNOWN` |
| URL | `/epic/presence/v1/:var/:var` |
| host | `not stated` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1938` |
| kind | `http` |

**Description:** kwargs: Any) -> Any: _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1938 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `POST` /epic/oauth/v2/token

| field | value |
|---|---|
| id | `ext-rebootpy-c5570fea` |
| title | Epic Account (id) API - eas_token_oauth_grant |
| service | Epic Account (id) API |
| method | `POST` |
| URL | `/epic/oauth/v2/token` |
| host | `not stated` |
| categories | `authentication`, `account` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1984` |
| kind | `http` |

**Description:** eas_token_oauth_grant _(from the source comment or call context)_

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1984 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /id/api/csrf

| field | value |
|---|---|
| id | `ext-rebootpy-b432b4e0` |
| title | Epic Account (id) API - epicgames_get_csrf |
| service | Epic Account (id) API |
| method | `GET` |
| URL | `/id/api/csrf` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L946` |
| kind | `http` |

**Description:** epicgames_get_csrf _(from the source comment or call context)_

**Also in:** `legendary-gl/legendary`, `AchetaGames/egs-api-rs`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 946 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `POST` /id/api/login/mfa

| field | value |
|---|---|
| id | `ext-rebootpy-f81ad6e0` |
| title | Epic Account (id) API - epicgames_mfa_login |
| service | Epic Account (id) API |
| method | `POST` |
| URL | `/id/api/login/mfa` |
| host | `not stated` |
| categories | `authentication`, `account` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L991` |
| kind | `http` |

**Description:** epicgames_mfa_login _(from the source comment or call context)_

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 991 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /id/api/reputation

| field | value |
|---|---|
| id | `ext-rebootpy-c99928b3` |
| title | Epic Account (id) API - epicgames_reputation |
| service | Epic Account (id) API |
| method | `GET` |
| URL | `/id/api/reputation` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L953` |
| kind | `http` |

**Description:** epicgames_reputation _(from the source comment or call context)_

**Also in:** `AchetaGames/egs-api-rs`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 953 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `POST` /fortnite/api/matchmaking/session/matchMakingRequest

| field | value |
|---|---|
| id | `ext-rebootpy-1bfb828c` |
| title | FN Service (Fortnite MCP) - matchmaking_request |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/matchmaking/session/matchMakingRequest` |
| host | `not stated` |
| categories | `matchmaking` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1955` |
| kind | `http` |

**Description:** matchmaking_request _(from the source comment or call context)_

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1955 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /links/api/fn/mnemonic/:var

| field | value |
|---|---|
| id | `ext-rebootpy-1873cfdb` |
| title | Links Service - lookup_island_data |
| service | Links Service |
| method | `GET` |
| URL | `/links/api/fn/mnemonic/:var` |
| host | `not stated` |
| categories | `creative-discovery`, `content-config` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1964` |
| kind | `http` |

**Description:** lookup_island_data _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1964 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /party/api/v1/Fortnite/epic-parties/:var/lobbies

| field | value |
|---|---|
| id | `ext-rebootpy-2d8464ab` |
| title | Party Service - party_lobby_join |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/epic-parties/:var/lobbies` |
| host | `not stated` |
| categories | `party`, `matchmaking` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1918` |
| kind | `http` |

**Description:** party_lobby_join _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1918 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `POST` /party/api/v1/Fortnite/parties

| field | value |
|---|---|
| id | `ext-rebootpy-35708291` |
| title | Party Service - Fortnite Parties |
| service | Party Service |
| method | `POST` |
| URL | `/party/api/v1/Fortnite/parties` |
| host | `not stated` |
| categories | `party` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1676` |
| kind | `http` |

**Description:** Fortnite Parties _(from the source comment or call context)_

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1676 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /party/api/v1/Fortnite/parties/:var

| field | value |
|---|---|
| id | `ext-rebootpy-767d220d` |
| title | Party Service - party_lookup |
| service | Party Service |
| method | `GET` |
| URL | `/party/api/v1/Fortnite/parties/:var` |
| host | `not stated` |
| categories | `party` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1624` |
| kind | `http` |

**Description:** party_lookup _(from the source comment or call context)_

**Path parameters:**

- `var`

**Conflict:** the main catalog documents `PATCH /party/api/v1/Fortnite/parties/:partyId` on this path. See the Conflicts section.

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1624 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. Method differs from the main catalog entry for this path.

---
### `UNKNOWN` /party/api/v1/Fortnite/parties/:var/invites

| field | value |
|---|---|
| id | `ext-rebootpy-97a59561` |
| title | Party Service - party_decline_invite |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/parties/:var/invites` |
| host | `not stated` |
| categories | `party`, `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1527` |
| kind | `http` |

**Description:** party_decline_invite _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1527 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /party/api/v1/Fortnite/parties/:var/members

| field | value |
|---|---|
| id | `ext-rebootpy-66528ed8` |
| title | Party Service - party_member_confirm |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/parties/:var/members` |
| host | `not stated` |
| categories | `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1536` |
| kind | `http` |

**Description:** party_member_confirm _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1536 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /party/api/v1/Fortnite/user/:var/pings

| field | value |
|---|---|
| id | `ext-rebootpy-50501a4a` |
| title | Party Service - party_lookup_ping |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/user/:var/pings` |
| host | `not stated` |
| categories | `account`, `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1635` |
| kind | `http` |

**Description:** party_lookup_ping _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1635 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /party/api/v1/Fortnite/user/:var/pings/:var

| field | value |
|---|---|
| id | `ext-rebootpy-b5005b51` |
| title | Party Service - party_send_ping |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/user/:var/pings/:var` |
| host | `not stated` |
| categories | `account`, `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1511` |
| kind | `http` |

**Description:** party_send_ping _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1511 (path literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `GET` /presence/api/v1/_/:var/last-online

| field | value |
|---|---|
| id | `ext-rebootpy-d8d48b12` |
| title | Presence Service - presence_get_last_online |
| service | Presence Service |
| method | `GET` |
| URL | `/presence/api/v1/_/:var/last-online` |
| host | `not stated` |
| categories | `social` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/xMistt_rebootpy/rebootpy/http.py#L1396` |
| kind | `http` |

**Description:** presence_get_last_online _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Hard-coded in xMistt/rebootpy at sources/xMistt_rebootpy/rebootpy/http.py line 1396 (path literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
## Squiddleton/Epic
_TypeScript wrapper for Epic's own API: auth, friends, parties, MCP operations, timeline._  
Licence: MIT. Last commit: 2026-12-09. Source: https://github.com/Squiddleton/Epic
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `UNKNOWN` /account/api/oauth/verify:var

| field | value |
|---|---|
| id | `ext-epic-0de09448` |
| title | Account Service - Oauth Verify:Var |
| service | Account Service |
| method | `UNKNOWN` |
| URL | `https://account-public-service-prod.ol.epicgames.com/account/api/oauth/verify:var` |
| host | `account-public-service-prod.ol.epicgames.com` |
| categories | `authentication`, `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Squiddleton_Epic/src/endpoints.ts#L110` |
| kind | `http` |

**Description:** Oauth Verify:Var _(from the source comment or call context)_

**Evidence:** Hard-coded in Squiddleton/Epic at sources/Squiddleton_Epic/src/endpoints.ts line 110 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /api/v1/games/:var/tracks/:var

| field | value |
|---|---|
| id | `ext-epic-e1b9eb49` |
| title | FN - Habanero Service - Games Tracks |
| service | FN - Habanero Service |
| method | `UNKNOWN` |
| URL | `https://fn-service-habanero-live-public.ogs.live.on.epicgames.com/api/v1/games/:var/tracks/:var` |
| host | `fn-service-habanero-live-public.ogs.live.on.epicgames.com` |
| categories | `music-tracks` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Squiddleton_Epic/src/endpoints.ts#L98` |
| kind | `http` |

**Description:** Games Tracks _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in Squiddleton/Epic at sources/Squiddleton_Epic/src/endpoints.ts line 98 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/receipts/v1/account/:var/receipts

| field | value |
|---|---|
| id | `ext-epic-41eaff10` |
| title | FN Service (Fortnite MCP) - Account Receipts |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fngw-mcp-gc-livefn.ol.epicgames.com/fortnite/api/receipts/v1/account/:var/receipts` |
| host | `fngw-mcp-gc-livefn.ol.epicgames.com` |
| categories | `account`, `store-commerce` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Squiddleton_Epic/src/endpoints.ts#L83` |
| kind | `http` |

**Description:** Account Receipts _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in Squiddleton/Epic at sources/Squiddleton_Epic/src/endpoints.ts line 83 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /friends/api/v1/:var/:var

| field | value |
|---|---|
| id | `ext-epic-ecd92793` |
| title | Friends Service - Friends |
| service | Friends Service |
| method | `UNKNOWN` |
| URL | `https://friends-public-service-prod.ol.epicgames.com/friends/api/v1/:var/:var` |
| host | `friends-public-service-prod.ol.epicgames.com` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Squiddleton_Epic/src/endpoints.ts#L68` |
| kind | `http` |

**Description:** Friends _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in Squiddleton/Epic at sources/Squiddleton_Epic/src/endpoints.ts line 68 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /statsproxy/api/statsv2/query:var

| field | value |
|---|---|
| id | `ext-epic-c9a567eb` |
| title | Stats Proxy Service - Statsv2 Query:Var |
| service | Stats Proxy Service |
| method | `UNKNOWN` |
| URL | `https://statsproxy-public-service-live.ol.epicgames.com/statsproxy/api/statsv2/query:var` |
| host | `statsproxy-public-service-live.ol.epicgames.com` |
| categories | `competitive-stats`, `telemetry-analytics` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Squiddleton_Epic/src/endpoints.ts#L26` |
| kind | `http` |

**Description:** Statsv2 Query:Var _(from the source comment or call context)_

**Evidence:** Hard-coded in Squiddleton/Epic at sources/Squiddleton_Epic/src/endpoints.ts line 26 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
## AchetaGames/egs-api-rs
_Rust crate for Epic Games Store/account APIs: OAuth grants, entitlements, catalog, assets, cloud saves._  
Licence: MIT. Last commit: 2026-02-18. Source: https://github.com/AchetaGames/egs-api-rs
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `UNKNOWN` /artifact-service/api/public/v1/dependency/sandbox/:var/artifact/:var/ticket

| field | value |
|---|---|
| id | `ext-egs-api-rs-621aa189` |
| title | Artifact Delivery Service - artifact_service_ticket |
| service | Artifact Delivery Service |
| method | `UNKNOWN` |
| URL | `https://artifact-public-service-prod.beee.live.use1a.on.epicgames.com/artifact-service/api/public/v1/dependency/sandbox/:var/artifact/:var/ticket` |
| host | `artifact-public-service-prod.beee.live.use1a.on.epicgames.com` |
| categories | `assets-build`, `platform`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L183` |
| kind | `http` |

**Description:** artifact_service_ticket _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 183 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /catalog/api/shared/bulk/namespaces/items

| field | value |
|---|---|
| id | `ext-egs-api-rs-3ea9a21c` |
| title | Catalog Service - bulk_catalog_items |
| service | Catalog Service |
| method | `UNKNOWN` |
| URL | `https://catalog-public-service-prod06.ol.epicgames.com/catalog/api/shared/bulk/namespaces/items` |
| host | `catalog-public-service-prod06.ol.epicgames.com` |
| categories | `store-commerce`, `inventory-progression`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L349` |
| kind | `http` |

**Description:** bulk_catalog_items _(from the source comment or call context)_

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 349 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /catalog/api/shared/currencies

| field | value |
|---|---|
| id | `ext-egs-api-rs-5072304c` |
| title | Catalog Service - currencies |
| service | Catalog Service |
| method | `UNKNOWN` |
| URL | `https://catalog-public-service-prod06.ol.epicgames.com/catalog/api/shared/currencies` |
| host | `catalog-public-service-prod06.ol.epicgames.com` |
| categories | `store-commerce`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L358` |
| kind | `http` |

**Description:** currencies _(from the source comment or call context)_

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 358 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /catalog/api/shared/namespace/:var/bulk/items

| field | value |
|---|---|
| id | `ext-egs-api-rs-d9085d2e` |
| title | Catalog Service - asset_info |
| service | Catalog Service |
| method | `UNKNOWN` |
| URL | `https://catalog-public-service-prod06.ol.epicgames.com/catalog/api/shared/namespace/:var/bulk/items` |
| host | `catalog-public-service-prod06.ol.epicgames.com` |
| categories | `store-commerce`, `inventory-progression`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L134` |
| kind | `http` |

**Description:** asset_info _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 134 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /catalog/api/shared/namespace/:var/items

| field | value |
|---|---|
| id | `ext-egs-api-rs-9b4d630d` |
| title | Catalog Service - catalog_items |
| service | Catalog Service |
| method | `UNKNOWN` |
| URL | `https://catalog-public-service-prod06.ol.epicgames.com/catalog/api/shared/namespace/:var/items` |
| host | `catalog-public-service-prod06.ol.epicgames.com` |
| categories | `store-commerce`, `inventory-progression`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L310` |
| kind | `http` |

**Description:** catalog_items _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 310 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /catalog/api/shared/namespace/:var/offers

| field | value |
|---|---|
| id | `ext-egs-api-rs-81905194` |
| title | Catalog Service - catalog_offers |
| service | Catalog Service |
| method | `UNKNOWN` |
| URL | `https://catalog-public-service-prod06.ol.epicgames.com/catalog/api/shared/namespace/:var/offers` |
| host | `catalog-public-service-prod06.ol.epicgames.com` |
| categories | `store-commerce`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L324` |
| kind | `http` |

**Description:** catalog_offers _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 324 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /ecommerceintegration/api/public/platforms/EPIC/identities/:var/ownershipToken

| field | value |
|---|---|
| id | `ext-egs-api-rs-84d1aec0` |
| title | Ecommerce Integration Service - ownership_token |
| service | Ecommerce Integration Service |
| method | `UNKNOWN` |
| URL | `https://ecommerceintegration-public-service-ecomprod02.ol.epicgames.com/ecommerceintegration/api/public/platforms/EPIC/identities/:var/ownershipToken` |
| host | `ecommerceintegration-public-service-ecomprod02.ol.epicgames.com` |
| categories | `authentication`, `platform`, `epic-games-store` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/egs.rs#L156` |
| kind | `http` |

**Description:** ownership_token _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/egs.rs line 156 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `POST` /id/api/exchange

| field | value |
|---|---|
| id | `ext-egs-api-rs-fe3630e1` |
| title | Epic Account (id) API - Id Exchange |
| service | Epic Account (id) API |
| method | `POST` |
| URL | `https://www.epicgames.com/id/api/exchange` |
| host | `www.epicgames.com` |
| categories | `account` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/cosmos.rs#L59` |
| kind | `http` |

**Description:** Id Exchange _(from the source comment or call context)_

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/cosmos.rs line 59 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /api/v1/access/egstore/savesync/:var/:var

| field | value |
|---|---|
| id | `ext-egs-api-rs-97c82997` |
| title | FN - Discovery Service - cloud_save_list |
| service | FN - Discovery Service |
| method | `UNKNOWN` |
| URL | `https://datastorage-public-service-liveegs.live.use1a.on.epicgames.com/api/v1/access/egstore/savesync/:var/:var` |
| host | `datastorage-public-service-liveegs.live.use1a.on.epicgames.com` |
| categories | `creative-discovery`, `cloud-save` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/cloud_save.rs#L27` |
| kind | `http` |

**Description:** cloud_save_list _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/cloud_save.rs line 27 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /orderprocessor/api/shared/accounts/:var/orders/quickPurchase

| field | value |
|---|---|
| id | `ext-egs-api-rs-c007aca2` |
| title | Order Processor Service - quick_purchase |
| service | Order Processor Service |
| method | `UNKNOWN` |
| URL | `https://orderprocessor-public-service-ecomprod01.ol.epicgames.com/orderprocessor/api/shared/accounts/:var/orders/quickPurchase` |
| host | `orderprocessor-public-service-ecomprod01.ol.epicgames.com` |
| categories | `account`, `store-commerce` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/commerce.rs#L32` |
| kind | `http` |

**Description:** quick_purchase _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/commerce.rs line 32 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /presence/api/v1/_/:var/presence/:var

| field | value |
|---|---|
| id | `ext-egs-api-rs-d5d53f4b` |
| title | Presence Service - update_presence |
| service | Presence Service |
| method | `UNKNOWN` |
| URL | `https://presence-public-service-prod.ol.epicgames.com/presence/api/v1/_/:var/presence/:var` |
| host | `presence-public-service-prod.ol.epicgames.com` |
| categories | `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/presence.rs#L14` |
| kind | `http` |

**Description:** update_presence _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/presence.rs line 14 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `GET` /priceengine/api/shared/offers/price

| field | value |
|---|---|
| id | `ext-egs-api-rs-8225d8ab` |
| title | Price Engine Service - offer_prices |
| service | Price Engine Service |
| method | `GET` |
| URL | `https://priceengine-public-service-ecomprod01.ol.epicgames.com/priceengine/api/shared/offers/price` |
| host | `priceengine-public-service-ecomprod01.ol.epicgames.com` |
| categories | `store-commerce` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/commerce.rs#L15` |
| kind | `http` |

**Description:** offer_prices _(from the source comment or call context)_

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/commerce.rs line 15 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
### `UNKNOWN` /api/v1/data/egstore/:var

| field | value |
|---|---|
| id | `ext-egs-api-rs-6cab00a0` |
| title | Unknown service - cloud_save_delete |
| service | Unknown service |
| method | `UNKNOWN` |
| URL | `https://datastorage-public-service-liveegs.live.use1a.on.epicgames.com/api/v1/data/egstore/:var` |
| host | `datastorage-public-service-liveegs.live.use1a.on.epicgames.com` |
| categories | `cloud-save` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/AchetaGames_egs-api-rs/src/api/cloud_save.rs#L59` |
| kind | `http` |

**Description:** cloud_save_delete _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in AchetaGames/egs-api-rs at sources/AchetaGames_egs-api-rs/src/api/cloud_save.rs line 59 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
## jryd/fortnite
_Small Go client with an endpoints.go file of hard-coded Epic URLs._  
Licence: MIT. Last commit: 2018-10-01. Source: https://github.com/jryd/fortnite
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `UNKNOWN` /account/api/oauth/sessions/kill/%v

| field | value |
|---|---|
| id | `ext-fortnite-501e6a46` |
| title | Account Service - Do Not Require Authentication |
| service | Account Service |
| method | `UNKNOWN` |
| URL | `https://account-public-service-prod03.ol.epicgames.com/account/api/oauth/sessions/kill/%v` |
| host | `account-public-service-prod03.ol.epicgames.com` |
| categories | `authentication`, `account` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/jryd_fortnite/endpoints.go#L34` |
| kind | `http` |

**Description:** Do Not Require Authentication _(from the source comment or call context)_

**Evidence:** Hard-coded in jryd/fortnite at sources/jryd_fortnite/endpoints.go line 34 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/game/v2/profile/%v/public/QueryProfile

| field | value |
|---|---|
| id | `ext-fortnite-6ef1c3f9` |
| title | FN Service (Fortnite MCP) - Do Not Require Authentication |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/game/v2/profile/%v/public/QueryProfile` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `inventory-progression` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/jryd_fortnite/endpoints.go#L30` |
| kind | `http` |

**Description:** Do Not Require Authentication _(from the source comment or call context)_

**Evidence:** Hard-coded in jryd/fortnite at sources/jryd_fortnite/endpoints.go line 30 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `UNKNOWN` /fortnite/api/stats/accountId/%v/bulk/window/alltime

| field | value |
|---|---|
| id | `ext-fortnite-75e6d1a2` |
| title | FN Service (Fortnite MCP) - Do Not Require Authentication |
| service | FN Service (Fortnite MCP) |
| method | `UNKNOWN` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/stats/accountId/%v/bulk/window/alltime` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `account`, `competitive-stats` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/jryd_fortnite/endpoints.go#L26` |
| kind | `http` |

**Description:** Do Not Require Authentication _(from the source comment or call context)_

**Evidence:** Hard-coded in jryd/fortnite at sources/jryd_fortnite/endpoints.go line 26 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract. The source does not state a method, so the method is recorded as UNKNOWN.

---
## RobertoGraham/fortnite-2
_Java client for the Fortnite HTTP APIs (account, friends, presence, status)._  
Licence: MIT. Last commit: 2019-09-23. Source: https://github.com/RobertoGraham/fortnite-2
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `GET` /eulatracking/api/public/agreements/fn/account

| field | value |
|---|---|
| id | `ext-fortnite-2-07368ea2` |
| title | EULA Tracking Service - Fn Account |
| service | EULA Tracking Service |
| method | `GET` |
| URL | `https://eulatracking-public-service-prod-m.ol.epicgames.com/eulatracking/api/public/agreements/fn/account` |
| host | `eulatracking-public-service-prod-m.ol.epicgames.com` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java#L119` |
| kind | `http` |

**Description:** Fn Account _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java line 119 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `POST` /eulatracking/api/public/agreements/fn/version

| field | value |
|---|---|
| id | `ext-fortnite-2-d6ed18eb` |
| title | EULA Tracking Service - Fn Version |
| service | EULA Tracking Service |
| method | `POST` |
| URL | `https://eulatracking-public-service-prod-m.ol.epicgames.com/eulatracking/api/public/agreements/fn/version` |
| host | `eulatracking-public-service-prod-m.ol.epicgames.com` |
| categories | `uncategorized` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java#L133` |
| kind | `http` |

**Description:** Fn Version _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java line 133 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `POST` /fortnite/api/game/v2/grant_access

| field | value |
|---|---|
| id | `ext-fortnite-2-9015605e` |
| title | FN Service (Fortnite MCP) - Game Grant Access |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/game/v2/grant_access` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `authentication` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java#L150` |
| kind | `http` |

**Description:** Game Grant Access _(from the source comment or call context)_

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/AuthenticationResource.java line 150 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /fortnite/api/game/v2/leaderboards/cohort

| field | value |
|---|---|
| id | `ext-fortnite-2-c0a8b54a` |
| title | FN Service (Fortnite MCP) - cohortAccounts |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/game/v2/leaderboards/cohort` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `account`, `competitive-stats` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultLeaderBoardResource.java#L56` |
| kind | `http` |

**Description:** cohortAccounts _(from the source comment or call context)_

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultLeaderBoardResource.java line 56 (RequestBuilder call). Client code shows the route the client calls, not Epic's response contract.

---
### `POST` /fortnite/api/leaderboards/type/global/stat/br_placetop1_%s_m0_%s/window/weekly

| field | value |
|---|---|
| id | `ext-fortnite-2-bf734790` |
| title | FN Service (Fortnite MCP) - findHighestWinnersByPlatformAndByPartyTypeForCurrentSeason |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/leaderboards/type/global/stat/br_placetop1_%s_m0_%s/window/weekly` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `party`, `competitive-stats` |
| access | unknown |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultLeaderBoardResource.java#L75` |
| kind | `http` |

**Description:** findHighestWinnersByPlatformAndByPartyTypeForCurrentSeason _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultLeaderBoardResource.java line 75 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /fortnite/api/stats/accountId

| field | value |
|---|---|
| id | `ext-fortnite-2-e6d513c2` |
| title | FN Service (Fortnite MCP) - findAllByAccountIdForWindow |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/stats/accountId` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `account`, `competitive-stats` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultStatisticResource.java#L53` |
| kind | `http` |

**Description:** findAllByAccountIdForWindow _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultStatisticResource.java line 53 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /fortnite/api/statsv2/account

| field | value |
|---|---|
| id | `ext-fortnite-2-43a6146c` |
| title | FN Service (Fortnite MCP) - findAllByAccountId |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `https://fortnite-public-service-prod11.ol.epicgames.com/fortnite/api/statsv2/account` |
| host | `fortnite-public-service-prod11.ol.epicgames.com` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultStatisticResource.java#L99` |
| kind | `http` |

**Description:** findAllByAccountId _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultStatisticResource.java line 99 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
### `GET` /friends/api/public/friends

| field | value |
|---|---|
| id | `ext-fortnite-2-9d8586ef` |
| title | Friends Service - findAllRequestsBySessionAccountId |
| service | Friends Service |
| method | `GET` |
| URL | `https://friends-public-service-prod06.ol.epicgames.com/friends/api/public/friends` |
| host | `friends-public-service-prod06.ol.epicgames.com` |
| categories | `account`, `social` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultFriendResource.java#L49` |
| kind | `http` |

**Description:** findAllRequestsBySessionAccountId _(from the source comment or call context)_

**Evidence:** Hard-coded in RobertoGraham/fortnite-2 at sources/RobertoGraham_fortnite-2/src/main/java/io/github/robertograham/fortnite2/implementation/DefaultFriendResource.java line 49 (URL literal). Client code shows the route the client calls, not Epic's response contract.

---
## gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd
_Gist with Retrofit interfaces that hard-code Epic service paths and methods._  
Licence: No licence file found. Last commit: 2019-10-04. Source: https://gist.github.com/PsychoPast/99e8907af938d71e934b2a9c7c3538fd
**Type:** gist with client interfaces. Methods come from Retrofit annotations; no prose, no responses.
### `GET` /api/v1/events/:var/:var/:var/history

| field | value |
|---|---|
| id | `ext-gist-psychopast-65a1ed0e` |
| title | Events Service - Events History |
| service | Events Service |
| method | `GET` |
| URL | `/api/v1/events/:var/:var/:var/history` |
| host | `not stated` |
| categories | `competitive-stats` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/EventsPublicService.java#L44` |
| kind | `http` |

**Description:** Events History _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`
- `var`

**Conflict:** the main catalog documents `POST /api/v1/events/:gameId/:eventId/:eventWindowId/history` on this path. See the Conflicts section.

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/EventsPublicService.java line 44 (Retrofit annotation). Gist code, no prose; method comes from the annotation. Method differs from the main catalog entry for this path.

---
### `GET` /fortnite/api/game/v2/creative/favorites/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-7f632417` |
| title | FN Service (Fortnite MCP) - Creative Favorites |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/creative/favorites/:var` |
| host | `not stated` |
| categories | `creative-discovery` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L77` |
| kind | `http` |

**Description:** Creative Favorites _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 77 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `PUT` /fortnite/api/game/v2/creative/favorites/:var/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-bdd73d79` |
| title | FN Service (Fortnite MCP) - Creative Favorites |
| service | FN Service (Fortnite MCP) |
| method | `PUT` |
| URL | `/fortnite/api/game/v2/creative/favorites/:var/:var` |
| host | `not stated` |
| categories | `creative-discovery` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L80` |
| kind | `http` |

**Description:** Creative Favorites _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 80 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `DELETE` /fortnite/api/game/v2/creative/favorites/:var/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-55d5f507` |
| title | FN Service (Fortnite MCP) - Requires permission fortnite:profile:MissingParameterValue:commands DELETE |
| service | FN Service (Fortnite MCP) |
| method | `DELETE` |
| URL | `/fortnite/api/game/v2/creative/favorites/:var/:var` |
| host | `not stated` |
| categories | `creative-discovery`, `inventory-progression` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L86` |
| kind | `http` |

**Description:** Requires permission fortnite:profile:MissingParameterValue:commands DELETE _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 86 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `GET` /fortnite/api/game/v2/creative/history/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-ebf37a1e` |
| title | FN Service (Fortnite MCP) - Requires permission fortnite:profile:MissingParameterValue:commands DELETE |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/creative/history/:var` |
| host | `not stated` |
| categories | `creative-discovery`, `inventory-progression` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L92` |
| kind | `http` |

**Description:** Requires permission fortnite:profile:MissingParameterValue:commands DELETE _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 92 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `PUT` /fortnite/api/game/v2/creative/history/:var/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-264debb0` |
| title | FN Service (Fortnite MCP) - Requires permission fortnite:fortnite_role:dedicated_server ALL |
| service | FN Service (Fortnite MCP) |
| method | `PUT` |
| URL | `/fortnite/api/game/v2/creative/history/:var/:var` |
| host | `not stated` |
| categories | `creative-discovery` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L98` |
| kind | `http` |

**Description:** Requires permission fortnite:fortnite_role:dedicated_server ALL _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 98 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `DELETE` /fortnite/api/game/v2/creative/history/:var/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-af6482fe` |
| title | FN Service (Fortnite MCP) - Requires permission fortnite:fortnite_role:dedicated_server ALL |
| service | FN Service (Fortnite MCP) |
| method | `DELETE` |
| URL | `/fortnite/api/game/v2/creative/history/:var/:var` |
| host | `not stated` |
| categories | `creative-discovery` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L101` |
| kind | `http` |

**Description:** Requires permission fortnite:fortnite_role:dedicated_server ALL _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 101 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `POST` /fortnite/api/game/v2/events/v2/processPendingRewards/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-0a9fa926` |
| title | FN Service (Fortnite MCP) - Events Process Pending Rewards |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/events/v2/processPendingRewards/:var` |
| host | `not stated` |
| categories | `competitive-stats`, `inventory-progression` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L56` |
| kind | `http` |

**Description:** Events Process Pending Rewards _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 56 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `POST` /fortnite/api/game/v2/grant_access/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-e7f4f7f9` |
| title | FN Service (Fortnite MCP) - Game Grant Access |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/grant_access/:var` |
| host | `not stated` |
| categories | `authentication` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L65` |
| kind | `http` |

**Description:** Game Grant Access _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 65 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-75405279` |
| title | FN Service (Fortnite MCP) - Profile Client |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/:var` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L29` |
| kind | `http` |

**Description:** Profile Client _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 29 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `GET` /fortnite/api/game/v2/tryPlayOnPlatform/account/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-af3c73af` |
| title | FN Service (Fortnite MCP) - Try Play On Platform Account |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/tryPlayOnPlatform/account/:var` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L59` |
| kind | `http` |

**Description:** Try Play On Platform Account _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 59 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `GET` /fortnite/api/receipts/v1/account/:var/receipts

| field | value |
|---|---|
| id | `ext-gist-psychopast-c43e3b03` |
| title | FN Service (Fortnite MCP) - Account Receipts |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/receipts/v1/account/:var/receipts` |
| host | `not stated` |
| categories | `account`, `store-commerce` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L71` |
| kind | `http` |

**Description:** Account Receipts _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 71 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `GET` /fortnite/api/statsv2/account/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-81132a18` |
| title | FN Service (Fortnite MCP) - Statsv2 Account |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/statsv2/account/:var` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L47` |
| kind | `http` |

**Description:** Statsv2 Account _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 47 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `POST` /fortnite/api/statsv2/query

| field | value |
|---|---|
| id | `ext-gist-psychopast-e8465d70` |
| title | FN Service (Fortnite MCP) - Statsv2 Query |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/statsv2/query` |
| host | `not stated` |
| categories | `uncategorized` |
| access | unknown |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FortnitePublicService.java#L50` |
| kind | `http` |

**Description:** Statsv2 Query _(from the source comment or call context)_

**Also in:** `Lawin0129/LawinServerV2`, `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FortnitePublicService.java line 50 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `GET` /friends/api/public/blocklist/:var/:var

| field | value |
|---|---|
| id | `ext-gist-psychopast-851304e4` |
| title | Friends Service - Public Blocklist |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/public/blocklist/:var/:var` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FriendsPublicService.java#L31` |
| kind | `http` |

**Description:** Public Blocklist _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Conflict:** the main catalog documents `DELETE /friends/api/public/blocklist/:accountId/:userId`, `POST /friends/api/public/blocklist/:accountId/:userId` on this path. See the Conflicts section.

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FriendsPublicService.java line 31 (Retrofit annotation). Gist code, no prose; method comes from the annotation. Method differs from the main catalog entry for this path.

---
### `GET` /friends/api/public/list/:var/:var/recentPlayers

| field | value |
|---|---|
| id | `ext-gist-psychopast-b2c5e49a` |
| title | Friends Service - Call<Friend> blockList(@Path("id") String id, @Path("block") String block); |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/public/list/:var/:var/recentPlayers` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FriendsPublicService.java#L34` |
| kind | `http` |

**Description:** Call<Friend> blockList(@Path("id") String id, @Path("block") String block); _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FriendsPublicService.java line 34 (Retrofit annotation). Gist code, no prose; method comes from the annotation.

---
### `PUT` /friends/api/v1/:var/settings

| field | value |
|---|---|
| id | `ext-gist-psychopast-de3ce7de` |
| title | Friends Service - Call<Friend> blockList(@Path("id") String id, @Path("block") String block); |
| service | Friends Service |
| method | `PUT` |
| URL | `/friends/api/v1/:var/settings` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | state-changing |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/gist_PsychoPast/FriendsPublicService.java#L40` |
| kind | `http` |

**Description:** Call<Friend> blockList(@Path("id") String id, @Path("block") String block); _(from the source comment or call context)_

**Path parameters:**

- `var`

**Conflict:** the main catalog documents `GET /friends/api/v1/:accountId/settings`, `PATCH /friends/api/v1/:accountId/settings` on this path. See the Conflicts section.

**Evidence:** Hard-coded in gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd at sources/gist_PsychoPast/FriendsPublicService.java line 40 (Retrofit annotation). Gist code, no prose; method comes from the annotation. Method differs from the main catalog entry for this path.

---
## Lawin0129/LawinServerV2
_Fortnite private-server backend. Reimplements Fortnite routes; routes may be reconstructed, not copied from Epic._  
Licence: GPL-3.0. Last commit: 2024-11-25. Source: https://github.com/Lawin0129/LawinServerV2
**Caution:** this is a private-server backend. It reimplements Fortnite routes and can add routes that Epic does not serve. All entries from this source are LOW confidence.
### `GET` /epic/id/v2/sdk/accounts

| field | value |
|---|---|
| id | `ext-lawinserverv2-f63cad5f` |
| title | EOS - Sdk Accounts |
| service | EOS |
| method | `GET` |
| URL | `/epic/id/v2/sdk/accounts` |
| host | `not stated` |
| categories | `account` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/user.js#L140` |
| kind | `http` |

**Description:** Sdk Accounts _(from the source comment or call context)_

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/user.js line 140 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api*/versioncheck*

| field | value |
|---|---|
| id | `ext-lawinserverv2-cae4dae0` |
| title | FN Service (Fortnite MCP) - Fortnite Versioncheck |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api*/versioncheck*` |
| host | `not stated` |
| categories | `content-config` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/version.js#L43` |
| kind | `http` |

**Description:** Fortnite Versioncheck _(from the source comment or call context)_

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/version.js line 43 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/feedback/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-bd67a17e` |
| title | FN Service (Fortnite MCP) - Fortnite Feedback |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/feedback/:var` |
| host | `not stated` |
| categories | `uncategorized` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L124` |
| kind | `http` |

**Description:** Fortnite Feedback _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 124 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/chat/:var/:var/:var/pc

| field | value |
|---|---|
| id | `ext-lawinserverv2-258e9883` |
| title | FN Service (Fortnite MCP) - Chat Pc |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/chat/:var/:var/:var/pc` |
| host | `not stated` |
| categories | `social` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L10` |
| kind | `http` |

**Description:** Chat Pc _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`
- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 10 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/chat/:var/recommendGeneralChatRooms/pc

| field | value |
|---|---|
| id | `ext-lawinserverv2-e1d4bb26` |
| title | FN Service (Fortnite MCP) - Recommend General Chat Rooms Pc |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/chat/:var/recommendGeneralChatRooms/pc` |
| host | `not stated` |
| categories | `social` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L159` |
| kind | `http` |

**Description:** Recommend General Chat Rooms Pc _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 159 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/game/v2/events/tournamentandhistory/:var/EU/WindowsClient

| field | value |
|---|---|
| id | `ext-lawinserverv2-4f1122f2` |
| title | FN Service (Fortnite MCP) - Tournamentandhistory Windows Client |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/events/tournamentandhistory/:var/EU/WindowsClient` |
| host | `not stated` |
| categories | `competitive-stats` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L93` |
| kind | `http` |

**Description:** Tournamentandhistory Windows Client _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 93 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/events/v2/setSubgroup/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-bead9f3f` |
| title | FN Service (Fortnite MCP) - Events Set Subgroup |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/events/v2/setSubgroup/:var` |
| host | `not stated` |
| categories | `competitive-stats` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L137` |
| kind | `http` |

**Description:** Events Set Subgroup _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 137 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/game/v2/matchmakingservice/ticket/player/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-413fac05` |
| title | FN Service (Fortnite MCP) - Ticket Player |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/matchmakingservice/ticket/player/:var` |
| host | `not stated` |
| categories | `matchmaking` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/matchmaking.js#L14` |
| kind | `http` |

**Description:** Ticket Player _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/matchmaking.js line 14 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/EquipBattleRoyaleCustomization

| field | value |
|---|---|
| id | `ext-lawinserverv2-cb596a8b` |
| title | FN Service (Fortnite MCP) - Client Equip Battle Royale Customization |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/EquipBattleRoyaleCustomization` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L859` |
| kind | `http` |

**Description:** Client Equip Battle Royale Customization _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 859 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/GiftCatalogEntry

| field | value |
|---|---|
| id | `ext-lawinserverv2-3bc88481` |
| title | FN Service (Fortnite MCP) - Client Gift Catalog Entry |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/GiftCatalogEntry` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L74` |
| kind | `http` |

**Description:** Client Gift Catalog Entry _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 74 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/MarkItemSeen

| field | value |
|---|---|
| id | `ext-lawinserverv2-4d7a925a` |
| title | FN Service (Fortnite MCP) - Client Mark Item Seen |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/MarkItemSeen` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L596` |
| kind | `http` |

**Description:** Client Mark Item Seen _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 596 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/PurchaseCatalogEntry

| field | value |
|---|---|
| id | `ext-lawinserverv2-4158aaf4` |
| title | FN Service (Fortnite MCP) - Client Purchase Catalog Entry |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/PurchaseCatalogEntry` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L416` |
| kind | `http` |

**Description:** Client Purchase Catalog Entry _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 416 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/RemoveGiftBox

| field | value |
|---|---|
| id | `ext-lawinserverv2-4299eb00` |
| title | FN Service (Fortnite MCP) - Client Remove Gift Box |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/RemoveGiftBox` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L330` |
| kind | `http` |

**Description:** Client Remove Gift Box _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 330 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetBattleRoyaleBanner

| field | value |
|---|---|
| id | `ext-lawinserverv2-312c3085` |
| title | FN Service (Fortnite MCP) - Client Set Battle Royale Banner |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetBattleRoyaleBanner` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L746` |
| kind | `http` |

**Description:** Client Set Battle Royale Banner _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 746 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetCosmeticLockerBanner

| field | value |
|---|---|
| id | `ext-lawinserverv2-d9141e68` |
| title | FN Service (Fortnite MCP) - Client Set Cosmetic Locker Banner |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetCosmeticLockerBanner` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L1062` |
| kind | `http` |

**Description:** Client Set Cosmetic Locker Banner _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 1062 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetCosmeticLockerSlot

| field | value |
|---|---|
| id | `ext-lawinserverv2-dd499706` |
| title | FN Service (Fortnite MCP) - Client Set Cosmetic Locker Slot |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetCosmeticLockerSlot` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L1188` |
| kind | `http` |

**Description:** Client Set Cosmetic Locker Slot _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 1188 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetItemFavoriteStatusBatch

| field | value |
|---|---|
| id | `ext-lawinserverv2-8b3fc99e` |
| title | FN Service (Fortnite MCP) - Client Set Item Favorite Status Batch |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetItemFavoriteStatusBatch` |
| host | `not stated` |
| categories | `authentication`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L667` |
| kind | `http` |

**Description:** Client Set Item Favorite Status Batch _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 667 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetReceiveGiftsEnabled

| field | value |
|---|---|
| id | `ext-lawinserverv2-14765b9c` |
| title | FN Service (Fortnite MCP) - Client Set Receive Gifts Enabled |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetReceiveGiftsEnabled` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/mcp.js#L14` |
| kind | `http` |

**Description:** Client Set Receive Gifts Enabled _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/mcp.js line 14 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/tryPlayOnPlatform/account/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-d1a3dd06` |
| title | FN Service (Fortnite MCP) - Try Play On Platform Account |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/tryPlayOnPlatform/account/:var` |
| host | `not stated` |
| categories | `account` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L16` |
| kind | `http` |

**Description:** Try Play On Platform Account _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 16 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/game/v2/twitch/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-42194dec` |
| title | FN Service (Fortnite MCP) - Game Twitch |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/twitch/:var` |
| host | `not stated` |
| categories | `uncategorized` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L150` |
| kind | `http` |

**Description:** Game Twitch _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 150 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/matchmaking/session/:var/join

| field | value |
|---|---|
| id | `ext-lawinserverv2-95f709ee` |
| title | FN Service (Fortnite MCP) - Session Join |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/matchmaking/session/:var/join` |
| host | `not stated` |
| categories | `matchmaking` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/matchmaking.js#L100` |
| kind | `http` |

**Description:** Session Join _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/matchmaking.js line 100 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/matchmaking/session/findPlayer/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-8a74d70d` |
| title | FN Service (Fortnite MCP) - Session Find Player |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/matchmaking/session/findPlayer/:var` |
| host | `not stated` |
| categories | `matchmaking` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/matchmaking.js#L10` |
| kind | `http` |

**Description:** Session Find Player _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/matchmaking.js line 10 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/stats/accountId/:accountId/bulk/window/alltime

| field | value |
|---|---|
| id | `ext-lawinserverv2-b8a3e254` |
| title | FN Service (Fortnite MCP) - Window Alltime |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/stats/accountId/:accountId/bulk/window/alltime` |
| host | `not stated` |
| categories | `account`, `competitive-stats` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L115` |
| kind | `http` |

**Description:** Window Alltime _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 115 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/version

| field | value |
|---|---|
| id | `ext-lawinserverv2-22a7eeb8` |
| title | FN Service (Fortnite MCP) - Fortnite Version |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/version` |
| host | `not stated` |
| categories | `uncategorized` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/version.js#L6` |
| kind | `http` |

**Description:** Fortnite Version _(from the source comment or call context)_

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/version.js line 6 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /friends/api/public/blocklist/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-d2dfafd9` |
| title | Friends Service - Public Blocklist |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/public/blocklist/:var` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/friends.js#L207` |
| kind | `http` |

**Description:** Public Blocklist _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/friends.js line 207 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /friends/api/public/list/fortnite/:var/recentPlayers

| field | value |
|---|---|
| id | `ext-lawinserverv2-7004c181` |
| title | Friends Service - Fortnite Recent Players |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/public/list/fortnite/:var/recentPlayers` |
| host | `not stated` |
| categories | `social` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/friends.js#L19` |
| kind | `http` |

**Description:** Fortnite Recent Players _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/friends.js line 19 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /launcher/api/public/assets/:var

| field | value |
|---|---|
| id | `ext-lawinserverv2-6f9cadcc` |
| title | Launcher Service - Public Assets |
| service | Launcher Service |
| method | `GET` |
| URL | `/launcher/api/public/assets/:var` |
| host | `not stated` |
| categories | `assets-build`, `platform` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Lawin0129_LawinServerV2/routes/main.js#L33` |
| kind | `http` |

**Description:** Public Assets _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Project-Reload/Reload-Backend`, `Aorux01/Neodyme`

**Evidence:** Implemented by Lawin0129/LawinServerV2 at sources/Lawin0129_LawinServerV2/routes/main.js line 33 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
## Project-Reload/Reload-Backend
_Modified fork of the Lawin backend by Project-Reload. Adds routes for newer seasons and services._  
Licence: BSD-3-Clause. Last commit: 2026-01-23. Source: https://github.com/Project-Reload/Reload-Backend
**Caution:** this is a private-server backend. It reimplements Fortnite routes and can add routes that Epic does not serve. All entries from this source are LOW confidence.
### `GET` /fortnite/api/game/v2/br-inventory/account/:var

| field | value |
|---|---|
| id | `ext-reload-backend-39aa7895` |
| title | FN Service (Fortnite MCP) - Br Inventory Account |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/br-inventory/account/:var` |
| host | `not stated` |
| categories | `account`, `inventory-progression` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/main.js#L314` |
| kind | `http` |

**Description:** Br Inventory Account _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/main.js line 314 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/CopyCosmeticLoadout

| field | value |
|---|---|
| id | `ext-reload-backend-ed6c9ff1` |
| title | FN Service (Fortnite MCP) - Client Copy Cosmetic Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/CopyCosmeticLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L3168` |
| kind | `http` |

**Description:** Client Copy Cosmetic Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 3168 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetCosmeticLockerName

| field | value |
|---|---|
| id | `ext-reload-backend-bce1f01a` |
| title | FN Service (Fortnite MCP) - Client Set Cosmetic Locker Name |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetCosmeticLockerName` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L3237` |
| kind | `http` |

**Description:** Client Set Cosmetic Locker Name _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 3237 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/AthenaPinQuest

| field | value |
|---|---|
| id | `ext-reload-backend-c63640a2` |
| title | FN Service (Fortnite MCP) - Client Athena Pin Quest |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/AthenaPinQuest` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L676` |
| kind | `http` |

**Description:** Client Athena Pin Quest _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 676 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/ClientQuestLogin

| field | value |
|---|---|
| id | `ext-reload-backend-4322bd09` |
| title | FN Service (Fortnite MCP) - Client Client Quest Login |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/ClientQuestLogin` |
| host | `not stated` |
| categories | `authentication`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L99` |
| kind | `http` |

**Description:** Client Client Quest Login _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 99 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/DeleteCosmeticLoadout

| field | value |
|---|---|
| id | `ext-reload-backend-4200f7f7` |
| title | FN Service (Fortnite MCP) - Client Delete Cosmetic Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/DeleteCosmeticLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L3297` |
| kind | `http` |

**Description:** Client Delete Cosmetic Loadout _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 3297 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/FortRerollDailyQuest

| field | value |
|---|---|
| id | `ext-reload-backend-72e5150d` |
| title | FN Service (Fortnite MCP) - Client Fort Reroll Daily Quest |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/FortRerollDailyQuest` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L431` |
| kind | `http` |

**Description:** Client Fort Reroll Daily Quest _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 431 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/IncrementNamedCounterStat

| field | value |
|---|---|
| id | `ext-reload-backend-bdb56551` |
| title | FN Service (Fortnite MCP) - Client Increment Named Counter Stat |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/IncrementNamedCounterStat` |
| host | `not stated` |
| categories | `competitive-stats`, `inventory-progression` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1724` |
| kind | `http` |

**Description:** Client Increment Named Counter Stat _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1724 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/MarkNewQuestNotificationSent

| field | value |
|---|---|
| id | `ext-reload-backend-6979b16d` |
| title | FN Service (Fortnite MCP) - Client Mark New Quest Notification Sent |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/MarkNewQuestNotificationSent` |
| host | `not stated` |
| categories | `messaging-motd`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L601` |
| kind | `http` |

**Description:** Client Mark New Quest Notification Sent _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 601 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/PutModularCosmeticLoadout

| field | value |
|---|---|
| id | `ext-reload-backend-7c2ec5ec` |
| title | FN Service (Fortnite MCP) - Client Put Modular Cosmetic Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/PutModularCosmeticLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L3709` |
| kind | `http` |

**Description:** Client Put Modular Cosmetic Loadout _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 3709 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/RefundMtxPurchase

| field | value |
|---|---|
| id | `ext-reload-backend-3dac56cb` |
| title | FN Service (Fortnite MCP) - Client Refund Mtx Purchase |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/RefundMtxPurchase` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1610` |
| kind | `http` |

**Description:** Client Refund Mtx Purchase _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1610 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/RequestRestedStateIncrease

| field | value |
|---|---|
| id | `ext-reload-backend-06f99be9` |
| title | FN Service (Fortnite MCP) - Client Request Rested State Increase |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/RequestRestedStateIncrease` |
| host | `not stated` |
| categories | `social`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1557` |
| kind | `http` |

**Description:** Client Request Rested State Increase _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1557 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetActiveArchetype

| field | value |
|---|---|
| id | `ext-reload-backend-9eea5dca` |
| title | FN Service (Fortnite MCP) - Client Set Active Archetype |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetActiveArchetype` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1079` |
| kind | `http` |

**Description:** Client Set Active Archetype _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1079 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetAffiliateName

| field | value |
|---|---|
| id | `ext-reload-backend-9a708d74` |
| title | FN Service (Fortnite MCP) - Client Set Affiliate Name |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetAffiliateName` |
| host | `not stated` |
| categories | `affiliate`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/affiliate.js#L42` |
| kind | `http` |

**Description:** Client Set Affiliate Name _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/affiliate.js line 42 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetItemArchivedStatusBatch

| field | value |
|---|---|
| id | `ext-reload-backend-df262628` |
| title | FN Service (Fortnite MCP) - Archive locker items |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetItemArchivedStatusBatch` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L2623` |
| kind | `http` |

**Description:** Archive locker items _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 2623 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/SetPartyAssistQuest

| field | value |
|---|---|
| id | `ext-reload-backend-2cc1bc76` |
| title | FN Service (Fortnite MCP) - Set party assist quest |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/SetPartyAssistQuest` |
| host | `not stated` |
| categories | `party`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1419` |
| kind | `http` |

**Description:** Set party assist quest _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1419 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/UnlockRewardNode

| field | value |
|---|---|
| id | `ext-reload-backend-f614ae81` |
| title | FN Service (Fortnite MCP) - Client Unlock Reward Node |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/UnlockRewardNode` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1128` |
| kind | `http` |

**Description:** Client Unlock Reward Node _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1128 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/client/UpdateQuestClientObjectives

| field | value |
|---|---|
| id | `ext-reload-backend-c14afffc` |
| title | FN Service (Fortnite MCP) - Client Update Quest Client Objectives |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/client/UpdateQuestClientObjectives` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/mcp.js#L1468` |
| kind | `http` |

**Description:** Client Update Quest Client Objectives _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/mcp.js line 1468 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/v2/versioncheck/:var

| field | value |
|---|---|
| id | `ext-reload-backend-48333f76` |
| title | FN Service (Fortnite MCP) - Fortnite Versioncheck |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/v2/versioncheck/:var` |
| host | `not stated` |
| categories | `content-config` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/version.js#L49` |
| kind | `http` |

**Description:** Fortnite Versioncheck _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/version.js line 49 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /links/api/fn/mnemonic

| field | value |
|---|---|
| id | `ext-reload-backend-6bd34f82` |
| title | Links Service - Fn Mnemonic |
| service | Links Service |
| method | `POST` |
| URL | `/links/api/fn/mnemonic` |
| host | `not stated` |
| categories | `creative-discovery`, `content-config` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/discovery.js#L22` |
| kind | `http` |

**Description:** Fn Mnemonic _(from the source comment or call context)_

**Also in:** `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/discovery.js line 22 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /links/api/fn/mnemonic/:playlist/related

| field | value |
|---|---|
| id | `ext-reload-backend-01a574e9` |
| title | Links Service - Mnemonic Related |
| service | Links Service |
| method | `GET` |
| URL | `/links/api/fn/mnemonic/:playlist/related` |
| host | `not stated` |
| categories | `creative-discovery`, `content-config` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/discovery.js#L32` |
| kind | `http` |

**Description:** Mnemonic Related _(from the source comment or call context)_

**Path parameters:**

- `playlist`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/discovery.js line 32 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /links/api/fn/mnemonic/:var

| field | value |
|---|---|
| id | `ext-reload-backend-e7c11f3c` |
| title | Links Service - Fn Mnemonic |
| service | Links Service |
| method | `GET` |
| URL | `/links/api/fn/mnemonic/:var` |
| host | `not stated` |
| categories | `creative-discovery`, `content-config` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/discovery.js#L50` |
| kind | `http` |

**Description:** Fn Mnemonic _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/discovery.js line 50 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /party/api/v1/Fortnite/parties/:pid/members/:accountId/conferences/connection

| field | value |
|---|---|
| id | `ext-reload-backend-4df1fb39` |
| title | Party Service - base64URLEncode |
| service | Party Service |
| method | `POST` |
| URL | `/party/api/v1/Fortnite/parties/:pid/members/:accountId/conferences/connection` |
| host | `not stated` |
| categories | `party` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/party.js#L698` |
| kind | `http` |

**Description:** base64URLEncode _(from the source comment or call context)_

**Path parameters:**

- `pid`
- `accountId`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/party.js line 698 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /party/api/v1/Fortnite/user/:accountId/notifications/undelivered/count

| field | value |
|---|---|
| id | `ext-reload-backend-7b9cb656` |
| title | Party Service - Undelivered Count |
| service | Party Service |
| method | `GET` |
| URL | `/party/api/v1/Fortnite/user/:accountId/notifications/undelivered/count` |
| host | `not stated` |
| categories | `messaging-motd`, `account`, `party` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/party.js#L16` |
| kind | `http` |

**Description:** Undelivered Count _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Also in:** `Aorux01/Neodyme`, `zinx28/FortServer`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/party.js line 16 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /party/api/v1/Fortnite/user/:accountId/pings/:pingerId/join

| field | value |
|---|---|
| id | `ext-reload-backend-f1240b17` |
| title | Party Service - Pings Join |
| service | Party Service |
| method | `POST` |
| URL | `/party/api/v1/Fortnite/user/:accountId/pings/:pingerId/join` |
| host | `not stated` |
| categories | `account`, `party` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Project-Reload_Reload-Backend/routes/party.js#L431` |
| kind | `http` |

**Description:** Pings Join _(from the source comment or call context)_

**Path parameters:**

- `accountId`
- `pingerId`

**Also in:** `Aorux01/Neodyme`

**Evidence:** Implemented by Project-Reload/Reload-Backend at sources/Project-Reload_Reload-Backend/routes/party.js line 431 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
## Aorux01/Neodyme
_TypeScript private-server backend with versioned route folders for auth, MCP, matchmaking and shop._  
Licence: MIT. Last commit: 2026-10-28. Source: https://github.com/Aorux01/Neodyme
**Caution:** this is a private-server backend. It reimplements Fortnite routes and can add routes that Epic does not serve. All entries from this source are LOW confidence.
### `POST` /account/api/oauth/exchange

| field | value |
|---|---|
| id | `ext-neodyme-f42c46b6` |
| title | Account Service - Oauth Exchange |
| service | Account Service |
| method | `POST` |
| URL | `/account/api/oauth/exchange` |
| host | `not stated` |
| categories | `authentication`, `account` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/account/oauth.js#L94` |
| kind | `http` |

**Description:** Oauth Exchange _(from the source comment or call context)_

**Conflict:** the main catalog documents `GET /account/api/oauth/exchange` on this path. See the Conflicts section.

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/account/oauth.js line 94 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it. Method differs from the main catalog entry for this path.

---
### `GET` /epic/friends/v1/:accountId/blocklist

| field | value |
|---|---|
| id | `ext-neodyme-e48cc16d` |
| title | EOS - Friends Blocklist |
| service | EOS |
| method | `GET` |
| URL | `/epic/friends/v1/:accountId/blocklist` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/account/epicgames.js#L129` |
| kind | `http` |

**Description:** Friends Blocklist _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/account/epicgames.js line 129 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/game/v2/events/tournamentandhistory/:var

| field | value |
|---|---|
| id | `ext-neodyme-0a53a2f9` |
| title | FN Service (Fortnite MCP) - Events Tournamentandhistory |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/events/tournamentandhistory/:var` |
| host | `not stated` |
| categories | `competitive-stats` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/game/arena.js#L6` |
| kind | `http` |

**Description:** Events Tournamentandhistory _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/game/arena.js line 6 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/game/v2/friendcodes/:var/epic

| field | value |
|---|---|
| id | `ext-neodyme-b3c7d1c4` |
| title | FN Service (Fortnite MCP) - Friendcodes Epic |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/game/v2/friendcodes/:var/epic` |
| host | `not stated` |
| categories | `uncategorized` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/game/game.js#L22` |
| kind | `http` |

**Description:** Friendcodes Epic _(from the source comment or call context)_

**Path parameters:**

- `var`

**Also in:** `zinx28/FortServer`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/game/game.js line 22 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/:var

| field | value |
|---|---|
| id | `ext-neodyme-0bc69834` |
| title | FN Service (Fortnite MCP) - This must be loaded AFTER all specific MCP handlers (alphabetically last via "zzz-" prefix) |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/:var` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/commun/zzz-mcp-fallback.js#L9` |
| kind | `http` |

**Description:** This must be loaded AFTER all specific MCP handlers (alphabetically last via "zzz-" prefix) _(from the source comment or call context)_

**Path parameters:**

- `accountId`
- `var`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/commun/zzz-mcp-fallback.js line 9 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AbandonExpedition

| field | value |
|---|---|
| id | `ext-neodyme-1cde1e55` |
| title | FN Service (Fortnite MCP) - Client Abandon Expedition |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AbandonExpedition` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/abandon-expedition.js#L18` |
| kind | `http` |

**Description:** Client Abandon Expedition _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/abandon-expedition.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ActivateConsumable

| field | value |
|---|---|
| id | `ext-neodyme-0f549c13` |
| title | FN Service (Fortnite MCP) - Client Activate Consumable |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ActivateConsumable` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/activate-consumable.js#L18` |
| kind | `http` |

**Description:** Client Activate Consumable _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/activate-consumable.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AssignGadgetToLoadout

| field | value |
|---|---|
| id | `ext-neodyme-13dc0689` |
| title | FN Service (Fortnite MCP) - Client Assign Gadget To Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AssignGadgetToLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-gadget-to-loadout.js#L18` |
| kind | `http` |

**Description:** Client Assign Gadget To Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-gadget-to-loadout.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AssignHeroToLoadout

| field | value |
|---|---|
| id | `ext-neodyme-d0538f67` |
| title | FN Service (Fortnite MCP) - Client Assign Hero To Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AssignHeroToLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-hero-to-loadout.js#L18` |
| kind | `http` |

**Description:** Client Assign Hero To Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-hero-to-loadout.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AssignTeamPerkToLoadout

| field | value |
|---|---|
| id | `ext-neodyme-5b3a242a` |
| title | FN Service (Fortnite MCP) - Client Assign Team Perk To Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AssignTeamPerkToLoadout` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-team-perk-to-loadout.js#L18` |
| kind | `http` |

**Description:** Client Assign Team Perk To Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-team-perk-to-loadout.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AssignWorkerToSquad

| field | value |
|---|---|
| id | `ext-neodyme-2ee37cbb` |
| title | FN Service (Fortnite MCP) - Client Assign Worker To Squad |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AssignWorkerToSquad` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-worker-to-squad.js#L18` |
| kind | `http` |

**Description:** Client Assign Worker To Squad _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-worker-to-squad.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/AssignWorkerToSquadBatch

| field | value |
|---|---|
| id | `ext-neodyme-1bc805e6` |
| title | FN Service (Fortnite MCP) - Client Assign Worker To Squad Batch |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/AssignWorkerToSquadBatch` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-worker-to-squad-batch.js#L18` |
| kind | `http` |

**Description:** Client Assign Worker To Squad Batch _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/assign-worker-to-squad-batch.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/BulkEquipBattleRoyaleCustomization

| field | value |
|---|---|
| id | `ext-neodyme-d6e98f51` |
| title | FN Service (Fortnite MCP) - Client Bulk Equip Battle Royale Customization |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/BulkEquipBattleRoyaleCustomization` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/battle-royale/bulk-equip-battle-royale-customization.js#L10` |
| kind | `http` |

**Description:** Client Bulk Equip Battle Royale Customization _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/battle-royale/bulk-equip-battle-royale-customization.js line 10 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ClaimCollectionBookRewards

| field | value |
|---|---|
| id | `ext-neodyme-c73e9b81` |
| title | FN Service (Fortnite MCP) - Client Claim Collection Book Rewards |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ClaimCollectionBookRewards` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-collection-book-rewards.js#L18` |
| kind | `http` |

**Description:** Client Claim Collection Book Rewards _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-collection-book-rewards.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ClaimLoginReward

| field | value |
|---|---|
| id | `ext-neodyme-d8310b3c` |
| title | FN Service (Fortnite MCP) - Client Claim Login Reward |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ClaimLoginReward` |
| host | `not stated` |
| categories | `authentication`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-login-reward.js#L18` |
| kind | `http` |

**Description:** Client Claim Login Reward _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-login-reward.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ClaimQuestReward

| field | value |
|---|---|
| id | `ext-neodyme-5505d84b` |
| title | FN Service (Fortnite MCP) - Client Claim Quest Reward |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ClaimQuestReward` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-quest-reward.js#L18` |
| kind | `http` |

**Description:** Client Claim Quest Reward _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/claim-quest-reward.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ClearHeroLoadout

| field | value |
|---|---|
| id | `ext-neodyme-e85a973d` |
| title | FN Service (Fortnite MCP) - Client Clear Hero Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ClearHeroLoadout` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/clear-hero-loadout.js#L18` |
| kind | `http` |

**Description:** Client Clear Hero Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/clear-hero-loadout.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/CollectExpedition

| field | value |
|---|---|
| id | `ext-neodyme-e0a203de` |
| title | FN Service (Fortnite MCP) - Client Collect Expedition |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/CollectExpedition` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/collect-expedition.js#L18` |
| kind | `http` |

**Description:** Client Collect Expedition _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/collect-expedition.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ConvertItem

| field | value |
|---|---|
| id | `ext-neodyme-8b9ba85e` |
| title | FN Service (Fortnite MCP) - Client Convert Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ConvertItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/convert-item.js#L18` |
| kind | `http` |

**Description:** Client Convert Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/convert-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ConvertSlottedItem

| field | value |
|---|---|
| id | `ext-neodyme-263c57c9` |
| title | FN Service (Fortnite MCP) - Client Convert Slotted Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ConvertSlottedItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/convert-slotted-item.js#L18` |
| kind | `http` |

**Description:** Client Convert Slotted Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/convert-slotted-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/CraftWorldItem

| field | value |
|---|---|
| id | `ext-neodyme-57fcf362` |
| title | FN Service (Fortnite MCP) - Client Craft World Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/CraftWorldItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/craft-world-item.js#L18` |
| kind | `http` |

**Description:** Client Craft World Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/craft-world-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/DestroyWorldItems

| field | value |
|---|---|
| id | `ext-neodyme-df8824a2` |
| title | FN Service (Fortnite MCP) - Client Destroy World Items |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/DestroyWorldItems` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/destroy-world-items.js#L18` |
| kind | `http` |

**Description:** Client Destroy World Items _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/destroy-world-items.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/DisassembleWorldItems

| field | value |
|---|---|
| id | `ext-neodyme-d80f5aa9` |
| title | FN Service (Fortnite MCP) - Client Disassemble World Items |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/DisassembleWorldItems` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/disassemble-world-items.js#L18` |
| kind | `http` |

**Description:** Client Disassemble World Items _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/disassemble-world-items.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ModifyQuickbar

| field | value |
|---|---|
| id | `ext-neodyme-d73c2599` |
| title | FN Service (Fortnite MCP) - Client Modify Quickbar |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ModifyQuickbar` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/modify-quickbar.js#L18` |
| kind | `http` |

**Description:** Client Modify Quickbar _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/modify-quickbar.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/OpenCardPack

| field | value |
|---|---|
| id | `ext-neodyme-1001947b` |
| title | FN Service (Fortnite MCP) - Client Open Card Pack |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/OpenCardPack` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/open-card-pack.js#L18` |
| kind | `http` |

**Description:** Client Open Card Pack _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/open-card-pack.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/PopulatePrerolledOffers

| field | value |
|---|---|
| id | `ext-neodyme-0768d782` |
| title | FN Service (Fortnite MCP) - Client Populate Prerolled Offers |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/PopulatePrerolledOffers` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/populate-prerolled-offers.js#L18` |
| kind | `http` |

**Description:** Client Populate Prerolled Offers _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/populate-prerolled-offers.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/PromoteItem

| field | value |
|---|---|
| id | `ext-neodyme-406fbada` |
| title | FN Service (Fortnite MCP) - Client Promote Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/PromoteItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/promote-item.js#L18` |
| kind | `http` |

**Description:** Client Promote Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/promote-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/PurchaseHomebaseNode

| field | value |
|---|---|
| id | `ext-neodyme-4ef7dfa9` |
| title | FN Service (Fortnite MCP) - Client Purchase Homebase Node |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/PurchaseHomebaseNode` |
| host | `not stated` |
| categories | `save-the-world`, `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-homebase-node.js#L18` |
| kind | `http` |

**Description:** Client Purchase Homebase Node _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-homebase-node.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/PurchaseOrUpgradeHomebaseNode

| field | value |
|---|---|
| id | `ext-neodyme-6aa78cdb` |
| title | FN Service (Fortnite MCP) - Client Purchase Or Upgrade Homebase Node |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/PurchaseOrUpgradeHomebaseNode` |
| host | `not stated` |
| categories | `save-the-world`, `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-or-upgrade-homebase-node.js#L18` |
| kind | `http` |

**Description:** Client Purchase Or Upgrade Homebase Node _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-or-upgrade-homebase-node.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/PurchaseResearchStatUpgrade

| field | value |
|---|---|
| id | `ext-neodyme-153d1740` |
| title | FN Service (Fortnite MCP) - Client Purchase Research Stat Upgrade |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/PurchaseResearchStatUpgrade` |
| host | `not stated` |
| categories | `store-commerce`, `competitive-stats`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-research-stat-upgrade.js#L18` |
| kind | `http` |

**Description:** Client Purchase Research Stat Upgrade _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/purchase-research-stat-upgrade.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/QueryProfile

| field | value |
|---|---|
| id | `ext-neodyme-5cfe30cf` |
| title | FN Service (Fortnite MCP) - Client Query Profile |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/QueryProfile` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/commun/query-profile.js#L13` |
| kind | `http` |

**Description:** Client Query Profile _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/commun/query-profile.js line 13 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RecycleItemBatch

| field | value |
|---|---|
| id | `ext-neodyme-a1487ffb` |
| title | FN Service (Fortnite MCP) - Client Recycle Item Batch |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RecycleItemBatch` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/recycle-item-batch.js#L18` |
| kind | `http` |

**Description:** Client Recycle Item Batch _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/recycle-item-batch.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RefreshExpeditions

| field | value |
|---|---|
| id | `ext-neodyme-fd068c15` |
| title | FN Service (Fortnite MCP) - Client Refresh Expeditions |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RefreshExpeditions` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/refresh-expeditions.js#L18` |
| kind | `http` |

**Description:** Client Refresh Expeditions _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/refresh-expeditions.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RefundItem

| field | value |
|---|---|
| id | `ext-neodyme-af7c1bfc` |
| title | FN Service (Fortnite MCP) - Client Refund Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RefundItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/refund-item.js#L18` |
| kind | `http` |

**Description:** Client Refund Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/refund-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/ResearchItemFromCollectionBook

| field | value |
|---|---|
| id | `ext-neodyme-15474d64` |
| title | FN Service (Fortnite MCP) - Client Research Item From Collection Book |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/ResearchItemFromCollectionBook` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/research-item-from-collection-book.js#L18` |
| kind | `http` |

**Description:** Client Research Item From Collection Book _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/research-item-from-collection-book.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RespecAlteration

| field | value |
|---|---|
| id | `ext-neodyme-693905d8` |
| title | FN Service (Fortnite MCP) - Client Respec Alteration |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RespecAlteration` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-alteration.js#L18` |
| kind | `http` |

**Description:** Client Respec Alteration _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-alteration.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RespecResearch

| field | value |
|---|---|
| id | `ext-neodyme-1586ee30` |
| title | FN Service (Fortnite MCP) - Client Respec Research |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RespecResearch` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-research.js#L18` |
| kind | `http` |

**Description:** Client Respec Research _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-research.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/RespecUpgrades

| field | value |
|---|---|
| id | `ext-neodyme-d875512e` |
| title | FN Service (Fortnite MCP) - Client Respec Upgrades |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/RespecUpgrades` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-upgrades.js#L18` |
| kind | `http` |

**Description:** Client Respec Upgrades _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/respec-upgrades.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetActiveHeroLoadout

| field | value |
|---|---|
| id | `ext-neodyme-cff5d656` |
| title | FN Service (Fortnite MCP) - Client Set Active Hero Loadout |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetActiveHeroLoadout` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/set-active-hero-loadout.js#L18` |
| kind | `http` |

**Description:** Client Set Active Hero Loadout _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/set-active-hero-loadout.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetHardcoreModifier

| field | value |
|---|---|
| id | `ext-neodyme-adf13b73` |
| title | FN Service (Fortnite MCP) - Client Set Hardcore Modifier |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetHardcoreModifier` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/battle-royale/set-hardcore-modifier.js#L11` |
| kind | `http` |

**Description:** Client Set Hardcore Modifier _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/battle-royale/set-hardcore-modifier.js line 11 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetHeroCosmeticVariants

| field | value |
|---|---|
| id | `ext-neodyme-09610373` |
| title | FN Service (Fortnite MCP) - Client Set Hero Cosmetic Variants |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetHeroCosmeticVariants` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/set-hero-cosmetic-variants.js#L18` |
| kind | `http` |

**Description:** Client Set Hero Cosmetic Variants _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/set-hero-cosmetic-variants.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetHomebaseBanner

| field | value |
|---|---|
| id | `ext-neodyme-c678bc8c` |
| title | FN Service (Fortnite MCP) - Client Set Homebase Banner |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetHomebaseBanner` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/set-homebase-banner.js#L18` |
| kind | `http` |

**Description:** Client Set Homebase Banner _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/set-homebase-banner.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetHomebaseName

| field | value |
|---|---|
| id | `ext-neodyme-276f1d2b` |
| title | FN Service (Fortnite MCP) - Client Set Homebase Name |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetHomebaseName` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/set-homebase-name.js#L18` |
| kind | `http` |

**Description:** Client Set Homebase Name _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/set-homebase-name.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetItemFavoriteStatus

| field | value |
|---|---|
| id | `ext-neodyme-eb82838f` |
| title | FN Service (Fortnite MCP) - Client Set Item Favorite Status |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetItemFavoriteStatus` |
| host | `not stated` |
| categories | `authentication`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/commun/set-item-favorite-status.js#L18` |
| kind | `http` |

**Description:** Client Set Item Favorite Status _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/commun/set-item-favorite-status.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetPinnedQuests

| field | value |
|---|---|
| id | `ext-neodyme-4b455a04` |
| title | FN Service (Fortnite MCP) - Client Set Pinned Quests |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetPinnedQuests` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/set-pinned-quests.js#L18` |
| kind | `http` |

**Description:** Client Set Pinned Quests _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/set-pinned-quests.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SetSeasonPassAutoClaim

| field | value |
|---|---|
| id | `ext-neodyme-b029f18c` |
| title | FN Service (Fortnite MCP) - Client Set Season Pass Auto Claim |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SetSeasonPassAutoClaim` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/battle-royale/set-season-pass-auto-claim.js#L18` |
| kind | `http` |

**Description:** Client Set Season Pass Auto Claim _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/battle-royale/set-season-pass-auto-claim.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/SlotItemInCollectionBook

| field | value |
|---|---|
| id | `ext-neodyme-1db6a517` |
| title | FN Service (Fortnite MCP) - Client Slot Item In Collection Book |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/SlotItemInCollectionBook` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/slot-item-in-collection-book.js#L18` |
| kind | `http` |

**Description:** Client Slot Item In Collection Book _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/slot-item-in-collection-book.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/StartExpedition

| field | value |
|---|---|
| id | `ext-neodyme-abe24313` |
| title | FN Service (Fortnite MCP) - Client Start Expedition |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/StartExpedition` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/start-expedition.js#L18` |
| kind | `http` |

**Description:** Client Start Expedition _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/start-expedition.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/StorageTransfer

| field | value |
|---|---|
| id | `ext-neodyme-5529e93e` |
| title | FN Service (Fortnite MCP) - Client Storage Transfer |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/StorageTransfer` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/storage-transfer.js#L18` |
| kind | `http` |

**Description:** Client Storage Transfer _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/storage-transfer.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/TransmogItem

| field | value |
|---|---|
| id | `ext-neodyme-8f923ba3` |
| title | FN Service (Fortnite MCP) - Client Transmog Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/TransmogItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/transmog-item.js#L18` |
| kind | `http` |

**Description:** Client Transmog Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/transmog-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UnassignAllSquads

| field | value |
|---|---|
| id | `ext-neodyme-685e26d2` |
| title | FN Service (Fortnite MCP) - Client Unassign All Squads |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UnassignAllSquads` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/unassign-all-squads.js#L18` |
| kind | `http` |

**Description:** Client Unassign All Squads _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/unassign-all-squads.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UnslotItemFromCollectionBook

| field | value |
|---|---|
| id | `ext-neodyme-f66884d4` |
| title | FN Service (Fortnite MCP) - Client Unslot Item From Collection Book |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UnslotItemFromCollectionBook` |
| host | `not stated` |
| categories | `save-the-world`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/unslot-item-from-collection-book.js#L18` |
| kind | `http` |

**Description:** Client Unslot Item From Collection Book _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/unslot-item-from-collection-book.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UpgradeAlteration

| field | value |
|---|---|
| id | `ext-neodyme-b71ec473` |
| title | FN Service (Fortnite MCP) - Client Upgrade Alteration |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UpgradeAlteration` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-alteration.js#L18` |
| kind | `http` |

**Description:** Client Upgrade Alteration _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-alteration.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UpgradeItem

| field | value |
|---|---|
| id | `ext-neodyme-98c3ee86` |
| title | FN Service (Fortnite MCP) - Client Upgrade Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UpgradeItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item.js#L18` |
| kind | `http` |

**Description:** Client Upgrade Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UpgradeItemBulk

| field | value |
|---|---|
| id | `ext-neodyme-875b8af0` |
| title | FN Service (Fortnite MCP) - Client Upgrade Item Bulk |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UpgradeItemBulk` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item-bulk.js#L18` |
| kind | `http` |

**Description:** Client Upgrade Item Bulk _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item-bulk.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UpgradeItemRarity

| field | value |
|---|---|
| id | `ext-neodyme-0ac6e653` |
| title | FN Service (Fortnite MCP) - Client Upgrade Item Rarity |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UpgradeItemRarity` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item-rarity.js#L18` |
| kind | `http` |

**Description:** Client Upgrade Item Rarity _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-item-rarity.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:accountId/client/UpgradeSlottedItem

| field | value |
|---|---|
| id | `ext-neodyme-181e3c27` |
| title | FN Service (Fortnite MCP) - Client Upgrade Slotted Item |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:accountId/client/UpgradeSlottedItem` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-slotted-item.js#L18` |
| kind | `http` |

**Description:** Client Upgrade Slotted Item _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/mcp/save-the-world/upgrade-slotted-item.js line 18 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/vbucks/add

| field | value |
|---|---|
| id | `ext-neodyme-faa139e3` |
| title | FN Service (Fortnite MCP) - Vbucks Add |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/vbucks/add` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/vbucks.js#L29` |
| kind | `http` |

**Description:** Vbucks Add _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/vbucks.js line 29 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/v1/profile/:accountId/vbucks/get

| field | value |
|---|---|
| id | `ext-neodyme-d75f1f59` |
| title | FN Service (Fortnite MCP) - Vbucks Get |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/v1/profile/:accountId/vbucks/get` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/vbucks.js#L7` |
| kind | `http` |

**Description:** Vbucks Get _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/vbucks.js line 7 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/vbucks/purchase

| field | value |
|---|---|
| id | `ext-neodyme-42132290` |
| title | FN Service (Fortnite MCP) - Vbucks Purchase |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/vbucks/purchase` |
| host | `not stated` |
| categories | `store-commerce`, `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/vbucks.js#L102` |
| kind | `http` |

**Description:** Vbucks Purchase _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/vbucks.js line 102 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/vbucks/set

| field | value |
|---|---|
| id | `ext-neodyme-a96bcf68` |
| title | FN Service (Fortnite MCP) - Vbucks Set |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/vbucks/set` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/vbucks.js#L67` |
| kind | `http` |

**Description:** Vbucks Set _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/vbucks.js line 67 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/xp/add

| field | value |
|---|---|
| id | `ext-neodyme-bd35b740` |
| title | FN Service (Fortnite MCP) - Xp Add |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/xp/add` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/experience.js#L8` |
| kind | `http` |

**Description:** Xp Add _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/experience.js line 8 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/xp/addSpecificAmount

| field | value |
|---|---|
| id | `ext-neodyme-82ee5dbc` |
| title | FN Service (Fortnite MCP) - Xp Add Specific Amount |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/xp/addSpecificAmount` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/experience.js#L48` |
| kind | `http` |

**Description:** Xp Add Specific Amount _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/experience.js line 48 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/v1/profile/:accountId/xp/get

| field | value |
|---|---|
| id | `ext-neodyme-a3a3ef84` |
| title | FN Service (Fortnite MCP) - Xp Get |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/v1/profile/:accountId/xp/get` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/experience.js#L90` |
| kind | `http` |

**Description:** Xp Get _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/experience.js line 90 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/v1/profile/:accountId/xp/setLevel

| field | value |
|---|---|
| id | `ext-neodyme-0288c113` |
| title | FN Service (Fortnite MCP) - Xp Set Level |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/v1/profile/:accountId/xp/setLevel` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/experience.js#L117` |
| kind | `http` |

**Description:** Xp Set Level _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/experience.js line 117 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/v1/xp/config

| field | value |
|---|---|
| id | `ext-neodyme-abb8f36a` |
| title | FN Service (Fortnite MCP) - Xp Config |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/v1/xp/config` |
| host | `not stated` |
| categories | `content-config`, `inventory-progression` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/economy/experience.js#L187` |
| kind | `http` |

**Description:** Xp Config _(from the source comment or call context)_

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/economy/experience.js line 187 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /friends/api/v1/:accountId/friends/:friendId/accept

| field | value |
|---|---|
| id | `ext-neodyme-da1c9683` |
| title | Friends Service - Friends Accept |
| service | Friends Service |
| method | `POST` |
| URL | `/friends/api/v1/:accountId/friends/:friendId/accept` |
| host | `not stated` |
| categories | `social` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/network/friends.js#L259` |
| kind | `http` |

**Description:** Friends Accept _(from the source comment or call context)_

**Path parameters:**

- `accountId`
- `friendId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/network/friends.js line 259 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `UNKNOWN` /party/api/v1/Fortnite/:var

| field | value |
|---|---|
| id | `ext-neodyme-933229c7` |
| title | Party Service - Party Fortnite |
| service | Party Service |
| method | `UNKNOWN` |
| URL | `/party/api/v1/Fortnite/:var` |
| host | `not stated` |
| categories | `party` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/network/party.js#L557` |
| kind | `http` |

**Description:** Party Fortnite _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/network/party.js line 557 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it. The source does not state a method, so the method is recorded as UNKNOWN.

---
### `GET` /party/api/v1/Fortnite/user/:accountId/settings/privacy

| field | value |
|---|---|
| id | `ext-neodyme-68dcf207` |
| title | Party Service - Settings Privacy |
| service | Party Service |
| method | `GET` |
| URL | `/party/api/v1/Fortnite/user/:accountId/settings/privacy` |
| host | `not stated` |
| categories | `account`, `party`, `settings-privacy` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/Aorux01_Neodyme/api/network/party.js#L553` |
| kind | `http` |

**Description:** Settings Privacy _(from the source comment or call context)_

**Path parameters:**

- `accountId`

**Evidence:** Implemented by Aorux01/Neodyme at sources/Aorux01_Neodyme/api/network/party.js line 553 (route declaration in a private-server backend). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
## zinx28/FortServer
_C# FortBackend private server (backend, matchmaker, launcher) with ASP.NET route attributes._  
Licence: Apache-2.0. Last commit: 2025-12-15. Source: https://github.com/zinx28/FortServer
**Caution:** this is a private-server backend. It reimplements Fortnite routes and can add routes that Epic does not serve. All entries from this source are LOW confidence.
### `GET` /account/api/oauth/websocket/addnew/token

| field | value |
|---|---|
| id | `ext-fortserver-d554f793` |
| title | Account Service - Addnew Token |
| service | Account Service |
| method | `GET` |
| URL | `/account/api/oauth/websocket/addnew/token` |
| host | `not stated` |
| categories | `authentication`, `account` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Oauth/OauthController.cs#L28` |
| kind | `http` |

**Description:** Addnew Token _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Oauth/OauthController.cs line 28 (ASP.NET route attribute (prefix 'account/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /account/api/persona/api/public/account/lookup

| field | value |
|---|---|
| id | `ext-fortserver-e537008b` |
| title | Account Service - persona/api/public/account/lookup |
| service | Account Service |
| method | `GET` |
| URL | `/account/api/persona/api/public/account/lookup` |
| host | `not stated` |
| categories | `account`, `social` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Accounts/AccountController.cs#L65` |
| kind | `http` |

**Description:** persona/api/public/account/lookup _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Accounts/AccountController.cs line 65 (ASP.NET route attribute (prefix 'account/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/api/v1/fortnite-br/surfaces/motd/target

| field | value |
|---|---|
| id | `ext-fortserver-a0cb1731` |
| title | FN Service (Fortnite MCP) - Motd Target |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/api/v1/fortnite-br/surfaces/motd/target` |
| host | `not stated` |
| categories | `messaging-motd`, `creative-discovery`, `content-config` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/ContentController.cs#L206` |
| kind | `http` |

**Description:** Motd Target _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/ContentController.cs line 206 (ASP.NET route attribute (prefix '/fortnite/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /fortnite/api/content/api/pages/fortnite-game

| field | value |
|---|---|
| id | `ext-fortserver-728c6533` |
| title | FN Service (Fortnite MCP) - I NEED TO REDO THIS AND MAKE IT SUPPORT OTHERS |
| service | FN Service (Fortnite MCP) |
| method | `GET` |
| URL | `/fortnite/api/content/api/pages/fortnite-game` |
| host | `not stated` |
| categories | `content-config` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/ContentController.cs#L24` |
| kind | `http` |

**Description:** I NEED TO REDO THIS AND MAKE IT SUPPORT OTHERS _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/ContentController.cs line 24 (ASP.NET route attribute (prefix '/fortnite/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/game/v2/profile/:var/:var/BulkEquipBattleRoyaleCustomization

| field | value |
|---|---|
| id | `ext-fortserver-3497328c` |
| title | FN Service (Fortnite MCP) - Profile Bulk Equip Battle Royale Customization |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/game/v2/profile/:var/:var/BulkEquipBattleRoyaleCustomization` |
| host | `not stated` |
| categories | `inventory-progression` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Profile/McpController.cs#L26` |
| kind | `http` |

**Description:** Profile Bulk Equip Battle Royale Customization _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Profile/McpController.cs line 26 (ASP.NET route attribute (prefix 'fortnite/api/game/v2/profile')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/matchmaking/session

| field | value |
|---|---|
| id | `ext-fortserver-178c8e51` |
| title | FN Service (Fortnite MCP) - Matchmaking Session |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/matchmaking/session` |
| host | `not stated` |
| categories | `matchmaking` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Matchmaker/MatchmakerController.cs#L130` |
| kind | `http` |

**Description:** Matchmaking Session _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Matchmaker/MatchmakerController.cs line 130 (ASP.NET route attribute (prefix 'fortnite/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/matchmaking/session/:var/players

| field | value |
|---|---|
| id | `ext-fortserver-3e8eb27e` |
| title | FN Service (Fortnite MCP) - Session Players |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/matchmaking/session/:var/players` |
| host | `not stated` |
| categories | `matchmaking` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Matchmaker/MatchmakerController.cs#L302` |
| kind | `http` |

**Description:** Session Players _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Matchmaker/MatchmakerController.cs line 302 (ASP.NET route attribute (prefix 'fortnite/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /fortnite/api/statsproxy/api/statsv2/query

| field | value |
|---|---|
| id | `ext-fortserver-c03bfafd` |
| title | FN Service (Fortnite MCP) - Statsv2 Query |
| service | FN Service (Fortnite MCP) |
| method | `POST` |
| URL | `/fortnite/api/statsproxy/api/statsv2/query` |
| host | `not stated` |
| categories | `competitive-stats`, `telemetry-analytics` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Leaderboards/StatsController.cs#L262` |
| kind | `http` |

**Description:** Statsv2 Query _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Leaderboards/StatsController.cs line 262 (ASP.NET route attribute (prefix 'fortnite/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /friends/api/epic/friends/v1/:var/blocklist

| field | value |
|---|---|
| id | `ext-fortserver-8b417eb6` |
| title | Friends Service - Friends Blocklist |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/epic/friends/v1/:var/blocklist` |
| host | `not stated` |
| categories | `social`, `settings-privacy` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs#L54` |
| kind | `http` |

**Description:** Friends Blocklist _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs line 54 (ASP.NET route attribute (prefix 'friends/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /friends/api/user/v9/product-users/search

| field | value |
|---|---|
| id | `ext-fortserver-0e49bb78` |
| title | Friends Service - Product Users Search |
| service | Friends Service |
| method | `POST` |
| URL | `/friends/api/user/v9/product-users/search` |
| host | `not stated` |
| categories | `account`, `social` |
| access | unknown |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs#L82` |
| kind | `http` |

**Description:** Product Users Search _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs line 82 (ASP.NET route attribute (prefix 'friends/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /friends/api/v1/:var/recent/fortnite

| field | value |
|---|---|
| id | `ext-fortserver-a49583f2` |
| title | Friends Service - Recent Fortnite |
| service | Friends Service |
| method | `GET` |
| URL | `/friends/api/v1/:var/recent/fortnite` |
| host | `not stated` |
| categories | `social` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs#L334` |
| kind | `http` |

**Description:** Recent Fortnite _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Friends/FriendController.cs line 334 (ASP.NET route attribute (prefix 'friends/api')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /launcher/api/v1/callback

| field | value |
|---|---|
| id | `ext-fortserver-14ab5434` |
| title | Launcher Service - Launcher Callback |
| service | Launcher Service |
| method | `GET` |
| URL | `/launcher/api/v1/callback` |
| host | `not stated` |
| categories | `platform` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LauncherController.cs#L113` |
| kind | `http` |

**Description:** Launcher Callback _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LauncherController.cs line 113 (ASP.NET route attribute (prefix 'launcher/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /launcher/api/v1/login

| field | value |
|---|---|
| id | `ext-fortserver-fbe6f537` |
| title | Launcher Service - Launcher Login |
| service | Launcher Service |
| method | `GET` |
| URL | `/launcher/api/v1/login` |
| host | `not stated` |
| categories | `authentication`, `platform` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LoginController.cs#L28` |
| kind | `http` |

**Description:** Launcher Login _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LoginController.cs line 28 (ASP.NET route attribute (prefix 'launcher/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /launcher/api/v1/login

| field | value |
|---|---|
| id | `ext-fortserver-961615eb` |
| title | Launcher Service - Launcher Login |
| service | Launcher Service |
| method | `POST` |
| URL | `/launcher/api/v1/login` |
| host | `not stated` |
| categories | `authentication`, `platform` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LauncherController.cs#L27` |
| kind | `http` |

**Description:** Launcher Login _(from the source comment or call context)_

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/Launcher Apis/LauncherController.cs line 27 (ASP.NET route attribute (prefix 'launcher/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /presence/api/v1/:var/:var/settings/subscriptions

| field | value |
|---|---|
| id | `ext-fortserver-7f20f7ed` |
| title | Presence Service - Settings Subscriptions |
| service | Presence Service |
| method | `GET` |
| URL | `/presence/api/v1/:var/:var/settings/subscriptions` |
| host | `not stated` |
| categories | `store-commerce`, `social`, `settings-privacy` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs#L9` |
| kind | `http` |

**Description:** Settings Subscriptions _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs line 9 (ASP.NET route attribute (prefix 'presence/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /presence/api/v1/:var/:var/subscriptions

| field | value |
|---|---|
| id | `ext-fortserver-69b62364` |
| title | Presence Service - GrabLastOnline |
| service | Presence Service |
| method | `GET` |
| URL | `/presence/api/v1/:var/:var/subscriptions` |
| host | `not stated` |
| categories | `store-commerce`, `social` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs#L23` |
| kind | `http` |

**Description:** GrabLastOnline _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs line 23 (ASP.NET route attribute (prefix 'presence/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `GET` /presence/api/v1/:var/:var/subscriptions/nudged

| field | value |
|---|---|
| id | `ext-fortserver-20edcb20` |
| title | Presence Service - SubWow |
| service | Presence Service |
| method | `GET` |
| URL | `/presence/api/v1/:var/:var/subscriptions/nudged` |
| host | `not stated` |
| categories | `store-commerce`, `social` |
| access | read-only |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs#L30` |
| kind | `http` |

**Description:** SubWow _(from the source comment or call context)_

**Path parameters:**

- `var`
- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs line 30 (ASP.NET route attribute (prefix 'presence/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
### `POST` /presence/api/v1/:var/subscriptions/broadcast

| field | value |
|---|---|
| id | `ext-fortserver-3a415938` |
| title | Presence Service - GrabNudged |
| service | Presence Service |
| method | `POST` |
| URL | `/presence/api/v1/:var/subscriptions/broadcast` |
| host | `not stated` |
| categories | `store-commerce`, `social` |
| access | state-changing |
| confidence | **LOW** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs#L38` |
| kind | `http` |

**Description:** GrabNudged _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Implemented by zinx28/FortServer at sources/zinx28_FortServer/FortBackend/src/App/Routes/API/PresenceController.cs line 38 (ASP.NET route attribute (prefix 'presence/api/v1')). Private-server backend route: it may be reconstructed or invented. Treat it as a lead, not as proof that Epic serves it.

---
## WorkingRobot/EGL3
_C++ Epic Games launcher clone. Hosts and API paths are hard-coded in the source._  
Licence: GPL-3.0. Last commit: 2021-09-02. Source: https://github.com/WorkingRobot/EGL3
**Type:** client library. Each route is one the library calls; method comes from the call site or annotation. MEDIUM confidence.
### `GET` /launcher/api/public/accounts/:var/wallet

| field | value |
|---|---|
| id | `ext-egl3-a02a70dc` |
| title | Launcher Service - Accounts Wallet |
| service | Launcher Service |
| method | `GET` |
| URL | `https://launcher-public-service-prod06.ol.epicgames.com/launcher/api/public/accounts/:var/wallet` |
| host | `launcher-public-service-prod06.ol.epicgames.com` |
| categories | `account`, `platform` |
| access | read-only |
| confidence | **MEDIUM** |
| auth | Not stated by this source; `authRequired` defaults to true |
| source | `sources/WorkingRobot_EGL3/src/web/epic/EpicClientAuthed.h#L65` |
| kind | `http` |

**Description:** Accounts Wallet _(from the source comment or call context)_

**Path parameters:**

- `var`

**Evidence:** Hard-coded in WorkingRobot/EGL3 at sources/WorkingRobot_EGL3/src/web/epic/EpicClientAuthed.h line 65 (URL literal in client code). Client code shows the route the client calls, not Epic's response contract.

---
