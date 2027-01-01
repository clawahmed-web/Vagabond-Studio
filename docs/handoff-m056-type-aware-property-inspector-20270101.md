# M056 — type-aware property inspector

## Changes
- Restrict rectangle/line dimensions, circle radius, and text content controls to their supported object types.
- Add a bounded text-content editor for text objects.
- Keep object identity, position, rotation, opacity, and fill controls available for supported scene objects.
- Add source-level regression contracts for field visibility and text editing guards.

## Verification
- GitHub Actions run [53171224146](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53171224146) completed successfully on exact PR head `68cd419600a97ac62654fda2b036740e7d321c02`.
- The `python-tests` job completed successfully, including “Run declarative scene and SVG preview tests”.
- This is Python/source-level scene and preview verification only. It does not establish browser visual QA, live Python/browser integration, playback, Blender execution, or animation/video export.

## Next
- M057: pin a supported browser runner and add browser-level selection/edit regression.
- Keep the runner version deterministic and run the browser test only after the dependency and CI workflow are committed.
