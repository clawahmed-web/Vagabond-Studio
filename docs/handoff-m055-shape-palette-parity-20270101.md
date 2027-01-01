# M055 — visible shape palette parity

## Changes
- Give the four visible shape-palette buttons explicit preset identities: rectangle, circle, line and text.
- Add explicit button types and accessible names.
- Extend the shape-library regression suite to assert that the browser palette exposes exactly the same four preset identities as the Python catalog, with matching type aliases and accessible labels.

## Verification
- Exact-head Python scene/preview CI is pending.
- The parity test is source-level; it does not claim a live Python/browser bridge or visual browser QA.
- The editor still creates its browser-side declarative scene objects locally. Python remains the validated internal model/evaluator; no arbitrary code import is introduced.

## Next
- M056: add a selected-object/property-inspector parity contract and prevent edits to unsupported fields.
