#!/usr/bin/env python3
"""Record the real Python cloud-sync module talking to a local stub server.

Run it with a Python that has `requests` installed:

    /tmp/pyenv/bin/python kotlin-core/fixtures/generate_cloudsync_fixtures.py

The script imports `kotlin-core/fixtures/python-reference/fortnite_cloud_sync_backend.py`, points
its base URLs at a raw TCP stub, and drives every public call the app uses: list, download, upload (new,
replace, 401, 403, 409, a dropped connection and a cut-off body), delete, token exchange and
verify. The stub stores the exact bytes of every request (request line, header order and
values, body) and the exact bytes of every response it sends.

The Kotlin test starts the same kind of stub, replays the recorded responses and asserts the
Kotlin client writes the same request bytes and produces the same result text. The stub's
port appears in `Host` and in error messages, so both sides replace it with `PORT` before the
comparison.
"""
from __future__ import annotations

import base64
import gzip
import json
import pathlib
import re
import socket
import sys
import threading

REPO = pathlib.Path(__file__).resolve().parents[2]
PYTHON = REPO / "kotlin-core" / "fixtures" / "python-reference"
sys.path.insert(0, str(PYTHON))

import requests  # noqa: E402

import fortnite_cloud_sync_backend as backend  # noqa: E402

OUTPUT = REPO / "kotlin-core" / "cloudsync" / "src" / "test" / "resources" / "cloudsync" / "recordings.json.gz.b64"
UPLOAD_BYTES = b"GAME-SETTINGS-BYTES\x00\x01"
PORT_RE_BYTES = re.compile(rb"127\.0\.0\.1:\d+")
PORT_RE_TEXT = re.compile(r"127\.0\.0\.1:\d+")
# The gzip header in the recorded reply carries the time the recording was made. Pinning it makes
# the regenerated fixture byte-identical to the committed one.
RECORDED_AT = 1796997423


def normalize_bytes(data: bytes) -> bytes:
    return PORT_RE_BYTES.sub(b"127.0.0.1:PORT", data)


def normalize_text(text: str) -> str:
    return PORT_RE_TEXT.sub("127.0.0.1:PORT", text)


def response(status: int = 200, reason: str = "OK", body: bytes = b"",
             content_type: str | None = "application/json",
             extra_headers: tuple[str, ...] = ()) -> bytes:
    head = ["HTTP/1.1 %d %s" % (status, reason)]
    if content_type is not None:
        head.append("Content-Type: " + content_type)
    head.extend(extra_headers)
    head.append("Content-Length: %d" % len(body))
    head.append("Connection: close")
    return ("\r\n".join(head) + "\r\n\r\n").encode("latin-1") + body


def json_body(value) -> bytes:
    return json.dumps(value).encode("utf-8")


def file_entry(name: str, size: int = 1234) -> dict:
    return {
        "uniqueFilename": name,
        "filename": name,
        "fileSize": size,
        "hash": "aabbccddeeff00112233445566778899",
        "lastModified": "2026-12-01T10:20:30.000Z",
    }


ALLOWED_FILE = "ClientSettings.Sav"
RESTRICTED_FILE = "ClientSettingsSwitch.Sav"
UUID_FILE = "0f0e0d0c-0b0a-0908-0706-050403020100_r1_a2.sav"

UPLOAD_PAYLOAD = UPLOAD_BYTES


