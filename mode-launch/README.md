# mode-launch: say a mode, get that mode next launch

This folder is a small spoken mode control for a blind Fortnite player on Xbox.
He cannot use the lobby menu, so this tool sets the link that Fortnite opens
from. He says a mode name, and the tool tells Epic's launch service to open
that mode next time the game starts.

It is plain Python with no extra packages.

**It changes one thing:** the launch link. It does not change settings,
friends, parties, the item shop or anything else. It reads the launch record,
checks the link with the Links service, pushes one code, and reads the record
back.

## What it needs

* Python 3.9 or newer.
* His Epic account, signed in once.

The sign-in uses the Fortnite client that this repository already uses: client
id `ec684b8c687f479fadea3cb2ad83f5c6`, `token_type` `eg1`. The client secret is
Epic's public Fortnite secret and is already published in
`FortniteCloudSettingsSync.py`. Set `EPIC_CLIENT_SECRET` to use a different
client.

## Set up once

```bash
cd mode-launch
python3 -m modelaunch.main login
```

That prints one Epic address. Open it, sign in to Epic, copy the code that Epic
shows, then run:

```bash
python3 -m modelaunch.main login --code THE-CODE
```

A short alias makes the commands match the words he says:

```bash
alias mode='python3 -m modelaunch.main'
```

The tool saves one session file at `.session/session.json`, readable by the
owner only (mode 600). The session file is git-ignored. It holds the refresh
token and the access token. The tool never prints a token, and any token-shaped
text in an error message becomes `[redacted]`.

## The commands

| command | what it does | one example of what it says |
| --- | --- | --- |
| `mode list` | says every mode it can set, one per line | "Mash Squads Legacy is unverified, because we have not run it yet." |
| `mode set zero build solo` | sets Zero Build solo for the next launch | "Fortnite will open in Zero Build solo next time you launch it." |
| `mode live zero build solo` | changes the lobby now, solo only | "Fortnite is now on Zero Build solo." |
| `mode status` | says what is set now | "Nothing is set, so Fortnite will open the usual way." |
| `mode clear` | goes back to plain Battle Royale | "Plain Battle Royale is set, so Fortnite will open in plain Battle Royale next time you launch it." |

Every command prints one clear spoken sentence, or one per mode for `list`.
Every sentence is under 25 words.

`mode list` reads the local `modes.json`, so it needs no sign-in and no
network. It also works while Fortnite is running and the tokens are dead.

A name can be a full mode name or an alias: `zero build`, `br`, `hype`,
`respawn alt`. The exact link code works too. Names are not case sensitive.

## `mode live`: change the lobby now

`mode set` changes the next launch. `mode live` changes the lobby that is open
now. It works in a solo party only.

It refuses before it writes anything when:

* the party has more than one member:
  `You are not alone in your party, so I will not do this.`
  A removal would drop you from a friend's party.
* the party is in a match or in matchmaking, when the party object shows it.

It never deletes the party. It removes only his own membership, once.

The order is: member meta, party meta with his exact config, one removal. Then
it polls the party until the client comes back.

The client writes its own member meta when it rejoins. It keeps our link only
when our timestamp is **one second ahead** of the timestamp the client wrote.
So `mode live` reads the client's timestamp, writes ours one second later, and
polls again. It tries three times at most, then it says plainly that the client
took its own value back:

> Fortnite took its own mode back after three tries. That did not work; your lobby kept its own mode.

Every timestamp and every attempt goes to `.session/live.log` (or
`MODE_LAUNCH_LOG`), so the race can be read afterwards. A timestamp is written
both as ISO text and as milliseconds. The file never holds a token.

The mode name is resolved by the same code as `mode set`. A raw playlist code
works too. The live switch writes the `island` link of a mode, because that is
the link the lobby holds. When a mode has no `island`, its `code` is used;
Zero Build solo uses `playlist_nobuildbr_solo` for live and
`playlist_blastberrynobuildsolo` for the next launch.

The party routes are:

* `GET /party/api/v1/Fortnite/user/{accountId}`: the parties for this account.
* `PATCH /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}/meta`:
the member meta, with `Default:MatchmakingInfo_j`.
* `PATCH /party/api/v1/Fortnite/parties/{partyId}`: the party meta with his
  exact `config` and `Default:PartyMatchmakingInfo_j`.
* `DELETE /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}`: his
  own membership, once.

## The exact routes

All four use his bearer token. Three are reads; one is the only write.

1. **Sign in.** `POST https://account-public-service-prod.ol.epicgames.com/account/api/oauth/token`
   with `grant_type=authorization_code` (or `refresh_token`), `token_type=eg1`.

2. **Check the link.** `GET https://links-public-service-live.ol.epicgames.com/links/api/fn/mnemonic/{linkCode}`
   The code must exist, and its `linkType` must be `BR:Playlist` or
   `valkyrie:application`. The tool reads `linkType` (or `type`), and it
   refuses anything else before it writes.

3. **Push the link.** `POST https://content-service.bfda.live.use1a.on.epicgames.com/api/content/v2/launch/link/{linkCode}`
   with the body `{}`. The reply says what happened:
   * `{"status":"queued"}`: Fortnite was not running. The link waits for the
     next launch.
   * `{"status":"notified"}`: Fortnite was running and was told now. The tool
     says "running" out loud, and never uses the "next launch" words.

