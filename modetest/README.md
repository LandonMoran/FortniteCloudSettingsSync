# modetest

One small, safe tool. It sets the party mode in his own member island selection,
once, and prints every step.

It does not fight the client, does not loop, and sends nothing unless you pass
`--live`.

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
| `MatchmakingInfo.islandSelection.timestamp` | his value + `--lead` |
| `MatchmakingInfo.islandSelection.matchmakingId` | fresh 32 hex, uppercase |

Everything else stays as it is: `readyStatus`, `result`, `bHasOwnerStartedMM`,
`bIsEligible`, `currentIsland`, `playlistVersion`, and any setting his record has
that is not on the list above.

A setting is written only if his record already has that key and the command
line gives a value. The tool never adds a key, and it never invents a region.
Settings are read from `MatchmakingSettingsV1` too, when a record has no V2.

## Use

Log in first, with the test kit:

```bash
python3 test/auth.py <code>
```

Dry run, the default, prints the exact bodies and sends nothing:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --fill Fill --ranked false
```

Live, one write, then a read back:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --fill Fill --ranked false --live
```

With the proven rejoin step:

```bash
python3 -m modetest.select_island --link playlist_defaultsquad --team 4 --live --rejoin
```

`--rejoin` does the party `PATCH` with `Default:PartyMatchmakingInfo_j` and his
config, one `DELETE` of his own membership, then reads the party every 5 seconds
for up to 60 seconds until his member is back. It never deletes the party.

Other flags: `--build`, `--region` (default `NAE`), `--lead` (default 120
seconds), `--session-file`.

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
party write and one removal.
