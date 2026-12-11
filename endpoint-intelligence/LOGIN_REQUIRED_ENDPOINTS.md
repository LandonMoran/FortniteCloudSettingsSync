# Login-Required Endpoints
Static list built from `endpoint_catalog.json`. Nothing was called and no credential was read, requested or stored. The repository was not changed.
## Scope of this list
- Catalog entries: **1024**.
- Entries marked `authRequired: true`: **628** (61%).
- Entries that need a **user sign-in**: **614**.
- Entries that need an **app token** (client credentials, no user sign-in): **14**.
- Entries that need **no login**: **396**.
- Entries with a documented permission scope: **261**, across **165** distinct scope groups.

The flag follows the page text: `Auth Required: Yes …` is true, `Auth Required: No` is false. One page says `Unknown` and two MCP endpoint pages have no auth line; those three are counted as login-required and grouped separately below, so you can see the difference. An app token is not a user login, so the `client_credentials` and Basic-auth entries are marked `authRequired: true` but sit in their own group.
## Which sign-in covers the most
One **Fortnite account sign-in** covers the most endpoints. 217 catalog entries are Fortnite MCP profile operations on the same account token (`POST /fortnite/api/game/v2/profile/:accountId/:route/:operation`). The per-operation pages do not repeat the permission, but the MCP pages that do show it use `fortnite:profile:{accountId}:commands` (READ, UPDATE or ALL). One token from the Fortnite game client or launcher is meant to carry those permissions.
The second-largest group is **Account token, scope not documented**, with 105 entries. No single scope covers all 628 entries: the list below has 172 groups, because Epic checks a different permission per service.
## Worth trying first once a login exists
All of these are reads. Each has a documented response, so a failure tells you something useful. The Global profiles call uses `PUT`, but its page describes a read that takes a list of account ids.
| endpoint | group | why first |
|---|---|---|
| `POST` `/fortnite/api/game/v2/profile/:accountId/:route/QueryProfile` | Fortnite MCP profile operations (Fortnite account token) | Full profile read for one profile id. It is the base read for any tool that inspects an account. |
| `GET` `/party/api/v1/Fortnite/user/:accountId` | Scope `social:party` | Returns the party, its members and the party `meta`. It is the only documented read with playlist and region hints. |
| `GET` `/v1/epic-settings/public/users/:accountId/values` | Scope `epic-settings:public:games:{game} READ` | Returns setting definitions and effective values for `game=fn`. It is the read side of the best documented settings writer. |
| `GET` `/fortnite/api/game/v2/privacy/account/:accountId` | Scope `fortnite:profile:{accountId}:commands ALL` | Small, documented privacy read for your own account; confirms the MCP token works for a simple GET. |
| `PUT` `/profiles` | Account token, no specific permission | Bulk read of up to 100 accounts with battle pass, region and language. `PUT` only carries the account list; the page calls it Get Profiles. No permission beyond a login is named. |
| `GET` `/fortnite/api/cloudstorage/user/:accountId` | Scope `fortnite:cloudstorage:user:{accountId} READ` | Lists the account's cloud files, including `ClientSettings.Sav`. Needed before any settings editor can read a settings file. |

Avoid the write endpoints on a first run: `PATCH` party meta, `POST` privacy settings, KWS `PATCH`, and the profile operations that change items or progress (all of them except `QueryProfile`). They change account or party state, and the docs do not describe how a bad value is handled.
## How to read the groups
A group is one documented scope string. Entries in the same group share the same permission, so one token with that scope covers all of them. Placeholders such as `{accountId}` stay as the repo writes them.
## Fortnite MCP profile operations (Fortnite account token) — 217 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-profile-operations-abandonexpedition-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AbandonExpedition` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-activateconsumable-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ActivateConsumable` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-activatedelilahshoptoken-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ActivateDelilahShopToken` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-addtocollection-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AddToCollection` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collections`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-applyvote-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ApplyVote` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assigndefendertoloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignDefenderToLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assigngadgettoloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignGadgetToLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assignherotoloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignHeroToLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assignteamperktoloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignTeamPerkToLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assignweapontodefender-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignWeaponToDefender` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assignworkertosquad-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignWorkerToSquad` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-assignworkertosquadbatch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AssignWorkerToSquadBatch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-athenapinquest-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AthenaPinQuest` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-athenaremovequests-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AthenaRemoveQuests` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-athenatrackquests-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/AthenaTrackQuests` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-bulkupdatecollections-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/BulkUpdateCollections` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collections`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-cancelorresumesubscription-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CancelOrResumeSubscription` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-challengebundlelevelup-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ChallengeBundleLevelUp` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimcollectedresources-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimCollectedResources` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimcollectionbookpagerewards-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimCollectionBookPageRewards` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collection_book_people0`, `collection_book_schematics0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimcollectionbookrewards-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimCollectionBookRewards` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimimportfriendsreward-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimImportFriendsReward` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimloginreward-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimLoginReward` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimmfaenabled-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimMfaEnabled` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimmissionalertrewards-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimMissionAlertRewards` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimquestreward-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimQuestReward` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-claimsubscriptionrewards-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClaimSubscriptionRewards` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-clearheroloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClearHeroLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-clientquestlogin-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ClientQuestLogin` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-collectexpedition-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CollectExpedition` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-completeplayersurvey-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CompletePlayerSurvey` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-convertitem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ConvertItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-convertlegacyalterations-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ConvertLegacyAlterations` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-convertslotteditem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ConvertSlottedItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collection_book_people0`, `collection_book_schematics0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-copycosmeticloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CopyCosmeticLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-craftworlditem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CraftWorldItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-createnewbattlelabfile-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CreateNewBattleLabFile` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-createnewisland-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CreateNewIsland` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-createnewislandfromlinkcode-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/CreateNewIslandFromLinkCode` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-deletebattlelabisland-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DeleteBattleLabIsland` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-deletecosmeticloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DeleteCosmeticLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-deleteisland-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DeleteIsland` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-deletemodularcosmeticloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DeleteModularCosmeticLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-depositpostresources-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DepositPostResources` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-destroyworlditems-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DestroyWorldItems` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `outpost0`, `theater0`, `theater1`, `theater2`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-disassembleworlditems-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DisassembleWorldItems` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`, `theater1`, `theater2`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-duplicateisland-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/DuplicateIsland` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-endbattleroyalegame-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/EndBattleRoyaleGame` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-endbattleroyalegamev2-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/EndBattleRoyaleGameV2` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-equipmodularcosmeticloadoutpreset-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/EquipModularCosmeticLoadoutPreset` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-exchangegamecurrencyforbattlepassoffer-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ExchangeGameCurrencyForBattlePassOffer` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-exchangegamecurrencyforseasonpassoffer-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ExchangeGameCurrencyForSeasonPassOffer` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-exchangegifttoken-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ExchangeGiftToken` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-executeterminalcommand-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ExecuteTerminalCommand` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-fortrerolldailyquest-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/FortRerollDailyQuest` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-giftcatalogentry-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/GiftCatalogEntry` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-initializetheater-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/InitializeTheater` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`, `theater1`, `theater2`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-issuefriendcode-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/IssueFriendCode` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-lockprofileforwrite-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/LockProfileForWrite` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `All theater profiles`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-markcollecteditemsseen-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/MarkCollectedItemsSeen` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collections`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-markitemseen-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/MarkItemSeen` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`, `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-marknewquestnotificationsent-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/MarkNewQuestNotificationSent` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-modifycreativeplotpermissions-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ModifyCreativePlotPermissions` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-modifymission-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ModifyMission` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-modifyquickbar-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ModifyQuickbar` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`, `theater1`, `theater2`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-opencardpack-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/OpenCardPack` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-opencardpackbatch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/OpenCardPackBatch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-populateprerolledoffers-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PopulatePrerolledOffers` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-promoteitem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PromoteItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`, `collection_book_people0`, `collection_book_schematics0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-createworld-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_CreateWorld` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-deleteallworlds-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_DeleteAllWorlds` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-deleteworld-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_DeleteWorld` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-markworlddeleted-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_MarkWorldDeleted` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-setworldname-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_SetWorldName` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-updateworldlastaccesstime-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_UpdateWorldLastAccessTime` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-updateworldmetadata-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_UpdateWorldMetadata` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-protojuno-updateworldsysmetadata-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ProtoJuno_UpdateWorldSysMetadata` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `proto_juno`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-purchasecatalogentry-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PurchaseCatalogEntry` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-purchasemultiplecatalogentries-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PurchaseMultipleCatalogEntries` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-purchaseorupgradehomebasenode-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PurchaseOrUpgradeHomebaseNode` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-purchaseresearchstatupgrade-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PurchaseResearchStatUpgrade` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-putmodularcosmeticloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/PutModularCosmeticLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Status only (no status text recorded) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-queryprofile-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/QueryProfile` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `ANY`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-querypublicprofile-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/QueryPublicProfile` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_public`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-recordcampaignmatchended-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RecordCampaignMatchEnded` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-recycleitem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RecycleItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-recycleitembatch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RecycleItemBatch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-redeemrealmoneypurchases-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RedeemRealMoneyPurchases` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-redeemresearchtoken-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RedeemResearchToken` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Status only (no status text recorded) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-redeemstwaccoladetokens-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RedeemSTWAccoladeTokens` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-refreshexpeditions-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RefreshExpeditions` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-refunditem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RefundItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-refundmtxpurchase-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RefundMtxPurchase` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-removegiftbox-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RemoveGiftBox` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `ANY`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-reportconsumableused-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ReportConsumableUsed` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-requestrestedstateincrease-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RequestRestedStateIncrease` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-researchitemfromcollectionbook-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ResearchItemFromCollectionBook` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`, `theater0`, `theater1`, `theater2`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-respecalteration-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RespecAlteration` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-respecresearch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RespecResearch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-respecupgrades-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RespecUpgrades` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-restoredeletedisland-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/RestoreDeletedIsland` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-serverquestlogin-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ServerQuestLogin` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setactivearchetype-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetActiveArchetype` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Status only (no status text recorded) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setactiveheroloadout-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetActiveHeroLoadout` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setaffiliatename-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetAffiliateName` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setcosmeticlockerbanner-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetCosmeticLockerBanner` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setcosmeticlockername-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetCosmeticLockerName` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setcosmeticlockerslot-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetCosmeticLockerSlot` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Status only (no status text recorded) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setcosmeticlockerslots-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetCosmeticLockerSlots` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Status only (no status text recorded) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setcreativeplotmetadata-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetCreativePlotMetadata` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setfactionchoice-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetFactionChoice` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setforcedintroplayed-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetForcedIntroPlayed` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setgameplaystats-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetGameplayStats` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-sethardcoremodifier-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetHardcoreModifier` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setherocosmeticvariants-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetHeroCosmeticVariants` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-sethomebasebanner-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetHomebaseBanner` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_public`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-sethomebasename-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetHomebaseName` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_public`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setintrogameplayed-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetIntroGamePlayed` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setitemarchivedstatusbatch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetItemArchivedStatusBatch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setitemfavoritestatus-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetItemFavoriteStatus` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setitemfavoritestatusbatch-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetItemFavoriteStatusBatch` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setlastusedbattlelabfile-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetLastUsedBattleLabFile` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setlastusedcreativeplot-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetLastUsedCreativePlot` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setlastusedproject-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetLastUsedProject` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setloadoutshuffleenabled-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetLoadoutShuffleEnabled` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setmatchmakingbansviewed-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetMatchmakingBansViewed` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setmtxplatform-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetMtxPlatform` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setpartyassistquest-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetPartyAssistQuest` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setpinnedquests-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetPinnedQuests` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setrandomcosmeticloadoutflag-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetRandomCosmeticLoadoutFlag` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setreceivegiftsenabled-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetReceiveGiftsEnabled` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setrewardgraphconfig-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetRewardGraphConfig` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-setseasonpassautoclaim-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SetSeasonPassAutoClaim` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-skiptutorial-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/SkipTutorial` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-startexpedition-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/StartExpedition` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-storagetransfer-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/StorageTransfer` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `theater0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-togglequestactivestate-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/ToggleQuestActiveState` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-unassignallsquads-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UnassignAllSquads` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-unlockprofileforwrite-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UnlockProfileForWrite` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `All theater profiles`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-unlockrewardnode-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UnlockRewardNode` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-unslotitemfromcollectionbook-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UnslotItemFromCollectionBook` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-updateplotpublishinfo-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpdatePlotPublishInfo` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `creative`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-updatequestclientobjectives-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpdateQuestClientObjectives` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`, `athena`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-updatequests-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpdateQuests` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `athena`, `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-upgradealteration-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpgradeAlteration` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-upgradeitem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpgradeItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-upgradeitembulk-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpgradeItemBulk` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-upgradeitemrarity-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpgradeItemRarity` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `campaign`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-upgradeslotteditem-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/UpgradeSlottedItem` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `collection_book_people0`, `collection_book_schematics0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-fn-service-game-profile-operations-verifyrealmoneypurchase-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/VerifyRealMoneyPurchase` | FN Service (Fortnite MCP) | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `common_core`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-abandonlevel-md` | `POST` | `/wex/api/game/v2/profile/:accountId/AbandonLevel` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-addepicfriend-md` | `POST` | `/wex/api/game/v2/profile/:accountId/AddEpicFriend` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-addfriend-md` | `POST` | `/wex/api/game/v2/profile/:accountId/AddFriend` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-addtomonsterpit-md` | `POST` | `/wex/api/game/v2/profile/:accountId/AddToMonsterPit` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `monsterpit`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-blitzlevel-md` | `POST` | `/wex/api/game/v2/profile/:accountId/BlitzLevel` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-bulkimproveheroes-md` | `POST` | `/wex/api/game/v2/profile/:accountId/BulkImproveHeroes` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-buybackfrommonsterpit-md` | `POST` | `/wex/api/game/v2/profile/:accountId/BuyBackFromMonsterPit` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `monsterpit`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-cashoutworkshop-md` | `POST` | `/wex/api/game/v2/profile/:accountId/CashOutWorkshop` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimaccountreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimAccountReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimcomebackreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimComeBackReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimeventrewards-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimEventRewards` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimgiftpoints-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimGiftPoints` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimloginreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimLoginReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimnotificationoptinreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimNotificationOptInReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimpersonalevent-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimPersonalEvent` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimquestreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimQuestReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-claimterritory-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClaimTerritory` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-clienttrackedretentionanalytics-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ClientTrackedRetentionAnalytics` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-deletefriend-md` | `POST` | `/wex/api/game/v2/profile/:accountId/DeleteFriend` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-evolvehero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/EvolveHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-finalizelevel-md` | `POST` | `/wex/api/game/v2/profile/:accountId/FinalizeLevel` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-foilhero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/FoilHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-generatedailyquests-md` | `POST` | `/wex/api/game/v2/profile/:accountId/GenerateDailyQuests` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-generatematchwithfriend-md` | `POST` | `/wex/api/game/v2/profile/:accountId/GenerateMatchWithFriend` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `multiplayer`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-initializelevel-md` | `POST` | `/wex/api/game/v2/profile/:accountId/InitializeLevel` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-joinmatchmaking-md` | `POST` | `/wex/api/game/v2/profile/:accountId/JoinMatchmaking` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `multiplayer`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-leveluphero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/LevelUpHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-markheroseen-md` | `POST` | `/wex/api/game/v2/profile/:accountId/MarkHeroSeen` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-markitemseen-md` | `POST` | `/wex/api/game/v2/profile/:accountId/MarkItemSeen` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-modifyheroarmor-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ModifyHeroArmor` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-modifyherogear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ModifyHeroGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-modifyheroweapon-md` | `POST` | `/wex/api/game/v2/profile/:accountId/ModifyHeroWeapon` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-opengiftbox-md` | `POST` | `/wex/api/game/v2/profile/:accountId/OpenGiftBox` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-openherochest-md` | `POST` | `/wex/api/game/v2/profile/:accountId/OpenHeroChest` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-pickherochest-md` | `POST` | `/wex/api/game/v2/profile/:accountId/PickHeroChest` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-promotehero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/PromoteHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-purchasecatalogentry-md` | `POST` | `/wex/api/game/v2/profile/:accountId/PurchaseCatalogEntry` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-queryprofile-md` | `POST` | `/wex/api/game/v2/profile/:accountId/QueryProfile` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`, `levels`, `friends`, `monsterpit`, `multiplayer`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-reconcile-md` | `POST` | `/wex/api/game/v2/profile/:accountId/Reconcile` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-redeemtoken-md` | `POST` | `/wex/api/game/v2/profile/:accountId/RedeemToken` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-removefrommonsterpit-md` | `POST` | `/wex/api/game/v2/profile/:accountId/RemoveFromMonsterPit` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `monsterpit`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-requestpreregistrationreward-md` | `POST` | `/wex/api/game/v2/profile/:accountId/RequestPreregistrationReward` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-rollhammerchest-md` | `POST` | `/wex/api/game/v2/profile/:accountId/RollHammerChest` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-selecthammerchest-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SelectHammerChest` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-selectstartoptions-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SelectStartOptions` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-sellgear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SellGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-sellhero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SellHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-sellmultiplegear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SellMultipleGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-selltreasure-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SellTreasure` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-sendgiftpoints-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SendGiftPoints` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-setdefaultparty-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SetDefaultParty` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-setrephero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SetRepHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-suggestfriends-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SuggestFriends` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-suggestionresponse-md` | `POST` | `/wex/api/game/v2/profile/:accountId/SuggestionResponse` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-taphammerchest-md` | `POST` | `/wex/api/game/v2/profile/:accountId/TapHammerChest` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-unlockarmorgear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UnlockArmorGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-unlockherogear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UnlockHeroGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-unlockregion-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UnlockRegion` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `levels`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-unlockweapongear-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UnlockWeaponGear` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-updateaccountheadlessstatus-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpdateAccountHeadlessStatus` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-updatefriends-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpdateFriends` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `friends`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-updatemonsterpitpower-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpdateMonsterPitPower` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `monsterpit`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-updateparty-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpdateParty` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-upgradebuilding-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpgradeBuilding` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-upgradehero-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpgradeHero` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-upgradeheroskills-md` | `POST` | `/wex/api/game/v2/profile/:accountId/UpgradeHeroSkills` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |
| `epicgames-wexservice-game-profile-operations-verifyrealmoneypurchase-md` | `POST` | `/wex/api/game/v2/profile/:accountId/VerifyRealMoneyPurchase` | Wex Service | Profile operations use the MCP endpoint auth (see EpicGames/FN-Service/Game/Profile/README.md) | Changed profile data (profiles: `profile0`) | The operation runs on your account profile. The token tells the service which account to change, and the profile endpoint page documents the profile permissions. |

