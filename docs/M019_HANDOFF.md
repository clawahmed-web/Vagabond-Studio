# M019 timeline authoring UI — 2026-12-30

Branch: `work/m019-timeline-authoring-ui-20261230`
Parent: M018 output-alias branch `work/m018-output-symlink-hardening-20261230`.

## Source changes
- `editor/index.html`: visible frame scrubber, frame readout, animated-property selector (x/y/rotation/opacity), add-or-replace keyframe action, keyframe track list, and separate timeline JSON export.
- Timeline data uses the Python engine's v1 declarative shape: version, fps, duration, tracks; each track contains object_id, property and ordered frame/value keys.
- Track/key limits match the Python timeline model (500 tracks, 2,000 keys per track).
- This is timeline authoring only. It does not perform live interpolation, playback, or call Python.

## Verification
- The follow-up source/test head `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9` passed Python CI run [52692992015](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52692992015).
- A later exact-head workflow run [52693348635](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52693348635) also completed successfully on `90034dccbafeeb8b6a7a84659064f59fe6babd59`.
- The current GitHub PR #15 description still records that browser visual QA and live Python/browser integration are pending. Neither is claimed here.
- Combined status endpoint returned no separate status entries; workflow-run records are the positive CI evidence.

## Resume
Do not repeat successful Python CI without a code/workflow change. Next perform browser QA, then test exported scene/timeline JSON through the existing Python renderer. Only after that add deterministic preview updates and playback.

## Architecture alignment
The visual no-code editor is the primary authoring layer, Python is the canonical declarative engine, and Android/native rendering are delivery adapters. Shared project schemas, trust boundaries, resource budgets and evidence-specific acceptance gates remain in `docs/ARCHITECTURE.md`.
