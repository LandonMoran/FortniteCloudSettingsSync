# Epic text chat: DMs and party chat

This is the service behind a Fortnite whisper. It is **not** EOS and not a party
call. The port is `kotlin-core/partysocial`, and it follows the owner's app
**FA11y**, `lib/utilities/epic_chat.py`
(<https://github.com/LandonMoran/FA11y>, commit `d7b23f1e78f8d5f8ec24a25e15f54521574a1f69`).

Evidence marks: **F** = the FA11y code, which the app runs. **S** = Epic's SDK
configuration. **T** = third-party captures and APK strings. **N** = not proven:
neither live nor by our own call.

## 1. Base and token

- Base: `https://api.epicgames.dev/epic/chat/v1/public/_` (F). The SDK names the
  same host as `TextChatFNService` (S).
- Every call carries `Authorization: Bearer <EAS token>`. Reading needs only the
  token (F).
- The app's one user agent goes on every call: `FortniteCloudSync/1.0 (EOS)`,
  party and chat alike.

## 2. Conversations and history

| Call | What it gives | Proven by |
| --- | --- | --- |
| `GET /users/{me}/conversations` | every conversation: `conversationId`, `type` (`dm` or `epic_party`), `members`, `unreadCount`, `isReportable` | **F** |
| `GET /users/{me}/conversations/dm/{friendId}` | the DM conversation with one player: `{"conversationId":...}` | **F** |
| `GET /conversations/{id}/messages?requestingAccountId={me}` | history under `page[]` | **F** |

A history entry holds `msgId`, `senderId`, `createdAt` and `message.body`. Entries
without a message body are system notes and are skipped (F).

Reads are kept for 5 seconds, because the social screen asks on every draw (F).
A `429` parks all reads until the service's `Retry-After` has passed, and the
last answer is served meanwhile (F). The response header is read for that value;
if it is missing, the body's `retryAfter` is used, then a minute.

## 3. Sending

```http
POST {base}/conversations/{id}/messages?fromAccountId={me}
Content-Type: application/json

{"allowedRecipients":["<friendId>"],
 "message":{"body":"<base64 body>"},
 "isReportable":true,
 "metadata":{"TmV":"2","Pub":"<jwt>","Sig":"<signature>","PlfNm":"WIN","PlfId":"<me>"}}
```

`allowedRecipients` never contains me (F). A party message adds
`"NPM":"1"` to the metadata (F). If the service answers `409` with
`is_reportable_mismatch`, the other `isReportable` value is tried once (F).

## 4. The message body

A body is base64 of this JSON, in this key order, with no spaces (F):

```json
{"mid":"<32 upper-case hex>","sid":"<me>","rid":"<conversation id>",
 "msg":"<text>","tst":1765490000,"seq":1,"rec":true,"mts":[],
 "cty":"Persistent"}
```

Python writes it with `json.dumps(payload, separators=(",", ":"))`, and its
default `ensure_ascii=True` escapes every non-ASCII character as `\uXXXX`. The
Kotlin writer (`com.fortnitecloudsync.eosparties.Json`) does the same, so the
bytes match. The module's tests compare three bodies with values computed by
Python for the same inputs, including a body with `é` and `☃` and one with a
newline and quotes.

## 5. The signature

1. The app makes an Ed25519 key (F).
2. It registers the public half:

```http
POST https://publickey-service-live.ecosec.on.epicgames.com/publickey/v2/publickey/
Authorization: Bearer <eg1 token>
Content-Type: application/json

{"key":"<base64 of the 32 raw public bytes>","algorithm":"ed25519"}
```

   The token here is the app's **plain Epic token**, not the EAS token (F). The
   answer holds `jwt` and `expiration`; the JWT lasts about 60 days (F).
3. It signs the **base64 body text as UTF-8, followed by one NUL byte** (F). The
   signature goes in `metadata.Sig` as base64, and the registration JWT in
   `metadata.Pub`.
4. A stored key is reused until a week before it expires; then a new key is
   registered (F). The stored record is
   `{"account_id","private_key","jwt","expires"}` (F).

Kotlin gets Ed25519 from the JDK itself (`Ed25519`, Java 15 and later), so the
module adds no dependency. The JDK wraps a key in DER: the private half in PKCS#8
and the public half in X.509. For this algorithm each wrapper is a fixed 12- or
16-byte header in front of the raw 32 bytes, so `Ed25519.rawPublic`,
`rawPrivate`, `fromRawPublic` and `fromRawPrivate` add or remove that header. The
tests check both halves, and check our signature of `abc` against the signature
the reference implementation makes with the same key.

## 6. Why a signature at all

The game checks the signature before it shows a message (F). A message sent
without it, or with a key Epic does not know, is refused or hidden. The SDK's own
`libEOSSDK.so` has no chat interface (T); the chat strings live in the app's
`classes.dex` (T).

## 7. Not ported

- Push events: FA11y gets new messages from the chat web socket and from push
  notifications. This port reads history only.
- The conversation list's unread counters are read, not maintained.
- Message editing, deleting and reactions: FA11y does not send them either.
- `isReportable` is sent as the conversation's value; the port does not learn it
  from an earlier read, so the first `409` is what teaches it.

## 8. Files

- `kotlin-core/partysocial/src/main/kotlin/com/fortnitecloudsync/partysocial/`
  - `ChatApi` — base URL, auth header, the one user agent.
  - `EpicChat` — conversations, DM lookup, history, send, the read cache and the
    429 wait.
  - `ChatBody` — the body build and decode, the history parse, time parsing.
  - `ChatKey` — the Ed25519 key, its registration, its store, the 7-day renewal.
  - `Ed25519` — raw key conversion and signing with the JDK.
  - `ChatException` — a spoken sentence and the status for the log.
- Tests: exact request strings for every call, the send body and signature
  against Python-computed values, the reportable retry, the read cache, the 429
  wait, and key registration and reuse.

No test and no source file holds a real token, a real JWT, a real signing key or
a real account id.
