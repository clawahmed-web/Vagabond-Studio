# M056 — type-aware property inspector

## Changes
- Restrict rectangle/line dimensions, circle radius, and text content controls to their supported object types.
- Add a bounded text-content editor for text objects.
- Keep object identity, position, rotation, opacity, and fill controls available for supported scene objects.
- Add source-level regression contracts for field visibility and text editing guards.

## Verification
- Exact-head Python scene/preview CI pending.
- Tests are source-level; no browser visual QA or live Python/browser bridge is claimed.

## Next
- M057: add browser-level selection/edit regression only after pinning an available browser runner in CI.
