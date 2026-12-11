# Endpoint Statistics — FortniteEndpointsDocumentation
Static analysis of the repository clone. No request was made to any documented host. Generated 2026-12-11 by `tools/build_reports.py` from `endpoint_catalog.json`. Sections 1-12 cover the main repository only; section 13 covers the entries added from other public repositories.

## 1. What was counted

| item | count |
|---|---|
| Markdown files scanned | 780 |
| Markdown pages that document a callable HTTP route | 484 |
| **HTTP endpoints (catalog entries, kind `http`)** | **486** |
| **Profile operations (catalog entries, kind `profile-operation`)** | **217** |
| **Total catalog entries** | **703** |
| Profile notifications (appendix, not callable) | 12 |
| Documentation pages with no endpoint (hosts, auth grants, errors) | 67 |
| Distinct hosts named in HTTP URLs | 54 |

The repo is plain markdown, not OpenAPI. The template is `## Service - Title`, `URL:`, `Method:`, `Auth Required:`, optional `## Path Parameters` / `## Parameters` / `## Query Parameters` / `## Headers`, a request body JSON block, `---`, then `*Example Response*` blocks. Two pages document two endpoints each (`EpicGames/Web/Fortnite/VideoClips.md`, `EpicGames/Web/Fortnite/Competitive/EventRegister.md`), so the catalog has 486 HTTP entries from 484 HTTP pages.
Profile operations are not separate HTTP routes. They are values of the `:operation` path parameter of the documented MCP profile endpoint. They are counted separately, because the repo documents them as operations with their own bodies, and they are the main way to change Fortnite account data.
A note on the request's estimate of ~1,300 endpoints: the clone contains 486 documented HTTP routes plus 217 profile operations, so the catalog is 703 entries. The remaining 67 markdown pages are explanatory pages, host lists, auth grant-type pages and error tables. Nothing was skipped; the count is smaller than the estimate because the estimate counts pages/operations, not distinct routes.

## 2. Total endpoints
- HTTP endpoints (main repo): **486**
- Profile operations: **217**
- Main repo catalog entries: **703**
- HTTP endpoints from other repositories: **321** (section 13)
- **Catalog total, all sources: 1024**

## 3. Count by HTTP method

| method | HTTP endpoints | share |
|---|---|---|
| `GET` | 272 | 56% |
| `POST` | 136 | 28% |
| `PUT` | 36 | 7% |
| `DELETE` | 35 | 7% |
| `PATCH` | 7 | 1% |
| `POST` (profile operations, MCP endpoint) | 217 | - |

`POST` dominates because every profile operation is a POST to the same MCP route.

## 4. Count by service

| service | HTTP | profile ops | total |
|---|---|---|---|
| FN Service (Fortnite MCP) | 50 | 150 | 200 |
| Wex Service | 16 | 67 | 83 |
| Account Service | 58 | 0 | 58 |
| Web - Fortnite website | 46 | 0 | 46 |
| Friends Service | 31 | 0 | 31 |
| Web - Id | 29 | 0 | 29 |
| Web - UE | 28 | 0 | 28 |
| Launcher Service | 23 | 0 | 23 |
| Web - Affiliate (SAC) | 23 | 0 | 23 |
| Wasp Service | 22 | 0 | 22 |
| FN - Discovery Service | 21 | 0 | 21 |
| EGS Platform Service | 17 | 0 | 17 |
| Library Service | 13 | 0 | 13 |
| Events Service | 9 | 0 | 9 |
| Party Service | 9 | 0 | 9 |
| Global Service | 8 | 0 | 8 |
| Links Service | 8 | 0 | 8 |
| FN - Habanero Service | 7 | 0 | 7 |
| Web - Redeem | 7 | 0 | 7 |
| Epic Games Store | 6 | 0 | 6 |
| Player Overview Page Service (pops) | 5 | 0 | 5 |
| KWS | 4 | 0 | 4 |
| PRM Dialog Service | 4 | 0 | 4 |
| Presence Service | 4 | 0 | 4 |
| Tag Management Service | 4 | 0 | 4 |
| Emerald Service | 3 | 0 | 3 |
| IP Data Service | 3 | 0 | 3 |
| Stats Proxy Service | 3 | 0 | 3 |
| Affiliate Service | 2 | 0 | 2 |
| Artifact Delivery Service | 2 | 0 | 2 |
| FN - Content API | 2 | 0 | 2 |
| FN - Discovery Search Service | 2 | 0 | 2 |
| Fulfillment Service | 2 | 0 | 2 |
| Lightswitch Service | 2 | 0 | 2 |
| Nelly Service | 2 | 0 | 2 |
| Public Key Service | 2 | 0 | 2 |
| Caldera Service | 1 | 0 | 1 |
| Data Asset Directory Service | 1 | 0 | 1 |
| Entitlement Service | 1 | 0 | 1 |
| FN Hotconfig | 1 | 0 | 1 |
| Interactions Service | 1 | 0 | 1 |
| Persona Service | 1 | 0 | 1 |
| PlayStation Store | 1 | 0 | 1 |
| User Search Service | 1 | 0 | 1 |
| Waiting Room Service | 1 | 0 | 1 |

