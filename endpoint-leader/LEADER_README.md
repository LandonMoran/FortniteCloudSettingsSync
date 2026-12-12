# Leader mode setter (second account)

`leader.py` runs the **leader** side of a two-account Fortnite test. A second
Epic account creates the party, invites the player, and writes the playlist
selection. The player keeps playing on the Xbox; their console joins the party
and follows the leader. Nothing is installed or changed on the console.

`LEADER_README` is written for the state "one account works, no second account
yet". The code is tested only against `mock_server.py`. It has **not** been run
against Epic.

## Files

| File | Purpose |
| --- | --- |
| `leader.py` | login, refresh, create, invite, invite-name, set-playlist, watch, leave, revoke |
| `mock_server.py` | local fake Epic services, for tests only |
| `tests/smoke.sh` | runs every command against the mock and checks the output |

Python 3.8+ only. No packages to install (`urllib` from the standard library).

## Safety rules in the code

- One request at a time. No background loops. Only `watch` polls, and that is
  the thing you asked to watch.
- One rerun only, and only after `stale_revision` (code 51018).
- Tokens are never printed. Session files are `chmod 600`, the folder `0700`,
  and `sessions/` is ignored by Git.
- Each account has its own file `sessions/<accountId>.json`, so two accounts
  can run side by side. `--account <id or name>` picks one; with no flag the
  most recent login is used.

## Routes used

| Action | Route | Source |
| --- | --- | --- |
| Token | `POST /account/api/oauth/token`, grant `authorization_code` or `refresh_token`, Basic auth | EpicGames/AccountService/Authentication/README.md |
| Account by name | `GET /account/api/public/account/displayName/{name}` | fortnitepy `http.py` → `account_get_by_display_name` |
| Create party | `POST /party/api/v1/Fortnite/parties` with `config` + `join_info` | fortnitepy `party_create`; connection keys from EpicGames/PartyService/Party/Join.md |
| Party read | `GET /party/api/v1/Fortnite/user/{accountId}` and `GET .../parties/{partyId}` | EpicGames/PartyService/Party/PartyInfo.md |
| Invite | `POST /party/api/v1/Fortnite/parties/{partyId}/invites/{friendId}?sendPing=true` | EpicGames/PartyService/Party/Invite.md (route, body, 204) and fortnitepy `party_send_invite` |
| Party meta write | `PATCH .../parties/{partyId}` with `{revision, meta:{update}}` | EpicGames/PartyService/Party/UpdateParty.md |
| Member meta write | `PATCH .../parties/{partyId}/members/{accountId}/meta` with `{revision, update}`, member revision | EpicGames/PartyService/Party/UpdatePartyMember.md |
| Leave | `DELETE .../parties/{partyId}/members/{accountId}` | EpicGames/PartyService/Party/Leave.md |
| Revoke | `DELETE /account/api/oauth/sessions/kill/{accessToken}` | EpicGames/AccountService/Authentication/Kill/Session.md |
| Mnemonic check | `GET /links/api/fn/mnemonic/{mnemonic}` | EpicGames/LinksService/Mnemonic/Info.md |

Meta key names come from two public clients: `Default:MatchmakingInfo_j` →
`MatchmakingInfo` → `islandSelection` (`island` is a JSON string, with
`LinkId`, `Session`, `MatchmakingSettingsV2`), `playlistVersion`, and
`Default:PartyMatchmakingInfo_j` → `PartyMatchmakingInfo.playlistName`
(fortnitepy `party.py`, Christian1100/Fortnite-Matchmaking-Bot `party.py`,
fnbr.js `resources/structs.ts`).

## Local test (no Epic account needed)

```bash
cd endpoint-leader
python3 -m py_compile leader.py mock_server.py
bash tests/smoke.sh
```

The mock answers every route above, and it makes a fake player join three
seconds after `create` so that `watch` shows a join and a meta change.

Manual run against the mock:

```bash
python3 mock_server.py --port 8765 &
export ACCOUNT_BASE=http://127.0.0.1:8765 PARTY_BASE=http://127.0.0.1:8765 \
       FORTNITE_BASE=http://127.0.0.1:8765 LINKS_BASE=http://127.0.0.1:8765 \
       LEADER_SESSION_DIR=/tmp/leader-sessions
python3 leader.py login ANY-CODE
python3 leader.py create
python3 leader.py set-playlist playlist_blastberrynobuildsolo
python3 leader.py watch --seconds 10 --interval 3
```

## Test with two real accounts: step by step

Do this in one sitting. The party does not last: this tool does not hold an
XMPP connection, so Epic can treat the leader's connection as gone and drop the
party. Keep the gap between steps small (a minute or less).

1. **Make the accounts friends.** On both accounts, add each other as Epic
   friends and accept. An invite to a non-friend is refused (`Forbidden`).