## Account token, scope not documented — 105 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-authentication-devicecode-delete-md` | `DELETE` | `/account/api/oauth/deviceAuthorization/:userCode` | Account Service | Yes | Status 204 | The page says auth is required but does not name the scope or permission. |
| `epicgames-accountservice-authentication-permissions-md` | `GET` | `/account/api/oauth/permissions` | Account Service | Yes | JSON: [] resource, [] action | The page says auth is required but does not name the scope or permission. |
| `epicgames-accountservice-authentication-kill-sessions-md` | `DELETE` | `/account/api/oauth/sessions/kill` | Account Service | Yes | Status 204 | The page says auth is required but does not name the scope or permission. |
| `epicgames-accountservice-authentication-kill-session-md` | `DELETE` | `/account/api/oauth/sessions/kill/:session` | Account Service | Yes | Status 204 | The page says auth is required but does not name the scope or permission. |
| `epicgames-accountservice-authentication-verify-md` | `GET` | `/account/api/oauth/verify` | Account Service | Yes | JSON: token, session_id, token_type, client_id, internal_client, client_service, … | The page says auth is required but does not name the scope or permission. |
| `epicgames-accountservice-account-checkagegate-md` | `GET` | `/account/api/public/account/ageGate` | Account Service | Yes | JSON: ageGateRequired | The page says auth is required but does not name the scope or permission. |
| `epicgames-egsplatformservice-account-parentalcontrols-verifypin-md` | `POST` | `/api/v1/private/egs/account/content-controls/verify-pin` | EGS Platform Service | Yes | JSON: status, errorMessage | The page says auth is required but does not name the scope or permission. |
| `epicgames-egsplatformservice-account-library-subscriptions-ea-timetrial-md` | `GET` | `/api/v1/private/egs/library/subscriptions/ea/time-trial/:sandboxId/:catalogItemId` | EGS Platform Service | Yes | Status only (no status text recorded) | The page says auth is required but does not name the scope or permission. |
| `epicgames-egsplatformservice-products-offers-offercontentcontrols-md` | `GET` | `/api/v1/private/egs/products/:productId/offers/:offerId/content-controls` | EGS Platform Service | Yes | JSON: __typename, contentControl | The page says auth is required but does not name the scope or permission. |
| `epicgames-egsplatformservice-products-offers-offerpurchasability-md` | `GET` | `/api/v1/private/egs/products/:productId/offers/:offerId/purchasability` | EGS Platform Service | Yes | JSON: __typename, purchasability | The page says auth is required but does not name the scope or permission. |
| `epicgames-eventsservice-player-tokens-md` | `GET` | `/api/v1/players/:gameId/tokens` | Events Service | Yes | JSON: accounts | The page says auth is required but does not name the scope or permission. |
| `epicgames-fn-service-game-savetheworld-allowedhomebasenamecharacters-md` | `GET` | `/fortnite/api/game/v2/homebase/allowed-name-chars` | FN Service (Fortnite MCP) | Yes | JSON: ranges, singlePoints, excludedPoints | The page says auth is required but does not name the scope or permission. |
| `epicgames-fn-service-game-statsleaderboard-md` | `GET` | `/fortnite/api/game/v2/leaderboards/cohort/:accountId` | FN Service (Fortnite MCP) | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-fn-service-game-savetheworld-missions-md` | `GET` | `/fortnite/api/game/v2/world/info` | FN Service (Fortnite MCP) | Yes | JSON: theaters, missions, missionAlerts | The page says auth is required but does not name the scope or permission. |
| `epicgames-fn-service-game-savetheworld-missiontile-md` | `GET` | `/fortnite/api/game/v2/world/tile/:theaterId/:tileTag` | FN Service (Fortnite MCP) | Yes | JSON: missionGuid, missionRewards, bonusMissionRewards, overrideMissionRewards, missionGenerator, missionDifficultyInfo, … | The page says auth is required but does not name the scope or permission. |
| `epicgames-fn-service-game-stats-md` | `GET` | `/fortnite/api/stats/accountId/:accountId/bulk/window/:windowId` | FN Service (Fortnite MCP) | Yes | JSON: [] name, [] value, [] window, [] ownerType | The page says auth is required but does not name the scope or permission. |
| `epicgames-kws-settings-sendverifyemail-md` | `POST` | `/v1/verifications/send-email` | KWS | Yes | JSON: meta, error | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-me-md` | `GET` | `/account/v2/api/creator-programs/creator` | Web - Affiliate (SAC) | Yes | JSON: success, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-code-availability-md` | `GET` | `/api/get-code-availability` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-earned-products-md` | `GET` | `/api/get-earned-products` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-earnings-data-md` | `GET` | `/api/get-earnings-data` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-news-md` | `GET` | `/api/get-news` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-news-article-md` | `GET` | `/api/get-news/:slug` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-organizations-md` | `GET` | `/api/get-organizations` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-products-md` | `GET` | `/api/get-products` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-profile-md` | `GET` | `/api/get-profile` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-social-channels-md` | `GET` | `/api/get-social-channels` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-download-payout-report-md` | `GET` | `/api/v1/download-payout-report` | Web - Affiliate (SAC) | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-account-status-md` | `GET` | `/api/v1/get-account-status` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-balance-payable-md` | `GET` | `/api/v1/get-balance-payable` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-hyperwallet-link-md` | `GET` | `/api/v1/get-hyperwallet-link` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-payout-acceptance-md` | `GET` | `/api/v1/get-payout-acceptance` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-payout-consent-md` | `GET` | `/api/v1/get-payout-consent` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-provider-type-md` | `GET` | `/api/v1/get-provider-type` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-report-detail-md` | `GET` | `/api/v1/get-report-detail` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-report-list-md` | `GET` | `/api/v1/get-report-list` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-retake-available-md` | `GET` | `/api/v1/get-retake-available` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-tax-record-md` | `GET` | `/api/v1/get-tax-record` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-affiliate-endpoints-get-tax-status-md` | `GET` | `/api/v1/get-tax-status` | Web - Affiliate (SAC) | Yes | JSON: data, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-videoclips-md-m1` | `GET` | `/:language/api/video-clips` | Web - Fortnite website | Yes | JSON: success, data, [] key, [] val | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-videoclips-md-m2` | `POST` | `/:language/api/video-clips` | Web - Fortnite website | Yes | JSON: [] key, [] val | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-accountinfo-md` | `GET` | `/:locale/api/accountInfo` | Web - Fortnite website | Yes | JSON: isLoggedIn, accountInfo | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-posa-redeem-md` | `POST` | `/:locale/api/posa/code/redeem` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-posa-status-md` | `POST` | `/:locale/api/posa/code/status` | Web - Fortnite website | Yes | JSON: errorCode, success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-coderedemption-info-general-md` | `GET` | `/ajax/redemption/validate-redemption-code?redeem-code={code}` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-coderedemption-redeem-md` | `POST` | `/ajax/redemption/validate-redemption-code?redeem-code={code}` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-favorite-md` | `PUT` | `/api/creative/islands/add-favorites/:islandcode` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-playlistadd-md` | `POST` | `/api/creative/islands/add-to-playlist-queue/:islandcode` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-islandinfo-md` | `POST` | `/api/creative/islands/check-playlist-queue/:islandcode` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-playlistremove-md` | `DELETE` | `/api/creative/islands/remove-from-playlist-queue/:islandcode` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-getsubscriptionstatus-md` | `GET` | `/api/get-subcription-status` | Web - Fortnite website | Yes | JSON: newUser, productSubscribed, listSubscribed | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-grantmobileentitlement-md` | `GET` | `/api/grant-mobile-entitlement` | Web - Fortnite website | Yes | JSON: Status, StatusCode | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-preregister-md` | `GET` | `/api/pre-register` | Web - Fortnite website | Yes | JSON: subscribed | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-promotion-code-md` | `POST` | `/api/promotion-code` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-promotion-status-md` | `POST` | `/api/promotion-status` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-signupnewsletter-md` | `POST` | `/api/sign-up-news-letter` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-welcomeemail-md` | `GET` | `/api/welcome-email` | Web - Fortnite website | Yes | JSON: success | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-publishedislands-md` | `GET` | `/en-US/api/creative-submission-form/published-islands` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-sacstatus-md` | `GET` | `/en-US/api/creative-submission-form/sac-status` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-discoverysubmission-md` | `POST` | `/en-US/api/creative-submission-form/submit` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-creative-discoverysubmissionfile-md` | `POST` | `/en-US/api/creative-submission-form/upload-image` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-competitive-eventcoderedeemed-md` | `POST` | `/en-US/event/code-redeemed` | Web - Fortnite website | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-competitive-eventregister-md-m1` | `GET` | `/en-US/event/register` | Web - Fortnite website | Yes | Status only (no status text recorded) | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-fortnite-competitive-eventregister-md-m2` | `POST` | `/en-US/event/register` | Web - Fortnite website | Yes | Status only (no status text recorded) | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-info-md` | `GET` | `/id/api/account` | Web - Id | Yes | JSON: email, hasHashedEmail, displayName, switchable, accountStatus, hasPassword, … | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-accountdeletion-md` | `POST` | `/id/api/account/deletion/cancel` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-checkdisplayname-md` | `POST` | `/id/api/account/displayName/validate` | Web - Id | Yes | JSON: errorCode, message, metadata, correlationId | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-heal-md` | `POST` | `/id/api/account/heal/email` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-verify-status-md` | `GET` | `/id/api/account/verify` | Web - Id | Yes | JSON: email, displayName, emailVerified, platformRestrictionRequired | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-verify-verify-md` | `POST` | `/id/api/account/verify` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-verify-sendcode-md` | `POST` | `/id/api/account/verify/send` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-analytics-md` | `GET` | `/id/api/analytics` | Web - Id | Yes | JSON: trackingUuid, accountId | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-sendanalytics-md` | `POST` | `/id/api/analytics` | Web - Id | Yes | JSON: accountId, trackingUuid | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-authorizeclient-md` | `POST` | `/id/api/client/:clientId/authorize` | Web - Id | Yes | JSON: errorCode, message, correlationId | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-unauthorizeclient-md` | `POST` | `/id/api/client/:clientId/revoke` | Web - Id | Yes | Status only (no status text recorded) | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-auth-devicecode-create-md` | `POST` | `/id/api/device` | Web - Id | Yes | JSON: userCode, expiresIn, interval, verificationUri | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-auth-devicecode-activate-md` | `POST` | `/id/api/device/:userCode/activate` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-email-verify-md` | `POST` | `/id/api/email/verify` | Web - Id | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-account-email-sendcode-md` | `POST` | `/id/api/email/verify/send` | Web - Id | Yes | Status 204 | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-auth-exchangecode-create-md` | `POST` | `/id/api/exchange/generate` | Web - Id | Yes | JSON: code | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-login-md` | `POST` | `/id/api/login` | Web - Id | Yes | JSON: errorCode, message, correlationId | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-logout-md` | `POST` | `/id/api/logout` | Web - Id | Yes | JSON: sid | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-auth-redirect-md` | `GET` | `/id/api/redirect` | Web - Id | Yes | JSON: warning, redirectUrl, authorizationCode, exchangeCode, sid | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-id-createoauthstate-md` | `POST` | `/id/api/state` | Web - Id | Yes | Status only (no status text recorded) | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-redeem-totalbalance-md` | `GET` | `/api/account/total-balance` | Web - Redeem | Yes | JSON: identityId, totalBalance | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-redeem-auth-md` | `GET` | `/api/auth` | Web - Redeem | Yes | JSON: isLoggedIn, clearedOffline, accountId | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-redeem-code-redeem-md` | `POST` | `/api/code/redeem` | Web - Redeem | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-redeem-code-verify-md` | `POST` | `/api/code/verify` | Web - Redeem | Yes | Not documented | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-asset-vault-md` | `GET` | `/marketplace/api/assets/vault` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-track-md` | `POST` | `/marketplace/api/purchase/track` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-add-md` | `POST` | `/marketplace/api/review/:offerId/:type/add` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-detail-md` | `GET` | `/marketplace/api/review/:offerId/:type/detail` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-edit-md` | `POST` | `/marketplace/api/review/:offerId/:type/edit` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-delete-md` | `DELETE` | `/marketplace/api/review/:offerId/reviews/:topicId` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-reply-delete-md` | `DELETE` | `/marketplace/api/review/:type/:replyId` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-reply-edit-md` | `PUT` | `/marketplace/api/review/:type/:replyId` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-reply-get-md` | `GET` | `/marketplace/api/review/:type/:topicId/reply` | Web - UE | Yes | JSON: elements, paging | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-reply-send-md` | `POST` | `/marketplace/api/review/:type/:topicId/reply` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-report-get-md` | `GET` | `/marketplace/api/review/:type/:topicId/report` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-report-add-md` | `POST` | `/marketplace/api/review/:type/:topicId/report` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-review-vote-md` | `POST` | `/marketplace/api/review/:type/:topicId/vote` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-cart-add-md` | `POST` | `/marketplace/api/shoppingCart` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-cart-clear-md` | `POST` | `/marketplace/api/shoppingCart/clear` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-cart-remove-md` | `POST` | `/marketplace/api/shoppingCart/delete` | Web - UE | Yes | JSON: data, status | The page says auth is required but does not name the scope or permission. |
| `epicgames-web-ue-marketplace-sso-md` | `GET` | `/marketplace/api/sso` | Web - UE | Yes | JSON: status, data | The page says auth is required but does not name the scope or permission. |

