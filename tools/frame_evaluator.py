"""Deterministic scene snapshot evaluation for a validated timeline.

This is a renderer-independent bridge for a future visual canvas. It accepts only
validated declarative scene/timeline dictionaries and never executes user code.
"""
from __future__ import annotations

from copy import deepcopy
from typing import Any

from tools.scene_model import validate_scene
from tools.timeline_model import validate_timeline, sample_track


def evaluate_frame(scene: Any, timeline: Any, frame: float) -> dict[str, Any]:
    """Return a normalized scene snapshot with supported animated properties applied."""
    clean_scene = validate_scene(scene)
    clean_timeline = validate_timeline(timeline, clean_scene)
    if isinstance(frame, bool) or not isinstance(frame, (int, float)):
        raise ValueError("frame must be a finite number")
    if not __import__("math").isfinite(float(frame)):
        raise ValueError("frame must be finite")
    bounded_frame = min(max(float(frame), 0.0),
                        clean_timeline["duration"] * clean_timeline["fps"])
    result = deepcopy(clean_scene)
    objects = {item["id"]: item for item in result["objects"]}
    for track in clean_timeline["tracks"]:
        objects[track["object_id"]][track["property"]] = sample_track(track, bounded_frame)
    return result
