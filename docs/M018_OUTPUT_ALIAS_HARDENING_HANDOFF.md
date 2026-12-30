# M018 output alias hardening — 2026-12-30

Branch: `work/m018-output-symlink-hardening-20261230`
Parent: `b6b74879dec6c5886d797fce5650eab81fb4e3fc` (M018 PR #13 head).

## Change
The frame renderer now rejects an output path that is itself a symbolic link, resolves the destination before comparing it with inputs, and rejects hard-link aliases to either input before opening the destination. This closes an overwrite-mode path that could otherwise truncate a symlink target or mutate an input through a hard link.

Added regression tests for symlink rejection with `overwrite=True` and hard-link alias rejection. Tests skip only when the host cannot create the relevant link type.

## Verification boundary
The changes are committed and the Python workflow is configured to run the timeline-frame tests. No test execution or CI pass is claimed until a workflow run reports success on the exact final head. No browser visual QA or live Python/browser bridge is claimed.

## Resume
Check the exact-head Python workflow. If it fails, inspect the failing job and fix it before adding UI work. After acceptance, integrate the timeline scrubber with the existing frame evaluator and keep rendering declarative and bounded.
