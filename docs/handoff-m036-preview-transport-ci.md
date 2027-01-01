# M036 — preview transport CI coverage

- Branch: `work/m036-preview-transport-test-ci-20270101`
- Workflow update commit: `c0493bbad0a10e72575d021243b5b6ee79eb1ba6`
- Change: added `tests.test_preview_transport` to the existing Python 3.12 scene/preview unittest command. This closes the coverage gap where M035's new transport tests were not part of the CI command.
- Exact-head CI must be checked for the final commit. No local Python execution, browser QA, live transport, Blender run, APK, or video export is claimed.
- Security boundary remains declarative JSON only; no imported script execution or arbitrary code evaluation.
- Resume: inspect the workflow run for the final branch HEAD, repair failures before implementing a socket or browser bridge.
