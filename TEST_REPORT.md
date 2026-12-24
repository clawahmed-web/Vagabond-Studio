# Test Report

## Latest attempted CI — native capability adapter

- Commit: `ab56e059d9d5fc53ee9e7d5e5b369a64edd8aa40`.
- Workflow: [Android CI #299](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51519213398).
- Native CMake/CTest: passed.
- Kotlin compilation/unit tests: failed at compile time. `VulkanSurfaceCapabilities` was public while its constructor exposed internal `VulkanSwapchainPolicy` types.
- APK assembly and artifact upload were skipped.
- Corrected by making the capability data class internal; the correction is awaiting CI.

## Latest fully verified CI — expanded M010 policy tests

- Commit: `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`.
- Workflow: [Android CI #298](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840).
- Result: **Passed** — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact: `vagabond-studio-debug-apk`, 16,434,491 bytes; SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2` (ZIP archive, not extracted APK).
- Verified expanded policy tests include exact format/color-space pair selection, min=max image count and unsupported present modes.
- This CI ran before the native capability adapter follow-up and does not verify that new code.

## Physical-device and release validation

- No physical-device Vulkan presentation or rendering test has been performed.
- No sustained FPS, input latency, battery, memory-pressure or thermal validation is claimed.
- No signed release APK exists; CI artifacts are debug APK archives.
- HONOR 400 Pro remains an unconfirmed test device.
