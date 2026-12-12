# voice-read: what the game does not say out loud

This folder is a small read-only helper for a blind Fortnite player on Xbox.
It asks Epic's servers five questions and says each answer as one short
sentence. It is plain Python with no extra packages.

**It cannot change anything.** There is no code here that invites, joins,
readies up, accepts, buys, keeps a party or starts a match. The tool sends five
reads and one token request. It never writes to Epic.

## What it needs

* Python 3.9 or newer.
* His Epic account, signed in once.

The sign-in uses the Fortnite client that this repository already uses:
client id `ec684b8c687f479fadea3cb2ad83f5c6`, `token_type` `eg1`. The client
secret is Epic's public Fortnite secret, and it is already published in
`FortniteCloudSettingsSync.py` in this repository. Set `EPIC_CLIENT_SECRET` to
use a different client.

## Set up once

```bash
cd voice-read
python3 -m voiceread.main login
```

That prints one Epic address. Open it, sign in to Epic, copy the code that Epic
shows, then run:

```bash
python3 -m voiceread.main login --code THE-CODE
```

A short alias helps: `alias vr='python3 -m voiceread.main'`.

The tool saves one session file at `.session/session.json`, readable by the
owner only (mode 600). The session file is git-ignored. The tool saves the
refresh token and the access token there, and it never prints a token. Any
token-shaped text in an error message is replaced with `[redacted]`.

## The commands

| command | what it reads | one example of what it says |
| --- | --- | --- |
| `friends` | his friends list | "You have four friends and two favourites: Sam and Alex." |
| `presence` | who is online now | "Three friends online: Sam is in a lobby, Jordan is in the menu and Alex is in a match." |
| `party` | his party | "Your party has 2 of 16 members and is invite only; Sam is ready." |
| `shop` | the item shop | "The item shop has four items and refreshes in three hours." |
| `live` | the live calendar | "Two things are live: Winterfest and Winterfest Challenges." |
| `brief` | party, presence, live | three sentences, in that order |

`brief` is the one to run before a game. It says the party first, then who is
online, then what is live.

Each sentence starts with the fact that helps most, and each sentence is under
25 words. Friends who can join his game come first: in a lobby, then in the
menu, then in a match.

Add `--json` to any read command to get structured data for his settings app:

```bash
python3 -m voiceread.main presence --json
```

The JSON holds `command`, `spoken` and `data`. `brief --json` holds `spoken`
plus `party`, `presence` and `live`.

## The routes

Each command is one GET, taken from the endpoint catalog
(`endpoint-intelligence/ENDPOINT_CATALOG.md`, branch `endpoint-intelligence`),
with his own account id filled in:

* friends: `/friends/api/v1/{accountId}/friends`
* presence: `/presence/api/v1/_/{accountId}/presence?circle=friends`
* party: `/party/api/v1/Fortnite/user/{accountId}`
* shop: `/fortnite/api/storefront/v2/catalog`
* live: `/fortnite/api/calendar/v1/timeline`

The account id comes from his own token reply, so nothing is guessed.

To say names instead of account ids, the tool also reads
`/account/api/public/account?accountId=...` once for the ids in the answer.
That route is read-only too. If it fails, the sentence still works and says
"a friend" instead of a name.

## What is not here, and why

* **Last online.** The catalog route is
  `/presence/api/v1/:namespace/:accountId/last-online`, and it needs a
  `namespace` value that his account data does not contain. The tool does not
  guess it, so there is no last-online command. `presence` says who is online
  now and what each friend is doing.
* **New items in the shop.** The catalog does not mark offers as new, so the
  shop sentence gives the number of offers and the time of the next refresh.
* **Matchmaking, parties, settings.** Every one of those is a write. The tool
  has none of them.

## Honest limits

* **A game launch kills the session.** When Fortnite starts on the Xbox, the
  tokens from outside stop working, and Epic refuses them. A fresh code is
  needed while the game is open: run `login` again and paste a new code. Do
  not be surprised when a command says the sign-in expired.
* **Some answers need a second read.** Presence, party members and ready
  state change within seconds. If a sentence looks old, run the command again.
  The tool reads once per command and does not wait for the servers to catch up.
* **The party ready state is a best reading.** Epic keeps ready state inside
  party member data, and the shape can change. When it is missing, the tool
  says so instead of guessing.
* **This was not run against Epic yet.** The owner must do the first live run.
  Until then, the tests only prove the code against a local fake server.

## Tests

```bash
bash run_tests.sh
```

That is one command. The suite uses a local fake server only. It covers the
sign-in, the refresh, the session file mode, each parser on a realistic
fixture, the exact spoken sentence of each command, and a check that no token
appears in any output. It makes no Epic calls.
