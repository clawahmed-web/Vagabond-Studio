# Browser QA gate — 2026-12-30 run 12

## Repository evidence reviewed
- Open PR #15: M019 no-code timeline keyframe authoring.
- PR #15 describes bounded x/y/rotation/opacity keyframes, scene-linked tracks, and declarative JSON export.
- Exact-head Python CI run 52810721110 passed on da4d962b986c98b02b44adaaedc559b747d34e26.
- The editor source contains a shape palette, SVG canvas, property inspector, scene JSON import/export, SVG export, and timeline keyframe authoring controls.

## Browser QA acceptance gate (not executed in this run)
1. Open editor/index.html in supported Chromium and Firefox builds.
2. Add each supported shape and verify pointer placement and selection.
3. Drag objects and edit x/y/width/height/fill/rotation/opacity.
4. Add, replace, and export keyframes for each supported animated property.
5. Import malformed JSON cases: duplicate IDs, unknown properties, non-finite numbers, oversized scenes, and invalid colors; verify rejection without mutating the current scene.
6. Verify keyboard-only focus and visible focus state for all controls.
7. Verify narrow viewport layout and that the inspector remains reachable.
8. Save console errors and screenshots with browser/version metadata.

## Boundary
This is a test plan only. No browser was launched, no visual QA was performed, and no Python/browser bridge or playback is claimed. The existing Python CI result is not a substitute for this gate.

## Resume
Run the browser matrix against the exact current PR #15 HEAD, record browser versions and evidence, fix failures before integrating live frame evaluation.
