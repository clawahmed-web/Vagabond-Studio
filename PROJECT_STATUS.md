# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M019 timeline authoring UI
- Branch: `work/m019-timeline-authoring-ui-20261230`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/15 (open, unmerged; stacked on PR #14).
- Current PR HEAD verified from GitHub: `166a6009c425f5960c83904465b7b6379494b4b7`.
- Timeline scrubber, frame readout, x/y/rotation/opacity keyframe authoring, bounded tracks/keys, and declarative timeline JSON export are implemented.
- Deleting a scene object removes its associated timeline tracks.

## Exact-head CI
- GitHub Actions run [52800386431](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52800386431) completed with conclusion `success` on exact PR HEAD `166a6009c425f5960c83904465b7b6379494b4b7`.
- Workflow: Python scene model and preview tests.
- This is Python scene/preview CI only. It does not establish browser visual QA, accessibility, a live Python/browser bridge, playback, project persistence, or video export.
- Do not reuse older SHA references from prior handoffs as current PR HEADs.

## Remaining
- Browser visual and keyboard/accessibility QA.
- Connect timeline output to the existing Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback.
- Undo/redo, layers, templates, project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Resume
1. Recheck PR #15 HEAD before editing.
2. Perform browser visual and keyboard/accessibility QA.
3. Validate exported scene/timeline JSON through the existing Python renderer.
4. Add a bounded local request/response bridge only after the browser contract is verified.
5. Then implement deterministic preview updates and playback.

Preserve PR #15's dependency on PR #14; do not merge without explicit approval.


## Run 23 — atomic keyframe overflow guard (2026-12-31)
- New branch: `work/run23-keyframe-overflow-fix-20261231`.
- Source change: reject a new key before mutation when a track already contains 2,000 keys; replacing the key at the same frame remains allowed.
- Regression tests cover pre-mutation rejection and replacement semantics.
- Exact final SHA: `59b1c129d4ba4a5dde27765e0e957fa4b8c55cae`.
- Tests and CI are pending; no browser QA or playback claim.
