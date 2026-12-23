# Changelog

## 2026-12-23 — M004 started

- Added a runtime OpenGL ES capability model and GL-thread probe.
- Added tests for GL version parsing, capability flags and diagnostic formatting.
- Updated preview status to report observed renderer and selected hardware limits.
- CI verification for this milestone is pending.

## Verified baseline — 2026-12-23

- Android editor, GLES preview, native particle simulation, scene editing and local project persistence are present on feature/project-persistence.
- CI run #249 passed native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload for commit 7c3894346856677c76dc738990bd1ecf256ebed8.

## 2026-12-23 — M005 foundation started

- Added a renderer selection contract that activates only the implemented GLES 2.0 backend when the live context is compatible.
- Explicit Vulkan preference currently falls back to GLES 2.0 with a clear explanation; no Vulkan renderer is claimed.
- Added selector regression tests and gated preview startup on the selected compatible backend.
- Latest branch CI remains pending.
