# M057 Playwright runner compatibility follow-up

Date: 2027-01-02

## Failure and correction
- Initial browser workflow runs failed before browser tests because Playwright 1.50.1 did not support the hosted Ubuntu 26.04 image selected by `ubuntu-latest`.
- Job log evidence: run [53212470016](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212470016), job `browser-editor`, step `Install Chromium`.
- Corrected `.github/workflows/browser-editor.yml` to use `ubuntu-24.04`, supported by the pinned Playwright version.
- Workflow fix commit: `624c3c2cb907f3e855fa0001303afd091b48d42e`.

## Verification — completed
- Push run [53212511923](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212511923): completed / success.
- Pull-request browser run [53212518705](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212518705): completed / success. The browser job completed Chromium installation, served `/editor/`, and passed the browser interaction smoke step.
- Pull-request Python run [53212518660](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212518660): completed / success; declarative scene and SVG preview tests passed.
- These are separate evidence streams. They do not establish live Python runtime integration, Blender execution, visual QA, or a packaged export build.

## Resume
Keep the browser smoke and Python tests as independent gates. Next reconcile the product direction addendum with the older Android-first product spec/README without implying that the Python engine is already integrated. Add further browser coverage only for a concrete user-visible workflow gap.
