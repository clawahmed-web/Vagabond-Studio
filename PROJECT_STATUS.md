# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M019 timeline authoring UI
- Branch: `work/m019-timeline-authoring-ui-20261230`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/15 (open, unmerged; stacked on PR #14).
- The PR conversation's latest published verification identifies exact PR HEAD `02a23ac7f3a629591b55fe01939c8beb98f1e238`.
- The fetched M019 handoff contains a conflicting older HEAD `2181cdc6d2df81c78d1465ba054e088b8f66ef9b`; do not use that value as current.
- Timeline scrubber, frame readout, x/y/rotation/opacity keyframe authoring, bounded tracks/keys, and declarative timeline JSON export are implemented.
- Deleting a scene object removes its associated timeline tracks.

## Exact-head CI
- GitHub Actions run [52778158803](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52778158803) completed with conclusion `success` on `02a23ac7f3a629591b55fe01939c8beb98f1e238`, as stated in the PR's current verification record.
- Workflow: Python scene model and preview tests.
- This is Python scene/preview CI only. It does not establish browser visual QA, accessibility, a live Python/browser bridge, playback, project persistence, or video export.
- No new run is claimed for documentation changes after that tested head.

## Remaining
- Browser visual and keyboard/accessibility QA.
- Connect timeline output to the existing Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback.
- Undo/redo, layers, templates, project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Resume
Do not repeat the successful exact-head Python workflow without a code or workflow change. First reconcile the M019 handoff's stale SHA, then perform browser QA and validate exported scene/timeline JSON through the Python renderer. Preserve PR #15's dependency on PR #14; do not merge without explicit approval.
