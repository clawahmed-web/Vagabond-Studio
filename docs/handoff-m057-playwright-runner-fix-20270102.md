# M057 Playwright runner compatibility follow-up

Date: 2027-01-02

## Failure and correction
- Initial browser workflow runs failed before browser tests because Playwright 1.50.1 did not support the hosted Ubuntu 26.04 image selected by `ubuntu-latest`.
- Job log evidence: run [53212470016](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212470016), job `browser-editor`, step `Install Chromium`.
- Corrected `.github/workflows/browser-editor.yml` to use `ubuntu-24.04`, which is supported by the pinned Playwright version.
- Workflow fix commit: `624c3c2cb907f3e855fa0001303afd091b48d42e`.

## Verification state
- Runs [53212511923](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212511923) (push) and [53212518705](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212518705) (pull_request) were observed in progress; Chromium installation had started and had not yet produced a final result at the time of this note.
- Earlier failed runs are not treated as product-test failures: they failed during browser installation, before the editor test ran.
- No browser interaction pass is claimed yet.

## Resume
Check the two exact runs above. If Chromium installs but the smoke test fails, use the failing step logs to fix the test or editor behavior before adding more coverage. Keep the browser smoke, Python tests and live Python integration as separate evidence.
