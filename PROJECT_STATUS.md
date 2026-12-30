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
- Strict-import source/test SHA `c8a022534b01f5d068a6478a6ff084832a0b520f` passed exact-head Python CI in runs 52594724211 and 52594714899.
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

 
## M016 — keyboard deletion

- Added Delete/Backspace deletion for selected canvas objects, while preserving typing in form and contenteditable controls.
- Source: e58ecaa1ae3557f8c9b60bb8ab65701a5c26355c.
- Static contract test: 45b5555a490cb7dcb8de929bbfe4b79fd3b36650.
- Exact-head workflow is queued at run 52604933928; not yet passed.
- Browser visual QA and Python/browser bridge remain pending.

 
## Exact-head M016 verification update — 2026-12-29

- GitHub Actions run 52604983603 completed successfully on branch head 4abb466d2fbed850c1a95a43e5a4afb619892783.
- [Python scene model and preview tests](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52604983603) — success.
- This confirms the repository's configured Python/static contract workflow; it is not browser visual QA and does not execute the browser UI or prove a live Python bridge.
- M016 keyboard deletion and focus-safety contract checks are included in this branch.


## M018 — bounded timeline-frame renderer and output alias hardening — 2026-12-30

- Added `tools/render_timeline_frame.py` to validate scene/timeline JSON, sample a frame with the existing evaluator, and render through the existing SVG renderer.
- Output safety rejects symbolic-link destinations and hard-link aliases to either input; overwrite remains opt-in.
- Exact implementation SHA `3f3d6e741d5f67c35915fc1d2fd2d458a110fdce` passed Python scene model and preview workflow run [52642936397](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52642936397).
- No browser visual QA, live Python/browser bridge, Blender run, video export, Android build, or physical-device validation is claimed.
- Next: integrate the frame evaluator into the visual timeline scrubber and verify the UI in a browser.
