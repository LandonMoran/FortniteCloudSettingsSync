# discovery

Finds a Fortnite mode or island by name or code, and turns each result into one line that
TalkBack can read.

```kotlin
val search = ModeSearch(
    transport = UrlConnectionTransport(),
    accessToken = epicAccessToken,
    discoveryAccessToken = search.fetchDiscoveryAccessToken("++Fortnite+Release-37.00"),
    accountId = playerId,
)

search.modes()                 // the fixed table: Battle Royale, Zero Build, Reload, Blitz Royale
search.searchLocal("blitz")    // the same table, filtered by name, with no network
search.search("blitz royale")  // live results, each read through the links record
search.lookup("playlist_nobuildbr_solo")
```

Every call returns `ModeResult`, whose `speakable` property is the whole line, for example
`Blitz Royale, solo, 32 players, 4 thousand playing now`.

The endpoints, their scopes and their example replies are in
[`docs/DISCOVERY_SEARCH.md`](../../docs/DISCOVERY_SEARCH.md).

The discovery access token belongs to one game build, so fetch it with the branch the player
runs. The module sends it as `X-Epic-Access-Token` on the surface and link-entries calls only.

## Test

```
cd kotlin-core
gradle :discovery:test
```

The tests use a fake transport. They also assert the exact request string of the surface and
search calls against the reference calls in the doc.
