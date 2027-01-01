import json
import unittest

from tools.preview_request_codec import (
    MAX_PREVIEW_REQUEST_BYTES,
    PreviewRequestDecodeError,
    decode_preview_request,
)


class PreviewRequestCodecTests(unittest.TestCase):
    def test_decodes_utf8_object(self):
        request = {"version": 1, "label": "مشهد"}
        self.assertEqual(decode_preview_request(json.dumps(request, ensure_ascii=False).encode()), request)

    def test_rejects_duplicate_keys_at_any_depth(self):
        for payload in (b'{"version":1,"version":1}', b'{"scene":{"x":1,"x":2}}'):
            with self.subTest(payload=payload):
                with self.assertRaises(PreviewRequestDecodeError):
                    decode_preview_request(payload)

    def test_rejects_non_object_roots(self):
        for payload in (b'[]', b'null', b'"scene"'):
            with self.subTest(payload=payload):
                with self.assertRaises(PreviewRequestDecodeError):
                    decode_preview_request(payload)

    def test_rejects_invalid_utf8_and_non_finite_constants(self):
        for payload in (b'{"x":"\\xff"}', b'{"x":NaN}', b'{"x":Infinity}'):
            with self.subTest(payload=payload):
                with self.assertRaises(PreviewRequestDecodeError):
                    decode_preview_request(payload)

    def test_enforces_payload_and_configured_budget(self):
        with self.assertRaises(PreviewRequestDecodeError):
            decode_preview_request(b'{"x":"12345"}', max_bytes=4)
        with self.assertRaises(PreviewRequestDecodeError):
            decode_preview_request(b'{}', max_bytes=MAX_PREVIEW_REQUEST_BYTES + 1)

    def test_rejects_empty_and_non_bytes_payloads(self):
        for payload in (b'', '{"version":1}'):
            with self.subTest(payload=payload):
                with self.assertRaises(PreviewRequestDecodeError):
                    decode_preview_request(payload)


if __name__ == "__main__":
    unittest.main()
