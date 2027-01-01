"""Bounded in-process dispatch from a validated preview request to the evaluator.

This module is a transport-neutral boundary. It does not start a server, import
project modules, execute scripts, or access the filesystem.
"""
from __future__ import annotations

from typing import Any

from tools.frame_evaluator import evaluate_frame
from tools.preview_protocol import PreviewRequestError, validate_preview_request


def dispatch_preview_request(request: Any) -> dict[str, Any]:
    """Validate one request and return its deterministic scene snapshot."""
    clean = validate_preview_request(request)
    try:
        snapshot = evaluate_frame(clean["scene"], clean["timeline"], clean["frame"])
    except (TypeError, ValueError, KeyError) as exc:
        raise PreviewRequestError("preview evaluation rejected the request") from exc
    return {
        "version": 1,
        "frame": clean["frame"],
        "scene": snapshot,
    }
