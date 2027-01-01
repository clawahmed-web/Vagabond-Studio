"""Strict bounded decoding for declarative preview request bytes.

This codec accepts JSON data only. It does not execute code or perform I/O.
"""
from __future__ import annotations

import json
from typing import Any

MAX_PREVIEW_REQUEST_BYTES = 2_000_000


class PreviewRequestDecodeError(ValueError):
    """Raised when request bytes are malformed or exceed protocol limits."""


def _unique_object(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise PreviewRequestDecodeError("duplicate JSON object key")
        result[key] = value
    return result


def decode_preview_request(payload: bytes, *, max_bytes: int = MAX_PREVIEW_REQUEST_BYTES) -> dict[str, Any]:
    """Decode one UTF-8 JSON object under a strict byte and duplicate-key budget."""
    if type(max_bytes) is not int or not 1 <= max_bytes <= MAX_PREVIEW_REQUEST_BYTES:
        raise PreviewRequestDecodeError("invalid request byte budget")
    if not isinstance(payload, bytes) or not payload or len(payload) > max_bytes:
        raise PreviewRequestDecodeError("request payload is empty, invalid, or oversized")
    try:
        decoded = payload.decode("utf-8", errors="strict")
        value = json.loads(decoded, object_pairs_hook=_unique_object, parse_constant=lambda _: (_ for _ in ()).throw(PreviewRequestDecodeError("non-finite JSON constant")))
    except PreviewRequestDecodeError:
        raise
    except (UnicodeError, json.JSONDecodeError, TypeError, ValueError) as exc:
        raise PreviewRequestDecodeError("request is not valid UTF-8 JSON") from exc
    if not isinstance(value, dict):
        raise PreviewRequestDecodeError("request root must be a JSON object")
    return value
