# M059 — project persistence browser round-trip

Date: 2027-01-02

## Scope
Extend the existing browser smoke over the editor's current project JSON export/open path. No new persistence engine or live Python bridge is claimed.

## Coverage added
- Export a project containing an edited rectangle and a timeline keyframe.
- Verify the downloaded JSON contains the expected scene property and keyframe.
- Start a new scene, reopen the exported project, and verify the scene and timeline were restored.
- Attempt to open a malformed project and verify the last valid scene remains intact.

## CI history
- Initial browser run [53265259153](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53265259153) failed only at the final status-text assertion: the editor emits `Open failed:`, not `Open failed.`.
- Corrected the assertion in commit `81db6e0768a8685892e1ec4dd9e7916483695225`.
- Exact-head browser run [53265389729](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53265389729) completed successfully on `81db6e0768a8685892e1ec4dd9e7916483695225`. The Playwright step printed: `Browser editor smoke passed: authoring, timeline, project export/open round-trip, and malformed-import preservation.`
- Python scene/preview tests passed on preceding commit `1db24102ffd4317161425ab88497605a5cda5b6e` in run [53265259173](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53265259173).

## Limits
This covers the browser's existing local JSON project export/open workflow. It does not establish autosave, recovery after browser crash, shared project storage, live Python engine invocation, Blender execution, video export, Android packaging, or device behavior.