## 5. Count by category
An endpoint can have more than one category, so the column sums to more than 703.

| category | endpoints |
|---|---|
| `profile-operation` | 217 |
| `account` | 167 |
| `inventory-progression` | 161 |
| `store-commerce` | 94 |
| `social` | 67 |
| `content-config` | 58 |
| `authentication` | 56 |
| `creative-discovery` | 48 |
| `web-page` | 46 |
| `platform` | 42 |
| `competitive-stats` | 29 |
| `telemetry-analytics` | 28 |
| `marketplace` | 28 |
| `affiliate` | 27 |
| `epic-games-store` | 27 |
| `save-the-world` | 27 |
| `assets-build` | 25 |
| `cloud-save` | 23 |
| `settings-privacy` | 22 |
| `matchmaking` | 18 |
| `music-tracks` | 13 |
| `party` | 13 |
| `messaging-motd` | 11 |
| `service-infrastructure` | 10 |
| `media-upload` | 8 |
| `player-overview` | 5 |
| `uncategorized` | 4 |
| `playstation-store` | 1 |

Categories are assigned by keyword rules over service, path, title and filename (`CATEGORY_RULES` in `tools/parse_repo.py`). `uncategorized` means no rule matched.

## 6. Documentation coverage (HTTP endpoints, n=486)

| documented element | endpoints | share |
|---|---|---|
| Has a description (prose or descriptive page title) | 484 | 100% |
|   of which a prose description (not only the title) | 20 | 4% |
| Has request input (params, query params, headers or body) | 397 | 82% |
| Has a request body example | 136 | 28% |
| Has an explicit example *request* block | 1 | 0% |
| Has an example response (JSON or status code) | 408 | 84% |
| Has a documented auth requirement | 484 | 100% |
| Has a usable schema signal (params or response keys) | 459 | 94% |
| Has all five: description, request input, response example, auth, schema | 331 | 68% |

Profile operations (n=217): 217 have a prose description, 217 have a documented body, 5 have an example response. The profile response model is documented once on the MCP endpoint page, not per operation.

## 7. Confidence distribution

| confidence | HTTP | profile ops | total | share of all |
|---|---|---|---|---|
| HIGH | 332 | 217 | 549 | 78% |
| MEDIUM | 141 | 0 | 141 | 20% |
| LOW | 13 | 0 | 13 | 2% |
| UNKNOWN | 0 | 0 | 0 | 0% |

Scoring rule (same in `tools/parse_repo.py`): prose description 1.0, title-only description 0.5, request input 1.0, example response 1.0, documented auth 0.5. HIGH >= 3.0, MEDIUM >= 1.5, LOW > 0, UNKNOWN = 0. A route that has only a title and an auth line therefore scores LOW even though it is callable. Confidence is about how much the repo documents, not about whether the endpoint still works.
No entry scores UNKNOWN, because every documented route has at least a page title and a method line. UNKNOWN stays in the enum for entries that would have neither.

## 8. Access classification

| class | HTTP endpoints |
|---|---|
| read-only (`GET`, `HEAD`, `OPTIONS`) | 272 |
| state-changing (`POST`/`PUT`/`PATCH`/`DELETE` with an action name) | 193 |
| unknown (`POST` that reads as a query; the page does not state side effects) | 21 |

Profile operations are all `POST` and all classified state-changing by the documentation: they mutate profile stats, items or quests. Exceptions exist in the docs (for example `QueryProfile` only reads), which is why the JSON has an explicit `readOnly` flag per entry rather than a method-only rule.

## 9. Gaps

| gap | HTTP endpoints |
|---|---|
| No description at all | 2 |
| No example response | 78 |
| No request input documented (no params, query, headers or body) | 89 |
| No example response **and** no request input | 13 |
| No schema signal (no params and no response keys) | 27 |
| Title-only description (no prose) | 464 |

Endpoints with no prose description: **466** (of 486). Endpoints with no example response and no request body: **52**; with no request input and no response example: **13**. Endpoints with an incomplete schema: **27** (no parameter list and no parseable response keys). The full list with guesses is in `UNKNOWN_ENDPOINTS.md`.

## 10. Hosts
Top hosts by endpoint count (full list in the JSON):

