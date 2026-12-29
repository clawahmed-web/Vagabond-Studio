# Project Status

**Product direction:** visual no-code creative studio. Users create scenes through a visible canvas, shape library, properties and timeline. Python is the internal declarative engine. Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone: M015 — first browser canvas slice

- Branch: `work/m015-visual-canvas-20261229`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/11
- Current source/test checkpoint: `c8a022534b01f5d068a6478a6ff084832a0b520f`

## Implemented
- Declarative scene model, timeline/keyframe model, frame evaluator and bounded SVG preview renderer remain available on the parent work branch.
- Browser canvas adds rectangle, circle, line and text tools; selection, pointer drag, property editing, bounded JSON open, JSON export and SVG export.
- Imported scenes now reject unknown object fields, duplicate/oversized IDs, missing shape geometry, invalid numeric ranges, unsafe colors, invalid stroke width and oversized text.
- No external scripts, eval, Function constructor, innerHTML or imported-code execution.

## Verification
- Initial canvas contract CI passed on `1c75ee758a602d412d3dfb30a8c55504b6c79c32`: https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52594360066
- Strict-import follow-up at `c8a022534b01f5d068a6478a6ff084832a0b520f` has an exact-head Python CI run queued; do not mark it passed until completed.
- No browser visual QA, Python/browser runtime bridge, timeline playback, video export, Blender run, Android build or device validation is claimed.
- Legacy Android CI failure on M014 remains a separate unresolved delivery-path issue: workflow calls CMake in missing `engine/native`.

## Remaining
- Browser visual QA and accessibility.
- Local explicit bridge to Python scene validation and SVG renderer.
- Timeline scrub/playback connected to frame evaluation.
- Undo/redo, layers, templates and project persistence/recovery.
- Bounded PNG sequence/video export and eventual Android delivery.

## Next
1. Resolve exact-head CI for strict import validation.
2. Perform browser QA.
3. Integrate the canvas with Python scene validation and frame evaluation.
4. Add timeline UI only after canvas acceptance.
