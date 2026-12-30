# Project Status

**Product direction:** visual no-code creative studio. Users author scenes through a visible canvas, shape library, property inspector and timeline. Python is the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M019 timeline authoring UI
- Branch: `work/m019-timeline-authoring-ui-20261230`
- Parent: M018 output-alias hardening branch at `6eed81d8ffef3ccab5142fd3c92e2ea838f541cd`.
- M019 source commit: `baa338e6aacb265595797145903683f70a139ceb`.
- M019 static contract test commit: `859a4a2fc7c2ff532d2cacf9342dbba78fd8bdb3`.

## Implemented
- Rewrote `docs/ARCHITECTURE.md` to make the visual authoring layer and Python engine canonical, with Android/native rendering as delivery adapters.
- Visible frame scrubber with frame readout.
- Restricted animated-property selector for x, y, rotation and opacity.
- Add/replace keyframe at the selected frame for the selected object.
- Bounded timeline tracks (500) and keys per track (2,000), with sorted frames.
- Separate declarative timeline JSON export for the existing Python frame evaluator.
- The UI explicitly does not claim live playback or a live Python/browser bridge.
- Existing scene JSON export and SVG preview remain separate.

## Verification
- Added `tests/test_timeline_ui_contract.py` for scrubber, property allowlist, keyframe bounds/order, timeline export and honest playback status.
- CI workflow was updated to include `tests.test_timeline_ui_contract`; the exact post-workflow-update HEAD has no matching run yet, so this new test remains pending.
- Browser visual QA and actual Python integration remain pending.
- Previous M018 Python CI passed on exact M018 HEAD `7833200ad342d474a93a74b4884926a56ae2d5ac`, run [52660342999](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52660342999). It does not validate M019.

## Remaining
- Run M019 static contract and full Python tests on exact head.
- Browser QA and accessibility.
- Connect timeline output to a local Python renderer/bridge.
- Playback, undo/redo, layers, templates, project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Resume
Run the exact-head Python workflow first. Fix failures before adding interpolation or playback. Keep the M019 PR stacked on M018 PR #14; do not merge the chain without explicit approval.


## M019 follow-up — orphaned timeline cleanup
- Deleting a selected scene object removes timeline tracks referencing that object. Both the inspector Delete button and keyboard Delete/Backspace use the same helper; editable controls remain excluded from keyboard deletion.
- Static regression coverage was added in `tests/test_timeline_ui_contract.py`.
- Follow-up code commits: `70b98aa6bff373fafce806204248278d8bfb69f3` and `8a24b23e234bfbbc5d8f2fbab1f69e6ff06bc57b`.
- Exact-head CI passed on `90fdf9d4ca65cc61a9501fe03784f13949a7c1f9`: [run 52692992015](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52692992015). Browser visual QA and live Python/browser integration remain pending.
