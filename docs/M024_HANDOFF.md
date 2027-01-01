# M024 handoff

- Branch: `work/m024-unified-project-json-20270101`
- Implementation: `765ffab55acb558ff7590435cfaffda3e5dc8964`
- Regression tests: `a702dbeca1f0500b5d57ce0a196bac2f31778644`
- Exact-head CI: PASS — run [53057369556](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53057369556), Python scene model and preview tests.
- Status update: `cde24a5c78625e946bad4a95b9b27b0dd5022a7c`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/20

M024 exports one versioned JSON project containing both scene and timeline. Opening accepts this format and legacy scene-only JSON. Unified projects are fully validated before editor state is replaced; timeline checks cover object references, supported properties, duplicate tracks/frames, frame/value ranges and resource limits.

Exact-head CI lookup returned no run at handoff time. Static test contracts were added but not executed locally. No browser visual QA, playback, Python bridge, or video export is claimed.

Next: run exact-head Python workflow; inspect failures; then add browser interaction tests and a bounded Python preview bridge. Do not merge stacked PRs without explicit approval.

# M025 handoff — 2027-01-01
- Branch: `work/m025-timeline-scrub-preview-20270101`
- Exact source/test SHA: `3049b7e06a2ab6a9c10e7f1efee2f4d4fe40b59b`
- PR: [#21](https://github.com/clawahmed-web/Vagabond-Studio/pull/21)
- CI: [run 53060385763](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53060385763) PASS on exact SHA.
- Files: `editor/index.html`, `tests/test_timeline_ui_contract.py`.

Scrubbing now evaluates linear interpolation between surrounding keys, clamps outside the keyed interval to the nearest endpoint, and renders a copied scene snapshot. It does not mutate saved scene values. The workflow ran Python scene/preview tests and static UI contracts. It did not run browser visual QA, live Python integration, playback, Blender, or video export.

Resume from this branch/commit. Next add browser interaction tests and playback after checking preview semantics. Keep code optional and imported scripts/shaders non-executable. Do not merge without explicit approval.
