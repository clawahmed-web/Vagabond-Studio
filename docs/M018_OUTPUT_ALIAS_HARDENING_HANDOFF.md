# M018 output alias hardening — 2026-12-30

Branch: `work/m018-output-symlink-hardening-20261230`
Parent implementation head: `3f3d6e741d5f67c35915fc1d2fd2d458a110fdce`.

## Change
The frame renderer rejects an output path that is itself a symbolic link, resolves the destination before comparing it with inputs, and rejects hard-link aliases to either input before opening the destination. Regression tests cover symlink rejection with overwrite enabled and hard-link alias rejection.

## Exact-head verification
GitHub Actions workflow run [52642936397](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52642936397) completed with conclusion `success` for exact commit `3f3d6e741d5f67c35915fc1d2fd2d458a110fdce`. This verifies the configured Python scene model and preview workflow, including the added timeline-frame test module. No browser visual QA, live Python/browser bridge, Blender run, video export, or Android build is claimed.

## Resume
Next: integrate the existing frame evaluator into the visual timeline scrubber. Keep rendering declarative and bounded; test the UI in a browser before claiming visual acceptance.
