# Project Status

**Product direction:** visual no-code creative studio. Users create scenes from the canvas, shape palette, properties and timeline. Python is the internal declarative engine; Android/native rendering remains an optional delivery layer and not the only authoring surface.

## Current milestone: M015 — first browser canvas slice

- Branch: `work/m015-visual-canvas-20261229`
- Source/test checkpoint: `1c75ee758a602d412d3dfb30a8c55504b6c79c32`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/11

## Implemented
- Validated declarative scene model.
- Timeline/keyframe model and deterministic frame evaluator.
- Bounded SVG preview renderer.
- First self-contained browser canvas: rectangle/circle/line/text palette, selection, drag movement, property editing, bounded JSON open, JSON project export and SVG export.
- Canvas static contract tests prohibit eval, Function construction, innerHTML and external script loading.

## Exact-head verification
- Python workflow run 52594244052 passed on source/test SHA `1c75ee758a602d412d3dfb30a8c55504b6c79c32`.
- This is static contract/unit CI only. It does not establish browser visual QA or Python/Canvas runtime integration.
- Android CI remains a separate failed legacy delivery path on M014 SHA `0502a5f0437062241e2d5f2e5a13252490a43770`: CMake references missing `engine/native`. No APK or Gradle build is claimed.

## Not yet complete
- Browser visual QA and accessibility review.
- Bridge canvas project JSON to Python scene validation/SVG preview.
- Timeline scrubber and playback.
- Undo/redo, layers and templates.
- Atomic project persistence/recovery.
- PNG sequence/video export and Android release.

## Next
1. Perform browser QA on M015.
2. Add a local explicit bridge that validates through `tools/scene_model.py` and renders with `tools/svg_preview.py`.
3. Integrate deterministic frame evaluation before timeline playback.
4. Keep Android/native CI failure visible until a real Android delivery project/toolchain exists; do not replace it with a false-green skipped build.
