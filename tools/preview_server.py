"""Loopback-only HTTP host for bounded declarative preview requests.

The host accepts one fixed POST endpoint, requires an exact same-host Origin
and an in-memory cryptographic session token, and never executes user code.
"""
from __future__ import annotations

import ipaddress
import json
import re
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from typing import Any

from tools.preview_dispatch import dispatch_preview_request
from tools.preview_protocol import PreviewRequestError
from tools.preview_request_policy import (
    generate_preview_session_token,
    validate_local_preview_request_metadata,
)
from tools.preview_transport import (
    MAX_PREVIEW_REQUEST_BYTES,
    MAX_PREVIEW_RESPONSE_BYTES,
    PreviewTransportError,
    decode_preview_request,
    encode_preview_response,
)


class LocalPreviewServer:
    """Explicitly loopback-bound preview host with deterministic shutdown."""

    def __init__(self, host: str = "127.0.0.1") -> None:
        try:
            address = ipaddress.ip_address(host)
        except ValueError as exc:
            raise PreviewTransportError("preview host must be a loopback IP literal") from exc
        if not address.is_loopback or address.version != 4:
            raise PreviewTransportError("preview host must be the IPv4 loopback address")
        self._token = generate_preview_session_token()
        self._thread: threading.Thread | None = None
        self._closed = False
        owner = self

        class PreviewHandler(BaseHTTPRequestHandler):
            protocol_version = "HTTP/1.1"

            def log_message(self, format: str, *args: Any) -> None:
                # Do not emit request metadata or session-related diagnostics.
                return

            def _reply(self, status: int, payload: bytes = b"") -> None:
                self.send_response(status)
                self.send_header("Content-Type", "application/json; charset=utf-8")
                self.send_header("Content-Length", str(len(payload)))
                self.send_header("Cache-Control", "no-store")
                self.send_header("X-Content-Type-Options", "nosniff")
                self.send_header("Connection", "close")
                self.end_headers()
                if payload:
                    self.wfile.write(payload)
                self.close_connection = True

            def do_GET(self) -> None:
                self._reply(405)

            def do_OPTIONS(self) -> None:
                self._reply(405)

            def handle_expect_100(self) -> bool:
                # Never invite a body upload before request metadata is validated.
                self._reply(417)
                return False

            def do_POST(self) -> None:
                if self.headers.get_all("Expect"):
                    self._reply(417)
                    return
                self.connection.settimeout(5.0)
                if self.path != "/preview":
                    self._reply(404)
                    return
                hosts = self.headers.get_all("Host")
                expected_host = f"127.0.0.1:{owner._httpd.server_address[1]}"
                if hosts is None or len(hosts) != 1 or hosts[0].strip().lower() != expected_host:
                    self._reply(400)
                    return
                if self.headers.get_all("Transfer-Encoding"):
                    self._reply(400)
                    return
                lengths = self.headers.get_all("Content-Length")
                if lengths is None or len(lengths) != 1 or not re.fullmatch(r"[0-9]{1,10}", lengths[0]):
                    self._reply(411)
                    return
                length = int(lengths[0])
                if length > MAX_PREVIEW_REQUEST_BYTES:
                    self._reply(413)
                    return
                content_types = self.headers.get_all("Content-Type")
                if content_types is None or len(content_types) != 1 or content_types[0].split(";", 1)[0].strip().lower() != "application/json":
                    self._reply(415)
                    return
                origins = self.headers.get_all("Origin")
                tokens = self.headers.get_all("X-Preview-Session")
                origin = origins[0] if origins is not None and len(origins) == 1 else None
                token = tokens[0] if tokens is not None and len(tokens) == 1 else None
                try:
                    validate_local_preview_request_metadata(
                        {
                            "method": "POST",
                            "origin": origin,
                            "session_token": token,
                            "content_length": length,
                        },
                        expected_origin=owner.origin,
                        expected_session_token=owner._token,
                        max_bytes=MAX_PREVIEW_REQUEST_BYTES,
                    )
                    chunks: list[bytes] = []
                    remaining = length
                    while remaining:
                        chunk = self.rfile.read(min(65_536, remaining))
                        if not chunk:
                            raise PreviewTransportError("incomplete preview request body")
                        chunks.append(chunk)
                        remaining -= len(chunk)
                    request = decode_preview_request(b"".join(chunks))
                    response = dispatch_preview_request(request)
                    payload = encode_preview_response(response, max_bytes=MAX_PREVIEW_RESPONSE_BYTES)
                except (PreviewTransportError, PreviewRequestError, TimeoutError, OSError):
                    self._reply(400)
                    return
                self._reply(200, payload)

        class PreviewHTTPServer(ThreadingHTTPServer):
            def get_request(self):
                request, client_address = super().get_request()
                # Bound header parsing too; do_POST's timeout starts only after
                # BaseHTTPRequestHandler has already consumed the full headers.
                request.settimeout(5.0)
                return request, client_address

        self._httpd = PreviewHTTPServer((str(address), 0), PreviewHandler)
        self._httpd.daemon_threads = True
        self._httpd.timeout = 0.25
        self.origin = f"http://127.0.0.1:{self._httpd.server_address[1]}"

    @property
    def session_token(self) -> str:
        """Return the per-instance token to the trusted local caller only."""
        return self._token

    @property
    def is_running(self) -> bool:
        return self._thread is not None and self._thread.is_alive()

    def start(self) -> str:
        if self._closed:
            raise PreviewTransportError("preview host is closed")
        if self._thread is not None:
            raise PreviewTransportError("preview host has already been started")
        self._thread = threading.Thread(
            target=self._httpd.serve_forever,
            kwargs={"poll_interval": 0.05},
            name="local-preview-host",
            daemon=True,
        )
        self._thread.start()
        return self.origin

    def close(self) -> None:
        if self._closed:
            return
        if self._thread is not None:
            self._httpd.shutdown()
            self._thread.join(timeout=5.0)
            if self._thread.is_alive():
                raise PreviewTransportError("preview host did not stop within the shutdown budget")
            self._thread = None
        self._httpd.server_close()
        self._closed = True

    def __enter__(self) -> "LocalPreviewServer":
        self.start()
        return self

    def __exit__(self, exc_type: Any, exc: Any, traceback: Any) -> None:
        self.close()