## Account token, no specific permission — 24 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-entitlementcheck-md` | `GET` | `/fortnite/api/entitlementCheck` | FN Service (Fortnite MCP) | Yes (No special Perm) | Not documented | The page says an authenticated account is enough and names no permission. |
| `epicgames-fn-service-game-br-inventory-md` | `GET` | `/fortnite/api/game/v2/br-inventory/account/:accountId` | FN Service (Fortnite MCP) | Yes (Any) | JSON: stash | The page says an authenticated account is enough and names no permission. |
| `epicgames-fn-service-game-enabledfeatures-md` | `GET` | `/fortnite/api/game/v2/enabled_features` | FN Service (Fortnite MCP) | Yes (No special Perm) | Status only (no status text recorded) | The page says an authenticated account is enough and names no permission. |
| `epicgames-fn-service-game-versioncheck-md` | `GET` | `/fortnite/api/v2/versioncheck/:platform` | FN Service (Fortnite MCP) | Yes (No special permission required) | JSON: type, appRedirect | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-profile-languageupdate-md` | `PUT` | `/profile/languages` | Global Service | Yes (No Perm required) | Status only (no status text recorded) | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-profile-regionupdate-md` | `PUT` | `/profile/play_region` | Global Service | Yes (No Perm required) | Status only (no status text recorded) | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-profile-privacysettingsupdate-md` | `POST` | `/profile/privacy_settings` | Global Service | Yes (No Perm required) | JSON: privacySettings | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-profile-privacysettings-md` | `PUT` | `/profile/privacy_settings` | Global Service | Yes (No Perm required) | JSON: privacySettings | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-profile-profiles-md` | `PUT` | `/profiles` | Global Service | Yes (No Perm required) | JSON: profiles | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-rebootrally-me-md` | `PUT` | `/v1/rebootrally/eligibility` | Global Service | Yes (No Perm required) | JSON: eligibility | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-rebootrally-user-md` | `PUT` | `/v1/rebootrally/eligibility/:accountId` | Global Service | Yes (No Perm required) | Status 401 (Invalid token); JSON: message, type, stackTrace, causes, code | The page says an authenticated account is enough and names no permission. |
| `epicgames-globalservice-rebootrally-friends-md` | `PUT` | `/v1/rebootrally/eligibility/friends` | Global Service | Yes (No Perm required) | JSON: eligibility | The page says an authenticated account is enough and names no permission. |
| `epicgames-kws-settings-updateuser-md` | `PATCH` | `/v1/epic-settings/public/users/:accountId` | KWS | Yes (Account Auth) | JSON: response, meta | The page says an authenticated account is enough and names no permission. |
| `epicgames-launcherservice-assets-v2-launcher-getlauncherbuild-md` | `GET` | `/launcher/api/public/assets/v2/platform/:platform/launcher` | Launcher Service | Yes (No perm required) | JSON: elements | The page says an authenticated account is enough and names no permission. |
| `epicgames-launcherservice-assets-v2-launcher-getlauncherbuildadvanced-md` | `POST` | `/launcher/api/public/assets/v2/platform/:platform/launcher/label/:label` | Launcher Service | Yes (No perm required) | JSON: elements | The page says an authenticated account is enough and names no permission. |
| `epicgames-tagmanagementservice-usertagsbulk-md` | `GET` | `/api/v1/public/accounts` | Tag Management Service | Yes (Account Auth) | JSON: accounts | The page says an authenticated account is enough and names no permission. |
| `epicgames-tagmanagementservice-owntags-md` | `GET` | `/api/v1/public/accounts/:accountId/tags` | Tag Management Service | Yes (Account Auth) | JSON: tags | The page says an authenticated account is enough and names no permission. |
| `epicgames-tagmanagementservice-updateowntags-md` | `PUT` | `/api/v1/public/accounts/:accountId/tags` | Tag Management Service | Yes (Account Auth) | JSON: tags | The page says an authenticated account is enough and names no permission. |
| `epicgames-tagmanagementservice-tagslist-md` | `GET` | `/api/v1/public/tags` | Tag Management Service | Yes (Account Auth) | JSON: tags, cursor | The page says an authenticated account is enough and names no permission. |
| `epicgames-wexservice-game-entitlementcheck-md` | `GET` | `/wex/api/entitlementCheck` | Wex Service | Yes (No perm required) | Not documented | The page says an authenticated account is enough and names no permission. |
| `epicgames-wexservice-game-enabledfeatures-md` | `GET` | `/wex/api/game/v2/enabled_features` | Wex Service | Yes (No perm required) | Status only (no status text recorded) | The page says an authenticated account is enough and names no permission. |
| `epicgames-wexservice-game-motd-md` | `GET` | `/wex/api/game/v2/motd` | Wex Service | Yes (No perm required) | Not documented | The page says an authenticated account is enough and names no permission. |
| `epicgames-wexservice-game-versionprobe-md` | `GET` | `/wex/api/game/version-probe` | Wex Service | Yes (No perm required) | Not documented | The page says an authenticated account is enough and names no permission. |
| `epicgames-wexservice-game-versioncheck-md` | `GET` | `/wex/api/v2/versioncheck/:platform` | Wex Service | Yes (No perm required) | JSON: type | The page says an authenticated account is enough and names no permission. |

## App/client token (client credentials), no user login — 14 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-authentication-devicecode-create-md` | `POST` | `/account/api/oauth/deviceAuthorization` | Account Service | Yes (client_credentials) | JSON: user_code, device_code, verification_uri, verification_uri_complete, prompt, expires_in, … | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-authentication-token-md` | `POST` | `/account/api/oauth/token` | Account Service | Yes (Basic Authentication where the username is the Client Id and the password is the Client Secret) | JSON: access_token, expires_in, expires_at, token_type, client_id, internal_client, … | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-accepteula-md` | `PUT` | `/account/api/public/corrections/acceptEula` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-acceptprivacypolicy-md` | `PUT` | `/account/api/public/corrections/acceptPrivacyPolicy` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-canceladultverification-md` | `DELETE` | `/account/api/public/corrections/adultVerification` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-cancelpendingdeletion-md` | `PUT` | `/account/api/public/corrections/cancelPendingDeletion` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-confirmdateofbirth-md` | `PUT` | `/account/api/public/corrections/confirmDateOfBirth` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-confirmdisplayname-md` | `PUT` | `/account/api/public/corrections/confirmDisplayName` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-dateofbirth-md` | `PUT` | `/account/api/public/corrections/dateOfBirth` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-guardianemail-md` | `PUT` | `/account/api/public/corrections/guardianEmail` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-promoteaccount-md` | `PUT` | `/account/api/public/corrections/promoteAccount` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-grabreserveddisplayname-md` | `GET` | `/account/api/public/corrections/resolveReservedDisplayName` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-accountservice-corrections-resolvereserveddisplayname-md` | `PUT` | `/account/api/public/corrections/resolveReservedDisplayName` | Account Service | Yes (client_credentials of the client you are trying to authenticate with) | Status 204 (No Content) | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |
| `epicgames-fn-service-eos-services-readme-md` | `POST` | `/auth/v1/oauth/token` | FN Service (Fortnite MCP) | Yes (Basic Authentication where the username is the Client Id and the password is the Client Secret) | JSON: access_token, token_type, expires_at, nonce, features, organization_id, … | The page asks for a client-credentials token built from a client id and secret. No user sign-in is involved. |