2. **Start the console.** Log the player in on the Xbox, stay in the Fortnite
   lobby (not in a match), and leave the party (so it can join one).
3. **Get a one-time code for the second (leader) account.** In a browser where
   only the second account is logged in, open
   `https://www.epicgames.com/id/login?redirectUrl=https%3A%2F%2Faccounts.epicgames.com%2Ffnauth`
   and sign in. The browser lands on `accounts.epicgames.com/fnauth?...&code=...`.
   Copy the `code` value. It works once and expires in a few minutes.
4. **Log in.**
   ```bash
   python3 leader.py login "<code>"
   ```
   The output shows the display name and account id. No token is shown. Note
   the account id — you need it as `--account` if you also have a session for
   the player's account.
5. **Create the party.**
   ```bash
   python3 leader.py create
   ```
   Expected: `created party <id>`, `leader status: you are the leader`, and a
   revision number.
6. **Invite the player.**
   ```bash
   python3 leader.py invite-name "<PlayerDisplayName>"
   ```
   Expected: `resolved ... to <accountId>` then `invited <accountId>`. Also send
   one `invite` by account id if the name lookup is ambiguous.
7. **Set the mode.**
   ```bash
   python3 leader.py set-playlist playlist_blastberrynobuildsolo
   ```
   Expected lines: mnemonic resolves, member meta written, party meta written,
   then a party dump with `party playlistName: playlist_blastberrynobuildsolo`
   and `member ... link=playlist_blastberrynobuildsolo ts=<now> playlistVersion=-1`.
8. **Watch while the player joins.**
   ```bash
   python3 leader.py watch
   ```
   Two minutes, one poll every five seconds. Accept the invite on the console
   during this window.
9. **Read the result.** In the watch output you should see the player's member
   entry appear, their ready state, and their member meta.
10. **Clean up.**
    ```bash
    python3 leader.py leave
    python3 leader.py revoke
    ```
    `revoke` kills the Epic session and deletes the local file. Run `leave`
    first while the token is still valid.

## What to expect on the player's screen

- The Epic friends list shows the second account "in a party", with the mode
  label of `playlist_blastberrynobuildsolo` (Reload, Zero Build, Solo).
- An invite appears in the console's social panel. The player accepts, or picks
  "Join party" on the friend.
- The lobby shows the party with the second account as leader (crown). The
  selected mode in the lobby is the leader's mode.
- The player does not choose the mode. If they open the mode selector and pick
  something, their client writes its own `islandSelection` and that wins.

## What proves the mode followed

1. The party dump after `set-playlist` shows `party playlistName` and the
   leader member's `link` as the mnemonic.
2. After the player joins, `watch` shows the player's member entry, and their
   `islandSelection` `LinkId` becomes the same mnemonic. Their client copies the
   leader selection into its own member meta — that copy is the proof, because
   it is written by the console, not by this tool.
3. The player's lobby shows the same playlist, and starting a match loads that
   playlist (Reload Zero Build Solo, not a different mode).

Point 2 is the strongest proof. A tool-side write proves nothing on its own:
writing your own member meta does not change your own game.

## What could make Epic refuse

| Symptom | Cause | What to do |
| --- | --- | --- |
| `401` on the first call | code already used or expired | get a new code, `login` again |
| `stale_revision` (51018) | another change landed between read and write | the tool re-reads once; if it still fails, run the command again |
| `party_not_found` (51002) | leader's party was dropped (no XMPP presence, or `leave` ran) | `create`, then `set-playlist` again, then invite |
| `Forbidden` on invite | the two accounts are not Epic friends | add each other, then `invite-name` again |
| `invite_already_exists` | duplicate invite | harmless; the tool reports it and continues |
| mnemonic check `404` | Epic does not know that mnemonic | the tool stops before writing; check the code |
| group or mode not selectable on console | age rating, entitlement, or the playlist is not live in that region | try a public playlist mnemonic |
| player still sees the old mode | the console rewrote its own selection, or joined before `set-playlist` | `set-playlist` again, then have them rejoin |
| party disappears within a minute | Epic expires the leader connection (no XMPP, `offline_ttl`) | run `create` + `set-playlist` + invite in one short burst |
| `403` with a scope error | token came from a client without `social:party` | use the Fortnite PC client credentials this file defaults to |

Two more limits:

- The tool does not speak XMPP, so it cannot see invites, pings or live events;
  it reads the party over HTTP instead. That is why `watch` polls.
- `create` sends a made-up XMPP connection id. If Epic rejects the create, the
  fallback is to start the leader account in the real Fortnite client once,
  make the party there, and use the party id from `GET .../user/{accountId}`.
  (No command exists for that join path yet.)

## Before you commit

`sessions/` is in `.gitignore`. Never commit a session file, a refresh token or
a code. `revoke` removes the local file after it kills the session.
