# Changelog

## 2026-12-24 — M010 swapchain policy hardening verified

- Android CI #297 passed on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact `vagabond-studio-debug-apk`: 16,434,489-byte ZIP, SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1`.
- Verified fixed `currentExtent` modeling and image-count overflow guards.
- The planner remains pure Kotlin and disconnected from live Vulkan; no swapchain or renderer exists.

## 2026-12-24 — M010 swapchain planner hardening

- CI #296 passed on `507141ffabd2ed69c982f35c372caa0f30d787ea`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Debug artifact: 16,434,058-byte ZIP, SHA-256 `c65fea2d803180388870291d9f8e8ca411029de57f1f16d2e0e4fec97513c145`.
- Modeled fixed Vulkan `currentExtent` separately from app-selected/clamped extents and guarded image-count increment overflow.

## 2026-12-24 — M010 swapchain policy tests; CI failure diagnosed

- CI #295 built native C++ and passed CTest, but Kotlin unit tests failed one incorrect MAILBOX-only expectation.
- Corrected the test to accept MAILBOX-only support while retaining rejection coverage for missing required image-usage flags.
- APK assembly and artifact upload were skipped on the failed run; CI #296 subsequently passed.

## 2026-12-24 — M009 verification closed; M010 planning foundation

- Android CI #294 passed on `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`.
- Added a deterministic, hardware-independent swapchain policy planner and unit tests. This is planning logic only; no VkDevice, swapchain, presentation or Vulkan renderer is implemented.

## 2026-12-23 — M009 Android Surface diagnostics verified

- Added a separate diagnostic Android SurfaceView and native `VkSurfaceKHR` probe with per-queue graphics/presentation checks and surface capability/format/present-mode queries.
- Hardened physical-device selection and serialized native probing against Surface destruction.
- Android CI #293 passed native CMake/CTest, Kotlin tests, Android debug APK assembly and artifact upload.

## 2026-12-23 — M009 Vulkan inventory verified

- CI #288 passed native CMake/CTest, Kotlin unit tests, Android NDK/Gradle debug APK assembly and artifact upload.
- Added diagnostic-only native Vulkan loader/device inventory and Kotlin parsing tests.
- Vulkan remains non-selectable; GLES2 remains the only active renderer.
