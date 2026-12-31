# Property inspector bounds handoff — 2026-12-31 02:08 Africa/Cairo

Branch: `work/m019-timeline-authoring-ui-20261230`

## Source change

Implementation commit: `c2d327923e414a8a6e13905fda0f8ffa4ce3574e`

File changed: `editor/index.html`

The visual property inspector now rejects non-finite values and values outside the scene schema bounds before mutating the selected object:
- X/Y: -100000 through 100000
- Rotation: -360000 through 360000
- Opacity: 0 through 1
- Width/height: greater than 0 and at most 100000

Rejected edits restore the control to the current object value and report the reason in the status area. Input min/max attributes were aligned with the scene bounds.

## Verification boundary

GitHub Actions lookup for the exact implementation SHA returned no pull_request or push workflow runs. The editor file is not covered by the previously cited Python scene-model run. Therefore this change is NOT CI-verified and no browser QA is claimed.

## Resume

1. Add a focused browser regression for each bound and for NaN/Infinity input.
2. Run browser/DOM tests against the exact source SHA.
3. Verify imported valid scenes remain editable and rejected edits do not mutate scene JSON.
4. Then connect the UI to the validated Python evaluator; do not claim playback until deterministic frame updates are tested.

Python remains the internal declarative engine and the visual editor remains the primary authoring surface. No Android-only or C++-only direction is introduced.
