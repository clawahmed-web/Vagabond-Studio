"""Bounded JSON envelope encoding for the local preview transport.

This module serializes only dispatcher output. It never executes code or opens
sockets; callers remain responsible for choosing an approved local transport.
"""
from __future__ import annotations

import json
from typing import Any

MAX_PREVIEW_RESPONSE_BYTES = 2_000_000


class PreviewTransportError(ValueError):
    """Raised when a preview response cannot be safely encoded."""


def _validate_preview_envelope(response: Any) -> dict[str, Any]:
    if not isinstance(response, dict) or set(response) != {"version", "frame", "scene"}:
        raise PreviewTransportError("invalid preview response envelope")
    if type(response["version"]) is not int or response["version"] != 1:
        raise PreviewTransportError("unsupported preview response version")
    if type(response["frame"]) is not int or not 0 <= response["frame"] <= 1_000_000:
        raise PreviewTransportError("invalid preview response frame")
    if not isinstance(response["scene"], dict):
        raise PreviewTransportError("invalid preview response scene")
    return response


def _reject_duplicate_keys(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise PreviewTransportError("duplicate JSON object key")
        result[key] = value
    return result


def _reject_non_finite_constant(value: str) -> None:
    raise PreviewTransportError("non-finite JSON number")


def encode_preview_response(response: Any, *, max_bytes: int = MAX_PREVIEW_RESPONSE_BYTES) -> bytes:
    if type(max_bytes) is not int or not 1 <= max_bytes <= MAX_PREVIEW_RESPONSE_BYTES:
        raise PreviewTransportError("invalid preview response byte budget")
    _validate_preview_envelope(response)
    if type(response["version"]) is not int or response["version"] != 1:
        raise PreviewTransportError("unsupported preview response version")
    if type(response["frame"]) is not int or not 0 <= response["frame"] <= 1_000_000:
        raise PreviewTransportError("invalid preview response frame")
    try:
        payload = json.dumps(response, ensure_ascii=False, allow_nan=False,
                             separators=(",", ":"), sort_keys=True).encode("utf-8")
    except (TypeError, ValueError, UnicodeError) as exc:
        raise PreviewTransportError("preview response is not finite JSON data") from exc
    if len(payload) > max_bytes:
        raise PreviewTransportError("preview response exceeds byte budget")
    return payload


def decode_preview_response(payload: Any, *, max_bytes: int = MAX_PREVIEW_RESPONSE_BYTES) -> dict[str, Any]:
    """Decode and validate a bounded UTF-8 response from an untrusted transport."""
    if type(max_bytes) is not int or not 1 <= max_bytes <= MAX_PREVIEW_RESPONSE_BYTES:
        raise PreviewTransportError("invalid preview response byte budget")
    if type(payload) is not bytes:
        raise PreviewTransportError("preview response payload must be bytes")
    if len(payload) > max_bytes:
        raise PreviewTransportError("preview response exceeds byte budget")
    try:
        text = payload.decode("utf-8", errors="strict")
        response = json.loads(
            text,
            object_pairs_hook=_reject_duplicate_keys,
            parse_constant=_reject_non_finite_constant,
        )
    except PreviewTransportError:
        raise
    except (UnicodeDecodeError, json.JSONDecodeError, RecursionError) as exc:
        raise PreviewTransportError("preview response is not valid bounded UTF-8 JSON") from exc
    return _validate_preview_envelope(response)
