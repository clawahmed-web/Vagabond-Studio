# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M019 timeline authoring UI
- Branch: `work/m019-timeline-authoring-ui-20261230`
- Timeline scrubber, frame readout, x/y/rotation/opacity keyframe authoring, bounded tracks/keys, and declarative timeline JSON export are implemented.
- Deleting a scene object removes its associated timeline tracks.
- Python CI passed on source/test SHA `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9`, run [52692992015](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52692992015).
- A later exact-head workflow run [52693348635](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52693348635) passed on `90034dccbafeeb8b6a7a84659064f59fe6babd59`.
- The latest run confirms the Python scene/preview workflow; it does not establish browser visual QA or a live Python/browser bridge.

## Remaining
- Browser visual QA and accessibility.
- Connect timeline output to the existing Python frame evaluator.
- Deterministic preview updates and playback.
- Undo/redo, layers, templates, project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Resume
Do not repeat the successful exact-head Python workflow without a code or workflow change. Perform browser QA, then validate exported scene/timeline JSON through the Python renderer. Keep PR #15 stacked on PR #14; no merge without explicit approval.
