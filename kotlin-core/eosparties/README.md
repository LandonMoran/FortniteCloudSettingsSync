# eosparties

Kotlin calls for the Epic party service: read a party, invite, join, ask to join,
accept an invite, decline, leave, kick and promote.

The port follows the owner's working app **FA11y**, `lib/utilities/epic_eos.py`
(<https://github.com/LandonMoran/FA11y>): the same routes, the same bodies, and
the same `404`/`409` handling. `docs/EOS_PARTIES.md` in the repository root has
every request written out, mark by mark.

## Use

```kotlin
// The party service accepts one token: an EAS token. EasToken gets it from the
// Epic `eg1` token in two calls, keeps it, and refreshes it before it expires.
val eas = EasToken(UrlConnectionTransport(), CLIENT_ID, CLIENT_SECRET, DEPLOYMENT_ID)

val api = EosPartyApi(
    transport = UrlConnectionTransport(),
    accessToken = { eas.validToken(session.epicAccessToken) },
    selfAccountId = session.accountId
)

val reads = FetchPartyState(api)
val state = reads.state()                        // 404 is "no party", not an error
state.invites.forEach { println(it.inviterName) }

InvitePartyMember(api).invite(friendAccountId)   // also accepts a join request
AcceptPartyInvite(api).accept(state.invites.first())
KickPartyMember(api).leave(state.party!!.id)
PromotePartyMember(api).promote(state.party!!.id, friendAccountId)
```

Every failure throws `PartyException`. Its `speakable` field is a short sentence
the UI can read out, and its `logLine` holds the HTTP status and the service
error code for the log.

## Rules kept from FA11y

- **Invite** is `POST /users/{friendId}/invites/{me}` with the body `{}`.
  `409` means an invite is already waiting: not a failure.
- **Join** sends my own running-game connection, the one whose meta `game` is
  `fn` or whose id carries `#sub-eas-`. That is what makes the open game follow.
- **Accepting an invite** reads the invited party (`404` = expired), takes my
  game connection from my party, leaves my old party, then joins.
- **Join request** is `POST /users/{friendId}/joinRequests/{me}` with `{}`.
  `409` is not a failure; `404` means that player is in no party to join.
- **Decline, leave and kick** treat `404` as "already gone": not a failure.

## Rules

- No tokens and no account ids in this module. The caller supplies both.
- One user agent for every Epic call the app makes, party and chat alike:
  `EpicUserAgent.VALUE`.
- `UrlConnectionTransport` is the only class that opens a socket. Tests use a
  fake transport and compare the exact method, URL, headers and body.
- The module has no dependency besides the Kotlin standard library.

## Tests

On a machine with a JDK:

```
gradle :kotlin-core:eosparties:test
```

Forty-two tests: the exact request for every call, the six-step accept flow, the
record parse, the `404`/`409` handling, the token steps and the error sentences.
They make no network calls.

## Status

Our own live calls prove the token (an EAS token answers `200`, an `eg1` token
`403`) and `GET /users/{accountId}` (`200`). Every other route is proven by the
FA11y code, not by a call of ours: with one account, the player-to-player calls
stay unexecuted. See `docs/EOS_PARTIES.md` section 6.
