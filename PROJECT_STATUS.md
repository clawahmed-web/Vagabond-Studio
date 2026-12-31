# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M023 project-open timeline isolation
- Branch: `work/m023-clear-timeline-on-open-20270101`
- Base: M022 exact head `c10ea373eb1f060c3b3ae89b43f9001a26ebf34f`
- M023 clears old timeline tracks when a validated scene JSON file is opened, preventing keyframes from a prior project from remaining attached to unrelated scene object IDs.
- M022 also clears tracks when New Scene is selected.
- Timeline is still separately exported as JSON; combined project persistence is not implemented.

## Verification
- M023 source and regression test committed; exact head CI lookup pending.
- No browser visual QA, playback, live Python/browser bridge, Blender run, APK build or video export is claimed.
- M021 exact-head Python scene/preview CI passed at `f85e2571a7e6bafa515b9778de3f41c4e89f5724` (run 53051495753).
- M022 exact-head CI was not found in the previous lookup; do not infer a pass.

## Remaining
- Validate scene/timeline JSON through the Python renderer.
- Connect browser authoring to the Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback.
- Undo/redo, layers, templates, project persistence/recovery and unified project format.
- Browser visual/keyboard/accessibility QA.
- Bounded PNG sequence/GIF/video export and Android delivery.

## Resume
1. Verify M023 exact-head tests.
2. Add a versioned unified project container that validates scene and timeline together before replacing current state.
3. Build a local preview request boundary around the existing Python evaluator; do not execute imported code.
4. Add playback only after deterministic preview integration and browser QA.

Do not merge PRs without explicit user approval.
