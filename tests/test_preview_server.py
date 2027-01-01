import http.client
import json
import socket
import time
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from urllib.parse import urlsplit

from tools.preview_server import LocalPreviewServer
from tools.preview_transport import MAX_PREVIEW_REQUEST_BYTES, PreviewTransportError


class LocalPreviewServerTests(unittest.TestCase):
    def setUp(self):
        self.request = {
            "version": 1,
            "scene": {"version": 1, "objects": [
                {"id": "box", "type": "rect", "x": 0, "y": 0, "width": 10, "height": 8}
            ]},
            "timeline": {"version": 1, "fps": 30, "duration": 10, "tracks": [
                {"object_id": "box", "property": "x", "keys": [
                    {"frame": 0, "value": 0}, {"frame": 30, "value": 30}
                ]}
            ]},
            "frame": 15,
        }

    def post(self, host, *, origin=None, token=None, body=None):
        payload = json.dumps(self.request).encode("utf-8") if body is None else body
        headers = {
            "Content-Type": "application/json",
            "Origin": host.origin if origin is None else origin,
            "X-Preview-Session": host.session_token if token is None else token,
        }
        return urlopen(Request(host.origin + "/preview", data=payload, headers=headers, method="POST"))

    def test_loopback_host_dispatches_bounded_declarative_request(self):
        with LocalPreviewServer() as host:
            response = self.post(host)
            self.assertEqual(response.status, 200)
            self.assertEqual(response.headers.get("Cache-Control"), "no-store")
            self.assertIsNone(response.headers.get("Access-Control-Allow-Origin"))
            result = json.loads(response.read())
            self.assertEqual(result["frame"], 15)
            self.assertEqual(result["scene"]["objects"][0]["x"], 15.0)

    def test_rejects_wrong_origin_and_session(self):
        with LocalPreviewServer() as host:
            for kwargs in (
                {"origin": "http://example.com"},
                {"token": "wrong-token"},
            ):
                with self.subTest(kwargs=kwargs):
                    with self.assertRaises(HTTPError) as error:
                        self.post(host, **kwargs)
                    self.assertEqual(error.exception.code, 400)

    def test_rejects_oversized_request_before_reading_body(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            connection = http.client.HTTPConnection(parsed.hostname, parsed.port, timeout=5)
            try:
                connection.putrequest("POST", "/preview")
                connection.putheader("Content-Type", "application/json")
                connection.putheader("Origin", host.origin)
                connection.putheader("X-Preview-Session", host.session_token)
                connection.putheader("Content-Length", str(MAX_PREVIEW_REQUEST_BYTES + 1))
                connection.endheaders()
                response = connection.getresponse()
                self.assertEqual(response.status, 413)
                self.assertEqual(response.read(), b"")
            finally:
                connection.close()

    def test_rejects_unknown_route_and_non_declarative_payload(self):
        with LocalPreviewServer() as host:
            with self.assertRaises(HTTPError) as route_error:
                urlopen(Request(host.origin + "/other", data=b"{}", method="POST"))
            self.assertEqual(route_error.exception.code, 404)
            with self.assertRaises(HTTPError) as payload_error:
                self.post(host, body=b'{"version":1,"script":"not executable"}')
            self.assertEqual(payload_error.exception.code, 400)

    def test_rejects_incomplete_request_body(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                connection.settimeout(5)
                headers = (
                    "POST /preview HTTP/1.1\r\n"
                    f"Host: {parsed.netloc}\r\n"
                    f"Origin: {host.origin}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n"
                    "Content-Type: application/json\r\n"
                    "Content-Length: 10\r\n"
                    "Connection: close\r\n\r\n"
                ).encode("ascii")
                connection.sendall(headers + b"{}")
                connection.shutdown(socket.SHUT_WR)
                response = connection.recv(4096).decode("iso-8859-1")
            self.assertIn("HTTP/1.1 400", response)

    def test_rejects_oversized_http_header_line(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                connection.settimeout(5)
                headers = (
                    b"GET /preview HTTP/1.1\r\n"
                    + f"Host: {parsed.netloc}\r\n".encode("ascii")
                    + b"X-Oversized-Header: " + (b"x" * 65_536) + b"\r\nConnection: close\r\n\r\n"
                )
                connection.sendall(headers)
                response = connection.recv(4096).decode("iso-8859-1")
            self.assertIn("HTTP/1.1 431", response, "oversized header lines must be rejected before route dispatch")

    def test_rejects_excessive_http_header_count(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                connection.settimeout(5)
                headers = (
                    "GET /preview HTTP/1.1\r\n"
                    f"Host: {parsed.netloc}\r\n"
                    + "".join(f"X-Bounded-Test-{index}: value\r\n" for index in range(101))
                    + "Connection: close\r\n\r\n"
                ).encode("ascii")
                connection.sendall(headers)
                response = connection.recv(4096).decode("iso-8859-1")
            self.assertIn("HTTP/1.1 431", response, "excessive header count must be rejected before route dispatch")

    def test_rejects_oversized_http_request_line(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                connection.settimeout(5)
                request_line = b"GET /" + (b"x" * 65_540) + b" HTTP/1.1\r\n\r\n"
                connection.sendall(request_line)
                response = connection.recv(4096).decode("iso-8859-1")
            self.assertIn("HTTP/1.1 414", response, "oversized request lines must be rejected before route dispatch")

    def test_rejects_incomplete_headers_after_bounded_read_timeout(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=8) as connection:
                connection.settimeout(8)
                connection.sendall(
                    (
                        "POST /preview HTTP/1.1\r\n"
                        f"Host: {parsed.netloc}\r\n"
                        "Content-Type: application/json\r\n"
                    ).encode("ascii")
                )
                started = time.monotonic()
                response = connection.recv(4096)
                elapsed = time.monotonic() - started
            self.assertEqual(response, b"", "incomplete headers must be closed without an HTTP response")
            self.assertGreaterEqual(elapsed, 4.0, "the server should enforce its configured header-read timeout")
            self.assertLess(elapsed, 7.0, "an incomplete header must not retain a handler thread indefinitely")

    def test_rejects_body_that_stalls_past_read_timeout(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            with socket.create_connection((parsed.hostname, parsed.port), timeout=8) as connection:
                connection.settimeout(8)
                headers = (
                    "POST /preview HTTP/1.1\r\n"
                    f"Host: {parsed.netloc}\r\n"
                    f"Origin: {host.origin}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n"
                    "Content-Type: application/json\r\n"
                    "Content-Length: 10\r\n"
                    "Connection: close\r\n\r\n"
                ).encode("ascii")
                connection.sendall(headers + b"{}")
                started = time.monotonic()
                response = connection.recv(4096).decode("iso-8859-1")
                elapsed = time.monotonic() - started
            self.assertIn("HTTP/1.1 400", response)
            self.assertLess(elapsed, 7.0, "stalled request must be rejected within the server read-timeout budget")

    def test_rejects_ambiguous_http_request_framing(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            requests = (
                (
                    "Content-Length: 2\r\n"
                    "Content-Length: 2\r\n",
                    411,
                ),
                (
                    "Content-Length: 0\r\n"
                    "Transfer-Encoding: chunked\r\n",
                    400,
                ),
            )
            for framing_headers, expected_status in requests:
                with self.subTest(expected_status=expected_status):
                    with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                        connection.settimeout(5)
                        headers = (
                            "POST /preview HTTP/1.1\r\n"
                            f"Host: {parsed.netloc}\r\n"
                            f"Origin: {host.origin}\r\n"
                            f"X-Preview-Session: {host.session_token}\r\n"
                            "Content-Type: application/json\r\n"
                            + framing_headers
                            + "Connection: close\r\n\r\n"
                        ).encode("ascii")
                        connection.sendall(headers)
                        response = connection.recv(4096).decode("iso-8859-1")
                    self.assertIn(f"HTTP/1.1 {expected_status}", response)

    def test_rejects_duplicate_origin_and_session_headers(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            requests = (
                (
                    f"Origin: {host.origin}\r\n"
                    f"Origin: {host.origin}\r\n",
                    f"X-Preview-Session: {host.session_token}\r\n",
                ),
                (
                    f"Origin: {host.origin}\r\n",
                    f"X-Preview-Session: {host.session_token}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n",
                ),
            )
            for origin_headers, token_headers in requests:
                with self.subTest(origin_headers=origin_headers, token_headers=token_headers):
                    with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                        connection.settimeout(5)
                        headers = (
                            "POST /preview HTTP/1.1\r\n"
                            f"Host: {parsed.netloc}\r\n"
                            + origin_headers
                            + token_headers
                            + "Content-Type: application/json\r\n"
                            "Content-Length: 2\r\n"
                            "Connection: close\r\n\r\n"
                            "{}"
                        ).encode("ascii")
                        connection.sendall(headers)
                        response = connection.recv(4096).decode("iso-8859-1")
                    self.assertIn("HTTP/1.1 400", response)

    def test_rejects_missing_or_malformed_http_metadata(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            cases = (
                (
                    f"Origin: {host.origin}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n"
                    "Content-Type: application/json\r\n"
                    "Connection: close\r\n\r\n",
                    411,
                ),
                (
                    f"Origin: {host.origin}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n"
                    "Content-Type: application/json\r\n"
                    "Content-Length: +2\r\n"
                    "Connection: close\r\n\r\n",
                    411,
                ),
                (
                    f"Origin: {host.origin}\r\n"
                    f"X-Preview-Session: {host.session_token}\r\n"
                    "Content-Type: application/json\r\n"
                    "Content-Type: application/json\r\n"
                    "Content-Length: 2\r\n"
                    "Connection: close\r\n\r\n{}",
                    415,
                ),
            )
            for framing_headers, expected_status in cases:
                with self.subTest(expected_status=expected_status):
                    with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                        connection.settimeout(5)
                        request = (
                            "POST /preview HTTP/1.1\r\n"
                            f"Host: {parsed.netloc}\r\n"
                            + framing_headers
                        ).encode("ascii")
                        connection.sendall(request)
                        response = connection.recv(4096).decode("iso-8859-1")
                    self.assertIn(f"HTTP/1.1 {expected_status}", response)

    def test_rejects_missing_duplicate_and_mismatched_host_headers(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            cases = (
                ("", 400),
                (f"Host: {parsed.netloc}\r\nHost: {parsed.netloc}\r\n", 400),
                ("Host: example.com\r\n", 400),
            )
            for host_headers, expected_status in cases:
                with self.subTest(host_headers=host_headers):
                    with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                        connection.settimeout(5)
                        request = (
                            "POST /preview HTTP/1.1\r\n"
                            + host_headers
                            + f"Origin: {host.origin}\r\n"
                            + f"X-Preview-Session: {host.session_token}\r\n"
                            + "Content-Type: application/json\r\n"
                            + "Content-Length: 2\r\n"
                            + "Connection: close\r\n\r\n{}"
                        ).encode("ascii")
                        connection.sendall(request)
                        response = connection.recv(4096).decode("iso-8859-1")
                    self.assertIn(f"HTTP/1.1 {expected_status}", response)

    def test_rejects_expect_headers_without_sending_continue(self):
        with LocalPreviewServer() as host:
            parsed = urlsplit(host.origin)
            for expectation in ("100-continue", "something-else"):
                with self.subTest(expectation=expectation):
                    with socket.create_connection((parsed.hostname, parsed.port), timeout=5) as connection:
                        connection.settimeout(5)
                        request = (
                            "POST /preview HTTP/1.1\r\n"
                            f"Host: {parsed.netloc}\r\n"
                            f"Origin: {host.origin}\r\n"
                            f"X-Preview-Session: {host.session_token}\r\n"
                            "Content-Type: application/json\r\n"
                            "Content-Length: 2\r\n"
                            f"Expect: {expectation}\r\n"
                            "Connection: close\r\n\r\n"
                        ).encode("ascii")
                        connection.sendall(request)
                        response = connection.recv(4096).decode("iso-8859-1")
                    self.assertIn("HTTP/1.1 417", response)
                    self.assertNotIn("HTTP/1.1 100", response)

    def test_host_requires_loopback_ip_and_shutdown_is_deterministic(self):
        with self.assertRaises(PreviewTransportError):
            LocalPreviewServer("0.0.0.0")
        host = LocalPreviewServer()
        origin = host.start()
        self.assertTrue(host.is_running)
        with self.assertRaises(PreviewTransportError):
            host.start()
        host.close()
        self.assertFalse(host.is_running)
        with self.assertRaises(PreviewTransportError):
            host.start()
        self.assertTrue(origin.startswith("http://127.0.0.1:"))


if __name__ == "__main__":
    unittest.main()
