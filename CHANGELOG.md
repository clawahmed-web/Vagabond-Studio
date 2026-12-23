# Changelog

## 2026-12-24 — M009 verification closed; M010 planning foundation

- Android CI #294 passed on `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload.
- The run verifies the M009 regression tests for missing graphics queue, missing swapchain extension, unsupported surface and detach invalidation.
- Artifact `vagabond-studio-debug-apk`: 16,431,613 bytes; SHA-256 `35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610` (GitHub Actions ZIP archive, not the extracted APK).
- Corrected the project status and Vulkan readiness documents to identify CI #294 as the latest verified head and to mark Android Surface diagnostics complete.
- Began M010 with a deterministic, hardware-independent swapchain policy planner and unit tests. This is planning logic only: no VkDevice, swapchain, presentation or Vulkan renderer is implemented.


## 2026-12-23 — M009 Android Surface diagnostics verified

- Added a separate diagnostic Android SurfaceView and native `VkSurfaceKHR` probe with per-queue graphics/presentation checks, surface capabilities, formats and present modes.
- Hardened physical-device selection for hybrid-GPU configurations and serialized native probing against Surface destruction.
- Added lifecycle regression coverage for stale probe results, surface recreation and detach.
- Android CI #293 passed native CMake/CTest, Kotlin tests, Android debug APK assembly and artifact upload on `8b0cb2796a1be69a904af1a2677dfc20d929690e`.
- Artifact ZIP: 16,431,615 bytes; SHA-256 `7593e1dd2281070fa2afb730399ab6d685aefb5349fee5ac4d9413372f92def5`.
- Vulkan remains diagnostic-only; no swapchain or renderer is implemented and no physical-device compatibility is claimed.

## 2026-12-23 — M009 Vulkan inventory verified

- CI #288 passed native CMake/CTest, Kotlin unit tests, Android NDK/Gradle debug APK assembly and artifact upload on `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`.
- Added diagnostic-only native Vulkan loader/device inventory and Kotlin parsing tests.
- Updated project status, roadmap, next task, Vulkan readiness and README to distinguish device inventory from Android presentation support.
- Corrected the graphics-quality UI label: particle/render-scale budgets are enforced; FPS is a scheduling target, not a guaranteed sustained rate.
- Vulkan remains non-selectable; GLES2 remains the only active renderer.
