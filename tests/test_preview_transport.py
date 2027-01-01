import json
import unittest

from tools.preview_transport import (
    MAX_PREVIEW_RESPONSE_BYTES,
    PreviewTransportError,
    encode_preview_response,
)


class PreviewTransportTests(unittest.TestCase):
    def setUp(self):
        self.response = {"version": 1, "frame": 3, "scene": {"objects": []}}

    def test_encodes_deterministic_utf8_json(self):
        first = encode_preview_response(self.response)
        second = encode_preview_response(self.response)
        self.assertEqual(first, second)
        self.assertEqual(json.loads(first), self.response)

    def test_rejects_extra_envelope_fields(self):
        with self.assertRaises(PreviewTransportError):
            encode_preview_response(dict(self.response, script="not executable"))

    def test_rejects_non_finite_values(self):
        response = {"version": 1, "frame": 3, "scene": {"value": float("nan")}}
        with self.assertRaises(PreviewTransportError):
            encode_preview_response(response)

    def test_rejects_oversized_payload(self):
        response = {"version": 1, "frame": 3, "scene": {"text": "x" * 100}}
        with self.assertRaises(PreviewTransportError):
            encode_preview_response(response, max_bytes=32)

    def test_budget_cannot_exceed_global_cap(self):
        with self.assertRaises(PreviewTransportError):
            encode_preview_response(self.response, max_bytes=MAX_PREVIEW_RESPONSE_BYTES + 1)

    def test_decode_round_trip_and_rejects_non_bytes(self):
        from tools.preview_transport import decode_preview_response
        encoded = encode_preview_response(self.response)
        self.assertEqual(decode_preview_response(encoded), self.response)
        with self.assertRaises(PreviewTransportError):
            decode_preview_response(encoded.decode("utf-8"))

    def test_decode_rejects_invalid_utf8_and_oversized_payload(self):
        from tools.preview_transport import decode_preview_response
        with self.assertRaises(PreviewTransportError):
            decode_preview_response(b"\\xff")
        with self.assertRaises(PreviewTransportError):
            decode_preview_response(b" " * 33, max_bytes=32)

    def test_decode_rejects_duplicate_keys_and_non_finite_values(self):
        from tools.preview_transport import decode_preview_response
        for payload in (
            b'{"version":1,"frame":1,"frame":2,"scene":{}}',
            b'{"version":1,"frame":1,"scene":{"x":NaN}}',
        ):
            with self.subTest(payload=payload):
                with self.assertRaises(PreviewTransportError):
                    decode_preview_response(payload)

    def test_decode_rejects_invalid_envelope_types(self):
        from tools.preview_transport import decode_preview_response
        for response in (
            {"version": True, "frame": 1, "scene": {}},
            {"version": 1, "frame": False, "scene": {}},
            {"version": 1, "frame": 1, "scene": []},
            {"version": 2, "frame": 1, "scene": {}},
        ):
            with self.subTest(response=response):
                with self.assertRaises(PreviewTransportError):
                    decode_preview_response(json.dumps(response).encode("utf-8"))


if __name__ == "__main__":
    unittest.main()