## Scope `friends:{accountId} READ` — 10 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-friends-friendslist-md` | `GET` | `/friends/api/public/friends/:accountId` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: [] accountId, [] status, [] direction, [] alias, [] note, [] created, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friendslist-md` | `GET` | `/friends/api/v1/:accountId/friends` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: [] accountId, [] groups, [] alias, [] note, [] favorite, [] created | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-friend-md` | `GET` | `/friends/api/v1/:accountId/friends/:friendId` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: accountId, groups, mutual, alias, note, favorite, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-mutuals-md` | `GET` | `/friends/api/v1/:accountId/friends/:friendId/mutual` | Friends Service | Yes (`friends:{accountId} READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-incomingfriendrequests-md` | `GET` | `/friends/api/v1/:accountId/incoming` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: [] accountId, [] groups, [] alias, [] note, [] favorite, [] created | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-outgoingfriendrequests-md` | `GET` | `/friends/api/v1/:accountId/outgoing` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: [] accountId, [] groups, [] alias, [] note, [] favorite, [] created | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-settings-privacysettings-getprivacysettings-md` | `GET` | `/friends/api/v1/:accountId/settings` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: acceptInvites, mutualPrivacy | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-settings-externalsourcesettings-getexternalsettings-md` | `GET` | `/friends/api/v1/:accountId/settings/externalSources/:source` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: doNotShowLinkingProposal | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-suggestedfriends-md` | `GET` | `/friends/api/v1/:accountId/suggested` | Friends Service | Yes (`friends:{accountId} READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-summary-md` | `GET` | `/friends/api/v1/:accountId/summary` | Friends Service | Yes (`friends:{accountId} READ`) | JSON: friends, incoming, outgoing, suggested, blocklist, settings, … | The page lists this permission. The service checks it on the access token. |

## Scope `friends:{accountId} UPDATE` — 10 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-friends-friend-remove-md` | `DELETE` | `/friends/api/public/friends/:accountId/:friendId` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-old-friends-friend-add-md` | `POST` | `/friends/api/public/friends/:accountId/:friendId` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-add-md` | `POST` | `/friends/api/v1/:accountId/friends/:friendId` | Friends Service | Yes (`friends:{accountId} UPDATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-alias-removealias-md` | `DELETE` | `/friends/api/v1/:accountId/friends/:friendId/alias` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-alias-editalias-md` | `PUT` | `/friends/api/v1/:accountId/friends/:friendId/alias` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status 204; JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-note-removenote-md` | `DELETE` | `/friends/api/v1/:accountId/friends/:friendId/note` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-note-editnote-md` | `PUT` | `/friends/api/v1/:accountId/friends/:friendId/note` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-acceptbulk-md` | `POST` | `/friends/api/v1/:accountId/incoming/accept` | Friends Service | Yes (`friends:{accountId} UPDATE`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-settings-privacysettings-updateprivacysettings-md` | `PATCH` | `/friends/api/v1/:accountId/settings` | Friends Service | Yes (`friends:{accountId} UPDATE`) | JSON: acceptInvites, mutualPrivacy | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-settings-externalsourcesettings-updateexternalsettings-md` | `PUT` | `/friends/api/v1/:accountId/settings/externalSources/:source` | Friends Service | Yes (`friends:{accountId} UPDATE`) | JSON: doNotShowLinkingProposal | The page lists this permission. The service checks it on the access token. |

## Scope `social:party` — 9 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-partyservice-party-sendrequesttojoin-md` | `POST` | `/party/api/v1/Fortnite/members/:friendId/intentions/:accountId` | Party Service | Yes (`social:party`) | Not documented | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-updateparty-md` | `PATCH` | `/party/api/v1/Fortnite/parties/:partyId` | Party Service | Yes (`social:party`) | Status 204; JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-invite-md` | `POST` | `/party/api/v1/Fortnite/parties/:partyId/invites/:friendId?sendPing=true` | Party Service | Yes (`social:party`) | Status 204; JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-leave-md` | `DELETE` | `/party/api/v1/Fortnite/parties/:partyId/members/:accountId` | Party Service | Yes (`social:party`) | Status 204; JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-join-md` | `POST` | `/party/api/v1/Fortnite/parties/:partyId/members/:accountId/join` | Party Service | Yes (`social:party`) | JSON: status, party_id, errorCode, errorMessage, numericErrorCode, originatingService, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-updatepartymember-md` | `PATCH` | `/party/api/v1/Fortnite/parties/:partyId/members/:accountId/meta` | Party Service | Yes (`social:party`) | Status 204; JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-promote-md` | `POST` | `/party/api/v1/Fortnite/parties/:partyId/members/:memberId/promote` | Party Service | Yes (`social:party`) | Status 204; JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-partyinfo-md` | `GET` | `/party/api/v1/Fortnite/user/:accountId` | Party Service | Yes (`social:party`) | JSON: current, pending, invites, pings | The page lists this permission. The service checks it on the access token. |
| `epicgames-partyservice-party-pinginfo-md` | `GET` | `/party/api/v1/Fortnite/user/:accountId/pings/:pingerId/parties` | Party Service | Yes (`social:party`) | JSON: [] id, [] created_at, [] updated_at, [] config, [] members, [] applicants, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:world READ` — 7 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-accountaccessibleworld-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/accessibleTo/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: [] world, [] grants, [] session, [] playermeta | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-accountworlds-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/ownedBy/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: [] namespaceId, [] worldId, [] ownerAccountId, [] version, [] currentVersion, [] name, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-worldinfo-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: namespaceId, worldId, ownerAccountId, version, currentVersion, name, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-createworldtoken-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/attest/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-checkinputrestrictions-md` | `POST` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/inputRestrictions/:restrictionId/check` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: allowed | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-playermeta-getplayer-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/playermeta/accountIds/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: namespaceId, worldId, accountId, totalSecondsPlayed, lastPlayed, metadata, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-playermeta-getplayers-md` | `POST` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/playermeta/bulk/get` | Wasp Service | Yes (`wasp:{namespaceId}:world READ`) | JSON: playermeta | The page lists this permission. The service checks it on the access token. |

## Scope `{gameId}:profile:{accountId}:commands READ` — 7 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-eventsservice-events-history-eventwindow-md` | `GET` | `/api/v1/events/:gameId/:eventId/:eventWindowId/history/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: [] scoreKey, [] teamId, [] teamAccountIds, [] liveSessionId, [] pointsEarned, [] score, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-events-history-event-md` | `GET` | `/api/v1/events/:gameId/:eventId/history/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: [] scoreKey, [] teamId, [] teamAccountIds, [] liveSessionId, [] pointsEarned, [] score, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-events-data-data-md` | `GET` | `/api/v1/events/:gameId/data/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: player, events, templates, leaderboardDefs, scoringRuleSets, payoutTables, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-events-data-download-md` | `GET` | `/api/v1/events/:gameId/download/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: events, templates, leaderboardDefs, scoringRuleSets, payoutTables, resolvedWindowLocations | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-events-leaderboard-md` | `GET` | `/api/v1/leaderboards/:gameId/:eventId/:eventWindowId/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: gameId, eventId, eventWindowId, page, totalPages, updatedTime, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-player-info-md` | `GET` | `/api/v1/players/:gameId/:accountId` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: gameId, accountId, tokens, teams, pendingPayouts, pendingPenalties, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-eventsservice-events-leaderboardscores-md` | `POST` | `/api/v2/games/:gameId/leaderboards/:eventId/:eventWindowId/scores` | Events Service | Yes (`{gameId}:profile:{accountId}:commands READ`) | JSON: [] scoreKey, [] teamId, [] teamAccountIds, [] pointsEarned, [] score, [] rank, … | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:download:{label}:{appName} READ` — 5 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-getasset-md` | `GET` | `/launcher/api/public/assets/:platform/:catalogItemId/:appName` | Launcher Service | Yes (`launcher:download:{label}:{appName} READ`) | JSON: appName, labelName, buildVersion, catalogItemId, metadata, expires, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-launcherservice-assets-v2-getitembuildsimple-md` | `GET` | `/launcher/api/public/assets/v2/platform/:platform/catalogItem/:catalogItemId/app/:appName` | Launcher Service | Yes (`launcher:download:{label}:{appName} READ`) | JSON: elements | The page lists this permission. The service checks it on the access token. |
| `epicgames-launcherservice-assets-v2-getitembuildsimpleadvanced-md` | `POST` | `/launcher/api/public/assets/v2/platform/:platform/catalogItem/:catalogItemId/app/:appName/label/:label` | Launcher Service | Yes (`launcher:download:{label}:{appName} READ`) | JSON: elements | The page lists this permission. The service checks it on the access token. |
| `epicgames-launcherservice-assets-v2-getitembuild-md` | `GET` | `/launcher/api/public/assets/v2/platform/:platform/namespace/:namespace/catalogItem/:catalogItemId/app/:appName/label/:label` | Launcher Service | Yes (`launcher:download:{label}:{appName} READ`) | JSON: elements | The page lists this permission. The service checks it on the access token. |
| `epicgames-launcherservice-assets-v2-getitembuildadvanced-md` | `POST` | `/launcher/api/public/assets/v2/platform/:platform/namespace/:namespace/catalogItem/:catalogItemId/app/:appName/label/:label` | Launcher Service | Yes (`launcher:download:{label}:{appName} READ`) | JSON: elements | The page lists this permission. The service checks it on the access token. |

## Account token, `eg1` JWT required — 4 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-prmdialogservice-channeltarget-md` | `POST` | `/api/v1/fortnite-br/channel/:channelId/target` | PRM Dialog Service | Yes (Account - `eg1`) | JSON: tcId, contentItems, combinedContentHash, analyticsEventsSendingActions | The page asks for an `eg1` (JWT) account token, not the plain access token. |
| `epicgames-prmdialogservice-interactions-md` | `POST` | `/api/v1/fortnite-br/interactions` | PRM Dialog Service | Yes (Account - `eg1`) | Not documented | The page asks for an `eg1` (JWT) account token, not the plain access token. |
| `epicgames-prmdialogservice-interactionscontenthash-md` | `POST` | `/api/v1/fortnite-br/interactions/contentHash` | PRM Dialog Service | Yes (Account - `eg1`) | Not documented | The page asks for an `eg1` (JWT) account token, not the plain access token. |
| `epicgames-prmdialogservice-surfacetarget-md` | `POST` | `/api/v1/fortnite-br/surfaces/:surfaceId/target` | PRM Dialog Service | Yes (Account - `eg1`) | JSON: contentType, contentId, tcId, contentMeta, contentItems | The page asks for an `eg1` (JWT) account token, not the plain access token. |

## Scope `blockList:{accountId} UPDATE` — 4 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-blocklist-unblock-md` | `DELETE` | `/friends/api/public/blocklist/:accountId/:userId` | Friends Service | Yes (`blockList:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-old-blocklist-block-md` | `POST` | `/friends/api/public/blocklist/:accountId/:userId` | Friends Service | Yes (`blockList:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-blocklist-unblock-md` | `DELETE` | `/friends/api/v1/:accountId/blocklist/:userId` | Friends Service | Yes (`blockList:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-blocklist-block-md` | `POST` | `/friends/api/v1/:accountId/blocklist/:userId` | Friends Service | Yes (`blockList:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `links:{namespace} READ` — 4 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-linksservice-mnemonic-infobulk-md` | `POST` | `/links/api/:namespace/mnemonic` | Links Service | Yes (`links:{namespace} READ`) | JSON: [] namespace, [] accountId, [] creatorName, [] mnemonic, [] linkType, [] metadata, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-linksservice-mnemonic-info-md` | `GET` | `/links/api/:namespace/mnemonic/:mnemonic` | Links Service | Yes (`links:{namespace} READ`) | JSON: namespace, accountId, creatorName, mnemonic, linkType, metadata, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-linksservice-mnemonic-all-md` | `GET` | `/links/api/:namespace/mnemonic/:mnemonic/all` | Links Service | Yes (`links:{namespace} READ`) | JSON: [] namespace, [] accountId, [] creatorName, [] mnemonic, [] linkType, [] metadata, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-linksservice-mnemonic-infowithrelated-md` | `GET` | `/links/api/:namespace/mnemonic/:mnemonic/related` | Links Service | Yes (`links:{namespace} READ`) | JSON: parentLinks, links | The page lists this permission. The service checks it on the access token. |

