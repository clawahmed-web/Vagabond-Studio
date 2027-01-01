"""Pure request-metadata policy for a future loopback-only preview host.

This module does not open sockets or implement an HTTP server. The eventual
host must call this policy before reading/dispatching a request.
"""
from __future__ import annotations

import hmac
import ipaddress
import secrets
from urllib.parse import urlsplit

from tools.preview_transport import MAX_PREVIEW_REQUEST_BYTES, PreviewTransportError


def generate_preview_session_token() -> str:
    """Create a fresh URL-safe session token using the OS cryptographic RNG."""
    return secrets.token_urlsafe(32)


def _is_loopback_origin(value: object) -> bool:
    if not isinstance(value, str) or not value or value.strip() != value:
        return False
    try:
        parsed = urlsplit(value)
        if parsed.scheme not in {"http", "https"} or not parsed.netloc:
            return False
        if parsed.username is not None or parsed.password is not None:
            return False
        if parsed.path not in {"", "/"} or parsed.query or parsed.fragment:
            return False
        if parsed.port is not None and not 1 <= parsed.port <= 65535:
            return False
        host = parsed.hostname
        if host is None:
            return False
        if host.lower() == "localhost":
            return True
        return ipaddress.ip_address(host).is_loopback
    except (ValueError, UnicodeError):
        return False


def _is_valid_session_token(value: object) -> bool:
    if not isinstance(value, str) or not 32 <= len(value) <= 256:
        return False
    return all(
        "A" <= char <= "Z" or "a" <= char <= "z" or
        "0" <= char <= "9" or char in "-_"
        for char in value
    )


def validate_local_preview_request_metadata(
    metadata: object,
    *,
    expected_origin: str,
    expected_session_token: str,
    max_bytes: int = MAX_PREVIEW_REQUEST_BYTES,
) -> None:
    """Fail closed unless method, loopback origin, session and length match.

    The caller must provide an independently generated, high-entropy session
    token and the exact origin bound by its local host. No secrets are returned
    or included in raised error messages.
    """
    if type(max_bytes) is not int or not 1 <= max_bytes <= MAX_PREVIEW_REQUEST_BYTES:
        raise PreviewTransportError("invalid request metadata byte budget")
    if not _is_loopback_origin(expected_origin):
        raise PreviewTransportError("configured preview origin must be loopback")
    if not _is_valid_session_token(expected_session_token):
        raise PreviewTransportError("invalid preview session configuration")
    if not isinstance(metadata, dict) or set(metadata) != {
        "method", "origin", "session_token", "content_length"
    }:
        raise PreviewTransportError("invalid preview request metadata")
    if metadata["method"] != "POST":
        raise PreviewTransportError("unsupported preview request method")
    origin = metadata["origin"]
    if not _is_loopback_origin(origin) or origin != expected_origin:
        raise PreviewTransportError("preview request origin rejected")
    token = metadata["session_token"]
    if not _is_valid_session_token(token):
        raise PreviewTransportError("preview session rejected")
    if not hmac.compare_digest(token, expected_session_token):
        raise PreviewTransportError("preview session rejected")
    length = metadata["content_length"]
    if type(length) is not int or not 0 <= length <= max_bytes:
        raise PreviewTransportError("preview request content length rejected")
