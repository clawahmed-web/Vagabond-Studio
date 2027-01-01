# M054 — built-in declarative shape presets

Date: 2027-01-01

## Change
- Added built-in rectangle, circle, line and text presets for the no-code editor.
- Presets return normalized scene objects through the existing strict validator.
- Added immutable scene insertion for editor actions.
- Per-shape overrides are allowlisted; unknown fields, script fields, invalid geometry and duplicate IDs fail closed.
- This is a Python model/API foundation for a visual shape palette, not a browser UI or visual QA claim.

## Verification
- Added eight unit tests in `tests/test_shape_library.py`, including rejection of non-string override keys.
- Updated the Python scene/preview workflow to explicitly run the scene model, timeline model and shape-library suites; the earlier green run did not yet include the new suite.
- Exact-head Python scene/preview CI [run 53164525120](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53164525120) passed on `8603a2769f230ae4480aa568c428f4545b2b5393`; the workflow explicitly ran `tests.test_shape_library` alongside the scene, timeline and preview suites.
- No live Python/browser bridge, browser visual QA, Android build, Blender run or animation export is claimed.

## Resume
1. Connect the visible shape palette to `available_presets` and `add_shape`.
2. Add selected-object/property-inspector state without mutating the source scene.
3. Wire editor actions to the bounded preview protocol.
4. Keep Python internal and prohibit arbitrary imported code.

## SHA and CI reconciliation
- Shape library implementation and initial seven-test commit: `d6bb14c3be3c2aef3997393ce5be8d831ba254e2`.
- Follow-up adds non-string override-key rejection and expands the test to eight cases; CI workflow update commit: `102e57182b3fe9ed1c452a3d82011be492204340`.
- Documentation follow-up: `46bdbd06ff40930d94d687ad816f6c012b0806fd`.
- Earlier PR CI run [53164089283](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53164089283) passed on the earlier M054 commit, but its command did not include `tests.test_shape_library`. The workflow now includes it, but the corrected exact-head run completed successfully. The eight shape-library tests are now CI-verified.