## Scope `rankings:{namespace}:playerprogress READ` — 4 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-habanero-service-progress-tracks-md` | `GET` | `/api/v1/games/:namespace/trackprogress/:accountId` | FN - Habanero Service | Yes (`rankings:{namespace}:playerprogress READ`) | JSON: [] gameId, [] trackguid, [] accountId, [] rankingType, [] lastUpdated, [] currentDivision, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-habanero-service-progress-track-md` | `GET` | `/api/v1/games/:namespace/trackprogress/:accountId/byTrack/:trackguid` | FN - Habanero Service | Yes (`rankings:{namespace}:playerprogress READ`) | JSON: gameId, trackguid, accountId, rankingType, lastUpdated, currentDivision, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-habanero-service-progress-bulkrankingtype-md` | `POST` | `/api/v1/games/:namespace/trackprogress/bulkByRankingType` | FN - Habanero Service | Yes (`rankings:{namespace}:playerprogress READ`) | JSON: [] gameId, [] trackguid, [] accountId, [] rankingType, [] lastUpdated, [] currentDivision, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-habanero-service-progress-bulktrack-md` | `POST` | `/api/v1/games/:namespace/trackprogress/byAccountIds/:trackguid` | FN - Habanero Service | Yes (`rankings:{namespace}:playerprogress READ`) | JSON: [] gameId, [] trackguid, [] accountId, [] rankingType, [] lastUpdated, [] currentDivision, … | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account READ` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-lookup-accountid-md` | `GET` | `/account/api/public/account/:accountId` | Account Service | Yes (`account:public:account READ`) | JSON: id, displayName, name, email, failedLoginAttempts, lastLogin, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-account-platformtoken-md` | `POST` | `/account/api/public/account/:accountId/platformToken/:externalAuthType/:clientId` | Account Service | Yes (`account:public:account READ`) | JSON: accessToken, expiresIn, expiresAt | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-account-lookup-displayname-md` | `GET` | `/account/api/public/account/displayName/:displayName` | Account Service | Yes (`account:public:account READ`) | JSON: id, displayName, externalAuths | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:guardians CREATE` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-guardians-createguardian-md` | `POST` | `/account/api/public/guardians` | Account Service | Yes (`account:public:guardians CREATE`) | JSON: id, guardianEmail, dateOfBirth, country, childAccountId, guardianAccountId, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-guardians-challenges-createchallenge-md` | `POST` | `/account/api/public/guardians/challenges` | Account Service | Yes (`account:public:guardians CREATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-guardians-challenges-sendchallengenotification-md` | `POST` | `/account/api/public/guardians/challenges/:challengeId/notifications` | Account Service | Yes (`account:public:guardians CREATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:surface:query READ` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-discovery-v2-linkentries-md` | `POST` | `/api/v2/discovery/link-entries` | FN - Discovery Service | Yes (`discovery:surface:query READ`) | JSON: playlist_trios | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-service-discovery-v2-main-md` | `POST` | `/api/v2/discovery/surface/:surfaceName` | FN - Discovery Service | Yes (`discovery:surface:query READ`) | JSON: testVariantName, testName, testAnalyticsId, testVariantAnalyticsId, panels | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-service-discovery-v2-page-md` | `POST` | `/api/v2/discovery/surface/:surfaceName/page` | FN - Discovery Service | Yes (`discovery:surface:query READ`) | JSON: results, hasMore, panelTargetName, pageMarker | The page lists this permission. The service checks it on the access token. |

## Scope `emerald:upload CREATE` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-emeraldservice-upload-uploadtext-md` | `POST` | `/emerald/v1/text/upload` | Emerald Service | Yes (`emerald:upload CREATE`) | JSON: token | The page lists this permission. The service checks it on the access token. |
| `epicgames-emeraldservice-upload-complete-md` | `POST` | `/emerald/v1/upload/complete` | Emerald Service | Yes (`emerald:upload CREATE`) | JSON: errorCode, errorMessage, numericErrorCode, messageVars, originatingService, intent | The page lists this permission. The service checks it on the access token. |
| `epicgames-emeraldservice-upload-init-md` | `POST` | `/emerald/v1/upload/init` | Emerald Service | Yes (`emerald:upload CREATE`) | JSON: token, files | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:profile:{accountId}:commands ALL` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-privacysettings-getsettings-md` | `GET` | `/fortnite/api/game/v2/privacy/account/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:profile:{accountId}:commands ALL`) | JSON: accountId, optOutOfPublicLeaderboards | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-privacysettings-updatesettings-md` | `POST` | `/fortnite/api/game/v2/privacy/account/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:profile:{accountId}:commands ALL`) | JSON: accountId, optOutOfPublicLeaderboards | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-catalog-receipts-md` | `GET` | `/fortnite/api/game/v2/receipts/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:profile:{accountId}:commands ALL`) | JSON: [] appStore, [] appStoreId, [] receiptId, [] receiptInfo | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:stats READ` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-statsproxyservice-stats-userstats-md` | `GET` | `/statsproxy/api/statsv2/account/:accountId` | Stats Proxy Service | Yes (`fortnite:stats READ`) | JSON: startTime, endTime, stats, accountId | The page lists this permission. The service checks it on the access token. |
| `epicgames-statsproxyservice-stats-leaderboard-md` | `GET` | `/statsproxy/api/statsv2/leaderboards/:leaderboardName` | Stats Proxy Service | Yes (`fortnite:stats READ`) | JSON: entries, maxSize, errorCode, errorMessage, messageVars, numericErrorCode, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-statsproxyservice-stats-userstatsbulk-md` | `POST` | `/statsproxy/api/statsv2/query` | Stats Proxy Service | Yes (`fortnite:stats READ`) | JSON: [] startTime, [] endTime, [] stats, [] accountId | The page lists this permission. The service checks it on the access token. |

## Scope `friends:{accountId} DELETE` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-friends-clearfriendslist-md` | `DELETE` | `/friends/api/public/friends/:accountId` | Friends Service | Yes (`friends:{accountId} DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-clearfriendslist-md` | `DELETE` | `/friends/api/v1/:accountId/friends` | Friends Service | Yes (`friends:{accountId} DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-friends-friend-remove-md` | `DELETE` | `/friends/api/v1/:accountId/friends/:friendId` | Friends Service | Yes (`friends:{accountId} DELETE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `locker:items` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-eos-services-locker-cosmeticdata-md` | `GET` | `/api/locker/v4/:deploymentId/account/:accountId/cosmetic-data` | FN Service (Fortnite MCP) | Yes (`locker:items`) | JSON: cosmeticItems, cosmeticItemAccessTokens, requestTime, nextToken | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-eos-services-locker-cosmeticusage-md` | `GET` | `/api/locker/v4/:deploymentId/account/:accountId/cosmetic-usage` | FN Service (Fortnite MCP) | Yes (`locker:items`) | JSON: cosmeticUsage | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-eos-services-locker-queryitems-md` | `GET` | `/api/locker/v4/:deploymentId/account/:accountId/items` | FN Service (Fortnite MCP) | Yes (`locker:items`) | JSON: activeLoadoutGroup, loadoutGroupPresets, loadoutPresets | The page lists this permission. The service checks it on the access token. |

## Scope `locker:{accountId} UPDATE` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-eos-services-locker-activeloadoutgroup-md` | `PUT` | `/api/locker/v4/:deploymentId/account/:accountId/active-loadout-group` | FN Service (Fortnite MCP) | Yes (`locker:{accountId} UPDATE`) | JSON: deploymentId, accountId, athenaItemId, creationTime, updatedTime, loadouts, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-eos-services-locker-changecompanionname-md` | `PATCH` | `/api/locker/v4/:deploymentId/account/:accountId/companion-name` | FN Service (Fortnite MCP) | Yes (`locker:{accountId} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-eos-services-locker-lockinimmutableitem-md` | `POST` | `/api/locker/v4/:deploymentId/account/:accountId/lock-in-immutable-item/:itemIdentifier` | FN Service (Fortnite MCP) | Yes (`locker:{accountId} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `rankings:{namespace}:tracks READ` — 3 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-habanero-service-tracks-info-md` | `GET` | `/api/v1/games/:namespace/tracks/byGUID/:trackguid` | FN - Habanero Service | Yes (`rankings:{namespace}:tracks READ`) | JSON: gameId, trackguid, rankingType, beginTime, endTime, divisionCount, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-habanero-service-tracks-list-md` | `GET` | `/api/v1/games/:namespace/tracks/query` | FN - Habanero Service | Yes (`rankings:{namespace}:tracks READ`) | JSON: [] gameId, [] trackguid, [] rankingType, [] beginTime, [] endTime, [] divisionCount, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-habanero-service-tracks-listactiveby-md` | `GET` | `/api/v1/games/fortnite/tracks/activeBy/:startDate` | FN - Habanero Service | Yes (`rankings:{namespace}:tracks READ`) | JSON: [] gameId, [] trackguid, [] rankingType, [] beginTime, [] endTime, [] divisionCount, … | The page lists this permission. The service checks it on the access token. |

## MCP profile endpoint pages (no Auth line on the page) — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-profile-readme-md` | `POST` | `/fortnite/api/game/v2/profile/:accountId/:route/:operation` | FN Service (Fortnite MCP) | _no auth line_ | Not documented | The page documents the MCP profile endpoint without an auth line. Every operation on that endpoint is account-scoped, so treat it as login-required. |
| `epicgames-wexservice-game-profile-readme-md` | `POST` | `/wex/api/game/v2/profile/:accountId/:operation` | Wex Service | _no auth line_ | Not documented | The page documents the MCP profile endpoint without an auth line. Every operation on that endpoint is account-scoped, so treat it as login-required. |

## Scope `account:public:account:deviceAuths READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-deviceauth-list-md` | `GET` | `/account/api/public/account/:accountId/deviceAuth` | Account Service | Yes (`account:public:account:deviceAuths READ`) | JSON: [] deviceId, [] accountId, [] userAgent, [] created, [] lastAccess | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-account-deviceauth-info-md` | `GET` | `/account/api/public/account/:accountId/deviceAuth/:deviceId` | Account Service | Yes (`account:public:account:deviceAuths READ`) | JSON: deviceId, accountId, userAgent, created, lastAccess | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:externalAuths READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-externalauth-list-md` | `GET` | `/account/api/public/account/:accountId/externalAuths` | Account Service | Yes (`account:public:account:externalAuths READ`) | JSON: [] accountId, [] type, [] externalAuthId, [] externalAuthIdType, [] externalDisplayName, [] authIds, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-account-externalauth-info-md` | `GET` | `/account/api/public/account/:accountId/externalAuths/:externalAuthType` | Account Service | Yes (`account:public:account:externalAuths READ`) | JSON: accountId, type, externalAuthId, externalAuthIdType, externalDisplayName, authIds, … | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:lookup:externalDisplayName:{externalAuthType} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-lookup-external-displayname-md` | `GET` | `/account/api/public/account/lookup/externalAuth/:externalAuthType/displayName/:displayName` | Account Service | Yes (`account:public:account:lookup:externalDisplayName:{externalAuthType} READ`) | JSON: [] id, [] displayName, [] links, [] externalAuths | The page lists this permission. The service checks it on the access token. |
| `epicgames-accountservice-account-lookup-external-displaynames-md` | `POST` | `/account/api/public/account/lookup/externalDisplayName` | Account Service | Yes (`account:public:account:lookup:externalDisplayName:{externalAuthType} READ`) | JSON: jemcer | The page lists this permission. The service checks it on the access token. |

## Scope `affiliate:public:affiliate READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-affiliateservice-searchbyslug-md` | `GET` | `/affiliate/api/public/affiliates/search` | Affiliate Service | Yes (`affiliate:public:affiliate READ`) | JSON: elements, paging, errorCode, errorMessage, messageVars, numericErrorCode, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-affiliateservice-lookupbyslug-md` | `GET` | `/affiliate/api/public/affiliates/slug/:slug` | Affiliate Service | Yes (`affiliate:public:affiliate READ`) | JSON: id, slug, displayName, status, verified, errorCode, … | The page lists this permission. The service checks it on the access token. |

## Scope `blockList:{accountId} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-blocklist-list-md` | `GET` | `/friends/api/public/blocklist/:accountId` | Friends Service | Yes (`blockList:{accountId} READ`) | JSON: blockedUsers | The page lists this permission. The service checks it on the access token. |
| `epicgames-friendsservice-blocklist-list-md` | `GET` | `/friends/api/v1/:accountId/blocklist` | Friends Service | Yes (`blockList:{accountId} READ`) | JSON: [] accountId, [] created | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:search:{accountId} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-search-service-searchcreators-md` | `POST` | `/api/creator-search/v1/search` | FN - Discovery Search Service | Yes (`discovery:search:{accountId} READ`) | JSON: results | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-search-service-searchlinks-md` | `POST` | `/api/island-search/v1/search` | FN - Discovery Search Service | Yes (`discovery:search:{accountId} READ`) | JSON: results | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:favorite READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-favorites-list-md` | `GET` | `/api/v1/links/favorites/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:links:favorite READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-service-links-favorites-check-md` | `POST` | `/api/v1/links/favorites/:accountId/check` | FN - Discovery Service | Yes (`discovery:{accountId}:links:favorite READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:lock-management READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-lock-management-checklockstatus-md` | `POST` | `/api/v1/links/lock-status/:accountId/check` | FN - Discovery Service | Yes (`discovery:{accountId}:links:lock-management READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-service-links-lock-management-listlocked-md` | `GET` | `/api/v1/links/unlock/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:links:lock-management READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:surface:query READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-discovery-v1-main-md` | `POST` | `/api/v1/discovery/surface/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:surface:query READ`) | JSON: panels, testCohorts | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-discovery-service-discovery-v1-page-md` | `POST` | `/api/v1/discovery/surface/page/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:surface:query READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:system READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-system-list-md` | `GET` | `/fortnite/api/cloudstorage/system` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system READ`) | JSON: [] uniqueFilename, [] filename, [] hash, [] hash256, [] length, [] contentType, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-cloudstorage-system-config-md` | `GET` | `/fortnite/api/cloudstorage/system/config` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system READ`) | JSON: lastUpdated, disableV2, isAuthenticated, enumerateFilesPath, enableMigration, enableWrites, … | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:system:{uniqueFilename} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-system-file-content-md` | `GET` | `/fortnite/api/cloudstorage/system/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system:{uniqueFilename} READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-cloudstorage-system-file-links-md` | `GET` | `/fortnite/api/cloudstorage/system/:uniqueFilename/links` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system:{uniqueFilename} READ`) | JSON: readLink, writeLink | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-storage-md` | `GET` | `/fortnite/api/cloudstorage/storage/:accountId/info` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId} READ`) | JSON: accountId, totalStorage, totalUsed | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-cloudstorage-user-list-md` | `GET` | `/fortnite/api/cloudstorage/user/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId} READ`) | JSON: [] uniqueFilename, [] filename, [] hash, [] hash256, [] length, [] contentType, … | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId}:{uniqueFilename} UPDATE` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-file-update-md` | `PUT` | `/fortnite/api/cloudstorage/user/:accountId/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{uniqueFilename} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-cloudstorage-user-file-updatepointer-md` | `POST` | `/fortnite/api/cloudstorage/user/:accountId/:uniqueFilename/updatePointer` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{uniqueFilename} UPDATE`) | JSON: uniqueFilename, filename, hash, hash256, length, contentType, … | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:fortnite_role:dedicated_server ALL` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-creative-islandaccolades-md` | `GET` | `/fortnite/api/game/v2/accolades/:islandCode/:islandVersion` | FN Service (Fortnite MCP) | Yes (`fortnite:fortnite_role:dedicated_server ALL`) | Not documented | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-savetheworld-missionsvalidate-md` | `POST` | `/fortnite/api/game/v2/world/validate` | FN Service (Fortnite MCP) | Yes (`fortnite:fortnite_role:dedicated_server ALL`) | JSON: worldId, theaterId, theaterMissionId, theaterMissionAlertId, zoneThemeClass | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:storefront READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-catalog-catalog-md` | `GET` | `/fortnite/api/storefront/v2/catalog` | FN Service (Fortnite MCP) | Yes (`fortnite:storefront READ`) | JSON: refreshIntervalHrs, dailyPurchaseHrs, expiration, storefronts | The page lists this permission. The service checks it on the access token. |
| `epicgames-fn-service-game-catalog-keychain-md` | `GET` | `/fortnite/api/storefront/v2/keychain` | FN Service (Fortnite MCP) | Yes (`fortnite:storefront READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |

## Scope `fulfillment:public:code CREATE` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fulfillmentservice-codes-redeemforaccount-md` | `POST` | `/fulfillment/api/public/accounts/:accountId/codes/:code` | Fulfillment Service | Yes (`fulfillment:public:code CREATE`) | JSON: offerId, accountId, identityId, details, errorCode, errorMessage, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-fulfillmentservice-codes-redeemforidentity-md` | `POST` | `/fulfillment/api/public/identities/:identityId/codes/:code` | Fulfillment Service | Yes (`fulfillment:public:code CREATE`) | JSON: offerId, accountId, identityId, details | The page lists this permission. The service checks it on the access token. |

## Scope `ipdata:region READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-ipdataservice-region-md` | `GET` | `/region` | IP Data Service | Yes (`ipdata:region READ`) | JSON: continent, country, subdivisions | The page lists this permission. The service checks it on the access token. |
| `epicgames-ipdataservice-regioncheck-md` | `POST` | `/region/check` | IP Data Service | Yes (`ipdata:region READ`) | JSON: continent, country, subdivisions, content_id, allowed, resolved, … | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:playtime UPDATE` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-playtime-add-add-md` | `PUT` | `/library/api/public/playtime/account/:accountId` | Library Service | Yes (`library:public:{accountId}:playtime UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |
| `epicgames-libraryservice-playtime-add-addbulk-md` | `PUT` | `/library/api/public/playtime/account/:accountId/bulk` | Library Service | Yes (`library:public:{accountId}:playtime UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `no perm needed` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-lightswitchservice-service-status-md` | `GET` | `/lightswitch/api/service/:serviceId/status` | Lightswitch Service | Yes (no perm needed) | JSON: serviceInstanceId, status, message, maintenanceUri, overrideCatalogIds, allowedActions, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-lightswitchservice-service-statusbulk-md` | `GET` | `/lightswitch/api/service/bulk/status` | Lightswitch Service | Yes (no perm needed) | JSON: [] serviceInstanceId, [] status, [] message, [] maintenanceUri, [] overrideCatalogIds, [] allowedActions, … | The page lists this permission. The service checks it on the access token. |

## Scope `pops:playerpage:{accountId} READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-popsservice-pages-getplayerpagebulk-md` | `POST` | `/page/v1` | Player Overview Page Service (pops) | Yes (`pops:playerpage:{accountId} READ`) | JSON: results | The page lists this permission. The service checks it on the access token. |
| `epicgames-popsservice-pages-getplayerpage-md` | `GET` | `/page/v1/:pagePlayerId` | Player Overview Page Service (pops) | Yes (`pops:playerpage:{accountId} READ`) | JSON: isFollowed, isSubscribed, subscriptions, displayName, surfaceName, bio, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:grant DELETE` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-grants-deletegrants-md` | `DELETE` | `/api/v1/namespace/:namespaceId/grants/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:grant DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-grants-deleteaccountgrants-md` | `DELETE` | `/api/v1/namespace/:namespaceId/grants/world/:worldId/account/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:grant DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:grant READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-grants-grantslist-md` | `GET` | `/api/v1/namespace/:namespaceId/grants/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:grant READ`) | JSON: [] namespaceId, [] worldId, [] accountId, [] roleId, [] type, [] grantedBy, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-grants-accountgrants-md` | `GET` | `/api/v1/namespace/:namespaceId/grants/world/:worldId/account/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:grant READ`) | JSON: [] namespaceId, [] worldId, [] accountId, [] roleId, [] type, [] grantedBy, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:world UPDATE` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-updateworld-md` | `PUT` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:world UPDATE`) | JSON: namespaceId, worldId, ownerAccountId, version, currentVersion, name, … | The page lists this permission. The service checks it on the access token. |
| `epicgames-waspservice-worlds-world-deletependingaction-md` | `DELETE` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/pendingActions/action/:actionId` | Wasp Service | Yes (`wasp:{namespaceId}:world UPDATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:profile:{accountId}:commands READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-searchfriends-md` | `GET` | `/wex/api/game/v2/friends/:accountId/search` | Wex Service | Yes (`wexp:profile:{accountId}:commands READ`) | JSON: [] accountId, [] snapshot | The page lists this permission. The service checks it on the access token. |
| `epicgames-wexservice-game-itemranking-md` | `GET` | `/wex/api/game/v2/item_ratings/:accountId/:templateId` | Wex Service | Yes (`wexp:profile:{accountId}:commands READ`) | JSON: myRating, overallRatings | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:storefront READ` — 2 endpoints
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-catalog-storefront-md` | `GET` | `/wex/api/storefront/v2/catalog` | Wex Service | Yes (`wexp:storefront READ`) | JSON: refreshIntervalHrs, dailyPurchaseHrs, expiration, storefronts | The page lists this permission. The service checks it on the access token. |
| `epicgames-wexservice-game-catalog-keychain-md` | `GET` | `/wex/api/storefront/v2/keychain` | Wex Service | Yes (`wexp:storefront READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |

## Auth state documented as unknown — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-web-id-validatestate-md` | `GET` | `/id/api/state/:state` | Web - Id | Unknown | JSON: isPopup, isWeb, oauthRedirectUrl, ip, origin, id, … | The page records the auth state as unknown. It is counted as login-required to stay on the safe side. |

## Scope `Fortnite Account Auth` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-entitlementrequestaccess-md` | `POST` | `/fortnite/api/storeaccess/v1/request_access/:accountId` | FN Service (Fortnite MCP) | Yes (Fortnite Account Auth) | JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `In Body, not in the Authorization Header` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-epicid-authentication-tokeninfo-md` | `POST` | `/account/api/epicid/v1/oauth/tokenInfo` | Account Service | Yes (In Body, not in the Authorization Header) | JSON: active, token_type, expires_in, expires_at, client_id, application_id | The page lists this permission. The service checks it on the access token. |

## Scope `MagpieService` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-eos-services-magpie-inventory-md` | `GET` | `/api/magpie/v2/deployment/:deploymentId/domain/:domain/account/:accountId/workspace/:workspace/linkMode/:linkMode/inventory` | FN Service (Fortnite MCP) | Yes ([EOS Connect Token](../README.md), `MagpieService` Client Feature) | JSON: accountId, deploymentId, domain, inventory, linkMode, workspace | The page lists this permission. The service checks it on the access token. |

## Scope `No Permission required` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-lookup-accountids-md` | `GET` | `/account/api/public/account` | Account Service | Yes (No Permission required) | JSON: [] id, [] displayName, [] externalAuths | The page lists this permission. The service checks it on the access token. |

## Scope `QuestService Client Feature` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-eos-services-quests-quests-md` | `GET` | `/api/quest/v3/:deploymentId/progress/account/:accountId` | FN Service (Fortnite MCP) | Yes (`QuestService Client Feature`) | JSON: questProgress, tokens, accountXp | The page lists this permission. The service checks it on the access token. |

## Scope `User Auth for FN` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-catalog-gifteligibility-md` | `GET` | `/fortnite/api/storefront/v2/gift/check_eligibility/recipient/:friendId/offer/:offerId` | FN Service (Fortnite MCP) | Yes (User Auth for FN) | JSON: price, items | The page lists this permission. The service checks it on the access token. |

## Scope `User access token / No special Perm` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-extractablerelicscatalog-md` | `GET` | `/fortnite/api/game/v2/extractablerelics/:moduleId/:version/getBackendCatalog/` | FN Service (Fortnite MCP) | Yes (User access token / No special Perm) | JSON: PeelyBones_Variant_A, TreasureChest_Variant_A | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:email:sendConfirmation CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-email-md` | `GET` | `/account/api/accounts/:accountId/email` | Account Service | Yes (`account:accounts:email:sendConfirmation CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:password:sendResetCode CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-resetpassword-md` | `POST` | `/account/api/accounts/:accountId/resetPassword` | Account Service | Yes (`account:accounts:password:sendResetCode CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:{accountId}:metadata READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-metadata-getmetadata-md` | `GET` | `/account/api/accounts/:accountId/metadata` | Account Service | Yes (`account:accounts:{accountId}:metadata READ`) | JSON: FGOnboarded | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:{accountId}:metadata:{key} CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-metadata-setmetadatakey-md` | `POST` | `/account/api/accounts/:accountId/metadata` | Account Service | Yes (`account:accounts:{accountId}:metadata:{key} CREATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:{accountId}:metadata:{key} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-metadata-deletemetadatakey-md` | `DELETE` | `/account/api/accounts/:accountId/metadata/:key` | Account Service | Yes (`account:accounts:{accountId}:metadata:{key} DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `account:accounts:{accountId}:metadata:{key} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-metadata-getmetadatakey-md` | `GET` | `/account/api/accounts/:accountId/metadata/:key` | Account Service | Yes (`account:accounts:{accountId}:metadata:{key} READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |

## Scope `account:oauth:continuationToken READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-authentication-continuationtoken-info-md` | `GET` | `/account/api/oauth/continuationToken/:continuationToken` | Account Service | Yes (`account:oauth:continuationToken READ`) | JSON: tokenId, shortTokenId, clientId, accountId, scopes, correctiveAction, … | The page lists this permission. The service checks it on the access token. |