| host | endpoints |
|---|---|
| `account-public-service-prod.ol.epicgames.com` | 55 |
| `fngw-mcp-gc-livefn.ol.epicgames.com` | 40 |
| `fortnite.com` | 39 |
| `www.epicgames.com` | 30 |
| `friends-public-service-prod.ol.epicgames.com` | 29 |
| `www.unrealengine.com` | 28 |
| `launcher-public-service-prod06.ol.epicgames.com` | 23 |
| `wasp-service-live-public.ogs.live.on.epicgames.com` | 22 |
| `sac.epicgames.com` | 22 |
| `fn-service-discovery-live-public.ogs.live.on.epicgames.com` | 21 |
| `egs-platform-service.store.epicgames.com` | 17 |
| `wex-public-service-live-prod.ol.epicgames.com` | 16 |
| `library-service.live.use1a.on.epicgames.com` | 13 |
| `events-public-service-live.ol.epicgames.com` | 9 |
| `party-service-prod.ol.epicgames.com` | 9 |

54 distinct hosts. `fortnite.com` and `www.fortnite.com` are website APIs, not the game client. `fngw-mcp-gc-livefn.ol.epicgames.com` is the live Fortnite MCP gateway used by the game client.

## 11. Limitations of these numbers
- Counts come from markdown structure. A page that mentions a URL but does not use the `URL:` line would not be counted; a check of all 780 pages found no such case (the only other URL lines are in `CONTRIBUTING.md`, which is a template).
- A response example is not proof that a route still exists. The repo marks some pages removed or deprecated in prose; those markers are preserved in the catalog description or other-sections text.
- `schema` means the page contains parameter lines or JSON keys. The repo has no shared model files, so no endpoint has a formal schema reference. `relatedDocs` in the JSON lists the pages a page links to.
- Profile operations inherit their request/response envelope from the MCP endpoint page. Their per-operation docs only cover the operation body.

## 12. Pages per kind

| kind | pages | entries |
|---|---|---|
| HTTP endpoint pages | 484 | 486 |
| Profile operation pages | 217 | 217 |
| Notification pages | 12 | 12 (appendix) |
| Other documentation pages | 67 | 0 |
## 13. External sources (other repositories)
These 321 entries come from 15 other public repositories. They are not markdown pages of the main repo, so they are left out of sections 1-12. Counts below are per source after merging duplicates inside the source; the last two columns describe the catalog entries that survived the cross-source merge.

| source repo | type | licence | last commit | candidates | already in catalog | new | conflict | entries added |
|---|---|---|---|---|---|---|---|---|
| `MixV2/EpicResearch` | docs | No licence file found | 2023-11-15 | 38 | 24 | 4 | 1 | 5 |
| `dippyshere/battle-breakers-documentation` | docs | No licence file found | 2024-11-14 | 86 | 72 | 9 | 0 | 9 |
| `fnbrjs/fnbr.js` | library | MIT | 2026-11-27 | 49 | 13 | 33 | 0 | 33 |
| `xMistt/rebootpy` | library | MIT | 2026-09-11 | 84 | 37 | 26 | 1 | 25 |
| `Squiddleton/Epic` | library | MIT | 2026-12-09 | 31 | 26 | 5 | 0 | 5 |
| `legendary-gl/legendary` | library | GPL-3.0 | 2026-11-04 | 5 | 3 | 1 | 0 | 0 |
| `AchetaGames/egs-api-rs` | library | MIT | 2026-02-18 | 40 | 22 | 15 | 0 | 13 |
| `jryd/fortnite` | library | MIT | 2018-10-01 | 10 | 7 | 3 | 0 | 3 |
| `RobertoGraham/fortnite-2` | library | MIT | 2019-09-23 | 15 | 4 | 8 | 0 | 8 |
| `gist:PsychoPast/99e8907af938d71e934b2a9c7c3538fd` | gist | No licence file found | 2019-10-04 | 56 | 39 | 14 | 3 | 17 |
| `Lawin0129/LawinServerV2` | emulator | GPL-3.0 | 2024-11-25 | 51 | 18 | 33 | 0 | 27 |
| `Project-Reload/Reload-Backend` | emulator | BSD-3-Clause | 2026-01-23 | 89 | 23 | 61 | 0 | 25 |
| `Aorux01/Neodyme` | emulator | MIT | 2026-10-28 | 148 | 25 | 120 | 1 | 69 |
| `zinx28/FortServer` | emulator | Apache-2.0 | 2025-12-15 | 48 | 21 | 27 | 0 | 18 |
| `WorkingRobot/EGL3` | library | GPL-3.0 | 2021-09-02 | 2 | 1 | 1 | 0 | 1 |

| external entries | count |
|---|---|
| type `library` | 141 |
| type `emulator` | 140 |
| type `docs` | 22 |
| type `gist` | 18 |
| method `POST` | 146 |
| method `GET` | 89 |
| method `UNKNOWN` | 68 |
| method `DELETE` | 6 |
| method `PUT` | 5 |
| method `WSS` | 4 |
| method `PATCH` | 3 |
| confidence HIGH | 43 |
| confidence MEDIUM | 65 |
| confidence LOW | 213 |
| conflicts with the main catalog (method differs) | 6 |

Method `UNKNOWN` means the source hard-codes the path but never states a verb. Emulator routes are LOW confidence because a private server can invent a route. See `NEW_SOURCES_ENDPOINTS.md`.
