# Presence fixtures

These files are record and replay fixtures for `:presence`.

* `*_request.txt` — the exact request shapes this module sends: the method, the
  URL, every header in order, and the form body. The tests build the request in
  code and compare it with the file byte for byte, so a change to a URL, a header
  name, the header order, the field order or the Basic credential fails a test.
* `exchange_reply.json` — the exchange code reply, with the `egs-desktop-mac`
  client id.
* `token_reply.json` — the token reply shape. The `scope` value is a placeholder:
  the live scope string of this grant was not recorded. The value that matters in
  the test is that the probe prints the reply's own `scope` field and nothing
  else.
* `presence_now.json` — the proven payload shape from a Reload Solo match at
  00:50: `circle=self`, `presences[0]`, the Fortnite `perNs` entry with
  `Event_PlayersAlive:"s49"`, `RichPresence:"sAthenaGameWithPlayers"`,
  `GamePlaylistName:"sPlaylist_RopeSmileSolo"`, `IsInZone:"btrue"` and
  `EOS_Platform:"XBL"`. It also holds a `friends` circle, so a test can prove the
  app never reads another player's number.
* `presence_not_found.json` — the 404 body the route gave before the correct
  client was used, with `numericErrorCode 24002`.

The account ids, tokens and exchange code in these files are fake. The payload
shape and the values in `presence_now.json` follow the recorded ones.