class StubServer:
    """One request per connection; every connection takes the next scripted action."""

    def __init__(self, script: list[dict]) -> None:
        self.script = script
        self.requests: list[dict] = []
        self.index = 0
        self.socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self.socket.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        self.socket.bind(("127.0.0.1", 0))
        self.socket.listen(16)
        self.socket.settimeout(0.1)
        self.port = self.socket.getsockname()[1]
        self.closed = False
        self.thread = threading.Thread(target=self._serve, daemon=True)

    def start(self) -> "StubServer":
        self.thread.start()
        return self

    def stop(self) -> None:
        self.closed = True
        try:
            self.socket.close()
        except OSError:
            pass
        self.thread.join(timeout=2)

    def _serve(self) -> None:
        while not self.closed:
            try:
                conn, _ = self.socket.accept()
            except socket.timeout:
                continue
            except OSError:
                return
            with conn:
                try:
                    self._handle(conn)
                except OSError:
                    pass

    def _handle(self, conn: socket.socket) -> None:
        data = b""
        while b"\r\n\r\n" not in data:
            chunk = conn.recv(65536)
            if not chunk:
                return
            data += chunk
        head, rest = data.split(b"\r\n\r\n", 1)
        length = 0
        for line in head.split(b"\r\n")[1:]:
            key, _, value = line.partition(b":")
            if key.strip().lower() == b"content-length":
                length = int(value.strip())

        step = self.script[self.index]
        self.index += 1

        if step["kind"] == "close_mid_body":
            need = step["after"]
            while len(rest) < need:
                chunk = conn.recv(65536)
                if not chunk:
                    break
                rest += chunk
            self.requests.append({
                "headers": head + b"\r\n\r\n",
                "body": b"",
                "compare": "headers",
            })
            return

        while len(rest) < length:
            chunk = conn.recv(65536)
            if not chunk:
                break
            rest += chunk
        self.requests.append({
            "headers": head + b"\r\n\r\n",
            "body": rest[:length],
            "compare": "exact",
        })
        if step["kind"] == "respond":
            conn.sendall(step["raw"])


def encode_script(script: list[dict]) -> list[dict]:
    encoded = []
    for step in script:
        if step["kind"] == "respond":
            encoded.append({"kind": "respond", "bytes_b64": base64.b64encode(step["raw"]).decode()})
        else:
            encoded.append({key: value for key, value in step.items() if key != "raw"})
    return encoded


def encode_requests(captured: list[dict]) -> list[dict]:
    return [
        {
            "headers_b64": base64.b64encode(normalize_bytes(item["headers"])).decode(),
            "body_b64": base64.b64encode(item["body"]).decode(),
            "compare": item["compare"],
        }
        for item in captured
    ]


def prepare(stub: StubServer, token: str | None = "test-access-token",
            account: str | None = "account-1234") -> None:
    base = "http://127.0.0.1:%d" % stub.port
    backend.AUTH.clear_session()
    backend.AUTH.access_token = token
    backend.AUTH.account_id = account
    backend.CLOUD.base_url = base
    backend.ACCOUNT_BASE_URL = base


def run_case(name: str, script: list[dict], action) -> dict:
    stub = StubServer(script).start()
    prepare(stub, token=None if name == "list_without_token" else "test-access-token")
    try:
        expected = action()
    except Exception as exc:  # noqa: BLE001 - the fixtures store exactly what Python raises
        # A dropped connection has no stable text: requests names its own exception classes and
        # the socket error depends on the kernel. The port keeps the same first words and the
        # test compares only those.
        if name in {"upload_connection_lost", "upload_partial_body"}:
            expected = {"type": "message_prefix", "value": "Upload failed: "}
        else:
            expected = {"type": "message", "value": normalize_text(str(exc))}
    finally:
        stub.stop()
    if stub.index != len(script):
        raise SystemExit("%s used %d of %d responses" % (name, stub.index, len(script)))
    return {
        "name": name,
        "script": encode_script(script),
        "requests": encode_requests(stub.requests),
        "expected": expected,
    }


