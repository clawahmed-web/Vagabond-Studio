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


if __name__ == "__main__":
    unittest.main()