4. **Read it back.** `GET https://content-service.bfda.live.use1a.on.epicgames.com/api/content/v2/launch-data`
   returns `{"$op":"LAUNCH_LINK_CODE","$ver":1,"linkCode":"..."}`, or an empty
   object when nothing is set. `mode set` and `mode clear` read this back after
   the push, and `mode status` reads it alone. If the code that comes back is
   not the one that was pushed, the tool says so, with the code Epic saved.

## Why a restart may be needed

The game reads the launch record when it starts. With `queued`, that is the
next start, so no restart is needed: he launches Fortnite and it opens in the
mode he set.

With `notified`, the game was already running. Epic told it to switch now. A
running client may take that link at once, or it may wait for the next match or
the next start. That is why the sentence for `notified` says "restart it if
that does not happen".

The tool cannot see the Xbox screen, so it cannot tell him the switch worked.
`mode status` shows what Epic holds, not what the screen shows.

## What is confirmed and what is not

Confirmed means the launch-link route accepted the code and changed the launch
record on 2026-12-10. The tests here also push every one of them to a fake
server.

| spoken name | link code | mark |
| --- | --- | --- |
| Zero Build solo | `playlist_blastberrynobuildsolo` | confirmed |
| plain Battle Royale | `experience_br` | confirmed |
| Hype Whale | `playlist_hypewhale` | confirmed |
| Mash Squads Legacy | `playlist_mash_squads_legacy` | unverified |
| Respawn Alt Mini Mobile | `playlist_respawn_alt_minimobile` | unverified |

Unverified means we have not run that code through the route yet. The tool
still checks the code with the Links service on every set, and it says
"unverified" out loud in `mode list` and in `mode set`.

The one thing nobody has watched yet: Fortnite opening in a mode after this
tool set it. The route answered, and the record changed, but the in-game result
is not seen. The owner must do the first live run. Until then, only the fake
server proves the code paths.

`modes.json` holds this list. Each entry has `name`, `code`, `status`
(`confirmed` or `unverified`), `aliases`, an optional `island` and a short
`note`. Add a mode by copying one entry. A name that is not in the file cannot
be set, so no guess reaches Epic.

## One worked example

He wants Zero Build solo. The game is closed.

```bash
$ python3 -m modelaunch.main set zero build solo
Fortnite will open in Zero Build solo next time you launch it.
```

What the tool did, in order:

1. It found `zero build solo` in `modes.json` and read the code
   `playlist_blastberrynobuildsolo`.
2. It asked the Links service about that code. The reply said `BR:Playlist`,
   which is allowed.
3. It pushed the code. The reply said `queued`.
4. It read the launch record back: `linkCode` was
   `playlist_blastberrynobuildsolo`, the code it pushed.
5. It said the sentence above.

He launches Fortnite, and it opens in Zero Build solo. To check later:

```bash
$ python3 -m modelaunch.main status
Zero Build solo is set for your next launch.
```

To go back to the normal game:

```bash
$ python3 -m modelaunch.main clear
Plain Battle Royale is set, so Fortnite will open in plain Battle Royale next time you launch it.
```

## When something goes wrong

* Every HTTP error says the exact code in plain words, for example "Epic said
  no with code 404 to this read." Nothing is written after an error: the tool
  checks the code first, and a failed check means nothing is pushed.
* A name that is not in `modes.json` says "There is no mode called that", and
  nothing is sent.
* A code the Links service rejects, or a code of the wrong type, says the code
  and the type, and nothing is set.
* A 401 says the sign-in has expired, and asks for `login` again. That is
  normal after a game launch, because Fortnite takes over the session.
* No output ever holds a token.

## Tests

```bash
bash run_tests.sh
```

That is one command. The suite uses a local fake server only. It covers:

* `list`: every line, the spoken count, and the word "unverified" for the two
  modes we have not run.
* `set`: the success path for a queued launch, the `notified` words when the
  game is running, an alias, an unverified mode, an unknown name, a code the
  Links service rejects with 404, and a code of the wrong type.
* `clear`: queued and notified, and the code it pushes.
* `status`: nothing set, a known mode, and a code that is not in the list.
* `live`: the success path in the three-write order, one removal only, a party
  of two refused with the exact sentence, matchmaking and a match in progress
  refused, a failed removal, a stale revision retried, one second ahead of the
  client's timestamp, three tries and then the plain "took its own mode back"
  sentence, no client timestamp, no rejoin, and no token in the race log.
* The session: mode 600, git-ignored, the `eg1` token request, one refresh,
  and no token in any output.
* A socket guard: it records every address the suite looks up, and it refuses
  any address that is not localhost. Two tests prove the guard works and that
  the rest of the suite never looked outside.

## Honest limits

* One write only. There is no code here that joins a mode, changes a setting,
  invites a friend or starts a match.
* The mode list is small. It holds only codes that the Links service knows and
  that someone wrote down. A new playlist needs a new entry, and a check with
  `mode set`.
* A playlist can be vaulted. The Links check then says no, with the exact code,
  and the mode stays unset.
* This was not run against Epic yet by this tool. The route answers were proven
  with another client on 2026-12-10.
