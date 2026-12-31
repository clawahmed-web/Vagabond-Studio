# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through the visible canvas, shape library, property inspector and timeline. Python remains the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M024 unified project persistence
- Branch: `work/m024-unified-project-json-20270101`
- Base: M023 `60a0ff9ed95b1ec93419d3a10a72f807c603a66e`
- Implementation: `765ffab55acb558ff7590435cfaffda3e5dc8964`
- Regression contracts: `93e5ad87b67394f03fbddeaeec5653990fa1205b`
- Project JSON now stores `format`, `version`, `scene`, and `timeline` together.
- Opening a unified project validates the scene and timeline before replacing editor state. It checks track ownership, supported properties, duplicate tracks and frames, frame bounds, value bounds, and collection limits.
- Legacy scene-only JSON remains supported and opens with an empty timeline.
- Timeline JSON export remains available separately.

## Verification
- Static regression tests added for unified export, validate-before-replace, and timeline rejection cases.
- Initial run 53057274314 failed on a stale M023 source-contract assertion. Updated the regression and added legacy-import/size-limit coverage. Exact code/test head `a702dbeca1f0500b5d57ce0a196bac2f31778644` passed run [53057369556](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53057369556). This is Python scene/preview CI only; no browser visual QA or live Python bridge.
- No browser visual QA, browser interaction, live Python/browser bridge, playback, Blender run, APK build or video export is claimed.

## Remaining
- Run exact-head Python CI and inspect logs.
- Add browser interaction/visual QA.
- Connect validated project data to the Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback, undo/redo, layers, templates, recovery, and bounded PNG/GIF/video export.

## Resume
1. Verify M024 exact-head tests.
2. Fix any failing tests before adding features.
3. Implement the local preview request boundary without executing imported code.
4. Keep user-facing code optional; Python remains an internal engine.

Do not merge PRs without explicit user approval.
