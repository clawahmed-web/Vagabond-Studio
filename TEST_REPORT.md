# Test Report

## Latest verified CI — M008

- Commit: `4e8217761180aa55efca8b891e3799f8393ace1f`.
- Workflow: [Android CI #285](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51372646674).
- Result: **Passed**.
- Native CMake build: passed.
- Native CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- Debug APK artifact upload: passed.
- Artifact name: `vagabond-studio-debug-apk`.
- Artifact archive size: 16,397,124 bytes.
- Artifact archive digest: `sha256:a3dffae5a0d7e432a9f2ef91259ad4a6e0ae30a08647d548f8027d4fafa25a7f`.
- The size and digest refer to the GitHub Actions ZIP artifact, not the extracted APK.
- Artifact is a debug build, not a signed release APK.

## M008 coverage

- Render-target sizing tests cover requested scale, aspect ratio, GL maximum texture size, invalid dimensions/scale and full-scale behavior.
- Frame-pacing tests cover 30 FPS on 60 Hz, 45 FPS on 60 Hz, 60 FPS on 60 Hz, higher-refresh scheduling, duplicate timestamps and reset.
- CI validates compilation and unit behavior; it does not validate real display timing or GPU presentation on physical devices.

## Earlier milestone evidence

- Android CI #282 passed M007 on `b1ba35b2701e94bc70fcd0711341985803c92e08`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365).
- Android CI #278 passed M004/M005/M006: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51366381542).
- Android CI #249 passed the earlier Android/native baseline: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976).

## Not covered / not claimed

- Physical-device visual correctness, framebuffer orientation and blend-mode behavior.
- Sustained FPS, input latency, touch responsiveness, battery use, memory pressure or thermal throttling.
- Dynamic display-mode changes on vendor-specific Android devices.
- EGL context loss/recreation on physical GPU drivers.
- Vulkan initialization or rendering.
- Runtime installation/execution across all configured ABIs.
- Release signing, update installation or distribution readiness.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.
