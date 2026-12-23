# Test Report

## Latest verified baseline

- Commit: 7c3894346856677c76dc738990bd1ecf256ebed8
- Workflow: [Android CI #249](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976)
- Result: Passed.
- Native CMake build and CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- APK artifact upload: passed.
- Artifact archive size: 16,372,751 bytes.
- Artifact SHA-256: d0a0be12dc7aac7d4ae19a4bd59342fbfe4149cb07519f33b0f2b72633f5fb67.

## Current milestone under test

M004 adds runtime GLES capability probing and JVM tests. No passing CI run for the M004 branch has been recorded yet. Do not treat the baseline APK as containing M004.

## Not covered by CI baseline

- Actual GPU rendering correctness on physical Android devices.
- EGL context loss/recreation across vendor drivers.
- Sustained FPS, memory, battery and thermal behavior.
- Vulkan initialization or rendering.
- Installation and runtime behavior on each configured ABI.
- Release APK signing and update installation.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.

## Additional M004/M005 tests added (not yet CI-verified)

- GLES version parsing and reported capability flags.
- Backend selection with automatic and explicit OpenGL ES preferences.
- Explicit Vulkan request fallback to the real GLES 2.0 backend.
- Missing or GLES 1.x context rejection without falsely reporting a renderer.

Latest branch head: 7dfb5098e9ab3c14fdd8a32e5b8c0ff0febaca98. CI run #263 is queued; earlier run #260 remains in progress on an older head. Do not report these new tests as passed until run #263 completes.

## M006 tests added — awaiting CI

- Graphics-tier classification across constrained, mid and higher capability combinations.
- Rolling frame-time average, bounded sample count and invalid-duration rejection.
- Quality hysteresis downshift, upshift, noisy-sample reset, emergency bypass and immediate manual override.
- Existing QualityManager tests continue to cover memory and thermal caps and frame-time recommendations.

Android framework telemetry collection itself has not been instrumented on physical devices. The unit tests cover the pure policy and rolling-window behavior, not actual thermal sensor accuracy or real-world GPU performance.

The latest branch changes include the telemetry pipeline and UI integration. No passing CI result or new APK artifact is claimed until the workflow for the latest branch head completes successfully.


## Android CI #278 — latest verified pre-M007 head

- Commit: e396706ecf082f8e089c4f85335bf02da55a5220
- Result: success.
- Native CMake/CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- Debug APK artifact upload: passed.
- Run: https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51366381542

## M007 validation status

- Implementation head: c35170215e76010eb8c1b39ff07b4191cd227d78.
- Includes live native capacity mutation, renderer-side particle bounds, profile-driven simulation cadence and regression tests.
- CI for this exact implementation is pending. Do not report M007 as passing until its run completes.
- Render-target scaling, display frame pacing and physical-device validation remain outstanding.


## M007 CI verification

- Commit: `b1ba35b2701e94bc70fcd0711341985803c92e08`.
- Android CI #282: passed — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Run: https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365

## M008 validation status

- GLES2 off-screen framebuffer scaling and blit presentation are implemented in the feature branch.
- Render target sizing tests added for aspect ratio, texture-size clamping, invalid values and full-scale behavior.
- CI for the M008 head is pending; no physical-device visual/performance validation is claimed.
- Display frame pacing remains unimplemented.


## M007 verified CI and artifact metadata

- Commit: `b1ba35b2701e94bc70fcd0711341985803c92e08`; Android CI #282 passed native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload.
- Run: https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365
- Artifact: `vagabond-studio-debug-apk`; archive size 16,392,570 bytes (ZIP archive, not raw APK size).
- SHA-256: `f1b8458b57f2f88dce2e111329f8026679bfc4646fa557e08765410e49b46c86`.

## M008 validation status

- Implemented GLES2 off-screen render-target scaling, texture composite, safe full-resolution fallback, and lifecycle-aware display-refresh frame scheduling.
- JVM tests cover scaling dimensions and frame-pacing phase behavior.
- CI for the latest M008 head is pending; no physical-device visual/performance validation is claimed.
