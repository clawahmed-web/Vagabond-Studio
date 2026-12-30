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


## Scheduled audit — 2026-12-30 10:13 Africa/Cairo

- Re-read README.md, PROJECT_STATUS.md and this handoff from the active M019 branch.
- Open PR #15 remains stacked on PR #14; do not merge either without explicit approval.
- The documented exact source/test SHA `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9` has a passing Python run, and follow-up head `90034dccbafeeb8b6a7a84659064f59fe6babd59` has passing push and pull_request runs. The current documentation branch tip must not be conflated with those tested code SHAs.
- No browser runtime or Python/browser bridge was exercised in this audit. Next acceptance step remains browser QA followed by a controlled scene/timeline JSON handoff to the existing Python frame evaluator; no arbitrary code execution.


## Scheduled automation audit — 2026-12-30 11:14 Africa/Cairo

- Re-fetched PR #15 metadata: open, unmerged, head `4eab09efbf3167a62b0c42615571025c113e579e`, base PR #14 branch. The dependency chain remains intact.
- GitHub Actions lookup for the exact current PR head returned workflow run `52709835037`, completed with conclusion `success` for `Python scene model and preview tests`.
- This exact-head Python CI result is separate from browser visual QA and does not prove a live Python/browser bridge or playback.
- No source code changed in this audit. Next implementation step remains a controlled browser-to-Python declarative request/response boundary and deterministic preview; do not duplicate Python animation semantics in JavaScript.


## Scheduled automation run — 2026-12-30 12:14 Africa/Cairo

- Re-fetched PR #15: open, unmerged, mergeable; head remains `54e13e0ed1edd3bf8cdd6c779e97079ec149b68a`, base `work/m018-output-symlink-hardening-20261230`.
- GitHub Actions run [52719235764](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52719235764) completed successfully on that exact head for `Python scene model and preview tests`.
- This closes the stale status note that the current branch tip lacked a matching run. It still does not establish browser visual QA, a Python/browser bridge, live preview or playback.
- No source change in this audit. Next implementation gate remains browser QA and a controlled declarative scene/timeline request to the existing Python frame evaluator.
