# M013 handoff — bounded declarative SVG preview

Base: ce0b7da612633a120ef736ec81752026fc61127a
Branch: work/m013-svg-preview-20261229
Scope: Python scene preview only; no Android/C++ dependency.

## Delivered
- tools/svg_preview.py renders validated rect/circle/line/text scene primitives to SVG.
- Text and color attributes are escaped; scene validation remains the single accepted input contract.
- Viewport dimensions and output bytes are bounded; no script, shader, or imported code is executed.
- tests/test_svg_preview.py covers primitive rendering, invalid viewport, unsupported operation and markup escaping.

## Verification
Source and tests committed; this GitHub-only run did not execute Python or exact-head CI. No visual browser QA, animation playback, video export or Android build is claimed.

## Resume
Run `python -m unittest tests.test_svg_preview` and the complete test suite at the exact PR head. Then connect evaluated frame snapshots to the UI canvas and scrubber.
