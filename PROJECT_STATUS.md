# Project Status

## M042 — loopback-only preview host (CI verified)
- Added an HTTP host bound only to IPv4 loopback 127.0.0.1 with an OS-assigned port and fresh in-memory cryptographic session token.
- The only route is POST /preview. It requires exact Origin and session headers, bounded Content-Length, JSON content type, strict UTF-8/protocol validation, and declarative frame dispatch. No CORS headers, request logging, public bind, token-in-URL, or script execution.
- Added loopback integration tests for success, wrong origin/token, oversized body, invalid route/payload, and shutdown lifecycle. CI workflow explicitly includes the new test module.
- Exact-head Python scene/preview CI [run 53146542459](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146542459) passed on `2e0e44f858f621563cf680c29f2332dbea37df42`; all 52 tests passed.
- No browser bridge, visual QA, playback or public-network access is claimed.
- Resume: add timeout/partial-body regressions before any browser integration.

**Product direction:** visual no-code creative studio. Users author scenes through the visible canvas, shape library, property inspector and timeline. Python remains the internal declarative engine; Android/native rendering is a delivery layer, not the only authoring path.

## Current milestone — M024 unified project persistence
- Branch: `work/m024-unified-project-json-20270101`
- Base: M023 `60a0ff9ed95b1ec93419d3a10a72f807c603a66e`
- Implementation: `765ffab55acb558ff7590435cfaffda3e5dc8964`
- Regression contracts: `93e5ad87b67394f03fbddeaeec5653990fa1205b`
- Project JSON now stores `format`, `version`, `scene`, and `timeline` together.
- Opening a unified project validates the scene and timeline before replacing editor state. It checks track ownership, supported properties, duplicate tracks and frames, frame bounds, value bounds, and collection limits.
- Legacy scene-only JSON remains supported and opens with an empty timeline.
- Timeline JSON export remains available separately.

## Verification
- Static regression tests added for unified export, validate-before-replace, and timeline rejection cases.
- Initial run 53057274314 failed on a stale M023 source-contract assertion. Updated the regression and added legacy-import/size-limit coverage. Exact code/test head `a702dbeca1f0500b5d57ce0a196bac2f31778644` passed run [53057369556](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53057369556). This is Python scene/preview CI only; no browser visual QA or live Python bridge.
- No browser visual QA, browser interaction, live Python/browser bridge, playback, Blender run, APK build or video export is claimed.

## Remaining
- Run exact-head Python CI and inspect logs.
- Add browser interaction/visual QA.
- Connect validated project data to the Python frame evaluator through a bounded declarative request/response boundary.
- Deterministic preview updates and playback, undo/redo, layers, templates, recovery, and bounded PNG/GIF/video export.

## Resume
1. Verify M024 exact-head tests.
2. Fix any failing tests before adding features.
3. Implement the local preview request boundary without executing imported code.
4. Keep user-facing code optional; Python remains an internal engine.

Do not merge PRs without explicit user approval.

## Current milestone — M025 timeline scrub preview
- Branch: `work/m025-timeline-scrub-preview-20270101`
- Exact implementation + regression SHA: `3049b7e06a2ab6a9c10e7f1efee2f4d4fe40b59b`
- The frame scrubber now samples each track with linear interpolation and renders a cloned scene snapshot. The authored scene state is not mutated by scrubbing.
- Regression contract covers interpolation, snapshot isolation, and scrub event wiring.
- Exact-head GitHub Actions run [53060385763](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53060385763) passed on the exact SHA above.

