# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M019 timeline authoring UI
- Branch: `work/m019-timeline-authoring-ui-20261230`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/15 (open, unmerged; stacked on PR #14).
- Current PR HEAD verified 2026-12-30 17:12 Africa/Cairo: `57c6c2292a5d430c74f91089659639f040eadd74`.
- Timeline scrubber, frame readout, x/y/rotation/opacity keyframe authoring, bounded tracks/keys, and declarative timeline JSON export are implemented.
- Deleting a scene object removes its associated timeline tracks.

## Exact-head CI
- GitHub Actions run [52767267160](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52767267160) completed with conclusion `success` on the exact current PR HEAD `57c6c2292a5d430c74f91089659639f040eadd74`.
- Workflow: Python scene model and preview tests.
- The separate combined-status endpoint returned no entries; the workflow run is the CI evidence.
- This is Python scene/preview CI only. It does not establish browser visual QA, accessibility, a live Python/browser bridge, playback, project persistence, or video export.

## Remaining
- Browser visual and keyboard/accessibility QA.
- Connect timeline output to the existing Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback.
- Undo/redo, layers, templates, project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Resume
Do not repeat the successful exact-head Python workflow without a code or workflow change. Perform browser QA, then validate exported scene/timeline JSON through the Python renderer. Preserve PR #15's dependency on PR #14; do not merge without explicit approval.
