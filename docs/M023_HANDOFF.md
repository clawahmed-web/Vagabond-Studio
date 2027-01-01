# M023 Handoff — project-open timeline isolation

Date: 2027-01-01
Branch: `work/m023-clear-timeline-on-open-20270101`
Base: `work/m022-clear-timeline-on-new-scene-20270101`
Exact implementation head: `27aea2d36fb39caf666d880297acb402c0305760`
Latest documentation head: `0586ddfe9bf8f36c4ec1f21485765c0b84f111b7`

## Change
Opening a valid scene JSON now clears old in-memory timeline tracks and refreshes the keyframe list before reporting success. This prevents keyframes from a previous scene from remaining attached to stale object IDs. Invalid JSON still leaves the existing scene untouched because validation occurs before assignment.

## Files
- `README.md` (aligned to visual no-code product direction)
- `editor/index.html`
- `tests/test_timeline_ui_contract.py`
- `PROJECT_STATUS.md`

## Verification boundary
- Regression source contract added.
- Exact-head GitHub Actions run 53054040959 completed successfully on `bc54eba04d9277bb37c2ea4f015c64c14864f4c7` (Python scene model and preview tests).
- No local Python execution, browser QA, playback, Blender run, APK, or video export is claimed.

## Next
1. Query CI for exact head `0586ddfe9bf8f36c4ec1f21485765c0b84f111b7`.
2. If no run exists, ensure workflow path filters include the editor/test changes or trigger a supported workflow; do not report a pass without a completed run.
3. Next useful increment: a versioned unified project JSON format containing both validated scene and timeline, validated fully before replacing in-memory state.
4. Then build the bounded local Python evaluator request/response bridge and deterministic preview.

No PR merge authorized.
