#!/usr/bin/env python3
"""One check for Epic presence, without the app.

It prints only two things on stdout:

  1. the `scope` string Epic granted, and then
  2. the presence JSON it reads.

Everything else, including every error, goes to stderr, so the two lines on
stdout are all he has to listen to.

The two token calls are the exact calls proven live on 2026-12-12. The presence
read tries the one documented REST route first, then the Epic Connect socket.

Usage:
    python3 presence_probe.py --token <eg1 token> --account <account id>
    EPIC_SESSION_TOKEN=... EPIC_ACCOUNT_ID=... python3 presence_probe.py

Exit codes: 0 when both lines printed, 1 on a network or Epic error, 2 when the
token or the account id is missing.
"""

import base64
import http.client
import json
import os
import socket
import ssl
import sys
import time
import urllib.parse

ACCOUNT_BASE_URL = "https://account-public-service-prod.ol.epicgames.com"
TOKEN_BASE_URL = "https://api.epicgames.dev"
EXCHANGE_URL = ACCOUNT_BASE_URL + "/account/api/oauth/exchange"
TOKEN_URL = TOKEN_BASE_URL + "/epic/oauth/v2/token"
PRESENCE_BASE_URL = "https://presence-public-service-prod.ol.epicgames.com"
CONNECT_HOST = "connect.epicgames.dev"
CONNECT_URL = "wss://" + CONNECT_HOST + "/"

CLIENT_ID = "ec684b8c687f479fadea3cb2ad83f5c6"
CLIENT_SECRET = "e1f31c211f28413186262d37a13fc84d"
DEPLOYMENT_ID = "62a9473a2dca46b29ccf17577fcf42d7"
SCOPE = "basic_profile friends_list presence"
SCOPE_FORM = "basic_profile+friends_list+presence"
OPEN_TIMEOUT_SECONDS = 20
CONNECT_READ_SECONDS = 25

# WebSocket opcodes.
OP_CONTINUATION = 0x0
OP_TEXT = 0x1
OP_BINARY = 0x2
OP_CLOSE = 0x8
OP_PING = 0x9
OP_PONG = 0xA


# The exact strings ------------------------------------------------------------


def token_body(code):
    """The token form body, field for field as the live call sent it.

    A space in the scope is `+`, which is how a form body writes one. The code is
    the only value that needs escaping.
    """
    return (
        "grant_type=exchange_code"
        "&exchange_code=" + urllib.parse.quote_plus(code) +
        "&deployment_id=" + DEPLOYMENT_ID +
        "&token_type=epic_id" +
        "&scope=" + SCOPE_FORM
    )


def basic_auth():
    raw = (CLIENT_ID + ":" + CLIENT_SECRET).encode("ascii")
    return "Basic " + base64.b64encode(raw).decode("ascii")


def handshake_request(token, key, host=CONNECT_HOST, path="/"):
    """The upgrade request, header by header in the order the live probe sent it.

    `Epic-Connect-Device-Id` keeps its name and a space, and has no value.
    """
    return (
        "GET " + path + " HTTP/1.1\r\n"
        "Host: " + host + "\r\n"
        "Upgrade: websocket\r\n"
        "Connection: Upgrade\r\n"
        "Sec-WebSocket-Key: " + key + "\r\n"
        "Sec-WebSocket-Version: 13\r\n"
        "Authorization: Bearer " + token + "\r\n"
        "Epic-Connect-Device-Id: \r\n"
        "Epic-Connect-Protocol: stomp\r\n"
        "\r\n"
    )


def connect_frame(host=CONNECT_HOST):
    """A STOMP 1.2 CONNECT frame. No login or passcode: this is the anonymous shape."""
    return (
        "CONNECT\n"
        "accept-version:1.2\n"
        "host:" + host + "\n"
        "heart-beat:0,0\n"
        "\n"
        "\x00"
    )


def subscribe_frame(account, deployment_id=DEPLOYMENT_ID, subscription_id="presence"):
    """A SUBSCRIBE frame for one account's presence on the Fortnite deployment."""
    return (
        "SUBSCRIBE\n"
        "id:" + subscription_id + "\n"
        "destination:" + deployment_id + "/account/" + account + "\n"
        "\n"
        "\x00"
    )


def presence_rest_url(account):
    """The only documented REST presence read: namespace `_`, circle self."""
    return PRESENCE_BASE_URL + "/presence/api/v1/_/" + urllib.parse.quote(account) + "/presence?circle=self"


# WebSocket frames -------------------------------------------------------------