def main() -> None:
    cases = []

    # Listing ------------------------------------------------------------------------------
    cases.append(run_case(
        "list_empty_array",
        [{"kind": "respond", "raw": response(body=b"[]")}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_empty_folder",
        [{"kind": "respond", "raw": response(body=b'{"files": []}')}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_files_filtered",
        [{"kind": "respond", "raw": response(body=json_body([
            file_entry(ALLOWED_FILE),
            file_entry(RESTRICTED_FILE),
            file_entry(UUID_FILE),
            file_entry("PlayerSettings.Sav", 42),
            file_entry("Gr\u00fc\u00dfe \U0001F600.Sav", 7),
        ]))}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_unexpected_format",
        [{"kind": "respond", "raw": response(body=b'{"unexpected": 1}')}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_redirects",
        [
            {"kind": "respond", "raw": response(
                status=302, reason="Found",
                body=b"",
                content_type=None,
                extra_headers=("Location: /fortnite/api/cloudstorage/user/account-1234",),
            )},
            {"kind": "respond", "raw": response(body=json_body([file_entry(ALLOWED_FILE)]))},
        ],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_gzip",
        [{"kind": "respond", "raw": response(
            # The timestamp stays fixed, so the recorded bytes are the same on every run.
            body=gzip.compress(json_body([file_entry(ALLOWED_FILE)]), mtime=RECORDED_AT),
            extra_headers=("Content-Encoding: gzip",),
        )}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_expired_token_401",
        [{"kind": "respond", "raw": response(status=401, reason="Unauthorized", body=json_body({
            "errorMessage": "Token is expired",
            "errorCode": "errors.com.epicgames.account.auth_token.need_to_refresh",
            "numericErrorCode": 18007,
            "messageVars": [],
        }))}],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))
    cases.append(run_case(
        "list_without_token",
        [],
        lambda: {"type": "json", "value": normalize_text(backend.list_files_json())},
    ))

    # Downloading --------------------------------------------------------------------------
    cases.append(run_case(
        "download_file",
        [{"kind": "respond", "raw": response(
            body=b"SAV-BYTES\x00\x01\x02",
            content_type="application/octet-stream",
        )}],
        lambda: {"type": "bytes", "value": base64.b64encode(
            backend.download_file_bytes(ALLOWED_FILE)).decode()},
    ))
    cases.append(run_case(
        "download_encoded_name",
        [{"kind": "respond", "raw": response(
            body=b"ENCODED-NAME-BYTES",
            content_type="application/octet-stream",
        )}],
        lambda: {"type": "bytes", "value": base64.b64encode(
            backend.download_file_bytes("Landon Settings+\u00fc.Sav")).decode()},
    ))
    cases.append(run_case(
        "download_forbidden_403",
        [{"kind": "respond", "raw": response(status=403, reason="Forbidden", body=json_body({
            "errorMessage": "You are not allowed to download this file",
            "errorCode": "errors.com.epicgames.cloudstorage.forbidden",
            "numericErrorCode": 18003,
        }))}],
        lambda: {"type": "message", "value": normalize_text(
            backend.download_file_bytes(ALLOWED_FILE).decode("latin-1"))},
    ))
    cases.append(run_case(
        "download_restricted",
        [],
        lambda: backend.download_file_bytes(RESTRICTED_FILE),
    ))

    # Uploading ----------------------------------------------------------------------------
    def upload() -> dict:
        return {"type": "message", "value": normalize_text(
            backend.upload_file_bytes(ALLOWED_FILE, UPLOAD_PAYLOAD))}

    cases.append(run_case(
        "upload_new",
        [
            {"kind": "respond", "raw": response(body=b"[]")},
            {"kind": "respond", "raw": response(body=b"", content_type=None)},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_replace",
        [
            {"kind": "respond", "raw": response(body=json_body([
                file_entry(ALLOWED_FILE),
                file_entry(RESTRICTED_FILE),
            ]))},
            {"kind": "respond", "raw": response(body=b"", content_type=None)},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_conflict_409",
        [
            {"kind": "respond", "raw": response(body=b"[]")},
            {"kind": "respond", "raw": response(status=409, reason="Conflict", body=json_body({
                "errorMessage": "The file is already there",
                "errorCode": "errors.com.epicgames.cloudstorage.conflict",
                "numericErrorCode": 18009,
            }))},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_expired_token_401",
        [
            {"kind": "respond", "raw": response(status=401, reason="Unauthorized", body=json_body({
                "errorMessage": "Token is expired",
                "errorCode": "errors.com.epicgames.account.auth_token.need_to_refresh",
            }))},
            {"kind": "respond", "raw": response(status=401, reason="Unauthorized", body=json_body({
                "errorMessage": "Token is expired",
                "errorCode": "errors.com.epicgames.account.auth_token.need_to_refresh",
            }))},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_forbidden_403",
        [
            {"kind": "respond", "raw": response(body=b"[]")},
            {"kind": "respond", "raw": response(status=403, reason="Forbidden", body=json_body({
                "errorMessage": "You are not allowed to upload this file",
                "errorCode": "errors.com.epicgames.cloudstorage.forbidden",
            }))},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_connection_lost",
        [
            {"kind": "respond", "raw": response(body=b"[]")},
            {"kind": "close"},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_partial_body",
        [
            {"kind": "respond", "raw": response(body=b"[]")},
            {"kind": "close_mid_body", "after": 8},
        ],
        upload,
    ))
    cases.append(run_case(
        "upload_restricted",
        [],
        lambda: backend.upload_file_bytes(RESTRICTED_FILE, UPLOAD_PAYLOAD),
    ))

    # Deleting -----------------------------------------------------------------------------
    cases.append(run_case(
        "delete_ok",
        [{"kind": "respond", "raw": response(status=204, reason="No Content", body=b"",
                                              content_type=None)}],
        lambda: {"type": "message", "value": normalize_text(backend.delete_file(ALLOWED_FILE))},
    ))
    cases.append(run_case(
        "delete_forbidden_403",
        [{"kind": "respond", "raw": response(status=403, reason="Forbidden", body=json_body({
            "errorMessage": "You are not allowed to delete this file",
            "errorCode": "errors.com.epicgames.cloudstorage.forbidden",
        }))}],
        lambda: {"type": "message", "value": normalize_text(backend.delete_file(ALLOWED_FILE))},
    ))

    # Signing in ---------------------------------------------------------------------------
    cases.append(run_case(
        "token_exchange_ok",
        [{"kind": "respond", "raw": response(body=json_body({
            "access_token": "new-access-token",
            "expires_in": 7200,
            "expires_at": "2026-12-11T20:00:00.000Z",
            "token_type": "bearer",
            "refresh_token": "new-refresh-token",
            "refresh_expires": 3600,
            "refresh_expires_at": "2026-12-11T19:00:00.000Z",
            "account_id": "account-5678",
            "client_id": backend.CLIENT_ID,
            "internal_client": False,
            "client_service": "fortnite",
            "displayName": "Landon",
            "app": "fortnite",
            "in_app_id": "account-5678",
            "device_id": "device-1234",
        }))}],
        lambda: {"type": "json", "value": normalize_text(
            backend.exchange_code_login_json("abc%2Bdef%20ghi"))},
    ))
    cases.append(run_case(
        "token_exchange_error",
        [{"kind": "respond", "raw": response(status=400, reason="Bad Request", body=json_body({
            "errorMessage": "Invalid authorization code",
            "errorCode": "errors.com.epicgames.account.oauth.invalid_grant",
            "numericErrorCode": 1013,
        }))}],
        lambda: {"type": "json", "value": normalize_text(
            backend.exchange_code_login_json("bad-code"))},
    ))
    cases.append(run_case(
        "verify_ok",
        [{"kind": "respond", "raw": response(body=b"{}")}],
        lambda: {"type": "boolean", "value": "true" if backend.verify_token() else "false"},
    ))
    cases.append(run_case(
        "verify_invalid",
        [{"kind": "respond", "raw": response(status=401, reason="Unauthorized", body=json_body({
            "errorMessage": "Token is expired",
            "errorCode": "errors.com.epicgames.account.auth_token.need_to_refresh",
        }))}],
        lambda: {"type": "boolean", "value": "true" if backend.verify_token() else "false"},
    ))

    # Sizes the app shows ------------------------------------------------------------------
    sizes = []
    for count in (0, 1, 1023, 1024, 1536, 1048576, 1310720, 1572864, 10485760, 123456789):
        sizes.append({"bytes": count, "text": backend.format_size(count)})

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    payload = json.dumps({
        "python": sys.version.split()[0],
        "requests": requests.__version__,
        "user_agent": requests.utils.default_headers()["User-Agent"],
        "sizes": sizes,
        "cases": cases,
    }, separators=(",", ":")).encode("utf-8")
    # The fixture is mostly repeated request heads, so it is gzipped to keep the repository
    # small, then written as base64 text so it stays a reviewable text file. mtime=0 makes the
    # bytes reproducible. The Kotlin test base64-decodes it and opens it with GZIPInputStream.
    OUTPUT.write_text(
        base64.encodebytes(gzip.compress(payload, 9, mtime=0)).decode("ascii"),
        encoding="ascii",
    )

    request_count = sum(len(case["requests"]) for case in cases)
    print("wrote %d cases with %d recorded requests to %s (%d bytes)" % (
        len(cases), request_count, OUTPUT.relative_to(REPO), OUTPUT.stat().st_size))


if __name__ == "__main__":
    main()
