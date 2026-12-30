# M018 output alias hardening — exact-head verification update — 2026-12-30

Branch: `work/m018-output-symlink-hardening-20261230`
PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/14
Exact branch HEAD: `7833200ad342d474a93a74b4884926a56ae2d5ac`
Parent implementation head: `3f3d6e741d5f67c35915fc1d2fd2d458a110fdce`.

## Change
The frame renderer rejects an output path that is itself a symbolic link, resolves the destination before comparing it with inputs, and rejects hard-link aliases to either input before opening the destination. Regression tests cover symlink rejection with overwrite enabled and hard-link alias rejection.

## Exact-head verification
GitHub Actions run [52660342999](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52660342999) completed with conclusion `success` on exact HEAD `7833200ad342d474a93a74b4884926a56ae2d5ac`. The run's `python-tests` job completed successfully, including the configured declarative scene and SVG preview test step.

No browser visual QA, live Python/browser bridge, Blender run, video export, Android build, or physical-device validation is claimed.

## Resume
Next: implement a visible timeline scrubber in the browser canvas and connect it to deterministic frame evaluation. Preserve the PR chain: this PR is stacked on M018 timeline-frame renderer PR #13. Run browser tests on the exact resulting SHA before claiming visual acceptance.
