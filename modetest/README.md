# modetest

One small, safe tool. It sets the party mode in his own member island selection,
once, and prints every step.

It does not fight the client, does not loop, and sends nothing unless you pass
`--live`.

## Known limit, proved live on 2026-12-11

The write lands and holds while the party is quiet, but his Xbox client does not
show it. On the next party-level change the client rewrites its own member record
from local memory, with an older timestamp, and the lobby keeps its own mode.
Both local `MatchmakingData1_j`/`MatchmakingData2_j` slots and the party keys
`Default:SelectedIsland_j` and `Default:PartyMatchmakingInfo_j` made no
difference. So this tool sets the stored value; it cannot move his screen. The
exact reads and timings are in `test/MODE_CHANNEL_RESULTS.md`.

## Why this shape

The research note on member selection says:

* the party mode is the member `Default:MatchmakingInfo_j` island selection with
  the largest `timestamp`;
* the timestamp is written by whoever writes the record;
* the game client compares member info by `matchmakingId`.

So a write that keeps the old `matchmakingId` and uses "now" can tie or lose.
This tool writes a fresh `matchmakingId` and a timestamp that is his own value
plus a lead, so the new value is clearly the newest one.

## What it changes

Only these fields, all inside **his own** member record:

| Field | New value |
| - | - |
| `MatchmakingInfo.islandSelection.island.LinkId` | `--link` |
| `MatchmakingSettingsV2.BuildMode` | `--build` |
| `MatchmakingSettingsV2.TeamSize` | `--team` |
| `MatchmakingSettingsV2.SquadFill` | `--fill` |
| `MatchmakingSettingsV2.Ranked` | `--ranked` |
| `MatchmakingSettingsV2.Region` | `--region` (default `NAE`) |
| `MatchmakingInfo.islandSelection.timestamp` | his value + `--lead` (default 5) |
| `MatchmakingInfo.islandSelection.matchmakingId` | fresh 32 hex, uppercase |

Everything else stays as it is: `readyStatus`, `result`, `bHasOwnerStartedMM`,
`bIsEligible`, `currentIsland`, `playlistVersion`, and any setting his record has
that is not on the list above.

A setting is written only if his record already has that key and the command
line gives a value. The tool never adds a key, and it never invents a region.
Settings are read from `MatchmakingSettingsV1` too, when a record has no V2.

## The session file

The tool reads the session of `mode-launch`, not `test/`:

```
mode-launch/.session/session.json
```

Set `MODE_LAUNCH_SESSION` to use a different file. This is the same file and the
same variable that `mode-launch/modelaunch/session.py` uses, so one sign-in
serves both tools.

A missing or expired session stops the tool before any request, and the message
names the login command below.

## Use

Log in first. Run this inside `mode-launch/`:

```bash
cd mode-launch
python3 -m modelaunch.main login --code CODE
```

With no `--code`, that command prints the Epic sign-in address, then the code
line. The session is saved in `mode-launch/.session/session.json`.

Dry run, the default, prints the exact bodies and sends nothing:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --fill Fill --ranked false
```

Live, one write with the default 5 second lead, then a read back:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --fill Fill --ranked false --live --lead 5
```

