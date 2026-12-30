# Project Status

**Product direction:** visual no-code creative studio. Users create scenes through a visible canvas, shape library, properties and timeline. Python is the internal declarative engine. Android/native rendering is a delivery layer, not the only authoring path.

## Current verified source checkpoint — M018
- Active implementation branch: `work/m018-output-symlink-hardening-20261230`
- PR: https://github.com/clawahmed-web/Vagabond-Studio/pull/14
- Exact branch HEAD: `7833200ad342d474a93a74b4884926a56ae2d5ac`
- M018 frame-render implementation and output-alias hardening are present in this stacked branch.
- M015 browser canvas and M016 keyboard deletion exist on their own earlier stacked PR branches; they are not on main until the PR chain is reviewed and merged.

## Implemented across open work branches
- Declarative scene model, timeline/keyframe model, frame evaluator and bounded SVG preview renderer.
- Browser canvas tools for rectangle, circle, line and text; selection, pointer drag, property editing, bounded JSON open, JSON export and SVG export.
- Delete/Backspace deletion for selected canvas objects while preserving text-entry controls.
- Safe scene-to-SVG file bridge.
- Timeline-frame renderer using the existing evaluator and SVG renderer.
- Output protection against symbolic-link destinations and hard-link aliases to scene/timeline inputs.
- No imported scripts or arbitrary code execution.

## Exact-head verification
- GitHub Actions run [52660342999](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/52660342999) completed successfully on exact branch HEAD `7833200ad342d474a93a74b4884926a56ae2d5ac`.
- Job `python-tests`: success; checkout, Python setup and declarative scene/SVG preview test step completed.
- This is Python CI, not browser visual QA or a live Python/browser bridge.
- No Blender run, video export, Android build or physical-device validation is claimed.
- The older M014 Android CI issue remains separate; it must be fixed in the Android delivery branch rather than hidden by the visual editor work.

## Remaining
- Browser visual QA and accessibility.
- Explicit local bridge from the browser canvas to Python validation/rendering.
- Timeline scrub/playback integrated into the browser UI.
- Undo/redo, layers, templates and project persistence/recovery.
- Bounded PNG sequence/video export and Android delivery.

## Next
1. Keep the PR dependency chain intact; PR #14 is stacked on PR #13.
2. Add a visible timeline scrubber to the canvas and connect it to deterministic frame state.
3. Add browser-level tests and run them on the exact head before claiming UI acceptance.
