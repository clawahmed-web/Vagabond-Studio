"""Strict, deterministic scene-data validation for Vagabond Studio.

This module validates declarative JSON only. It never imports or executes project code.
"""
from __future__ import annotations

import math
from typing import Any

SCENE_VERSION = 1
MAX_OBJECTS = 500
MAX_COORDINATE = 100_000.0
MAX_TEXT_LENGTH = 2_000
ALLOWED_TYPES = {"rect", "circle", "line", "text"}
ALLOWED_KEYS = {
    "id", "type", "x", "y", "width", "height", "radius",
    "rotation", "opacity", "fill", "stroke", "stroke_width", "text",
}


class SceneValidationError(ValueError):
    """Raised when declarative scene data violates the supported contract."""


def _number(value: Any, field: str, *, minimum: float, maximum: float) -> float:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise SceneValidationError(f"{field} must be a finite number")
    result = float(value)
    if not math.isfinite(result) or not minimum <= result <= maximum:
        raise SceneValidationError(f"{field} is outside the supported range")
    return result


def validate_scene(scene: Any) -> dict[str, Any]:
    """Return a normalized copy of a valid scene; reject unknown operations."""
    if not isinstance(scene, dict) or set(scene) != {"version", "objects"}:
        raise SceneValidationError("scene must contain only version and objects")
    if scene["version"] != SCENE_VERSION:
        raise SceneValidationError("unsupported scene version")
    objects = scene["objects"]
    if not isinstance(objects, list) or len(objects) > MAX_OBJECTS:
        raise SceneValidationError("objects must be a list within the object limit")

    normalized: list[dict[str, Any]] = []
    seen: set[str] = set()
    for index, item in enumerate(objects):
        if not isinstance(item, dict):
            raise SceneValidationError(f"object {index} must be an object")
        unknown = set(item) - ALLOWED_KEYS
        if unknown:
            raise SceneValidationError(f"object {index} has unsupported fields: {sorted(unknown)}")
        object_id, kind = item.get("id"), item.get("type")
        if not isinstance(object_id, str) or not object_id or len(object_id) > 80:
            raise SceneValidationError(f"object {index} has an invalid id")
        if object_id in seen:
            raise SceneValidationError(f"duplicate object id: {object_id}")
        seen.add(object_id)
        if kind not in ALLOWED_TYPES:
            raise SceneValidationError(f"object {object_id} has an unsupported type")

        obj: dict[str, Any] = {"id": object_id, "type": kind}
        for field in ("x", "y"):
            obj[field] = _number(item.get(field, 0), f"{object_id}.{field}",
                                 minimum=-MAX_COORDINATE, maximum=MAX_COORDINATE)
        obj["rotation"] = _number(item.get("rotation", 0), f"{object_id}.rotation",
                                  minimum=-360_000, maximum=360_000)
        obj["opacity"] = _number(item.get("opacity", 1), f"{object_id}.opacity",
                                 minimum=0, maximum=1)

        required = {"rect": ("width", "height"), "circle": ("radius",),
                    "line": ("width", "height"), "text": ()}[kind]
        for field in required:
            obj[field] = _number(item.get(field), f"{object_id}.{field}",
                                 minimum=0.001, maximum=MAX_COORDINATE)
        if kind == "text":
            text = item.get("text")
            if not isinstance(text, str) or len(text) > MAX_TEXT_LENGTH:
                raise SceneValidationError(f"{object_id}.text is invalid or too long")
            obj["text"] = text
        for field in ("fill", "stroke"):
            if field in item:
                value = item[field]
                if not isinstance(value, str) or len(value) > 32:
                    raise SceneValidationError(f"{object_id}.{field} is invalid")
                obj[field] = value
        if "stroke_width" in item:
            obj["stroke_width"] = _number(item["stroke_width"],
                                           f"{object_id}.stroke_width",
                                           minimum=0, maximum=10_000)
        normalized.append(obj)
    return {"version": SCENE_VERSION, "objects": normalized}
