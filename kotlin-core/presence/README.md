# `:presence` — how many players are left

This module reads Epic presence for one account and returns one number: the
players alive in the owner's own match. It is a read-only module. It never sends
PATCH or DELETE, never signs in as a second account, and never sends a password.

## The proven part

Proven live on his own account, 2026-12-12:

```
GET https://account-public-service-prod.ol.epicgames.com/account/api/oauth/exchange
Authorization: Bearer <existing session token>
-> {"expiresInSeconds":299,"code":"<32 hex>"}

POST https://api.epicgames.dev/epic/oauth/v2/token
Authorization: Basic <base64(ec684b8c687f479fadea3cb2ad83f5c6:e1f31c211f28413186262d37a13fc84d)>
Content-Type: application/x-www-form-urlencoded

grant_type=exchange_code
&exchange_code=<code>
&deployment_id=62a9473a2dca46b29ccf17577fcf42d7
&token_type=epic_id
&scope=basic_profile+friends_list+presence

-> "scope":"basic_profile friends_list offline_access presence"
```

The `scope` field is the fix. Every earlier token in this app left it out, so Epic
granted `basic_profile` only, and presence was refused. `token_type=epic_id` is
part of the proven call too.

`EosPresenceAuth` keeps the token and its expiry, and mints a new one from the
session token when it is within one minute of expiry. A test pins the two request
shapes byte for byte (`src/test/resources/presence/*_request.txt`).

## The players-left prop

`Event_PlayersAlive` is the prop. Its value is an Epic typed string, so `s4` is
four players; `i4` and a plain `4` are read as well. `Event_PlayersAlive_s` is the
older name and is read too. Source: the documented presence record in
FortniteEndpointsDocumentation (`"Event_PlayersAlive":"s4"`), and the parsers in
fnbr.js and rebootpy, which strip the first character and read the rest.

**Not proven:** that an Xbox client sends this prop. The one recorded payload with
the prop has `EOS_Platform: "WIN"`. No source shows a console capture either way.
The app therefore shows nothing when the prop is absent, and never falls back to
`FortPartySize`, `Event_PartySize` or a total player count.

## The read path

Two attempts, in this order.

1. **REST, the documented route.**
   `GET https://presence-public-service-prod.ol.epicgames.com/presence/api/v1/_/{accountId}/presence?circle=self`
   with `Authorization: Bearer <EOS token>`. Its permission is
   `presence:_:{accountId} READ`, which an EOS deployment token may not hold, so a
   refusal here is expected.

2. **Epic Connect, the socket.**
   `wss://connect.epicgames.dev` with `Authorization: Bearer <EOS token>`,
   `Epic-Connect-Device-Id:` (empty) and `Epic-Connect-Protocol: stomp`. Then a
   STOMP CONNECT, then SUBSCRIBE to
   `62a9473a2dca46b29ccf17577fcf42d7/account/{accountId}`. A `presence.v1.UPDATE`
   message holds `payload.accountId` and `payload.perNs[]`; the entry whose `ns` is
   the deployment id holds `props.Event_PlayersAlive`.

**No EOS REST read path exists.** There is no `/presence/query`,
`/presence/self` or `/presence/subscriptions` route on `api.epicgames.dev`: his
probes got 405 `errors.com.epicgames.social.presence.method_not_allowed`, which
proves the namespace exists and those paths do not. `GET .../{deploymentId}/{accountId}/presence?circle=self`
gave 404 `errors.com.epicgames.social.presence.not_found` (numeric code 24002) for
him and six friends. The only documented reads on that host are the record write
(`PATCH`) and `last-online`. So the socket is the real route, and REST stays as one
cheap try in case the new scope makes it work.

**Unproven:** the exact STOMP CONNECT headers. He recorded CONNECT and SUBSCRIBE
but not the header lines, so the frames here are the smallest legal STOMP 1.2
request with no login or passcode. If Epic rejects them, that is the first thing to
change.

## The check he can run

```
EPIC_SESSION_TOKEN='eg1~...' EPIC_ACCOUNT_ID='...' python3 kotlin-core/presence/tools/presence_probe.py
```

It prints only the granted `scope` line, then the presence JSON. Reasons go to
stderr. 12 offline tests cover the form body, the handshake headers, the WebSocket
frames and the STOMP frames:

```
cd kotlin-core/presence/tools && python3 -m unittest
```

## Tests

```
gradle -p kotlin-core :presence:test
```
