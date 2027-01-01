""""Bounded declarative keyframe timeline. Never evaluates imported code."""
from __future__ import annotations
import math
from typing import Any

MAX_TRACKS = 500
MAX_KEYS_PER_TRACK = 2_000
MAX_FRAME = 1_000_000
ALLOWED_PROPERTIES = {"x", "y", "rotation", "opacity", "width", "height", "radius"}

class TimelineValidationError(ValueError):
    pass

def _number(value: Any, field: str) -> float:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise TimelineValidationError(f"{field} must be numeric")
    result = float(value)
    if not math.isfinite(result):
        raise TimelineValidationError(f"{field} must be finite")
    return result

def validate_timeline(timeline: Any, scene: dict[str, Any]) -> dict[str, Any]:
    if not isinstance(timeline, dict) or set(timeline) != {"version", "fps", "duration", "tracks"}:
        raise TimelineValidationError("invalid timeline shape")
    if timeline["version"] != 1:
        raise TimelineValidationError("unsupported timeline version")
    fps, duration = _number(timeline["fps"], "fps"), _number(timeline["duration"], "duration")
    if not 1 <= fps <= 120 or not 1 <= duration <= 3600:
        raise TimelineValidationError("fps or duration outside supported bounds")
    tracks = timeline["tracks"]
    if not isinstance(tracks, list) or len(tracks) > MAX_TRACKS:
        raise TimelineValidationError("track limit exceeded")
    ids = {item["id"] for item in scene["objects"]}
    seen, normalized = set(), []
    for track in tracks:
        if not isinstance(track, dict) or set(track) != {"object_id", "property", "keys"}:
            raise TimelineValidationError("invalid track shape")
        object_id, prop, keys = track["object_id"], track["property"], track["keys"]
        if object_id not in ids or prop not in ALLOWED_PROPERTIES:
            raise TimelineValidationError("unknown target object or property")
        if (object_id, prop) in seen:
            raise TimelineValidationError("duplicate property track")
        seen.add((object_id, prop))
        if not isinstance(keys, list) or not 1 <= len(keys) <= MAX_KEYS_PER_TRACK:
            raise TimelineValidationError("invalid key count")
        clean, previous = [], -1
        for key in keys:
            if not isinstance(key, dict) or set(key) != {"frame", "value"}:
                raise TimelineValidationError("invalid keyframe shape")
            frame = key["frame"]
            if isinstance(frame, bool) or not isinstance(frame, int) or not 0 <= frame <= MAX_FRAME:
                raise TimelineValidationError("invalid frame")
            if frame <= previous or frame > duration * fps:
                raise TimelineValidationError("frames must be ordered within duration")
            previous = frame
            value = _number(key["value"], "keyframe value")
            if prop == "opacity" and not 0 <= value <= 1:
                raise TimelineValidationError("opacity outside [0, 1]")
            clean.append({"frame": frame, "value": value})
        normalized.append({"object_id": object_id, "property": prop, "keys": clean})
    return {"version": 1, "fps": fps, "duration": duration, "tracks": normalized}

def sample_track(track: dict[str, Any], frame: float) -> float:
    frame = _number(frame, "sample frame")
    if not isinstance(track, dict) or "keys" not in track:
        raise TimelineValidationError("invalid sample track shape")
    keys = track["keys"]
    if not isinstance(keys, list) or not keys:
        raise TimelineValidationError("sample track keys must be a non-empty list")
    previous = -1
    for key in keys:
        if not isinstance(key, dict) or set(key) != {"frame", "value"}:
            raise TimelineValidationError("invalid sample keyframe shape")
        key_frame = key["frame"]
        if isinstance(key_frame, bool) or not isinstance(key_frame, int) or key_frame < 0 or key_frame > MAX_FRAME or key_frame <= previous:
            raise TimelineValidationError("sample keyframes must be ordered non-negative integers within the frame budget")
        _number(key["value"], "sample keyframe value")
        previous = key_frame
    if frame < 0 or frame > MAX_FRAME:
        raise TimelineValidationError("sample frame outside supported bounds")
    if frame <= keys[0]["frame"]:
        return keys[0]["value"]
    if frame >= keys[-1]["frame"]:
        return keys[-1]["value"]
    for left, right in zip(keys, keys[1:]):
        if left["frame"] <= frame <= right["frame"]:
            alpha = (frame - left["frame"]) / (right["frame"] - left["frame"])
            return left["value"] + (right["value"] - left["value"]) * alpha
    raise TimelineValidationError("frame could not be sampled")
