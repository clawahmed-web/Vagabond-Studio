# M057 — browser editor interaction smoke

Date: 2027-01-02

## Exact checkpoint
- Branch: `work/product-direction-no-code-python-20270102`
- Code/test commit: `ca44fcf872ac5fc9c80b792b147dd884051498a4`
- Workflow commit: `1948641916c61c93325fa7c9dfb89612d30eb1f1`
- PR: #55 (open, draft; stacked on M056).

## Change
Added `tests/browser_editor.mjs` using Playwright 1.50.1 and `.github/workflows/browser-editor.yml`. The workflow installs Chromium, serves the repository locally, and checks browser interactions for:
- adding a rectangle from the visual shape palette;
- changing its width through the property inspector;
- adding an X-position keyframe and scrubbing the timeline;
- starting and pausing the browser timeline preview.

This is a real-browser test definition. It is not evidence of a successful browser run until the workflow result is completed for the relevant commit.

## Existing functionality reviewed
The editor already contains shape creation, SVG canvas selection/dragging, type-aware properties, bounded timeline tracks/keyframes, scene/project JSON validation and export, and a browser-only playback module. The Python engine remains separate; the browser smoke does not claim a live Python bridge.

## Resume
1. Inspect the new Browser editor smoke workflow on the exact branch head.
2. Fix any browser selector or runtime failure before adding coverage.
3. After green browser CI, expand interaction coverage to project open/save and malformed import rejection.
4. Keep Python unit tests, browser interaction, live Python invocation and export/device validation as separate evidence classes.
