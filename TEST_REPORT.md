# Test Report

## Latest verified CI — expanded M010 policy tests

- Commit: `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`.
- Workflow: [Android CI #298](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact: `vagabond-studio-debug-apk`, 16,434,491 bytes; SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2` (ZIP archive, not extracted APK).
- Verified expanded policy tests include exact format/color-space pair selection, min=max image count and unsupported present modes.
- This CI ran before the native capability adapter follow-up and does not verify that new code.

## Pending verification — native VkSurfaceCapabilitiesKHR adapter

- Adds currentExtent, min/max image extents, supported image usage flags and supported composite-alpha flags to a 19-value JNI snapshot.
- Encodes Vulkan's variable-extent UINT32_MAX sentinel as -1.
- Adds Kotlin parser/adapter tests for fixed/variable extent, malformed dimensions and unsupported usage requirements.
- CI result is pending; do not count this as passed until the workflow completes.

## Previous verified CI — M010 swapchain policy hardening

- Commit: `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`.
- Workflow: [Android CI #297](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51473196878).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact ZIP: 16,434,489 bytes; SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1`.

## Previous verified CI — M010 planner correction

- CI #296 passed on `507141ffabd2ed69c982f35c372caa0f30d787ea`.
- CI #295 failed one incorrect MAILBOX-only expectation after native CMake/CTest passed; corrected in the subsequent commit.

## Physical-device and release validation

- No physical-device Vulkan presentation or rendering test has been performed.
- No sustained FPS, input latency, battery, memory-pressure or thermal validation is claimed.
- No signed release APK exists; CI artifacts are debug APK archives.
- HONOR 400 Pro remains an unconfirmed test device.
