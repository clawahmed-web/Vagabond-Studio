# M024 handoff

- Branch: `work/m024-unified-project-json-20270101`
- Implementation: `765ffab55acb558ff7590435cfaffda3e5dc8964`
- Contract tests: `7f6293ac2c1b5444c656bc290f38fbdb36cf66a9`
- Status update: `cde24a5c78625e946bad4a95b9b27b0dd5022a7c`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/20

M024 exports one versioned JSON project containing both scene and timeline. Opening accepts this format and legacy scene-only JSON. Unified projects are fully validated before editor state is replaced; timeline checks cover object references, supported properties, duplicate tracks/frames, frame/value ranges and resource limits.

Exact-head CI lookup returned no run at handoff time. Static test contracts were added but not executed locally. No browser visual QA, playback, Python bridge, or video export is claimed.

Next: run exact-head Python workflow; inspect failures; then add browser interaction tests and a bounded Python preview bridge. Do not merge stacked PRs without explicit approval.
