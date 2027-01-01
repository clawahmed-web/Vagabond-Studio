# M056 — type-aware property inspector

## Changes
- Restrict rectangle/line dimensions, circle radius, and text content controls to their supported object types.
- Add a bounded text-content editor for text objects.
- Keep object identity, position, rotation, opacity, and fill controls available for supported scene objects.
- Add source-level regression contracts for field visibility and text editing guards.

## Verification
- Exact-head Python scene/preview CI passed on source/test SHA `e6e0624485194772f3ee498301e8bc6144effde5` (run [53170472668](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53170472668)); job steps completed successfully. This does not establish browser visual QA or live Python/browser integration.
- Tests are source-level; no browser visual QA or live Python/browser bridge is claimed.

## Next
- M057: add browser-level selection/edit regression only after pinning an available browser runner in CI.
