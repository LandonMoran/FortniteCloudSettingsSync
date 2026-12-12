# partysocial

Epic text chat for the app: the conversations list, DM lookup, history, and
sending a DM or a party message with the Ed25519 signature the game requires.

The port follows the owner's working app **FA11y**, `lib/utilities/epic_chat.py`
(<https://github.com/LandonMoran/FA11y>). `docs/EPIC_CHAT.md` in the repository
root has every path, the message body and the signature written out.

## Use

```kotlin
val chatApi = ChatApi(UrlConnectionTransport(), accessToken = { eas.validToken(epicToken) })
val keys = ChatKey(
    transport = UrlConnectionTransport(),
    epicAccessToken = { session.epicAccessToken },
    accountId = session.accountId,
    store = FileKeyStore(File(filesDir, "chat_key.json"))
)
val chat = EpicChat(chatApi, keys, session.accountId)

chat.conversations().forEach { println(it.type + ": " + it.id) }
chat.messages(conversationId).forEach { println(it.text) }
chat.sendDirect(friendAccountId, "hello")
chat.send(partyConversationId, members, "on my way", party = true)
```

Every failure throws `ChatException`. Its `speakable` field is a short sentence
the UI can read out, and `logLine` holds the status for the log.

## What it keeps from FA11y

- Reads are cached for 5 s, and a `429` parks all reads until `Retry-After` has
  passed while the last answer is served.
- The message body is base64 JSON in FA11y's key order, with Python's
  `ensure_ascii` escaping, so the bytes match.
- The signature covers the base64 body text plus one NUL byte. The signing key is
  an Ed25519 key whose public half is registered with Epic's key service, and it
  is renewed a week before it expires.
- A `409` with `is_reportable_mismatch` is retried once with the other flag.

## Ed25519 without a dependency

Java 15 and later ship Ed25519. The JDK wraps keys in DER, so `Ed25519.rawPublic`
and `rawPrivate` strip the fixed header to give Epic the raw 32 bytes, and
`fromRawPrivate` and `fromRawPublic` put it back. No library is added.

## Tests

```
gradle :kotlin-core:partysocial:test
```

Twenty-four tests: the exact request for every call, the send body and signature
against values computed by Python for the same inputs, the key registration and
reuse, the read cache and the rate-limit wait. They make no network calls.