## Remaining / resume
- Add browser interaction/visual QA; this source-contract workflow does not prove actual browser rendering.
- Add play/pause playback and a bounded Python preview request/response bridge.
- Then add templates, recovery, and safe still/animation export.
- No live Python/browser bridge, playback, Blender run, or video export is claimed.
- PR [#21](https://github.com/clawahmed-web/Vagabond-Studio/pull/21) is stacked on M024 and remains unmerged.

## M026 — validate timeline sample-frame input
- Added finite numeric validation to `sample_track` before comparisons/interpolation; booleans, strings, NaN and infinities are rejected consistently with timeline authoring validation.
- Added regression coverage for invalid sample-frame values.
- Exact source/test SHA: pending CI on this branch. No browser visual QA or live Python bridge is claimed.
- Resume: inspect exact-head CI; then implement bounded playback controls only after browser interaction checks.


## M027 — sampled track structure guard (2027-01-01)
- `sample_track` now rejects malformed track containers, missing/empty key lists, malformed key objects, duplicate or unordered frame indices, boolean/non-integer/negative key frames, and non-finite values before interpolation.
- Added malformed-key regression cases. Exact-head CI is pending; no local Python execution or browser visual QA is claimed.
- Resume from this branch and inspect the exact-head Actions result before adding playback.

- CI follow-up: the first M027 run exposed that renderer callers pass normalized track metadata alongside `keys`; the guard was narrowed to require a dictionary containing `keys` while retaining metadata. Fix commit: `804a661a4d7cb3dcac9245097bb6476d8e941ab0`. Exact-commit push run 53074109477 was queued at last check; final result must be checked before proceeding.


## M028 — bounded browser timeline playback controls (2027-01-01)
- Added Play, Pause and Stop controls in a separate editor/playback.js file; the playback loop advances the existing frame scrubber and therefore reuses the current interpolated scene preview.
- Playback is capped by the existing timeline frame range and uses requestAnimationFrame; playback pauses when the editor tab becomes hidden.
- Added a static contract regression for control wiring and visibility cleanup.
- This is browser-side preview playback only. It does not claim Python-engine execution or a live Python/browser bridge; the UI reports that limitation.
- Exact-head CI is pending. Browser visual QA has not been performed.
- Resume: inspect exact-head Python scene/preview CI; then add browser interaction QA and design the bounded Python request/response bridge.


## M029 — direct sample-frame budget guard (2027-01-01)
- `sample_track` now rejects direct sample requests outside the supported 0..1,000,000 frame range and rejects malformed keyframe data above the same cap, even when called outside `validate_timeline`.
- Added regressions for negative/oversized sample frames and oversized keyframe positions.
- Exact branch HEAD: `3bdb86dc08cb9b0765a42e5e17e1b4542ab27849`.
- Exact-head GitHub Actions run [53087077957](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53087077957) succeeded; Python scene/preview test job passed. No browser visual QA, live Python bridge, Blender run, APK build or video export is claimed.
- Resume: inspect browser interaction/visual QA and design the bounded UI-to-Python request/response bridge; keep Python internal and declarative.


## M031 — reconcile legacy regression contracts (2027-01-01)
- Exact-head review of M030 run 53093349788 found two stale tests: the timeline test still expected negative sample frames to clamp, while `sample_track` now intentionally rejects out-of-budget requests; the canvas test prohibited all external script tags even though the editor loads its own fixed local `playback.js` module.
- Updated `tests/test_timeline_model.py` to assert fail-closed rejection for a negative frame while retaining upper-endpoint clamping coverage.
- Updated `tests/test_canvas_contract.py` to permit only the fixed local playback module and continue rejecting dynamic script construction/source assignment, `eval`, `Function`, and `innerHTML`.
- Test commits: `82ac584716e94a8e34bc3042d1e7dfbac08bf2ab`, `c9db53675eaa4c615cf1c687427406f55815630f`.
- Exact-head CI is pending; no local test execution is claimed.
- Resume: inspect all workflow results on the final branch SHA and fix any remaining failure before bridge work. No browser visual QA or live Python/browser bridge is claimed.


## M032 — Android CI scaffold preflight (2027-01-01)
- M031 Python scene/preview CI passed on exact M031 head `a07cf16d13bbb87a19d50bff69537f2518ba0594`: run 53099394629. The separate scene-model workflow also passed on the same SHA: run 53099394664.
- Android CI on the same SHA failed because `engine/native` does not exist; Gradle and APK steps were skipped after that failure.
- Updated `.github/workflows/android-ci.yml` to detect the Android Gradle and native CMake project files before toolchain setup. Build/test steps now run only for scaffolds that actually exist; absence is reported as skipped rather than a false build pass.
- Workflow commit: `0d0eb1112147c9af4f0fe361a094f466cae1582e`.
- Exact workflow validation pending. No APK, native build, or Android unit test is claimed.


## M033 — bounded declarative preview request protocol (2027-01-01)
- Added `tools/preview_protocol.py` and `tests/test_preview_protocol.py`.
- Requests must contain exactly version, scene, timeline and frame; scene/timeline are validated by the existing Python validators; invalid, boolean, negative, oversized and beyond-duration frames are rejected.
- Protocol source SHA: `f5bd44a38706ada5395541e58da36d307756a4ae`; regression test SHA: `422e61ebbedaf7700ffebbb7903d2a9d6f32c1f3`; handoff SHA: `1f7834a6fc3484d20e125840c0752651ae8d92bd`.
- Exact-head push CI was not returned at the last lookup. No local Python execution, live transport, browser visual QA or export is claimed.
- Resume: inspect Python scene-model and scene/preview CI on the final branch SHA; fix failures before adding transport.


## M034 — deterministic preview dispatch (2027-01-01)
- Added `tools/preview_dispatch.py`: validates a versioned preview request through the existing protocol, evaluates the selected frame with the deterministic Python evaluator, and returns a versioned scene snapshot envelope.
- Added `tests/test_preview_dispatch.py` for interpolated frame output, rejection of unknown script fields, and request immutability.
- Implementation commit: `23d14dd83a7134a9f12119528f9f96c2661adfe7`; regression commit: `72a2d107ae7ca96a8acd671f45e6ec413161656a`.
- Handoff: `docs/handoff-m034-deterministic-preview-dispatch-20270101.md` (commit `1978616f7802c9eab8f70ff6edffadd77503d528`).
- Exact-head Python scene-model/preview workflow passed on `1978616f7802c9eab8f70ff6edffadd77503d528` (run 53117190741). No browser visual QA or live Python transport is claimed.
- Next: implement a bounded local host transport with origin/session/size checks; do not expose arbitrary code execution.


## M035 — bounded preview response encoding (2027-01-01)
- Added deterministic JSON encoding for dispatcher envelopes with a 2,000,000-byte hard cap, exact envelope keys, finite JSON enforcement and frame bounds.
- Added focused tests. Test execution is pending on exact PR head; no live transport or browser integration is claimed.
- Handoff: `docs/handoff-m035-bounded-preview-envelope-20270101.md`.


## M036 — preview transport CI coverage (2027-01-01)
- Added `tests.test_preview_transport` to `.github/workflows/python-scene-tests.yml`; M035 transport tests are now part of the existing Python scene/preview test command.
- Workflow update: `c0493bbad0a10e72575d021243b5b6ee79eb1ba6`.
- Handoff: `docs/handoff-m036-preview-transport-ci.md`.
- Verify exact-head CI before treating M035 transport tests as accepted. No browser visual QA or live Python/browser bridge is claimed.


## M037 — strict bounded preview response decoding (2027-01-01)
- Added decode_preview_response for transport-provided bytes: strict UTF-8, byte budget, duplicate-key rejection, non-finite JSON rejection, exact envelope keys, version/frame scalar bounds and scene-object validation.
- Added regressions for round-trip, non-bytes, invalid UTF-8, oversize, duplicate keys, NaN, booleans, wrong version and non-object scene payloads.
- The decoder is a pure boundary function; it opens no sockets and executes no imported code. Exact-head CI is pending; no browser transport or visual QA is claimed.


## M037 verification update — 2027-01-01
- Local isolated harness run using exact source and test contents fetched from this branch passed all 9 `test_preview_transport` tests, including invalid UTF-8, duplicate JSON keys, NaN, type and byte-budget rejection. The harness was not a Git checkout and this is not GitHub Actions evidence.
- Decoder source commit: 5dea9844c94e5c8b2cf30177555d954fcab813b2; follow-up duplicate-check cleanup: 6fbd78ee833d15a52a4e56ab0b88e684a158ec56.
- Final test fixture commit: 2dda6f2f3e67041b6b5b37e450aee57b916c431f.
- Exact branch-head GitHub Actions run 53137347921 passed on `f610894583263b274b96e866109af56673428ef4`; the job ran all five configured test modules and reported 42 tests, OK. The PR merge-ref run 53137352814 also passed. This verifies Python CI only, not browser visual QA or live host transport.


## M038 — strict bounded declarative preview request decoding (2027-01-01)
- Added `decode_preview_request` to parse only strict UTF-8 JSON bytes under a 2,000,000-byte global cap and caller-supplied budget.
- Duplicate JSON object keys, NaN/Infinity, invalid UTF-8, non-bytes, oversized payloads and malformed request envelopes are rejected before dispatch.
- Parsed requests pass through the existing scene/timeline validator. Protocol version validation now requires an actual integer, rejecting JSON boolean `true` (which otherwise compares equal to Python integer 1).
- Added request regressions for valid normalization, malformed payloads, duplicate keys, non-finite values, unknown fields, boolean/wrong versions and budget limits.
- Local isolated harness using the fetched source/test content passed 14/14 `test_preview_transport` tests. This was not a full checkout.
- Exact code/test branch SHA `526df7760b455765f0dae74c34dd440cf5b938af` passed GitHub Actions run [53139421116](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53139421116); the Python scene/preview job completed successfully.
- This is parser/validator coverage only. No local host transport, origin/session enforcement, browser visual QA, live Python bridge, playback integration or export is claimed.
- PR [#34](https://github.com/clawahmed-web/Vagabond-Studio/pull/34) is open as a draft and unmerged.
- Resume: design and implement a separately bounded local host transport only after its origin/session model is explicit; keep sockets and browser integration out of the pure decoder.


## M039 — loopback preview request metadata policy (2027-01-01)
- Added `tools/preview_request_policy.py`, a pure policy function for a future local preview host. It requires POST, an exact configured loopback HTTP(S) Origin, an ASCII session token of at least 32 characters compared with `hmac.compare_digest`, and a bounded integer content length.
- Rejects non-loopback/malformed origins, Origin mismatch, missing or incorrect session, unexpected metadata fields, invalid methods and invalid byte budgets.
- Added `tests/test_preview_request_policy.py` with IPv4/IPv6 loopback, origin mismatch, token, method, metadata-shape and byte-budget regressions.
- The policy opens no sockets and is not yet wired to an HTTP server or browser client. It is not a claim of live transport security until integrated and tested at the host boundary.
- Exact PR-head GitHub Actions run [53139878769](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53139878769) passed on `620065d9ca74bbce2d1895e94cf1cf39e4226fdc`; the Python scene/preview test job completed successfully.
- PR [#35](https://github.com/clawahmed-web/Vagabond-Studio/pull/35) is open and unmerged.
- Resume: integrate the policy only in a separately reviewed loopback host, with an independently generated session token and explicit lifecycle/port-binding rules. Do not expose arbitrary code execution or claim browser integration without browser tests.


## M040 — URL-safe preview session token alphabet (2027-01-01)
- Tightened the pure request-metadata policy so both configured and presented session tokens must be 32–256 characters from the URL-safe ASCII alphabet `A-Z a-z 0-9 _ -`.
- Token comparison remains constant-time after shape validation. Whitespace, punctuation, non-ASCII and out-of-range tokens are rejected.
- Policy commit: `088a70f8ed40cc21d2b4418b3fc4b34f8c4eed78`; tests: `ba767e76a6d36994b696e8f02c97e9b42ebf8c63`.
- Handoff: `docs/handoff-m040-session-token-alphabet-20270101.md`.
- Exact-head Python scene/preview CI passed on final docs-updated HEAD `e39950e6e558205682319010962976ac06941f6e` in run `53140645185`; code/test SHA `ba767e76a6d36994b696e8f02c97e9b42ebf8c63` passed run `53140627384`.
- No sockets, HTTP server, browser bridge, live transport or browser visual QA is claimed.


## M041 — cryptographic preview session token factory (2027-01-01)
- Added `generate_preview_session_token()`, backed by Python's `secrets.token_urlsafe(32)` OS cryptographic random source.
- Added tests for uniqueness across two generated values, URL-safe alphabet, accepted length and successful validation by the M039/M040 policy.
- Implementation commit: `8a9ff8e8cadab68436bd2125806883df0f3b8dc8`; test commit: `002e4c7864a5dd369f9b86517fd8f4163b55dbe2`.
- Exact-head Python CI pending. No server, socket binding, HTTP lifecycle or browser integration is added.

## M043 — reject incomplete preview request bodies (CI pending)
- Added a loopback regression that sends fewer bytes than the advertised Content-Length and half-closes the client write side.
- Requires a prompt HTTP 400 response rather than partial dispatch or a hang.
- Test commit: `571081470191bbe0b66b7f5da77725f6d3b21846`; handoff: `docs/handoff-m043-incomplete-preview-body-20270101.md`.
- Exact-head Python CI pending; no browser or public-network integration claimed.
- Verification: first run [53146731180](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146731180) exposed a malformed raw-HTTP test fixture (literal backslash sequences instead of CRLF), not a server defect. Fixed in `5cb29a5d1bfba1b1910a5a35d2c62b34ad48594e`. Retry [53146770584](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146770584) passed; all 53 tests passed.


## M049 — reject HTTP Expect headers before preview uploads (2027-01-01)
- The loopback preview server now rejects `Expect: 100-continue` with HTTP 417 in the protocol handshake, before inviting request-body transmission. Other Expect header values are rejected by the POST handler with the same status.
- Added raw-socket regressions that require 417 and assert that no interim HTTP 100 response is sent.
- Source commit: `7715f7b2deaaecd43eec88cebaa358f581902ead`; test commit: `73317aac1836ac9c72035b81a8baa0e345a92179`; CRLF fixture correction: `1b50e855995ff8d27fd2ee6fee5af487233b09cd`.
- Handoff: `docs/handoff-m049-reject-expect-continue-20270101.md`.
- Exact-head CI [53152738753](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53152738753) passed on `1b50e855995ff8d27fd2ee6fee5af487233b09cd`; all 59 Python scene/preview tests passed.
- This verifies loopback HTTP/Python tests only. No browser visual QA, public-network integration, Android packaging or physical-device validation is claimed.
- PR [#47](https://github.com/clawahmed-web/Vagabond-Studio/pull/47) is open, draft and unmerged, stacked on M048 PR #46.


## M050 — bound preview HTTP header reads (2027-01-01)
- Applied a five-second socket timeout immediately after accept, before HTTP request-line/header parsing. The previous timeout was set only inside `do_POST`, after headers had already been consumed.
- Added a raw-socket regression for an incomplete header block; the client must be disconnected within the bounded timeout and must not receive an HTTP response.
- Source commit: `bdc888557c446ff5dad6877380d98c0dd4e92f5e`; test/fixture commits: `d4865c40fdff34c0fd8263ef9b0f150f7c944e7b`, `51f0e4f7ea4f15831804da814e3b5f0cd3bdb943`, `b74f62442ee036645d2ea0a79affd5fafcfdbd40`.
- Handoff: `docs/handoff-m050-bound-preview-header-read-20270101.md` (commit `f0a1e22c7e25b57a24d4933f2c6f92dc8741cc0b`).
- Exact-head Python scene/preview push CI [run 53155080712](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53155080712) passed on docs-updated branch HEAD `a3c1a2204eaab47e5d5b2858206471771c2976f0` (including code/test commit `1ec344566968f662cdb96ab14b4f30e925dee4da`); the complete Python scene/preview test job passed. Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation is claimed.


## M051 — reject oversized preview HTTP request lines (2027-01-01)
- Added a raw-socket regression sending a request line beyond the HTTP parser limit and requiring HTTP 414 before route dispatch.
- No production code change; the standard-library parser already enforces the limit. M051 locks that behavior into the preview host's test suite.
- Test commit: `f76039fb7f8e5ae148b098caa84dd3355ddb8ef1`; CRLF fixture correction: `1ec344566968f662cdb96ab14b4f30e925dee4da`.
- Handoff: `docs/handoff-m051-reject-oversized-request-line-20270101.md` (commit `bb606f7c06107cc2591d98ec79b270bf08964b90`).
- Exact-head Python scene/preview CI pending. Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation.


## M052 — reject excessive preview HTTP header counts (2027-01-01)
- Added a raw-socket regression sending 101 HTTP request headers and requiring HTTP 431 before route dispatch.
- No production code change; Python's standard-library HTTP parser already enforces the header-count limit. This locks that parser boundary into the preview-host regression suite.
- Test commit: `82e50d8bf00393a539ed89106fe500a647dcb867`; CRLF fixture correction: `9d1cfacf4204227549182c334a3c40bc1ea292e6`.
- Handoff: `docs/handoff-m052-reject-excessive-preview-headers-20270101.md` (commit `8fbc183bf139b9ec9f2207a147d3e75541d8ae76`).
- Exact-head Python scene/preview push CI [run 53160041947](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53160041947) passed on `eac4829df1471f4cb5690280152bd8b64734f82d`; the Python scene/preview test job passed.
- Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation is claimed.


## M053 — reject oversized preview HTTP header lines (2027-01-01)
- Added a raw-socket regression sending a single HTTP header line larger than Python's standard-library parser limit; require HTTP 431 before route dispatch.
- No production code change; the parser already enforces this line-size bound.
- Test commit: `bbef82612d8f8465d7704238a855c38479a79687`.
- Handoff: `docs/handoff-m053-reject-oversized-preview-header-line-20270101.md` (commit `18eadc38c73480715693edb25e0f8ac586afd135`).
- Python scene/preview push CI [run 53160942760](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53160942760) passed on test commit `bbef82612d8f8465d7704238a855c38479a79687`; all 63 Python scene/preview tests passed.
- Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation claimed.


## M054 — built-in declarative shape presets (2027-01-01)
- Added a Python preset library for rectangle, circle, line and text objects, with per-type allowlisted overrides.
- Preset creation and scene insertion pass through the existing strict scene validator; script fields and arbitrary imported code are rejected.
- Added eight unit tests, including non-string override-key rejection. Updated the Python workflow to execute the scene, timeline and shape-library suites explicitly; the initial M054 CI success preceded that workflow correction, so the corrected exact-head run is required.
- No browser UI, live Python bridge, playback, Blender run, APK or video export is claimed.
- Handoff: `docs/handoff-m054-no-code-shape-presets-20270101.md`.


## M054 CI follow-up
- The first M054 green run did not invoke the new shape-library test module. The workflow now explicitly includes `tests.test_scene_model`, `tests.test_timeline_model` and `tests.test_shape_library`.
- This status-only follow-up requests a fresh exact-head run; do not treat the earlier green run as validation of M054 tests.


## M054 verification reconciliation
- Implementation: `d6bb14c3be3c2aef3997393ce5be8d831ba254e2`; follow-up code + workflow: `102e57182b3fe9ed1c452a3d82011be492204340`; current docs head before this note: `46bdbd06ff40930d94d687ad816f6c012b0806fd`.
- CI run [53164089283](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53164089283) passed on the earlier commit but did not invoke the new shape-library suite. The corrected workflow includes it; a fresh exact-head run is still pending. Do not mark M054 tests verified yet.


## M054 — built-in declarative shape presets (exact-head CI verified)
- Added rectangle, circle, line and text presets with allowlisted per-type overrides and immutable insertion through the existing scene validator.
- Exact-head CI [run 53164525120](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53164525120) passed on `8603a2769f230ae4480aa568c428f4545b2b5393`; the workflow ran the eight shape-library tests plus the scene, timeline and preview suites.
- No browser visual QA or live Python/browser bridge is claimed.
- Resume: connect the visible shape palette to the validated preset API, then add selected-object/property-inspector state without mutating source scene data.


## M055 — visible shape palette parity (candidate; exact-head CI pending)
- Added stable preset identifiers and accessible names to the four visible shape-palette buttons.
- Added a regression asserting exact parity between browser palette identities and the Python preset catalog.
- Exact-head Python CI pending. No live Python/browser bridge or visual QA is claimed.
- See `docs/handoff-m055-shape-palette-parity-20270101.md`. Resume with M056 selected-object/property-inspector parity.


## M057 — browser editor interaction smoke (2027-01-02)
- Added a Playwright browser smoke for the current visual editor: load editor, add a rectangle, edit a property, add a keyframe, scrub timeline, and start/stop playback.
- Initial browser runs failed during Chromium installation because Playwright 1.50.1 did not support the hosted Ubuntu 26.04 image. The workflow was pinned to `ubuntu-24.04`.
- Browser PR run [53212518705](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212518705) passed, including Chromium installation, editor serving and the interaction smoke.
- Python PR run [53212518660](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53212518660) passed the declarative scene and SVG preview tests.
- Browser and Python results are separate evidence. No live Python/browser bridge, Blender execution, export package, Android APK or physical-device validation is claimed.
- Handoff: `docs/handoff-m057-playwright-runner-fix-20270102.md`.

## M058 — product roadmap alignment (2027-01-02)
- Reworked `docs/ROADMAP.md` to align implementation sequencing with the established visual-first, no-code product contract.
- The roadmap now starts with the platform-neutral declarative scene/timeline contract, browser visual authoring, project persistence and templates, then Python-backed preview/export, Android delivery and optional native graphics.
- Android remains a delivery target; Python remains an internal engine. This documentation change does not claim live integration.
- Handoff: `docs/handoff-m058-product-roadmap-alignment-20270102.md`.
- Roadmap commit: `1f587ba23b7e157d6f5fbf839293a3336ff3f143`.


## M060 — browser timeline stop regression (2027-01-02)
- Added a browser smoke assertion that Stop returns the timeline playhead to frame 0 and reports the stopped state.
- Test implementation SHA: `0f93f6de39771bb5c23a9996df6d373729ad3e3f`.
- Handoff commit: `d209f30a8a629b001b6111b20ad8a339e359bd66`.
- PR #56 is open as Draft. Browser CI for the test SHA was in progress; documentation HEAD runs were queued. Do not mark M060 accepted until exact-head browser CI passes.
- Python bridge, Blender, image/video export and Android build remain unverified.


## M061 — preview bridge integration boundary audit (2027-01-02)
- Rechecked the M060 PR #56 head `45ed8714fd767b4b4a80a0f89de8f6cfcd9cf4c2` (the earlier `ec3f3fdb0d20750073b1ab28de61b4d4b6215b66` is its parent).
- Exact PR-head Python scene/preview run [53264373313](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53264373313) passed; exact PR-head browser editor smoke [53264373259](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53264373259) passed, including Chromium install, editor serving and browser interaction smoke.
- The successful browser test proves shape creation, inspector edit, keyframe authoring, pause and stop. It does not prove a live Python/browser bridge.
- Audit finding: `tools/preview_server.py` is POST-only and emits no CORS headers; the browser smoke serves `editor/index.html` on a separate origin. A browser client cannot read the preview response across those origins. The session token also has no trusted editor bootstrap yet.
- No product code was changed in M061. A safe same-origin/bootstrap design and real browser-to-Python integration test are required before implementing the client. Do not enable broad CORS or weaken token/Origin validation.
- Handoff: `docs/handoff-m061-preview-bridge-boundary-20270102.md`.
- No Blender, image/video export, Android APK or physical-device validation is claimed.
