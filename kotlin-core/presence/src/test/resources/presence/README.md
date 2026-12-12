# Presence fixtures

These files are record and replay fixtures for `:presence`.

They hold two things:

* `*_request.txt` — the exact request shapes this module sends: the method, the
  URL, every header in order, and the form body. The tests build the request in
  code and compare it with the file byte for byte, so a change to a URL, a header
  name, the header order, the field order or the `+` in the scope fails a test.
* `*_reply.json` — recorded reply shapes, replayed by a fake transport. The
  values are fake. The shapes come from the live calls documented in
  the `README.md` of the module:
  * `exchange_reply.json` — the exchange code reply;
  * `token_reply.json` — the token reply, with the `scope` that includes
    `presence`. This is the proof of the missing scope;
  * `presence_record.json` — the documented REST presence answer;
  * `presence_update.json` — the socket `presence.v1.UPDATE` payload;
  * `presence_not_found.json` — the 404 body the REST route gave him, with
    `numericErrorCode 24002`.

The two STOMP frames and the WebSocket upgrade request are compared in
`StompTest` and `WebSocketTest`, where the line endings and the NUL terminator are
written as escapes.

None of these files has a real token, a real account id or a real exchange code.
