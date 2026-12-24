# Changelog

## 2026-12-24 — M010 native adapter visibility correction

- CI #300 passed native CMake/CTest but Kotlin compilation failed because the public `VulkanDiagnosticSurfaceView` constructor exposed the now-internal `VulkanSurfaceCapabilities` callback type.
- Made the diagnostic view internal as well, keeping the capability model and its consumer inside the Android app module.
- The correction awaits a new CI run; no build/test pass is claimed.

## 2026-12-24 — M010 native surface capability adapter submitted

- Added 19-field JNI surface diagnostic snapshot for current extent, min/max image extents, supported image usage and composite-alpha flags.
- Encoded Vulkan's `UINT32_MAX` variable-extent sentinel as -1, distinct from a fixed extent.
- Added Kotlin parsing validation and a native-capability-to-policy adapter with tests for fixed/variable extent and unsupported usage requirements.
- CI verification is pending; no native swapchain or renderer is claimed.

## 2026-12-24 — M010 policy edge coverage verified

- Android CI #298 passed on `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Artifact `vagabond-studio-debug-apk`: 16,434,491-byte ZIP; SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2`.
- Added exact format/color-space pair, min=max image count and unsupported present-mode regression cases.

## 2026-12-24 — M010 swapchain policy hardening verified

- Android CI #297 passed on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- Fixed `currentExtent` modeling and image-count overflow guards.

## 2026-12-24 — M010 swapchain planner hardening

- CI #296 passed on `507141ffabd2ed69c982f35c372caa0f30d787ea`.
- Modeled fixed Vulkan `currentExtent` separately from app-selected/clamped extents and guarded image-count increment overflow.

## 2026-12-24 — M010 swapchain policy tests; CI failure diagnosed

- CI #295 built native C++ and passed CTest, but Kotlin unit tests failed one incorrect MAILBOX-only expectation.
- Corrected the test; CI #296 subsequently passed.