## Scope `account:oauth:exchangeTokenCode CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-authentication-exchangecode-create-md` | `GET` | `/account/api/oauth/exchange` | Account Service | Yes (`account:oauth:exchangeTokenCode CREATE`) | JSON: expiresInSeconds, code, creatingClientId, consumingClientId | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-createaccount-md` | `POST` | `/account/api/public/account` | Account Service | Yes (`account:public:account CREATE`) | JSON: accountInfo, oauthSession, internalAuthKey, deviceAuth | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:deviceAuths CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-deviceauth-create-md` | `POST` | `/account/api/public/account/:accountId/deviceAuth` | Account Service | Yes (`account:public:account:deviceAuths CREATE`) | JSON: deviceId, accountId, secret, userAgent, created | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:deviceAuths DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-deviceauth-delete-md` | `DELETE` | `/account/api/public/account/:accountId/deviceAuth/:deviceId` | Account Service | Yes (`account:public:account:deviceAuths DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:displayName:resetViaCode CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-resetdisplayname-md` | `POST` | `/account/api/public/account/:accountId/resetDisplayName` | Account Service | Yes (`account:public:account:displayName:resetViaCode CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:email READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-emails-md` | `GET` | `/account/api/public/account/:accountId/email` | Account Service | Yes (`account:public:account:email READ`) | JSON: accountId, emails, lastEmailUpdate, canUpdateEmail | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:externalAuths CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-externalauth-create-md` | `POST` | `/account/api/public/account/:accountId/externalAuths` | Account Service | Yes (`account:public:account:externalAuths CREATE`) | JSON: accountId, type, externalAuthId, externalAuthIdType, externalDisplayName, authIds, … | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:externalAuths DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-externalauth-delete-md` | `DELETE` | `/account/api/public/account/:accountId/externalAuths/:externalAuthType` | Account Service | Yes (`account:public:account:externalAuths DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:linkedIdentity CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-linkidentity-md` | `POST` | `/account/api/public/account/:accountId/linkIdentity` | Account Service | Yes (`account:public:account:linkedIdentity CREATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:lookup:email READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-lookup-email-md` | `GET` | `/account/api/public/account/email/:email` | Account Service | Yes (~~`account:public:account:byEmail`~~ `account:public:account:lookup:email READ`) | JSON: id, displayName, externalAuths | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:lookup:externalId READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-lookup-external-ids-md` | `POST` | `/account/api/public/account/lookup/externalId` | Account Service | Yes (`account:public:account:lookup:externalId READ`) | JSON: lp1_e7b6e8e2e07fab26 | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:sensitive UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-updateaccount-md` | `PUT` | `/account/api/public/account/:accountId` | Account Service | Yes (`account:public:account UPDATE`, some need `account:public:account:sensitive UPDATE`) | JSON: accountInfo | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:singleUsePassword CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-singleusepassword-md` | `POST` | `/account/api/public/account/:email/sendSingleUsePassword` | Account Service | Yes (`account:public:account:singleUsePassword CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:account:validateCreds READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-account-validatecredentials-md` | `POST` | `/account/api/public/account/:accountId/validateCreds` | Account Service | Yes (`account:public:account:validateCreds READ`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `account:public:guardians READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-accountservice-guardians-challenges-latestchallenge-md` | `GET` | `/account/api/public/guardians/challenges` | Account Service | Yes (`account:public:guardians READ`) | JSON: id, guardianEmail, createdAt, lastNotification, completed, errorCode, … | The page lists this permission. The service checks it on the access token. |

## Scope `blockList:{accountId} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-old-blocklist-clear-md` | `DELETE` | `/friends/api/public/blocklist/:accountId` | Friends Service | Yes (`blockList:{accountId} DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `buildinfo:buildmanifest:app:EpicGamesLauncher:build:{version}:status READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-launcher-checkversion-md` | `GET` | `/launcher/api/public/assets/info/launcher/:version` | Launcher Service | Yes (`buildinfo:buildmanifest:app:EpicGamesLauncher:build:{version}:status READ`) | JSON: status | The page lists this permission. The service checks it on the access token. |

## Scope `clientVersion` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-v2-launcher-getlauncherassets-md` | `GET` | `/launcher/api/public/assets/v2/platform/:platform/launcher/version` | Launcher Service | Yes (`buildinfo:buildmanifest:app:EpicGamesLauncher:build:{version}:status READ` if using `clientVersion`, else None) | JSON: elements, buildStatuses | The page lists this permission. The service checks it on the access token. |

## Scope `dad:{gameId}:assets:updateCheck READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-dataassetdirectoryservice-assets-md` | `POST` | `/api/v1/assets/:gameId/:branch/:changelist` | Data Asset Directory Service | Yes (`dad:{gameId}:assets:updateCheck READ`) | JSON: FortCreativeDiscoverySurface | The page lists this permission. The service checks it on the access token. |

## Scope `delivery:public:downloadurls:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-artifactdeliveryservice-downloadurls-md` | `POST` | `/artifact-delivery/api/public/v1/delivery/account/:accountId/downloadurls` | Artifact Delivery Service | Yes (`delivery:public:downloadurls:{accountId} READ`) | JSON: 4F2230B528691E80_55B266154D97BA6252E59B88E70EED90 | The page lists this permission. The service checks it on the access token. |

## Scope `delivery:public:patch:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-artifactdeliveryservice-patch-md` | `POST` | `/artifact-delivery/api/public/v1/delivery/account/:accountId/patch` | Artifact Delivery Service | Yes (`delivery:public:patch:{accountId} READ`) | JSON: artifactId, binaryVersion, distributionPoints | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:surface:config READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-discovery-v2-config-md` | `GET` | `/api/v2/discovery/surface/:surfaceName/config` | FN - Discovery Service | Yes (`discovery:surface:config READ`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:creator:page READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-creator-page-md` | `GET` | `/api/v1/creator/page/:creatorAccountId` | FN - Discovery Service | Yes (`discovery:{accountId}:creator:page READ` - Your Account Id) | JSON: creatorId, links, hasMore | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:favorite CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-favorites-add-md` | `POST` | `/api/v1/links/favorites/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:favorite CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:favorite DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-favorites-remove-md` | `DELETE` | `/api/v1/links/favorites/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:favorite DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:history CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-history-add-md` | `POST` | `/api/v1/links/history/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:history CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:history DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-history-remove-md` | `DELETE` | `/api/v1/links/history/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:history DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:history READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-history-list-md` | `GET` | `/api/v1/links/history/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:links:history READ`) | JSON: results, hasMore | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:lock-management DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-lock-management-unlocklegacy-md` | `DELETE` | `/api/v1/links/legacy-unlock/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:links:lock-management DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:lock-management UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-lock-management-unlocklink-md` | `PUT` | `/api/v1/links/unlock/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:lock-management UPDATE`) | JSON: errorCode, errorMessage | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:queue CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-queue-add-md` | `POST` | `/api/v1/links/queue/:accountId/:linkCode` | FN - Discovery Service | Yes (`discovery:{accountId}:links:queue CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `discovery:{accountId}:links:queue READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-links-queue-list-md` | `GET` | `/api/v1/links/queue/:accountId` | FN - Discovery Service | Yes (`discovery:{accountId}:links:queue READ`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `entitlement:account:{accountId}:entitlements READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-entitlementservice-entitlements-md` | `GET` | `/entitlement/api/account/:accountId/entitlements` | Entitlement Service | Yes (`entitlement:account:{accountId}:entitlements READ`) | JSON: [] id, [] entitlementName, [] namespace, [] catalogItemId, [] store, [] accountId, … | The page lists this permission. The service checks it on the access token. |

## Scope `epic-settings:public:games:{game} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-kws-settings-definitions-md` | `GET` | `/v1/epic-settings/public/users/:accountId/values` | KWS | Yes (`epic-settings:public:games:{game} READ`) | JSON: response, meta | The page lists this permission. The service checks it on the access token. |

## Scope `epic-settings:public:games:{game} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-kws-settings-update-md` | `PATCH` | `/v1/epic-settings/public/users/:accountId/values` | KWS | Yes (`epic-settings:public:games:{game} UPDATE`) | JSON: response, meta | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:calendar READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-calendar-md` | `GET` | `/fortnite/api/calendar/v1/timeline` | FN Service (Fortnite MCP) | Yes (`fortnite:calendar READ`) | JSON: channels, cacheIntervalMins, currentTime | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:system CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-system-createfile-md` | `POST` | `/fortnite/api/cloudstorage/system` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system CREATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:system:{uniqueFilename} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-system-file-delete-md` | `DELETE` | `/fortnite/api/cloudstorage/system/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system:{uniqueFilename} DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:system:{uniqueFilename} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-system-file-update-md` | `PUT` | `/fortnite/api/cloudstorage/system/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:system:{uniqueFilename} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:config READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-config-md` | `GET` | `/fortnite/api/cloudstorage/user/config` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:config READ`) | JSON: lastUpdated, disableV2, isAuthenticated, enumerateFilesPath, enableMigration, enableWrites, … | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId}:{filename} CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-createfile-md` | `POST` | `/fortnite/api/cloudstorage/user/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{filename} CREATE`) | JSON: errorCode, errorMessage, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId}:{uniqueFilename} CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-file-links-md` | `GET` | `/fortnite/api/cloudstorage/user/:accountId/:uniqueFilename/links` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{uniqueFilename} CREATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId}:{uniqueFilename} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-file-delete-md` | `DELETE` | `/fortnite/api/cloudstorage/user/:accountId/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{uniqueFilename} DELETE`) | Status 200 (but no content) | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:cloudstorage:user:{accountId}:{uniqueFilename} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-cloudstorage-user-file-content-md` | `GET` | `/fortnite/api/cloudstorage/user/:accountId/:uniqueFilename` | FN Service (Fortnite MCP) | Yes (`fortnite:cloudstorage:user:{accountId}:{uniqueFilename} READ`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:discovery:fortnite READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-creative-discoveryaccesstoken-md` | `GET` | `/fortnite/api/discovery/accessToken/:branch` | FN Service (Fortnite MCP) | Yes (`fortnite:discovery:fortnite READ`) | JSON: branchName, appId, token | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:fortnite_role:dedicated_server READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-discovery-service-discovery-hubportals-md` | `GET` | `/api/v1/discovery/hub/portals` | FN - Discovery Service | Yes (`fortnite:fortnite_role:dedicated_server READ`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:profile:{accountId}:commands UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-clientfeaturekeys-md` | `GET` | `/fortnite/api/game/v2/clientfeaturekeys/:accountId` | FN Service (Fortnite MCP) | Yes (`fortnite:profile:{accountId}:commands UPDATE`) | JSON: errorCode, errorMessage, messageVars, numericErrorCode, originatingService, intent | The page lists this permission. The service checks it on the access token. |

## Scope `fortnite:profile:{accountId}:friendcodes ALL` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-game-savetheworld-friendcodes-md` | `GET` | `/fortnite/api/game/v2/friendcodes/:accountId/:codeType` | FN Service (Fortnite MCP) | Yes (`fortnite:profile:{accountId}:friendcodes ALL`) | JSON: [] codeId, [] codeType, [] dateCreated | The page lists this permission. The service checks it on the access token. |

## Scope `friends:{accountId}:relations READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-friendsservice-friends-relations-md` | `GET` | `/friends/api/v1/:accountId/relations` | Friends Service | Yes (`friends:{accountId}:relations READ`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `interactions:{namespace}:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-interactionsservice-interactions-aggregated-md` | `GET` | `/api/v2/interactions/aggregated/:namespace/:accountId` | Interactions Service | Yes (`interactions:{namespace}:{accountId} READ`) | JSON: aggregatedInteractions | The page lists this permission. The service checks it on the access token. |

## Scope `inventories:readPlayerInventoryForLocalUser` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-fn-service-eos-services-inventory-playerinventory-md` | `GET` | `/api/inventory/v3/:deploymentId/players/:productUserId/:inventoryName` | FN Service (Fortnite MCP) | Yes (`inventories:readPlayerInventoryForLocalUser`) | JSON: binary, inventory, continuationToken | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:cloudstorage:system CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-cloudstorage-system-createfile-md` | `POST` | `/launcher/api/cloudstorage/system` | Launcher Service | Yes (`launcher:cloudstorage:system CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:cloudstorage:system READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-cloudstorage-system-list-md` | `GET` | `/launcher/api/cloudstorage/system` | Launcher Service | Yes (`launcher:cloudstorage:system READ`) | JSON: [] uniqueFilename, [] filename, [] hash, [] hash256, [] length, [] contentType, … | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:cloudstorage:system:{uniqueFilename} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-cloudstorage-system-file-delete-md` | `DELETE` | `/launcher/api/cloudstorage/system/:uniqueFilename` | Launcher Service | Yes (`launcher:cloudstorage:system:{uniqueFilename} DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:cloudstorage:system:{uniqueFilename} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-cloudstorage-system-file-content-md` | `GET` | `/launcher/api/cloudstorage/system/:uniqueFilename` | Launcher Service | Yes (`launcher:cloudstorage:system:{uniqueFilename} READ`) | JSON: DataType, Builds, Data | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:cloudstorage:system:{uniqueFilename} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-cloudstorage-system-file-update-md` | `PUT` | `/launcher/api/cloudstorage/system/:uniqueFilename` | Launcher Service | Yes (`launcher:cloudstorage:system:{uniqueFilename} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:download:android:metadata:bulk READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-android-getmetadatabulk-md` | `POST` | `/launcher/api/public/android/v1/metadata/bulk` | Launcher Service | Yes (`launcher:download:android:metadata:bulk READ`) | JSON: results | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:download:app:{appName} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-v2-ticket-getticket-md` | `POST` | `/launcher/api/public/assets/v2/by-ticket/app/:appName` | Launcher Service | Yes (`launcher:download:app:{appName} READ`) | JSON: elements | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:download:label:{label}:app:{appName}:ticket CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-v2-ticket-createticket-md` | `POST` | `/launcher/api/public/assets/v2/ticket` | Launcher Service | Yes (`launcher:download:label:{label}:app:{appName}:ticket CREATE`) | JSON: signedTicket, expiresAt | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:download:{label} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-assets-getentitledbuilds-md` | `GET` | `/launcher/api/public/assets/:platform` | Launcher Service | Yes (`launcher:download:{label} READ`) | JSON: [] appName, [] labelName, [] buildVersion, [] catalogItemId, [] namespace, [] metadata, … | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:library:items READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-library-items-md` | `GET` | `/launcher/api/public/library/items` | Launcher Service | Yes (`launcher:library:items READ`) | JSON: records, responseMetadata | The page lists this permission. The service checks it on the access token. |

