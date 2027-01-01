# M038 — Strict bounded declarative preview request decoder

Branch: `work/m038-strict-preview-request-decode-20270101`
Base M037: `9ef37b04dac59602228baea4616de6e5b8086d50`

## Change
- `tools/preview_transport.py` adds `decode_preview_request(payload, max_bytes=...)`.
- Accepts only exact `bytes`, enforces the global 2,000,000-byte cap and caller budget, decodes strict UTF-8, rejects duplicate JSON object keys and non-finite constants, then validates the declarative request through `validate_preview_request`.
- `tools/preview_protocol.py` now requires `version` to be an actual integer. This rejects `true`, which Python otherwise treats as equal to integer 1.
- No sockets, server, browser APIs, dynamic imports, or user-code execution were added.

## Verification
- Isolated temporary Python harness, populated with source/test contents fetched from this branch: `python -m unittest discover -s tests -p 'test_preview_transport.py' -v` passed 14/14.
- This was not a full Git checkout.
- GitHub Actions run [53139421116](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53139421116) passed on exact code/test SHA `526df7760b455765f0dae74c34dd440cf5b938af`. The Python scene/preview job completed successfully.
- The run executed the configured workflow command: `tests.test_svg_preview`, `tests.test_render_scene_file`, `tests.test_render_timeline_frame`, `tests.test_timeline_ui_contract`, and `tests.test_preview_transport`.
- No browser visual QA, live local transport, origin/session enforcement, playback integration, APK, Blender, or export test is claimed.

## Commits
- Request decoder: `5002642398b520194d94cd2ed50c97b318b9cfdd`
- Protocol version guard: `be1e5008a11a12334f24ec1c2eacf96fda440d25`
- Request regression tests and UTF-8 fixture correction: `0c383947d68681a794617a8f3a65e566d0ad277d`, `526df7760b455765f0dae74c34dd440cf5b938af`
- Status: pending final branch reconciliation.

## Resume
Next, design a local host transport as a separate milestone. Define origin and session validation, request/response byte budgets, lifecycle and shutdown behavior before implementing any socket or browser bridge. Keep the pure parser free of transport side effects. Do not claim browser integration until exercised in a real browser.
