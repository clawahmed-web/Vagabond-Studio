"""Built-in declarative shape presets for the no-code Vagabond editor."""
from __future__ import annotations
from copy import deepcopy
from typing import Any
from tools.scene_model import validate_scene

_PRESETS: dict[str, dict[str, Any]] = {
    "rectangle": {"type": "rect", "width": 160, "height": 100, "fill": "#5965d8"},
    "circle": {"type": "circle", "radius": 56, "fill": "#e36b78"},
    "line": {"type": "line", "width": 160, "height": 1, "stroke": "#263247", "stroke_width": 4},
    "text": {"type": "text", "text": "Text", "fill": "#263247"},
}
_COMMON = {"x", "y", "rotation", "opacity", "fill", "stroke", "stroke_width"}
_TYPE_FIELDS = {"rect": {"width", "height"}, "circle": {"radius"},
                "line": {"width", "height"}, "text": {"text"}}

class ShapePresetError(ValueError):
    """Invalid request to the built-in, declarative shape library."""

def available_presets() -> tuple[str, ...]:
    return tuple(_PRESETS)

def create_shape(preset: str, object_id: str, *, x: float = 0, y: float = 0,
                 overrides: dict[str, Any] | None = None) -> dict[str, Any]:
    if not isinstance(preset, str) or preset not in _PRESETS:
        raise ShapePresetError("unknown shape preset")
    if not isinstance(object_id, str) or not object_id or len(object_id) > 80:
        raise ShapePresetError("object_id must be a non-empty string of at most 80 characters")
    if overrides is None:
        overrides = {}
    if not isinstance(overrides, dict):
        raise ShapePresetError("overrides must be an object")
    if any(not isinstance(key, str) for key in overrides):
        raise ShapePresetError("override keys must be strings")
    kind = _PRESETS[preset]["type"]
    unknown = set(overrides) - (_COMMON | _TYPE_FIELDS[kind])
    if unknown:
        raise ShapePresetError(f"unsupported preset overrides: {sorted(unknown)}")
    item = {"id": object_id, **deepcopy(_PRESETS[preset]), "x": x, "y": y}
    item.update(deepcopy(overrides))
    try:
        return validate_scene({"version": 1, "objects": [item]})["objects"][0]
    except ValueError as exc:
        raise ShapePresetError(str(exc)) from exc

def add_shape(scene: Any, preset: str, object_id: str, *, x: float = 0, y: float = 0,
              overrides: dict[str, Any] | None = None) -> dict[str, Any]:
    clean = validate_scene(scene)
    shape = create_shape(preset, object_id, x=x, y=y, overrides=overrides)
    return validate_scene({"version": 1, "objects": [*clean["objects"], shape]})
