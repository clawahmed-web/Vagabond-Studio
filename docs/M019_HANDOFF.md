# M019 timeline authoring UI — 2026-12-30

Branch: `work/m019-timeline-authoring-ui-20261230`
Parent: M018 output-alias branch `work/m018-output-symlink-hardening-20261230`.

## Source changes
- `editor/index.html`: visible frame scrubber, frame readout, animated-property selector (x/y/rotation/opacity), add-or-replace keyframe action, keyframe track list, and separate timeline JSON export.
- Timeline data uses the Python engine's v1 declarative shape: version, fps, duration, tracks; each track contains object_id, property and ordered frame/value keys.
- Track/key limits match the Python timeline model (500 tracks, 2,000 keys per track).
- This is timeline authoring only. It does not perform live interpolation, playback, or call Python.

## Verification — updated 2026-12-30 07:08 Africa/Cairo
- Exact M019 head `980953f14266a4054bcf9d9ba5e5912df2d418ee` has a successful GitHub Actions run: [run 52669733298](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52669733298).
- The successful run is associated with this exact commit and the Python scene model/preview workflow.
- This supersedes the earlier pending statement for the exact head.
- The combined commit status endpoint returned no separate status entries; the workflow-run record is the positive CI evidence.
- Browser visual QA and actual Python/browser integration remain pending.

## Resume
Do not repeat the successful exact-head workflow without a code/workflow change. Next perform browser QA, then test exported scene/timeline JSON through the existing Python renderer. Only after that add deterministic preview updates and playback.

## Architecture alignment
The visual no-code editor is the primary authoring layer, Python is the canonical declarative engine, and Android/native rendering are delivery adapters. Shared project schemas, trust boundaries, resource budgets and evidence-specific acceptance gates remain in `docs/ARCHITECTURE.md`.

## Follow-up hardening — 2026-12-30 08:13 Africa/Cairo

- Deleting a selected scene object now removes its timeline tracks before the scene is redrawn, preventing exported timeline JSON from retaining references to an object that no longer exists.
- Both the Delete button and keyboard Delete/Backspace route through the same cleanup helper. Keyboard deletion still ignores editable inputs, textareas and selects.
- Added a static contract regression in `tests/test_timeline_ui_contract.py` for the cleanup helper and both call sites.
- Source commit: `70b98aa6bff373fafce806204248278d8bfb69f3`.
- Test commit: `8a24b23e234bfbbc5d8f2fbab1f69e6ff06bc57b`.
- The previous M019 CI success does not cover these follow-up commits. Exact-head CI is required before acceptance; no browser QA is claimed.

## Follow-up CI acceptance — 2026-12-30 08:13 Africa/Cairo
- The orphaned-track cleanup and static regression test are included in the exact-head Python workflow.
- Run `52692992015` passed on SHA `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9`; job `python-tests` and step `Run declarative scene and SVG preview tests` completed successfully.
- This verifies the Python workflow and static timeline contract test. It is not browser visual QA or a live Python/browser bridge test.

## CI trigger coverage
The Python scene workflow path filter now includes `editor/**`, so future browser editor changes are eligible to trigger the same scene/timeline contract suite. Workflow change commit: `f2f1eeb77cecfb2459d88f5a9e47b1ee383ecc72`. No workflow run was returned for this final workflow-only commit at the time of this handoff; the previous code/test head `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9` passed run `52692992015`.
