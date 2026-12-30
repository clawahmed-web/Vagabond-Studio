# M019 timeline authoring UI — 2026-12-30

Branch: `work/m019-timeline-authoring-ui-20261230`
Parent: M018 output-alias branch `work/m018-output-symlink-hardening-20261230` at `6eed81d8ffef3ccab5142fd3c92e2ea838f541cd`.

## Source changes
- `editor/index.html`: added a visible frame scrubber, frame readout, animated-property selector (x/y/rotation/opacity), add-or-replace keyframe action, keyframe track list, and separate timeline JSON export.
- Timeline data uses the Python engine's v1 declarative shape: version, fps, duration, tracks; each track contains object_id, property and ordered frame/value keys.
- Track/key limits match the Python timeline model (500 tracks, 2,000 keys per track).
- This is timeline authoring only. The scrubber currently selects a frame and the UI exports timeline JSON; it does not perform live frame interpolation, playback, or call Python.

## Commits
- UI: `baa338e6aacb265595797145903683f70a139ceb`
- Static contract test: `859a4a2fc7c2ff532d2cacf9342dbba78fd8bdb3`

## Verification
Added `tests/test_timeline_ui_contract.py`. It checks scrubber/readout presence, the property allowlist, track/key bounds and sorting, declarative JSON export, and explicit non-claim of live playback. The test is committed but has not yet been executed on this exact head. No browser visual QA or Python/browser bridge is claimed.

Previous M018 CI run [52660342999](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52660342999) passed on M018 SHA `7833200ad342d474a93a74b4884926a56ae2d5ac`; it does not cover M019.

## Resume
Run the Python scene workflow on the final M019 head. Fix any failure. Then perform browser QA and test exported scene/timeline JSON through the existing Python renderer. Only after that add deterministic preview updates and playback.

## Architecture alignment
Updated `docs/ARCHITECTURE.md` in commit `40dbf61ec8dfba0652ae32cc8c53001bc2deffe2` to establish the visual no-code editor as the primary authoring layer, Python as the canonical declarative engine, and Android/native rendering as delivery adapters. The document also defines shared project schemas, trust boundaries, resource budgets and evidence-specific acceptance gates.

## CI discovery and correction
Inspection showed the prior workflow command explicitly ran three Python modules and omitted the newly added timeline UI contract test. Updated `.github/workflows/python-scene-tests.yml` in commit `936d3040b77a3b5d8aa44353c45d570de1c045c1` to include `tests.test_timeline_ui_contract`. The earlier PR run completed successfully on the prior HEAD, but no run is yet associated with the workflow-update commit. Do not treat that earlier success as verification of the new test. Exact-head CI remains pending.
