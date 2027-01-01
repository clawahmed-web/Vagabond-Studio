"""Render a validated Vagabond scene JSON file to SVG without executing user code."""
from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import sys

from tools.svg_preview import render_svg

MAX_INPUT_BYTES = 2_000_000


def render_file(source: Path, destination: Path, width: int = 1280,
                height: int = 720, overwrite: bool = False) -> int:
    """Validate bounded JSON and atomically create an SVG output file."""
    try:
        source_path = source.resolve(strict=True)
        if not source_path.is_file() or source_path.stat().st_size > MAX_INPUT_BYTES:
            raise ValueError("input file is missing, not regular, or exceeds 2 MB")
        data = json.loads(source_path.read_text(encoding="utf-8"))
        svg = render_svg(data, width=width, height=height)
        target = destination.absolute()
        if target == source_path:
            raise ValueError("input and output must be different files")
        flags = os.O_WRONLY | os.O_CREAT
        flags |= os.O_TRUNC if overwrite else os.O_EXCL
        fd = os.open(target, flags, 0o600)
        try:
            with os.fdopen(fd, "w", encoding="utf-8", newline="") as stream:
                stream.write(svg)
        except Exception:
            try:
                target.unlink(missing_ok=True)
            finally:
                raise
        return 0
    except (OSError, UnicodeError, json.JSONDecodeError, ValueError) as exc:
        print(f"render failed: {type(exc).__name__}: {exc}", file=sys.stderr)
        return 2


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("scene", type=Path, help="declarative scene JSON")
    parser.add_argument("output", type=Path, help="new SVG output path")
    parser.add_argument("--width", type=int, default=1280)
    parser.add_argument("--height", type=int, default=720)
    parser.add_argument("--overwrite", action="store_true",
                        help="explicitly replace an existing output file")
    args = parser.parse_args(argv)
    return render_file(args.scene, args.output, args.width, args.height, args.overwrite)


if __name__ == "__main__":
    raise SystemExit(main())
