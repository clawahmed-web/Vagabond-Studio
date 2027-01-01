# M015 handoff — first no-code visual canvas

Branch: `work/m015-visual-canvas-20261229`
Base: `0502a5f0437062241e2d5f2e5a13252490a43770`
Initial canvas/test checkpoint: `1c75ee758a602d412d3dfb30a8c55504b6c79c32`
Strict import validation source/test checkpoint: `c8a022534b01f5d068a6478a6ff084832a0b520f`
PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/11

## Delivered
- Browser canvas with rectangle/circle/line/text palette.
- Selection, pointer dragging, position/dimension/fill/rotation/opacity inspector.
- Bounded JSON import and JSON/SVG export.
- Strict object whitelist, required geometry by primitive, finite/ranged numbers, bounded IDs/text/object count and safe color values.
- Static Python contract tests ensure the editor does not use eval, Function, innerHTML or external scripts.

## Verification
- Initial canvas/test checkpoint passed Python CI: run 52594360066.
- Strict import validation checkpoint `c8a0225...` is awaiting exact-head Python CI; run 52594724211 was queued at handoff update time.
- No browser visual QA or live Python bridge has been performed.
- No playback, Blender, video export, Android build or device test is claimed.

## Resume
1. Preserve the passing strict-import regression; rerun only if its source/test files change.
2. Browser QA: add/select/drag/edit/delete, invalid JSON rejection, project JSON round-trip and SVG export.
3. Connect JSON to `tools/scene_model.py` and `tools/svg_preview.py` through a local explicit bridge.
4. Add timeline scrubbing and deterministic playback after canvas acceptance.

## M016 keyboard deletion checkpoint — 2026-12-29

- Added Delete/Backspace removal for the selected canvas object.
- Keyboard deletion is ignored while focus is in input, textarea, select, or contenteditable controls, so property editing is not hijacked.
- Source commit: e58ecaa1ae3557f8c9b60bb8ab65701a5c26355c
- Contract test commit: 45b5555a490cb7dcb8de929bbfe4b79fd3b36650
- Exact-head CI for the updated source/test pair is pending; do not claim acceptance until the workflow run completes.
- No browser visual QA or live Python bridge is claimed.

## M016 keyboard-delete follow-up — 2026-12-29

- Added Delete/Backspace removal for the selected canvas object.
- The shortcut does not intercept typing in input, textarea, select, or contenteditable controls.
- Source commit: e58ecaa1ae3557f8c9b60bb8ab65701a5c26355c
- Contract test commit: 45b5555a490cb7dcb8de929bbfe4b79fd3b36650
- Exact-head Python CI for the earlier M015 head e0bf286bfc81e9056db5515f2103eaa24b97633e passed in run 52594871683. The M016 source/test changes require a new run.
- Browser visual QA and live Python bridge remain unverified.

 
## Exact-head M016 verification update — 2026-12-29

- GitHub Actions run 52604983603 completed successfully on branch head 4abb466d2fbed850c1a95a43e5a4afb619892783.
- [Python scene model and preview tests](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52604983603) — success.
- This confirms the repository's configured Python/static contract workflow; it is not browser visual QA and does not execute the browser UI or prove a live Python bridge.
- M016 keyboard deletion and focus-safety contract checks are included in this branch.


## M017 — safe scene-to-SVG file bridge (2026-12-29)

- Added `tools/render_scene_file.py`: a bounded JSON-file CLI that validates the declarative scene through the existing SVG renderer and writes an SVG output.
- Input is capped at 2 MB; output is created without overwrite by default. Replacing an existing output requires the explicit `--overwrite` flag.
- Added `tests/test_render_scene_file.py` for valid render, overwrite protection, explicit overwrite, invalid scene rejection, and input/output alias rejection.
- Source commit: 37c1e2e349ced24bb8794bb8a90b714253d4df86.
- Test commit: 695d4c96dfb824553d914c8a440c24d274a9a123.
- Exact-head CI is pending; no Python execution or visual browser QA is claimed in this handoff.
- This CLI is a local file bridge only. It does not expose a network service or execute imported code. The browser canvas is not yet wired to it.
- Resume: inspect exact-head Python CI; if green, connect an explicit user-triggered local bridge and add deterministic timeline preview.


## M017 exact-head CI result — 2026-12-29

- GitHub Actions run 52615563718 completed successfully on commit 2f9287438658aef91051558de69f3c3617908269.
- Job: `python-tests`; step `Run declarative scene and SVG preview tests` completed successfully.
- This confirms the repository's configured Python scene/preview workflow on the M017 commit. The new file-bridge test module is present in the PR, but the current workflow step does not explicitly report a separate test count for it; do not claim browser QA or a live Python/browser bridge.
- The CLI remains local-file only, bounded, and non-executing.


## M017 regression correction — 2026-12-29

- The first CI run including the new file-bridge tests failed because the assertion expected integer formatting (`x="10"`) while the validated scene renderer normalizes numeric values to floats (`x="10.0"`). The renderer output was correct; the test expectation was wrong.
- Corrected `tests/test_render_scene_file.py` to assert the normalized SVG representation.
- Correction commit: `b0e80cf8197f4f44f3a9ae634c5227f56eba3b7f`.
- Exact-head run 52615867591 was queued at the last check; acceptance remains pending until it completes successfully.


## M017 exact code verification after correction — 2026-12-29

- GitHub Actions run 52615878012 passed on corrected source/test SHA `b0e80cf8197f4f44f3a9ae634c5227f56eba3b7f`.
- The workflow executed `python -m unittest tests.test_svg_preview tests.test_render_scene_file`; 11 tests passed, 0 failures.
- The earlier failing assertion was corrected to match the renderer's normalized float output; no renderer behavior was changed for that test-only failure.
- The current PR branch has a later documentation-only handoff commit `91f74e7c42c938e9f044385b6964dfbb9eff4d50`. The successful run validates the code/test checkpoint; no browser visual QA or live Python/browser bridge is claimed.
