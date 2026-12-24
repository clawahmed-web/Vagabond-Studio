# Test Report

## Latest verified CI — M010 test correction

- Commit: `507141ffabd2ed69c982f35c372caa0f30d787ea`.
- Workflow: [Android CI #296](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51467106260).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload.
- Artifact: `vagabond-studio-debug-apk`, 16,434,058 bytes; SHA-256 `c65fea2d803180388870291d9f8e8ca411029de57f1f16d2e0e4fec97513c145` (ZIP archive, not extracted APK).
- This verifies the corrected MAILBOX-only test and produces a debug artifact, not a signed release APK.


## Latest attempted CI — M010 planner (failed; correction committed separately)

- Commit tested: `0d932b96acaf2d5f3c1d2d840d228d518692f031`.
- Workflow: [Android CI #295](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51466050026).
- Native CMake build and CTest: passed.
- Kotlin compilation: passed; unit tests: 107 completed, 1 failed.
- Failing assertion: `VulkanSwapchainPolicyTest.rejectsMissingRequiredUsageOrFifoPresentMode`, which incorrectly expected MAILBOX-only support to be rejected. The planner's MAILBOX selection is valid; the test is corrected in the next commit.
- APK assembly and artifact upload: skipped after the unit-test failure.
- This run is not a passing verification. Latest passing baseline remains CI #294 below.


## Latest verified CI — M009 regression coverage

- Commit: `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`.
- Workflow: [Android CI #294](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51448476148).
- Result: **Passed**.
- Native CMake build and CTest: passed.
- Kotlin unit tests: passed, including missing graphics queue, missing swapchain extension, unsupported surface and detach invalidation regressions.
- Android debug APK assembly and artifact upload: passed.
- Artifact name: `vagabond-studio-debug-apk`.
- Artifact archive size: 16,431,613 bytes.
- Artifact archive digest: `sha256:35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610`.
- Size and digest refer to the GitHub Actions ZIP artifact, not the extracted APK.
- Artifact is a debug build, not a signed release APK.

## Previous verified CI — M009 Android surface diagnostics

- Commit: `8b0cb2796a1be69a904af1a2677dfc20d929690e`.
- Workflow: [Android CI #293](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51441480338).
- Result: **Passed**.
- Native CMake build: passed.
- Native CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- Debug APK artifact upload: passed.
- Artifact name: `vagabond-studio-debug-apk`.
- Artifact archive size: 16,431,615 bytes.
- Artifact archive digest: `sha256:7593e1dd2281070fa2afb730399ab6d685aefb5349fee5ac4d9413372f92def5`.
- Size and digest refer to the GitHub Actions ZIP artifact, not the extracted APK.
- Artifact is a debug build, not a signed release APK.

## M009 coverage

- CI #291 passed the initial Android Surface probe; CI #293 passed physical-device selection and Surface lifecycle hardening.
- CI #293 covered valid/invalid surface candidates, missing presentation support, malformed snapshots, stale generations and destruction/recreation. CI #294 adds and verifies explicit missing-graphics, missing-swapchain, unsupported-surface and detach-invalidation regressions.

- Kotlin snapshot parsing tests cover a valid candidate, absent loader, failed instance creation, missing graphics queue, missing swapchain extension, missing Android surface extension and malformed snapshots.
- Native Android build/link and Gradle APK assembly passed in CI #288.
- The probe creates a temporary Android VkSurfaceKHR, checks graphics and presentation queue availability, and queries surface capabilities, formats and present modes. It does not create a swapchain or render frames.
- Vulkan remains non-selectable; GLES2 is the only active renderer.

## M008 coverage

- Render-target sizing tests cover requested scale, aspect ratio, GL maximum texture size, invalid dimensions/scale and full-scale behavior.
- Frame-pacing tests cover 30 FPS on 60 Hz, 45 FPS on 60 Hz, 60 FPS on 60 Hz, higher-refresh scheduling, duplicate timestamps and phase reset on refresh-rate/target-FPS changes.
- CI validates compilation and unit behavior; it does not validate real display timing or GPU presentation on physical devices.

## Earlier milestone evidence

- Android CI #287 passed the prior frame-pacing hardening baseline: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51389033919).
- Android CI #285 passed M008: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51372646674).
- Android CI #282 passed M007: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365).
- Android CI #278 passed M004/M005/M006: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51366381542).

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
