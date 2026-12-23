# Test Report

## Latest verified CI — M009 native Vulkan inventory

- Commit: `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`.
- Workflow: [Android CI #288](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51396877563).
- Result: **Passed**.
- Native CMake build: passed.
- Native CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- Debug APK artifact upload: passed.
- Artifact name: `vagabond-studio-debug-apk`.
- Artifact archive size: 16,416,140 bytes.
- Artifact archive digest: `sha256:408da6ed1d0b57dbeab298bc59d55db217cb35fd533f6b3078e9a5fae1717d70`.
- Size and digest refer to the GitHub Actions ZIP artifact, not the extracted APK.
- Artifact is a debug build, not a signed release APK.

## M009 coverage

- Kotlin snapshot parsing tests cover a valid candidate, absent loader, failed instance creation, missing graphics queue, missing swapchain extension, missing Android surface extension and malformed snapshots.
- Native Android build/link and Gradle APK assembly passed in CI #288.
- The probe inventories loader/device capabilities only. It does not create VkSurfaceKHR, check presentation support, enumerate surface formats/present modes or create a swapchain.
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
- Vulkan Android-surface presentation or Vulkan rendering.
- Runtime installation/execution across all configured ABIs.
- Release signing, update installation or distribution readiness.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.
