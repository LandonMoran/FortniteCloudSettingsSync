# `:presence` — how many players are left

This module reads Epic presence for one account and returns one number: the
players alive in the owner's own match. It is read-only. It never sends PATCH or
DELETE, never signs in as a second account, never sends a password, and never uses
its token for party, storefront or profile calls.

## Why the EOS token was removed

The token from `api.epicgames.dev` is never accepted by the presence service. That
service needs the root permission `presence:_:{accountId} READ`, and the game
clients do not hold it. They hold `presence:Fortnite:fn:batch`,
`presence:*:{accountId}:lastOnline` and subscriptions only, which is why every
earlier attempt got 403. The socket never delivered presence either, so that path
is deleted.

## The proven sequence

Proven live on his own account at 00:50 in a Reload Solo match, 2026-12-12:

```
GET https://account-public-service-prod.ol.epicgames.com/account/api/oauth/exchange
Authorization: Bearer <eg1 session token>
-> {"expiresInSeconds":299,"code":"<32 hex>","creatingClientId":"..."}

POST https://account-public-service-prod03.ol.epicgames.com/account/api/oauth/token
Authorization: basic <base64(c85f4c6238b04d3399bc0080e83b83fb:b774e207-6a46-4238-ae70-1dcd49b161d7)>
Content-Type: application/x-www-form-urlencoded

grant_type=exchange_code&exchange_code=<code>

-> {"access_token":"eg1~...","account_id":"...","expires_in":...}

GET https://presence-public-service-prod.ol.epicgames.com
    /presence/api/v1/_/{accountId}/presence?circle=self&circle=friends
Authorization: Bearer <new eg1 token>
-> 200
```

The client is `egs-desktop-mac`. The exchange code lives 299 seconds, so
`PresenceAuth` mints one right before the token call and never stores it. The
token is kept with its `expires_in` and renewed one minute early.

`token_type` is not needed; the proved call has two fields only.

## The answer

An array of circles. The app uses the `self` circle, its first `presences[]`
entry, then the `perNs[]` entry whose `ns` is
`62a9473a2dca46b29ccf17577fcf42d7`, then `props`:

* `Event_PlayersAlive` = `"s49"`, then `"s47"` in the same match;
* `RichPresence` = `sAthenaGameWithPlayers`, and `sAthenaLobby` when the match ends;
* `GamePlaylistName` = `sPlaylist_RopeSmileSolo`;
* `IsInZone` = `btrue` in the match, `bfalse` after it.

The first character of a prop is the type prefix: `s` text, `i` int, `b` bool,
`m` map. The prefix is stripped. A match count is a typed string, so `s49` gives
49.

The console client is the Xbox client, and it publishes `Event_PlayersAlive` with
`EOS_Platform` = `XBL`. So the prop is not PC-only.

`Event_PartySize`, `Event_PartyMaxSize` and `Event_PartiesAlive` are not read as
players left. Nothing falls back to a party size or a total player count.

## The check he can run

```
EPIC_SESSION_TOKEN='eg1~...' EPIC_ACCOUNT_ID='...' python3 kotlin-core/presence/tools/presence_probe.py
```

It prints only the granted `scope` line, then the presence JSON. Reasons go to
stderr, and the players-left count is repeated there for a quick read.

```
cd kotlin-core/presence/tools && python3 -m unittest
```

## Tests

```
gradle -p kotlin-core :presence:test
```

The request tests compare the exact bytes: the exchange URL and its one header,
the prod03 token URL with the `basic` credential and the two-field body in order,
and the presence URL with both circles. The payload tests cover the `s`/`i`/`b`/`m`
prefixes, a lobby record with no number, another game's namespace, and a friends
circle whose number must never be read.