With the proven rejoin step:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --live --lead 5 --rejoin
```

`--rejoin` does the party `PATCH` with `Default:PartyMatchmakingInfo_j` and his
config, one `DELETE` of his own membership, then reads the party every 5 seconds
for up to 60 seconds until his member is back. It never deletes the party.

Other flags: `--build`, `--region` (default `NAE`), `--session-file`.

## The lead

`--lead` is the number of seconds added to his own timestamp. The default is
**5**.

5 is small on purpose. It is enough to beat the client's own "now", and small
enough that the value goes stale fast. A value that goes stale fast cannot get
stuck in the lobby or hold a party on a mode he no longer wants.

Use 5, 10 or 20. **20 is the safe maximum for a first run.** Do not start with a
large lead; a large lead keeps the value newest for longer, and then a test can
sit on a mode he did not mean to keep.

## The five steps

1. `GET /party/api/v1/Fortnite/user/{accountId}` and print the party id, the
   party revision, his member revision, his record at both levels, and every
   member's `timestamp` and `matchmakingId`, with the winning one marked.
2. Build the new value from his own record, changing only the fields above.
3. `PATCH .../parties/{partyId}/members/{accountId}/meta` with
   `{"delete": [], "revision": N, "update": {"Default:MatchmakingInfo_j": "<string>"}}`.
   On a stale revision (error 51018) it takes the server's number and retries
   once.
4. `GET` again and print the read back, saying plainly whether the link, the
   `matchmakingId` and the timestamp were kept.
5. `--rejoin` only: the party write, one member removal, then the poll.

## Safety

* One write. If the tile does not move, that is the result. Run it again by hand
  only if you decide to.
* No token is printed, and no body with a token in it is written to a file.
  The token stays in the `Authorization` header.
* A dry run sends one `GET` and nothing else.

## Tests

```bash
python3 -m pytest modetest
```

The tests use a fake transport and a recorded member read in `fixtures/`.
They check the exact body text, that the timestamp is his value plus the lead,
that `matchmakingId` is fresh uppercase 32 hex, that nothing else in the record
changes, that a dry run sends no write, that a live run sends one `PATCH` and
one read back, that a stale revision retries once, and that `--rejoin` does one
party write and one removal. It also checks the default lead of 5 seconds, that
the session file is `mode-launch/.session/session.json`, that
`MODE_LAUNCH_SESSION` moves it, and that a missing or expired session names the
login command.

## `launch_mode.py`: switch the mode that is on screen

Epic's content service tells the open game client to select a link. The client
writes the mode into its own party record and the lobby changes, with no restart
and no party write. This is the channel that works. It was proved live on
2026-12-11 on Xbox; the call, the proof and the dead routes are in
[`docs/LIVE_MODE_LAUNCHLINK.md`](../docs/LIVE_MODE_LAUNCHLINK.md).

```
python3 modetest/launch_mode.py --mode blitz --team solo
python3 modetest/launch_mode.py --mode zero-build --team squad --dry
python3 modetest/launch_mode.py --island 4059-2791-0712
python3 modetest/launch_mode.py --list
```

The body is always `{}`. The reply `200 {"status":"notified"}` means the game was
open and was told to switch. `{"status":"queued"}` means it waits for the next
start.

### Modes and team sizes

| `--mode` | Name | Team sizes | Link code |
| - | - | - | - |
| `br` | Battle Royale | solo, duo, squad | `experience_br` |
| `zero-build` | Zero Build | solo | `playlist_nobuildbr_solo` |
| | | duo | `playlist_nobuildbr_duo` |
| | | squad | `playlist_nobuildbr_squad` |
| `reload` | Reload | solo | `experience_reload` |
| `blitz` | Blitz Royale | solo | `playlist_forbiddenfruitnobuildbrsolo` |
| | | duo | `playlist_forbiddenfruitnobuildbrduo` |
| | | squad | `playlist_forbiddenfruitnobuildbrsquad` |
| `--island CODE` | any island | from the code | the code, as given |

`--team` defaults to `solo`. The tool never tries a code that is not in this
table, and `--island` is passed through exactly as typed.

### The team size check is live

A team size the mode does not offer is refused before anything is sent. The tool
reads the code from the links service and uses its `matchmakingV2.maxTeamSize`:

```
GET https://links-public-service-live.ol.epicgames.com/links/api/fn/mnemonic/{code}
```

If the reply does not report a maximum, the tool refuses instead of guessing. So
`--mode blitz --team duo` stops with "offers teams up to 1, and duo needs 2" when
the solo code says 1. Team size also comes with the code, so the mode codes above
already pick the right team.

### Flags

| Flag | Meaning |
| - | - |
| `--mode` | a mode from the table |
| `--team` | `solo`, `duo` or `squad` (default `solo`) |
| `--island CODE` | any live link code, passed through as given |
| `--dry` | print the request byte for byte and send nothing |
| `--session PATH` | session file (default: `$MODE_LAUNCH_SESSION`, else `mode-launch/.session/session.json`) |
| `--list` | print the table and stop |

The token needs the scope `content-service:project:launch-data=6`. The tool never
prints the token.

### The request

```
POST /api/content/v2/launch/link/{code} HTTP/1.1
Host: content-service.bfda.live.use1a.on.epicgames.com
Authorization: bearer <token>
Content-Type: application/json
User-Agent: python-requests/2.34.2
Accept: */*
Accept-Encoding: gzip, deflate
Connection: keep-alive
Content-Length: 2

{}
```

The Android app builds the same request and renders it the same way. The fixture
`app/src/test/resources/launch_request.txt` is the shared proof: the Python test
compares its render with the file, and the Kotlin test compares its render with
the same file, so both are the same character for character.

## Tests

```
python3 -m pytest modetest -q
```

No network: every opener is a fake. The tests cover the table, the island
passthrough, the refusal of a team the mode does not offer, the exact request
line, headers and body, the percent-encoded path, the dry run, and the wording of
each reply.

## Where this stands

- Launch link: **works live**. The mode changes on screen with no restart.
- Team size: **comes with the code**. A code that does not offer a size is refused
  from the live maximum.
- Party privacy: **not tested live** for `CLOSED` and for invite permission;
  `OPEN` and `INVITE_ONLY` were proved live through the party config. See the
  `PartyPrivacy` class and the app README.
