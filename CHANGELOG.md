# Changelog

## 2026-12-23 — M009 Vulkan inventory verified

- CI #288 passed native CMake/CTest, Kotlin unit tests, Android NDK/Gradle debug APK assembly and artifact upload on `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`.
- Added diagnostic-only native Vulkan loader/device inventory and Kotlin parsing tests.
- Updated project status, roadmap, next task, Vulkan readiness and README to distinguish device inventory from Android presentation support.
- Corrected the graphics-quality UI label: particle/render-scale budgets are enforced; FPS is a scheduling target, not a guaranteed sustained rate.
- Vulkan remains non-selectable; GLES2 remains the only active renderer.
