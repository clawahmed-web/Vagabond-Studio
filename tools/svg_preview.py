"""Safe SVG preview renderer for validated declarative Vagabond scenes."""
from __future__ import annotations

from html import escape
import math
from typing import Any

from tools.scene_model import validate_scene

MAX_VIEWPORT = 8192
MAX_SVG_BYTES = 2_000_000


def render_svg(scene: Any, width: int = 1280, height: int = 720) -> str:
    """Render validated primitives to standalone SVG; never executes scene content."""
    clean = validate_scene(scene)
    for name, value in (("width", width), ("height", height)):
        if isinstance(value, bool) or not isinstance(value, int) or not 1 <= value <= MAX_VIEWPORT:
            raise ValueError(f"{name} must be an integer in 1..{MAX_VIEWPORT}")
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}">']
    for obj in clean["objects"]:
        x, y = obj["x"], obj["y"]
        fill = escape(obj.get("fill", "#808080"), quote=True)
        stroke = escape(obj.get("stroke", "none"), quote=True)
        common = f'fill="{fill}" stroke="{stroke}" stroke-width="{obj.get("stroke_width", 0)}" opacity="{obj["opacity"]}"'
        transform = f' transform="rotate({obj["rotation"]} {x} {y})"' if obj["rotation"] else ""
        kind = obj["type"]
        if kind == "rect":
            shape = f'<rect x="{x}" y="{y}" width="{obj["width"]}" height="{obj["height"]}" {common}{transform}/>'
        elif kind == "circle":
            shape = f'<circle cx="{x}" cy="{y}" r="{obj["radius"]}" {common}{transform}/>'
        elif kind == "line":
            shape = f'<line x1="{x}" y1="{y}" x2="{x + obj["width"]}" y2="{y + obj["height"]}" fill="none" stroke="{stroke if stroke != "none" else fill}" stroke-width="{obj.get("stroke_width", 1)}" opacity="{obj["opacity"]}"{transform}/>'
        else:
            shape = f'<text x="{x}" y="{y}" {common}{transform}>{escape(obj["text"])}</text>'
        parts.append(shape)
    parts.append("</svg>")
    result = "".join(parts)
    if len(result.encode("utf-8")) > MAX_SVG_BYTES:
        raise ValueError("rendered SVG exceeds output budget")
    return result
