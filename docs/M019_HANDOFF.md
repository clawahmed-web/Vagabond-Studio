# M019 timeline authoring UI — 2026-12-30

Branch: `work/m019-timeline-authoring-ui-20261230`
Parent: M018 output-alias branch `work/m018-output-symlink-hardening-20261230`.

## Source changes
- `editor/index.html`: visible frame scrubber, frame readout, animated-property selector (x/y/rotation/opacity), add-or-replace keyframe action, keyframe track list, and separate timeline JSON export.
- Timeline data uses the Python engine's v1 declarative shape: version, fps, duration, tracks; each track contains object_id, property and ordered frame/value keys.
- Track/key limits match the Python timeline model (500 tracks, 2,000 keys per track).
- This is timeline authoring only. It does not perform live interpolation, playback, or call Python.

## Current exact-head evidence — 2026-12-30 17:12 Africa/Cairo
- PR #15 remains open and unmerged, stacked on PR #14.
- Current PR HEAD at this audit: `2181cdc6d2df81c78d1465ba054e088b8f66ef9b`.
- GitHub Actions run [52778035761](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52778035761) completed with conclusion `success` on that exact HEAD.
- Workflow: Python scene model and preview tests.
- The combined-status endpoint returned no separate entries; the workflow-run record is the positive CI evidence.
- The run does not establish browser visual QA, keyboard/accessibility QA, live Python/browser integration, playback, persistence, video export, Blender or Android delivery.

## Resume
Do not repeat the successful exact-head Python workflow without a code or workflow change. Next perform browser QA, then validate exported scene/timeline JSON through the existing Python renderer. Only after that add deterministic preview updates and playback.

## Architecture alignment
The visual no-code editor is the primary authoring layer, Python is the canonical declarative engine, and Android/native rendering are delivery adapters. Shared project schemas, trust boundaries, resource budgets and evidence-specific acceptance gates remain in `docs/ARCHITECTURE.md`.

## Earlier evidence
- Run 52692992015 passed on source/test head `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9`.
- Run 52693348635 passed on `90034dccbafeeb8b6a7a84659064f59fe6babd59`.
- Run 52719235764 passed on `54e13e0ed1edd3bf8cdd6c779e97079ec149b68a`.
- Run 52746839738 passed on `1f9461bdcea552c06c651d6b648d41bd3f211230`.
- These historical runs are not substitutes for the current exact-head run above.
