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

## Product-direction audit — 2027-01-02
- Re-read `README.md`, `PROJECT_STATUS.md`, `docs/PRODUCT_SPEC.md`, `docs/ARCHITECTURE.md`, and `docs/ROADMAP.md` on the active branch.
- README, Product Spec, and Architecture consistently define a visible no-code authoring surface with Python as an internal declarative engine; Android/native rendering is a delivery adapter, not the only creation path.
- The roadmap still orders Android foundation/native graphics before its Stage 6 visual editor. This is a sequencing conflict with the approved product direction, not a code failure. No roadmap rewrite was made in this cycle because it would reorder milestones and acceptance gates; next step is a deliberate authoring-first roadmap revision while preserving Android as a delivery target.
- The editor currently has canvas primitives, properties, bounded JSON/SVG export, timeline/keyframe controls, and browser playback. Playback explicitly reports browser interpolation; it does not call the Python engine. Unified project persistence and live Python bridge remain unfinished.
- No product code changed in this audit cycle; no new CI run or visual QA is claimed.
