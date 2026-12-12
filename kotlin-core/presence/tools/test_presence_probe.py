"""Self-test for presence_probe.py. No network.

Run from this folder:

    python3 -m unittest -v
"""

import io
import unittest

import presence_probe as probe

ACCOUNT = "0123456789abcdef0123456789abcdef"
CODE = "abcdef0123456789abcdef0123456789"


class TokenBodyTest(unittest.TestCase):
    def test_body_is_the_exact_live_string(self):
        expected = (
            "grant_type=exchange_code"
            "&exchange_code=abcdef0123456789abcdef0123456789"
            "&deployment_id=62a9473a2dca46b29ccf17577fcf42d7"
            "&token_type=epic_id"
            "&scope=basic_profile+friends_list+presence"
        )
        self.assertEqual(expected, probe.token_body(CODE))

    def test_the_code_is_form_escaped(self):
        self.assertIn("&exchange_code=a+b%2Bc&", probe.token_body("a b+c") + "&")

    def test_basic_auth_is_the_fortnite_pc_client(self):
        self.assertEqual(
            "Basic ZWM2ODRiOGM2ODdmNDc5ZmFkZWEzY2IyYWQ4M2Y1YzY6ZTFmMzFjMjExZjI4NDEzMTg2MjYyZDM3YTEzZmM4NGQ=",
            probe.basic_auth(),
        )

    def test_token_calls_have_the_proven_addresses(self):
        self.assertEqual(
            "https://account-public-service-prod.ol.epicgames.com/account/api/oauth/exchange",
            probe.EXCHANGE_URL,
        )
        self.assertEqual("https://api.epicgames.dev/epic/oauth/v2/token", probe.TOKEN_URL)


class HandshakeTest(unittest.TestCase):
    def test_header_names_and_order(self):
        text = probe.handshake_request("eos-token", "test-key")
        lines = [line for line in text.split("\r\n") if line]
        self.assertEqual("GET / HTTP/1.1", lines[0])
        names = [line.split(":", 1)[0] for line in lines[1:]]
        self.assertEqual(
            [
                "Host",
                "Upgrade",
                "Connection",
                "Sec-WebSocket-Key",
                "Sec-WebSocket-Version",
                "Authorization",
                "Epic-Connect-Device-Id",
                "Epic-Connect-Protocol",
            ],
            names,
        )

    def test_the_device_id_header_is_sent_empty(self):
        text = probe.handshake_request("eos-token", "test-key")
        self.assertIn("Epic-Connect-Device-Id: \r\n", text)
        self.assertIn("Epic-Connect-Protocol: stomp\r\n", text)
        self.assertIn("Authorization: Bearer eos-token\r\n", text)
        self.assertTrue(text.endswith("\r\n\r\n"))


class FrameTest(unittest.TestCase):
    def test_masked_text_frame_reads_back(self):
        payload = b"CONNECT\naccept-version:1.2\n\n\x00"
        frame = probe.encode_frame(probe.OP_TEXT, payload, b"\x01\x02\x03\x04")
        self.assertEqual(0x81, frame[0])
        self.assertTrue(frame[1] & 0x80, "a client frame is masked")
        decoded = probe.read_frame(io.BytesIO(frame))
        self.assertEqual(probe.OP_TEXT, decoded.opcode)
        self.assertTrue(decoded.masked)
        self.assertTrue(decoded.fin)
        self.assertEqual(payload, decoded.payload)

    def test_server_frame_with_130_byte_payload(self):
        payload = bytes(index % 256 for index in range(130))
        frame = bytes([0x81, 126]) + (130).to_bytes(2, "big") + payload
        decoded = probe.read_frame(io.BytesIO(frame))
        self.assertEqual(probe.OP_TEXT, decoded.opcode)
        self.assertFalse(decoded.masked)
        self.assertEqual(payload, decoded.payload)

    def test_a_short_payload_uses_the_one_byte_length(self):
        frame = probe.encode_frame(probe.OP_TEXT, b"hi", b"\x00\x00\x00\x00")
        self.assertEqual(2, frame[1] & 0x7F)
        self.assertEqual(b"hi", probe.read_frame(io.BytesIO(frame)).payload)


class StompTest(unittest.TestCase):
    def test_connect_frame_ends_with_a_nul(self):
        frame = probe.connect_frame()
        self.assertTrue(frame.startswith("CONNECT\n"))
        self.assertTrue(frame.endswith("\x00"))
        self.assertIn("accept-version:1.2\n", frame)

    def test_subscribe_frame_names_the_account(self):
        frame = probe.subscribe_frame(ACCOUNT)
        self.assertTrue(frame.startswith("SUBSCRIBE\n"))
        self.assertTrue(frame.endswith("\x00"))
        self.assertIn("id:presence\n", frame)
        self.assertIn(
            "destination:62a9473a2dca46b29ccf17577fcf42d7/account/" + ACCOUNT + "\n",
            frame,
        )


class RestUrlTest(unittest.TestCase):
    def test_documented_rest_read(self):
        self.assertEqual(
            "https://presence-public-service-prod.ol.epicgames.com"
            "/presence/api/v1/_/" + ACCOUNT + "/presence?circle=self",
            probe.presence_rest_url(ACCOUNT),
        )


if __name__ == "__main__":
    unittest.main()
