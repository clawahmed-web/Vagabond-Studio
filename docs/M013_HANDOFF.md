# M013 handoff — bounded declarative SVG preview

Branch: work/m013-svg-preview-20261229
Base: ce0b7da612633a120ef736ec81752026fc61127a
Latest source commit: e6affd2fb71a1965242e98c92d63dd3557c81c7f
Latest test commit: d98737481579fc8585d6c038e675a5c51a14a9b7
Latest workflow commit: 1daf8f2d7297731257928f27e63b52fd8dd4117a

## Delivered
- tools/svg_preview.py renders validated rect/circle/line/text scene primitives to standalone SVG.
- Paint values accept only a small named-color allowlist or hexadecimal colors; arbitrary CSS paint servers and external SVG references are rejected.
- Text is escaped; viewport dimensions and output bytes are bounded.
- Tests cover primitive rendering, invalid viewport, unsupported operation, text escaping, external paint-reference rejection, and safe colors.
- .github/workflows/python-scene-tests.yml runs the preview test module on Python 3.12 for PR changes to tools/tests.

## Verification
Tests and workflow are committed but were not executed in this GitHub-only run. No exact-head CI result is yet confirmed. No visual browser QA, animation playback, video export, Blender, or Android build is claimed.

## Resume
Wait for Python CI on the latest PR SHA. If it passes, connect evaluated frame snapshots to the canvas/scrubber UI. If it fails, fix the exact failure before adding UI integration.
