import unittest

from tools.preview_request_policy import (
    generate_preview_session_token,
    validate_local_preview_request_metadata,
)
from tools.preview_transport import PreviewTransportError


class PreviewRequestPolicyTests(unittest.TestCase):
    def setUp(self):
        self.origin = "http://127.0.0.1:43127"
        self.token = "a" * 48
        self.metadata = {
            "method": "POST",
            "origin": self.origin,
            "session_token": self.token,
            "content_length": 256,
        }

    def validate(self, metadata=None, **kwargs):
        return validate_local_preview_request_metadata(
            self.metadata if metadata is None else metadata,
            expected_origin=kwargs.get("expected_origin", self.origin),
            expected_session_token=kwargs.get("expected_session_token", self.token),
            max_bytes=kwargs.get("max_bytes", 2_000_000),
        )

    def test_accepts_exact_loopback_origin_session_and_bounded_post(self):
        self.assertIsNone(self.validate())

    def test_rejects_non_loopback_or_malformed_configured_origin(self):
        for origin in (
            "http://example.com:43127",
            "http://127.0.0.1.evil:43127",
            "http://user@127.0.0.1:43127",
            "http://127.0.0.1:43127/path",
            "null",
            "http://127.0.0.1:0",
        ):
            with self.subTest(origin=origin):
                with self.assertRaises(PreviewTransportError):
                    self.validate(expected_origin=origin)

    def test_rejects_wrong_or_non_loopback_request_origin(self):
        for origin in ("http://localhost:43127", "http://example.com", "null"):
            metadata = dict(self.metadata, origin=origin)
            with self.subTest(origin=origin):
                with self.assertRaises(PreviewTransportError):
                    self.validate(metadata)

    def test_rejects_wrong_method_and_unknown_metadata_fields(self):
        for metadata in (
            dict(self.metadata, method="GET"),
            dict(self.metadata, script="not accepted"),
            {key: value for key, value in self.metadata.items() if key != "origin"},
        ):
            with self.subTest(metadata=metadata):
                with self.assertRaises(PreviewTransportError):
                    self.validate(metadata)

    def test_rejects_missing_short_non_ascii_and_wrong_session_tokens(self):
        for token in (None, "", "short", "é" * 40, "b" * 48, "a" * 47 + " ", "a" * 47 + "+"):
            metadata = dict(self.metadata, session_token=token)
            with self.subTest(token=token):
                with self.assertRaises(PreviewTransportError):
                    self.validate(metadata)

    def test_rejects_invalid_content_lengths(self):
        for length in (-1, 2_000_001, True, 1.5, "256", None):
            metadata = dict(self.metadata, content_length=length)
            with self.subTest(length=length):
                with self.assertRaises(PreviewTransportError):
                    self.validate(metadata)

    def test_rejects_invalid_configured_session_and_budget(self):
        for token in ("short", "é" * 40, "a" * 31, "a" * 257, "a" * 47 + " "):
            with self.subTest(token=token):
                with self.assertRaises(PreviewTransportError):
                    self.validate(expected_session_token=token)
        for budget in (0, -1, 2_000_001, True):
            with self.subTest(budget=budget):
                with self.assertRaises(PreviewTransportError):
                    self.validate(max_bytes=budget)

    def test_accepts_url_safe_session_token_alphabet(self):
        token = "Abcdef0123456789_-Abcdef0123456789_-Abcdef01"
        metadata = dict(self.metadata, session_token=token)
        self.assertIsNone(self.validate(metadata, expected_session_token=token))

    def test_generated_session_tokens_are_url_safe_and_accepted(self):
        first = generate_preview_session_token()
        second = generate_preview_session_token()
        self.assertNotEqual(first, second)
        self.assertGreaterEqual(len(first), 32)
        self.assertLessEqual(len(first), 256)
        for token in (first, second):
            metadata = dict(self.metadata, session_token=token)
            self.assertIsNone(self.validate(metadata, expected_session_token=token))
            self.assertTrue(all(
                "A" <= char <= "Z" or "a" <= char <= "z" or
                "0" <= char <= "9" or char in "-_"
                for char in token
            ))

    def test_accepts_ipv6_loopback_origin(self):
        origin = "http://[::1]:43127"
        metadata = dict(self.metadata, origin=origin)
        self.assertIsNone(self.validate(metadata, expected_origin=origin))


if __name__ == "__main__":
    unittest.main()