class Frame(object):
    def __init__(self, fin, opcode, masked, payload):
        self.fin = fin
        self.opcode = opcode
        self.masked = masked
        self.payload = payload


def encode_frame(opcode, payload, mask):
    """One client frame, always masked, always FIN."""
    if len(mask) != 4:
        raise ValueError("a mask is four bytes")
    out = bytearray()
    out.append(0x80 | opcode)
    length = len(payload)
    if length < 126:
        out.append(0x80 | length)
    elif length <= 0xFFFF:
        out.append(0x80 | 126)
        out += length.to_bytes(2, "big")
    else:
        out.append(0x80 | 127)
        out += length.to_bytes(8, "big")
    out += mask
    for index, byte in enumerate(payload):
        out.append(byte ^ mask[index % 4])
    return bytes(out)


def _read_exact(stream, count):
    data = b""
    while len(data) < count:
        chunk = stream.read(count - len(data))
        if not chunk:
            raise EOFError("the connection closed")
        data += chunk
    return data


def read_frame(stream):
    """Read one frame from `stream`, which needs a `.read(n)` method."""
    two = _read_exact(stream, 2)
    first, second = two[0], two[1]
    fin = bool(first & 0x80)
    opcode = first & 0x0F
    masked = bool(second & 0x80)
    length = second & 0x7F
    if length == 126:
        length = int.from_bytes(_read_exact(stream, 2), "big")
    elif length == 127:
        length = int.from_bytes(_read_exact(stream, 8), "big")
    mask = _read_exact(stream, 4) if masked else None
    payload = bytearray(_read_exact(stream, length)) if length else bytearray()
    if mask:
        for index in range(len(payload)):
            payload[index] ^= mask[index % 4]
    return Frame(fin, opcode, masked, bytes(payload))


# HTTP -------------------------------------------------------------------------


def http_request(method, url, headers, body=None):
    """One HTTPS call. Returns the status and the raw body; no exception on 4xx."""
    parts = urllib.parse.urlsplit(url)
    path = parts.path or "/"
    if parts.query:
        path += "?" + parts.query
    connection = http.client.HTTPSConnection(parts.hostname, parts.port or 443, timeout=OPEN_TIMEOUT_SECONDS)
    try:
        connection.request(method, path, body=body, headers=headers)
        response = connection.getresponse()
        return response.status, response.read()
    finally:
        connection.close()


# The presence socket ----------------------------------------------------------


def read_connect(token, account, seconds=CONNECT_READ_SECONDS):
    """Open Epic Connect and return the JSON body of the best presence update.

    The first update that carries `Event_PlayersAlive` wins. If none does, the
    last update for the account is returned, so a record without the prop is still
    visible. None means no update arrived.
    """
    key = base64.b64encode(os.urandom(16)).decode("ascii")
    context = ssl.create_default_context()
    raw = socket.create_connection((CONNECT_HOST, 443), timeout=OPEN_TIMEOUT_SECONDS)
    sock = context.wrap_socket(raw, server_hostname=CONNECT_HOST)
    sock.settimeout(OPEN_TIMEOUT_SECONDS)
    try:
        sock.sendall(handshake_request(token, key).encode("ascii"))
        stream = sock.makefile("rb", buffering=0)

        head = b""
        while b"\r\n\r\n" not in head:
            head += _read_exact(stream, 1)
        status_line = head.split(b"\r\n", 1)[0].decode("ascii", "replace")
        if " 101" not in status_line:
            raise RuntimeError("Epic Connect refused the upgrade: " + status_line)

        mask = os.urandom(4)
        sock.sendall(encode_frame(OP_TEXT, connect_frame().encode("utf-8"), mask))

        pending = b""
        last_body = None
        connected = False
        deadline = time.time() + seconds
        while time.time() < deadline:
            sock.settimeout(max(0.5, deadline - time.time()))
            try:
                frame = read_frame(stream)
            except socket.timeout:
                break
            if frame.opcode == OP_PING:
                sock.sendall(encode_frame(OP_PONG, frame.payload, os.urandom(4)))
                continue
            if frame.opcode == OP_CLOSE:
                break
            if frame.opcode not in (OP_TEXT, OP_BINARY, OP_CONTINUATION):
                continue
            pending += frame.payload
            while b"\x00" in pending:
                raw_frame, pending = pending.split(b"\x00", 1)
                command, _, body = raw_frame.replace(b"\r\n", b"\n").partition(b"\n\n")
                command = command.split(b"\n", 1)[0].strip().decode("ascii", "replace")
                if command == "CONNECTED" and not connected:
                    connected = True
                    sock.sendall(encode_frame(OP_TEXT, subscribe_frame(account).encode("utf-8"), os.urandom(4)))
                elif command == "ERROR":
                    raise RuntimeError("Epic Connect sent ERROR: " + body.decode("utf-8", "replace")[:200])
                elif command == "MESSAGE":
                    text = body.decode("utf-8", "replace").strip()
                    if not text:
                        continue
                    try:
                        message = json.loads(text)
                    except ValueError:
                        continue
                    kind = str(message.get("type", ""))
                    if not kind.endswith("presence.v1.UPDATE"):
                        continue
                    payload = message.get("payload") or {}
                    if payload.get("accountId") and payload.get("accountId") != account:
                        continue
                    last_body = text
                    for entry in payload.get("perNs") or []:
                        props = (entry or {}).get("props") or {}
                        if "Event_PlayersAlive" in props or "Event_PlayersAlive_s" in props:
                            return text
        if not connected:
            raise RuntimeError("Epic Connect did not answer the CONNECT frame")
        return last_body
    finally:
        try:
            sock.close()
        except Exception:
            pass


