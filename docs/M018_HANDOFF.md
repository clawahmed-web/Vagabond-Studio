# M018 — deterministic timeline frame render

Branch: `work/m018-timeline-frame-render-20261230`
Base: M017 branch head `ade3d4ae3df0634130a18b5cb9969d9d3c7b3c99`

## Change
- Added a local CLI that loads bounded scene and timeline JSON, samples one frame through the existing frame evaluator, and renders the validated snapshot through the SVG renderer.
- Output is exclusive-create by default; overwrite requires an explicit flag.
- Output cannot alias either input. No imported scripts, network bridge, or shader execution.

## Verification
- Exact-head CI must run `tests.test_render_timeline_frame` together with existing scene/preview/file-bridge tests.
- No browser visual QA or live browser/Python bridge is claimed.
- Resume only after exact-head CI passes; then implement user-driven timeline scrubbing in the editor.


## Final handoff checkpoint
- Branch head after workflow update: `b0d837cba4022592bc9a3f628fffdf5ba18a16eb`.
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/13.
- Exact-head CI has not yet appeared at the last status query; do not mark M018 accepted until the workflow completes.
