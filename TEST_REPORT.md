# Test Report

## Latest verified CI — M010 swapchain policy hardening

- Commit: `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`.
- Workflow: [Android CI #297](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51473196878).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact: `vagabond-studio-debug-apk`, 16,434,489 bytes; SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1` (ZIP archive, not extracted APK).
- Verified regression cases include fixed surface extent selection, rejection of out-of-range fixed extent and image-count increment overflow.
- This validates deterministic code and Android packaging only; no Vulkan swapchain is created and no physical-device rendering is tested.

## Previous verified CI — M010 policy correction

- Commit: `507141ffabd2ed69c982f35c372caa0f30d787ea`.
- Workflow: [Android CI #296](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51467106260).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload.
- Artifact: `vagabond-studio-debug-apk`, 16,434,058 bytes; SHA-256 `c65fea2d803180388870291d9f8e8ca411029de57f1f16d2e0e4fec97513c145` (ZIP archive, not extracted APK).
- This verifies the corrected MAILBOX-only test and produces a debug artifact, not a signed release APK.

## Earlier attempted CI — M010 planner (failed; correction committed separately)

- Commit tested: `0d932b96acaf2d5f3c1d2d840d228d518692f031`.
- Workflow: [Android CI #295](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51466050026).
- Native CMake build and CTest: passed.
- Kotlin compilation: passed; unit tests: 107 completed, 1 failed.
- Failing assertion incorrectly expected MAILBOX-only support to be rejected. The policy's MAILBOX selection is valid; the assertion was corrected and CI #296 passed.
- APK assembly and artifact upload were skipped after the unit-test failure.

## M009 verification

- Android CI #294 passed on `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`: native CMake/CTest, Kotlin tests, debug APK assembly and artifact upload.
- Artifact ZIP: 16,431,613 bytes; SHA-256 `35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610`.
- The Android Surface diagnostic creates a temporary VkSurfaceKHR, checks graphics and presentation queue availability, and queries surface capabilities, formats and present modes. It does not create a swapchain or render frames.

## M008 coverage

- Render-target sizing tests cover requested scale, aspect ratio, GL maximum texture size, invalid dimensions/scale and full-scale behavior.
- Frame-pacing tests cover 30 FPS on 60 Hz, 45 FPS on 60 Hz, 60 FPS on 60 Hz, higher-refresh scheduling, duplicate timestamps and phase reset on refresh-rate/target-FPS changes.
- CI validates compilation and unit behavior; it does not validate real display timing or GPU presentation on physical devices.

## Not covered / not claimed

- Physical-device visual correctness, framebuffer orientation and blend-mode behavior.
- Sustained FPS, input latency, touch responsiveness, battery use, memory pressure or thermal throttling.
- Dynamic display-mode changes on vendor-specific Android devices.
- EGL context loss/recreation on physical GPU drivers.
- Physical-device Vulkan Android-surface presentation or Vulkan rendering (CI validates build and deterministic logic only).
- Runtime installation/execution across all configured ABIs.
- Release signing, update installation or distribution readiness.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.