# Entry point ------------------------------------------------------------------


def parse_args(argv):
    """Read --token and --account, or the two environment variables.

    A hand-written parser keeps stdout clean; `--help` writes to stderr.
    """
    token = os.environ.get("EPIC_SESSION_TOKEN", "")
    account = os.environ.get("EPIC_ACCOUNT_ID", "")
    index = 0
    while index < len(argv):
        arg = argv[index]
        if arg in ("--token", "--account"):
            if index + 1 >= len(argv):
                raise SystemExit(2)
            value = argv[index + 1]
            if arg == "--token":
                token = value
            else:
                account = value
            index += 2
            continue
        if arg.startswith("--token="):
            token = arg.split("=", 1)[1]
        elif arg.startswith("--account="):
            account = arg.split("=", 1)[1]
        elif arg in ("-h", "--help"):
            sys.stderr.write(__doc__ or "")
            raise SystemExit(0)
        else:
            sys.stderr.write("unknown argument: " + arg + "\n")
            raise SystemExit(2)
        index += 1
    return token.strip(), account.strip()


def main(argv):
    token, account = parse_args(argv)
    if not token:
        sys.stderr.write("No Epic session token. Pass --token or set EPIC_SESSION_TOKEN.\n")
        return 2
    if not account:
        sys.stderr.write("No account id. Pass --account or set EPIC_ACCOUNT_ID.\n")
        return 2

    try:
        status, data = http_request("GET", EXCHANGE_URL, {"Authorization": "Bearer " + token})
        if status != 200:
            sys.stderr.write("The exchange code call returned " + str(status) + ".\n")
            return 1
        code = (json.loads(data.decode("utf-8")) or {}).get("code")
        if not code:
            sys.stderr.write("Epic did not return an exchange code. Sign in again.\n")
            return 1

        status, data = http_request(
            "POST",
            TOKEN_URL,
            {
                "Authorization": basic_auth(),
                "Content-Type": "application/x-www-form-urlencoded",
            },
            token_body(code).encode("ascii"),
        )
        if status != 200:
            sys.stderr.write("The token call returned " + str(status) + ".\n")
            return 1
        reply = json.loads(data.decode("utf-8")) or {}
        eos_token = reply.get("access_token")
        if not eos_token:
            sys.stderr.write("Epic did not return an access token. Sign in again.\n")
            return 1

        # Line one: the scope, exactly as Epic wrote it.
        print(reply.get("scope", ""), flush=True)

        # REST first. A 404 or 405 here is expected: that route needs a permission
        # an EOS token may not have.
        status, data = http_request("GET", presence_rest_url(account), {"Authorization": "Bearer " + eos_token})
        if 200 <= status < 300:
            print(data.decode("utf-8", "replace").strip(), flush=True)
            return 0
        sys.stderr.write("The REST presence read returned " + str(status) + "; using the socket.\n")

        body = read_connect(eos_token, account)
        if body is None:
            sys.stderr.write("No presence update arrived in " + str(CONNECT_READ_SECONDS) + " seconds.\n")
            return 1
        print(body, flush=True)
        return 0
    except (RuntimeError, OSError, EOFError, ValueError, ssl.SSLError) as error:
        sys.stderr.write("The check failed: " + str(error) + "\n")
        return 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
