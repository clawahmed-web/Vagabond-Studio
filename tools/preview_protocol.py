"""Bounded, declarative preview request validation; never executes user code."""
from __future__ import annotations

from typing import Any

from tools.scene_model import validate_scene, SceneValidationError
from tools.timeline_model import validate_timeline, TimelineValidationError

MAX_REQUEST_FRAME = 1_000_000


class PreviewRequestError(ValueError):
    """Raised when a preview request is outside the supported protocol."""


def validate_preview_request(request: Any) -> dict[str, Any]:
    """Validate and normalize one preview request before evaluator dispatch."""
    if not isinstance(request, dict) or set(request) != {"version", "scene", "timeline", "frame"}:
        raise PreviewRequestError("request must contain exactly version, scene, timeline and frame")
    if type(request["version"]) is not int or request["version"] != 1:
        raise PreviewRequestError("unsupported preview protocol version")
    frame = request["frame"]
    if isinstance(frame, bool) or not isinstance(frame, int) or not 0 <= frame <= MAX_REQUEST_FRAME:
        raise PreviewRequestError("frame is outside the supported integer budget")
    try:
        scene = validate_scene(request["scene"])
        timeline = validate_timeline(request["timeline"], scene)
    except (SceneValidationError, TimelineValidationError) as exc:
        raise PreviewRequestError(str(exc)) from exc
    if frame > timeline["duration"] * timeline["fps"]:
        raise PreviewRequestError("frame exceeds the timeline duration")
    return {"version": 1, "scene": scene, "timeline": timeline, "frame": frame}
