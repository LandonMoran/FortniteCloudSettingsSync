# Live mode change that works: the launch link

Found and proven on 2026-12-11, 16:13 America/Chicago, Xbox client open in the lobby.
Every earlier channel failed because the Xbox client owns its mode record and writes
it back over anything sent from outside. The launch link does not fight the client;
it tells it what to select.

## The call

```
POST https://content-service.bfda.live.use1a.on.epicgames.com/api/content/v2/launch/link/{linkCode}
Authorization: bearer <user access token>
Content-Type: application/json

{}
```

Reply `200 {"status":"notified"}` means Epic told the running client to switch to that
link. The client then writes the mode into its own party member record and the lobby
changes, with no restart and no party write.

The token needs the scope `content-service:project:launch-data=6`.

## Proof

After the call the member record showed
`islandSelection.island.LinkId = playlist_forbiddenfruitnobuildbrsolo` with a
fresh timestamp and the client's own `MatchmakingSettingsV2`
(BuildMode Zero, TeamSize Solo, Ranked Unranked, SquadFill NoFill, MatchFill Public,
Region NA), and the lobby showed Blitz Royale. Saved run: `live/snap/WORKED-launchlink.json`.

## Link codes (verified live)

| Mode | Code |
| --- | --- |
| Battle Royale | `experience_br` |
| Zero Build solo | `playlist_nobuildbr_solo` |
| Zero Build duo / squad | `playlist_nobuildbr_duo` / `playlist_nobuildbr_squad` |
| Blitz Royale solo / duo / squad | `playlist_forbiddenfruitnobuildbrsolo` / `...brduo` / `...brsquad` |
| Blitz Royale experience | `experience_blitz` |
| Reload | `experience_reload` |
| Creative island | its code, e.g. `4059-2791-0712` |

Any live link code is accepted. Team size comes with the code; the Blitz codes report
`matchmakingV2.maxTeamSize` 1, 2 and 4.

## What does not work, and why

- Member `Default:MatchmakingInfo_j` PATCH: 204 and the value holds, but the client
  overwrites it when the player queues (it restores its own older timestamp).
- Party `Default:PartyMatchmakingInfo_j` or `Default:SelectedIsland_j`: accepted,
  ignored by the client.
- Leave and rejoin the party: the client republishes its own choice within 5 s.
- `Default:MatchmakingData1_j` / `Data2_j`: accepted, no effect on the lobby.
- Athena profile: no saved mode to write.
- `tryPlayOnPlatform` alone: returns `true`, no visible effect.

The rule behind all of it: a client copies `islandSelection` only from other members,
so a solo party can never be steered through the party service.
