# M013 handoff — bounded declarative SVG preview

Branch: work/m013-exact-head-ci-handoff-20261229
Verified source SHA: 5a03adf7c3b90c93a4cb02dd5799db820efa04a8
Verification: GitHub Actions PR run 52550347674, workflow "Python scene model and preview tests", completed success for the exact SHA above.

## Delivered
- tools/svg_preview.py renders validated rect/circle/line/text primitives to standalone SVG.
- Paint values use a small named-color allowlist or hexadecimal colors; external CSS paint servers/references are rejected.
- Text is escaped; viewport dimensions and output bytes are bounded.
- Tests cover primitive rendering, invalid viewport, unsupported operations, text escaping, external paint-reference rejection and safe colors.
- Python 3.12 CI covers the SVG preview test module and triggers on product docs/status changes.
- README and PROJECT_STATUS describe the primary product as a visual no-code authoring studio; Python is internal, not an authoring requirement, and Android/native are not the only creation path.

## Verification boundary
Exact-head Python CI passed on 5a03adf7c3b90c93a4cb02dd5799db820efa04a8 (run 52550347674). This verifies the workflow test command only. No browser visual QA, interactive canvas, timeline playback, video export, Blender run, Android build, or packaged application is claimed.

## Resume
Proceed to the first interactive canvas/scrubber integration, reusing the validated Scene Model, frame evaluator and SVG renderer. Keep rendering declarative and bounded. Expose generated Python only as an optional view; do not execute imported scripts or shaders. Add deterministic unit tests and exact-head CI for the integration.