## Scope `launcher:purchase:offers READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-purchase-checkoffers-md` | `POST` | `/launcher/api/public/purchase/offers/bulk` | Launcher Service | Yes (~~`purchase:offers READ`~~ `launcher:purchase:offers READ`) | JSON: fn:554f1353544248d8af51cc42df4f0a42 | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:items READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-libraryitems-md` | `GET` | `/library/api/public/items` | Library Service | Yes (`library:public:items READ`) | JSON: responseMetadata, records | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:stateToken:status READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-statetoken-md` | `GET` | `/library/api/public/stateToken/:stateToken/status` | Library Service | Yes (`library:public:stateToken:status READ`) | JSON: valid | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-create-md` | `POST` | `/library/api/public/collection/account/:accountId` | Library Service | Yes (`library:public:{accountId}:collection CREATE`) | JSON: collectionId, name, libraryItemContentVersion | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-delete-md` | `DELETE` | `/library/api/public/collection/:collectionId/account/:accountId` | Library Service | Yes (`library:public:{accountId}:collection DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-list-md` | `GET` | `/library/api/public/collection/account/:accountId` | Library Service | Yes (`library:public:{accountId}:collection READ`) | JSON: collections | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-update-md` | `PUT` | `/library/api/public/collection/account/:accountId` | Library Service | Yes (`library:public:{accountId}:collection UPDATE`) | JSON: collectionId, name, libraryItemContentVersion | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection:item CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-items-additem-md` | `POST` | `/library/api/public/collection/:collectionId/item/account/:accountId/sandbox/:sandboxId/catalog/:catalogId/artifact/:artifactId` | Library Service | Yes (`library:public:{accountId}:collection:item CREATE`) | JSON: collectionId, name, libraryItemContentVersion | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection:item DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-items-removeitem-md` | `DELETE` | `/library/api/public/collection/:collectionId/item/account/:accountId/sandbox/:sandboxId/catalog/:catalogId/artifact/:artifactId` | Library Service | Yes (`library:public:{accountId}:collection:item DELETE`) | JSON: collectionId, name, libraryItemContentVersion | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:collection:item READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-collection-items-list-md` | `GET` | `/library/api/public/collection/:collectionId/item/account/:accountId` | Library Service | Yes (`library:public:{accountId}:collection:item READ`) | JSON: responseMetadata, records | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:playtime READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-playtime-info-artifact-md` | `GET` | `/library/api/public/playtime/account/:accountId/artifact/:artifactId` | Library Service | Yes (`library:public:{accountId}:playtime READ`) | JSON: accountId, artifactId, totalTime | The page lists this permission. The service checks it on the access token. |

## Scope `library:public:{accountId}:playtime:all READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-libraryservice-playtime-info-all-md` | `GET` | `/library/api/public/playtime/account/:accountId/all` | Library Service | Yes (`library:public:{accountId}:playtime:all READ`) | JSON: [] accountId, [] artifactId, [] totalTime | The page lists this permission. The service checks it on the access token. |

## Scope `links:{namespace}:privileged_only CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-linksservice-user-createmnemonicbulk-md` | `POST` | `/links/api/:namespace/author/:accountId/bulk` | Links Service | Yes (`links:{namespace}:privileged_only CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `links:{namespace}:{accountId} CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-linksservice-user-createmnemonic-md` | `POST` | `/links/api/:namespace/author/:accountId` | Links Service | Yes (`links:{namespace}:{accountId} CREATE`) | JSON: namespace, accountId, creatorName, mnemonic, linkType, metadata, … | The page lists this permission. The service checks it on the access token. |

## Scope `links:{namespace}:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-linksservice-user-mnemonics-md` | `GET` | `/links/api/:namespace/author/:accountId` | Links Service | Yes (`links:{namespace}:{accountId} READ`) | JSON: [] namespace, [] accountId, [] creatorName, [] mnemonic, [] linkType, [] metadata, … | The page lists this permission. The service checks it on the access token. |

## Scope `links:{namespace}:{accountId} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-linksservice-user-updatemnemonic-md` | `PUT` | `/links/api/:namespace/author/:accountId/:mnemonic/:version/activate` | Links Service | Yes (`links:{namespace}:{accountId} UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `payment:public:{accountId}:billingaccount:default READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-launcherservice-payment-defaultbillingaccount-md` | `GET` | `/launcher/api/public/payment/accounts/:accountId/billingaccounts/default` | Launcher Service | Yes (`payment:public:{accountId}:billingaccount:default READ`) | JSON: country, countrySource, currency | The page lists this permission. The service checks it on the access token. |

## Scope `persona:account:lookup READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-personaservice-account-accountlookup-md` | `GET` | `/persona/api/public/account/lookup` | Persona Service | Yes (`persona:account:lookup READ`) | JSON: id, displayName | The page lists this permission. The service checks it on the access token. |

## Scope `pops:follow:{accountId} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-popsservice-followers-unfollowplayerpage-md` | `DELETE` | `/followers/v1/:playerId` | Player Overview Page Service (pops) | Yes (`pops:follow:{accountId} DELETE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `pops:follow:{accountId} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-popsservice-followers-followplayerpage-md` | `PUT` | `/followers/v1/:playerId` | Player Overview Page Service (pops) | Yes (`pops:follow:{accountId} UPDATE`) | Status 204 | The page lists this permission. The service checks it on the access token. |

## Scope `pops:playerpage READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-popsservice-pages-checkhasplayerpage-md` | `GET` | `/page/v1/:pagePlayerId/check` | Player Overview Page Service (pops) | Yes (`pops:playerpage READ`) | JSON: hasPage | The page lists this permission. The service checks it on the access token. |

## Scope `presence:_:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-presenceservice-presence-getpresence-md` | `GET` | `/presence/api/v1/_/:accountId/presence` | Presence Service | Yes (`presence:_:{accountId} READ`) | JSON: [] circle, [] presences | The page lists this permission. The service checks it on the access token. |

## Scope `presence:{namespace}:{accountId} DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-presenceservice-presence-deletepresence-md` | `DELETE` | `/presence/api/v1/:namespace/:accountId/presence/:connectionId` | Presence Service | Yes (`presence:{namespace}:{accountId} DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `presence:{namespace}:{accountId} UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-presenceservice-presence-setpresence-md` | `PATCH` | `/presence/api/v1/:namespace/:accountId/presence/:connectionId` | Presence Service | Yes (`presence:{namespace}:{accountId} UPDATE`) | JSON: own | The page lists this permission. The service checks it on the access token. |

## Scope `presence:{namespace}:{accountId}:lastOnline READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-presenceservice-presence-lastonline-md` | `GET` | `/presence/api/v1/:namespace/:accountId/last-online` | Presence Service | Yes (`presence:{namespace}:{accountId}:lastOnline READ`) | JSON: 192b217e425b429f8b52c2004dbbaa85, 040fc7da57354ec4bd1e437ae6cc1d82 | The page lists this permission. The service checks it on the access token. |

## Scope `publickey:public CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-publickeyservice-publickey-register-md` | `POST` | `/publickey/v2/publickey/` | Public Key Service | Yes (`publickey:public CREATE`) | JSON: key, account_id, key_guid, kid, expiration, jwt, … | The page lists this permission. The service checks it on the access token. |

## Scope `reward:public:{accountId}:reward-accounts READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-egsplatformservice-account-wallet-md` | `GET` | `/api/v1/private/egs/account/wallet` | EGS Platform Service | Yes (apparently `reward:public:{accountId}:reward-accounts READ`) | JSON: errorMessage, __typename, coupons, epicRewards, wallet | The page lists this permission. The service checks it on the access token. |

## Scope `social:search:{accountId} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-usersearchservice-searchusers-md` | `GET` | `/api/v1/search/:accountId` | User Search Service | Yes (`social:search:{accountId} READ`) | JSON: [] accountId, [] matches, [] matchType, [] epicMutuals, [] sortPosition | The page lists this permission. The service checks it on the access token. |

## Scope `subscription:public:subscription-def READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-egsplatformservice-account-subscriptions-benefits-md` | `GET` | `/api/v1/private/egs/products/:productId/offers/:offerId/subscriptions/benefits` | EGS Platform Service | Yes (apparently `subscription:public:subscription-def READ`) | JSON: applicableBenefits, offerId, sandboxId | The page lists this permission. The service checks it on the access token. |

## Scope `subscription:public:{accountId}:claim-benefit CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-egsplatformservice-account-subscriptions-claimbenefits-md` | `POST` | `/api/v1/private/egs/account/subscriptions/claim-benefit` | EGS Platform Service | Yes (apparently `subscription:public:{accountId}:claim-benefit CREATE`) | JSON: errorMessage | The page lists this permission. The service checks it on the access token. |

## Scope `subscription:public:{accountId}:subscription READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-egsplatformservice-account-subscriptions-subscriptions-md` | `GET` | `/api/v1/private/egs/account/subscriptions` | EGS Platform Service | Yes (apparently `subscription:public:{accountId}:subscription READ`) | JSON: errorMessage, paging, subscriptions | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:grant CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-grants-creategrant-md` | `POST` | `/api/v1/namespace/:namespaceId/grants/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:grant CREATE`) | JSON: messageVars, errorMessage, errorCode, correlationId, numericErrorCode, responseStatus, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:invite CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-invites-createinvite-md` | `POST` | `/api/v1/namespace/:namespaceId/invites/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:invite CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:invite DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-invites-deleteinvite-md` | `DELETE` | `/api/v1/namespace/:namespaceId/invites/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:invite DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:invite READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-invites-inviteslist-md` | `GET` | `/api/v1/namespace/:namespaceId/invites/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:invite READ`) | JSON: messageVars, errorMessage, errorCode, correlationId, numericErrorCode, responseStatus, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:session DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-session-remove-md` | `PUT` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/session/remove` | Wasp Service | Yes (`wasp:{namespaceId}:session DELETE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:session READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-session-sessioninfo-md` | `GET` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/session` | Wasp Service | Yes (`wasp:{namespaceId}:session READ`) | JSON: namespaceId, worldId, owningSessionId, sessionKey, currentPlayers, sessionCreatedAt, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:session UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-session-heartbeat-md` | `PUT` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId/session/heartbeat` | Wasp Service | Yes (`wasp:{namespaceId}:session UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:world CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-createworld-md` | `POST` | `/api/v1/namespace/:namespaceId/worlds/account/:accountId` | Wasp Service | Yes (`wasp:{namespaceId}:world CREATE`) | JSON: namespaceId, worldId, ownerAccountId, version, currentVersion, name, … | The page lists this permission. The service checks it on the access token. |

## Scope `wasp:{namespaceId}:world DELETE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-waspservice-worlds-world-deleteworld-md` | `DELETE` | `/api/v1/namespace/:namespaceId/worlds/world/:worldId` | Wasp Service | Yes (`wasp:{namespaceId}:world DELETE`) | Status 204; JSON: messageVars, errorMessage, errorCode, correlationId, numericErrorCode, responseStatus, … | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:calendar READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-calendar-md` | `GET` | `/wex/api/calendar/v1/timeline` | Wex Service | Yes (`wexp:calendar READ`) | JSON: channels, cacheIntervalMins, currentTime | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:cloudstorage:system READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-cloudstorage-system-list-md` | `GET` | `/wex/api/cloudstorage/system` | Wex Service | Yes (`wexp:cloudstorage:system READ`) | JSON: [] uniqueFilename, [] filename, [] hash, [] hash256, [] length, [] contentType, … | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:cloudstorage:system:{uniqueFilename} READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-cloudstorage-system-file-content-md` | `GET` | `/wex/api/cloudstorage/system/:uniqueFilename` | Wex Service | Yes (`wexp:cloudstorage:system:{uniqueFilename} READ`) | Status only (no status text recorded) | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:profile:{accountId}:receipts READ` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-game-catalog-receipts-md` | `GET` | `/wex/api/receipts/v1/account/:accountId/receipts` | Wex Service | Yes (`wexp:profile:{accountId}:receipts READ`) | JSON: [] appStore, [] appStoreId, [] receiptId, [] receiptInfo | The page lists this permission. The service checks it on the access token. |

## Scope `wexp:push:devices:{accountId} CREATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-wexservice-push-register-md` | `POST` | `/wex/api/push/:accountId/register` | Wex Service | Yes (`wexp:push:devices:{accountId} CREATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Scope `{gameId}:matchmaking:session UPDATE` — 1 endpoint
| id | method | path | service | auth as documented | what it returns | why a login is needed |
|---|---|---|---|---|---|---|
| `epicgames-eventsservice-events-history-createeventwindowsession-md` | `POST` | `/api/v1/events/:gameId/:eventId/:eventWindowId/history` | Events Service | Yes (`{gameId}:matchmaking:session UPDATE`) | Not documented | The page lists this permission. The service checks it on the access token. |

## Entries with no login
396 entries document `Auth Required: No`. They are not in the groups above and they carry `authRequired: false` in the JSON. Examples: public website pages, store content, hotconfig, public keys, the PlayStation Store page.
