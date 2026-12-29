"""Render one validated animation frame to SVG without executing user code."""
from __future__ import annotations
import argparse
import json
import os
from pathlib import Path
import sys

from tools.frame_evaluator import evaluate_frame
from tools.svg_preview import render_svg

MAX_INPUT_BYTES = 2_000_000

def render_timeline_frame(scene_path: Path, timeline_path: Path, frame: float,
                          output_path: Path, overwrite: bool = False) -> int:
    try:
        for path in (scene_path, timeline_path):
            resolved = path.resolve(strict=True)
            if not resolved.is_file() or resolved.stat().st_size > MAX_INPUT_BYTES:
                raise ValueError("input missing, non-file, or exceeds 2 MB")
        scene = json.loads(scene_path.read_text(encoding="utf-8"))
        timeline = json.loads(timeline_path.read_text(encoding="utf-8"))
        snapshot = evaluate_frame(scene, timeline, frame)
        svg = render_svg(snapshot)
        target = output_path.absolute()
        if target in {scene_path.resolve(), timeline_path.resolve()}:
            raise ValueError("output must not replace an input")
        flags = os.O_WRONLY | os.O_CREAT | (os.O_TRUNC if overwrite else os.O_EXCL)
        fd = os.open(target, flags, 0o600)
        try:
            with os.fdopen(fd, "w", encoding="utf-8", newline="") as stream:
                stream.write(svg)
        except Exception:
            target.unlink(missing_ok=True)
            raise
        return 0
    except (OSError, UnicodeError, json.JSONDecodeError, ValueError) as exc:
        print(f"timeline render failed: {type(exc).__name__}: {exc}", file=sys.stderr)
        return 2

def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("scene", type=Path)
    parser.add_argument("timeline", type=Path)
    parser.add_argument("frame", type=float)
    parser.add_argument("output", type=Path)
    parser.add_argument("--overwrite", action="store_true")
    args = parser.parse_args(argv)
    return render_timeline_frame(args.scene, args.timeline, args.frame, args.output, args.overwrite)

if __name__ == "__main__":
    raise SystemExit(main())
