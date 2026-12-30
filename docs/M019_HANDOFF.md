# M019 timeline authoring UI — evidence reconciliation 2026-12-30

Branch: `work/m019-timeline-authoring-ui-20261230`.
PR #15 remains open and unmerged, stacked on PR #14.

## Source changes
- `editor/index.html`: visible frame scrubber, frame readout, animated-property selector (x/y/rotation/opacity), add-or-replace keyframe action, keyframe track list, and separate timeline JSON export.
- Timeline data uses the Python engine's v1 declarative shape: version, fps, duration, tracks; each track contains object_id, property and ordered frame/value keys.
- Track/key limits match the Python timeline model (500 tracks, 2,000 keys per track).
- This is timeline authoring only. It does not perform live interpolation, playback, or call Python.

## Exact-head evidence
- The PR #15 conversation's latest verification record identifies tested HEAD `02a23ac7f3a629591b55fe01939c8beb98f1e238`.
- GitHub Actions run [52778158803](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52778158803) completed successfully on that SHA.
- Workflow: Python scene model and preview tests.
- The prior handoff value `2181cdc6d2df81c78d1465ba054e088b8f66ef9b` is stale and must not be treated as the current PR head.
- Documentation commits made after the tested SHA are not covered by that run.

## Verification boundary
The CI result is Python scene/preview evidence only. It does not establish browser visual QA, keyboard/accessibility QA, live Python/browser integration, playback, persistence, video export, Blender or Android delivery.

## Resume
1. Inspect the latest PR head before further edits.
2. Perform browser visual and keyboard/accessibility QA.
3. Validate exported scene/timeline JSON through the existing Python renderer.
4. Add a bounded local request/response bridge only after the browser contract is verified.
5. Then implement deterministic preview updates and playback.

## Architecture alignment
The visual no-code editor is the primary authoring layer, Python is the canonical declarative engine, and Android/native rendering are delivery adapters. Shared project schemas, trust boundaries, resource budgets and evidence-specific acceptance gates remain in `docs/ARCHITECTURE.md`.

No PR is merged without explicit owner approval.
