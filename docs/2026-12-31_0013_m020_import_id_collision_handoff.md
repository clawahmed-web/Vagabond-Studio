# M020 handoff — 2026-12-31 00:13 UTC

## Exact change
Commit: 3896711bbdd3b8565ee1e350421456404e077468
Branch: work/m019-timeline-authoring-ui-20261230
File changed: editor/index.html

Fixed an ID collision when opening a project whose objects already use IDs such as shape-1. New shapes now advance the local serial until an ID not present in the imported scene is found. This preserves imported object identity and avoids duplicate IDs on subsequent additions.

## Verification boundary
- Source change is committed.
- Exact-head GitHub Actions must be checked for this SHA.
- No browser visual test is claimed.
- No Python bridge, playback, Blender, video export or Android build is claimed.

## Resume
1. Check Actions for this exact SHA.
2. Add a regression test that imports a scene containing shape-1, adds a new shape, and asserts unique IDs.
3. Run browser QA for import/add/delete and timeline integrity.
4. Continue the bounded Python frame-evaluator bridge only after the browser contract passes.
