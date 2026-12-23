# Changelog

## 2026-12-23 — M008 render scaling and frame pacing (CI pending)

- Added profile-driven GLES2 off-screen framebuffer rendering and a texture-composite pass.
- Added aspect-ratio-preserving render-target sizing with GL texture-limit clamping and full-resolution fallback.
- Switched GLSurfaceView to on-demand rendering and added lifecycle-aware Choreographer frame scheduling.
- Added display-refresh-aware phase accumulation for 30 / 45 / 60 FPS targets without catch-up bursts.
- Added JVM tests for render-target sizing and frame-pacing policy.
- Physical-device visual, performance and responsiveness validation remains outstanding.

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

## 2026-12-23 — M006 runtime quality integration started

- Added Android available-memory sampling and thermal-status collection; unsupported thermal APIs are reported as unknown.
- Added graphics-tier classification using observed GLES limits and Android memory class.
- Added a bounded rolling 60-frame GL frame-time window and a two-second telemetry callback.
- Connected live device signals to automatic profile selection while preserving manual controls and emergency caps.
- Added hysteresis: two confirmations for downshifts and three for upgrades; emergency pressure bypasses the delay.
- Added JVM tests for telemetry classification, frame-time sampling and hysteresis.
- Profile particle and render-scale budgets are still targets only; actual renderer enforcement is M007.
- Latest branch CI and APK build are pending.
# Changelog

## 2026-12-23 — M007 implementation (CI pending)

- Connected quality-profile particle limits to the active GLES renderer and native simulation.
- Added live native capacity changes without emitter recreation; excess particles are trimmed when lowering the cap.
- Expanded renderer buffers to a bounded 2,000-particle capacity and clamped draw counts to profile limits.
- Added bounded 30 / 45 / 60 Hz simulation stepping.
- Added Kotlin quality-budget assertions and native capacity-change regression coverage.
- Render-target scaling and display frame pacing remain deferred.

# Changelog

## 2026-12-23 — M008 GLES2 render-target scaling (CI pending)

- Applied Low/Balanced render-scale settings using an RGBA texture-backed GLES2 framebuffer.
- Added a full-screen texture composite pass to present scaled scene rendering.
- Added maximum-texture-size clamping, aspect-ratio-preserving sizing and full-resolution fallback for framebuffer/shader/allocation failures.
- Added JVM tests for target dimensions and invalid inputs.
- Display frame pacing remains unimplemented.



## 2026-12-23 — M008 verified

- Android CI #285 passed native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload on `4e8217761180aa55efca8b891e3799f8393ace1f`.
- Artifact: `vagabond-studio-debug-apk`; ZIP archive size 16,397,124 bytes; SHA-256 `a3dffae5a0d7e432a9f2ef91259ad4a6e0ae30a08647d548f8027d4fafa25a7f`.
- Artifact metadata describes the ZIP archive, not the extracted APK; it is a debug build, not a signed release.
- Physical-device visual, frame-pacing, performance and thermal validation remains outstanding.

## 2026-12-23 — M008 frame-pacing hardening

- Frame-pacing phase now resets when display refresh rate or target FPS changes, preventing phase carried over from a previous display/profile mode.
- Added regression coverage for refresh-rate transitions, quality-target transitions and reset behavior.
- CI verification for this hardening commit is pending.


## 2026-12-23 — M008 hardening verified / M009 boundary

- Android CI #286 passed native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload on `3d804c2e6dbff0f6d412911197ac52948134a6aa`.
- Added regression tests for frame-pacing phase reset on refresh-rate and target-FPS changes; all passed.
- Added `PreviewBackendController` and adapted the existing GLES2 view and MainActivity to the abstraction.
- Added Vulkan readiness documentation. Vulkan remains unimplemented; GLES2 remains the active backend.


## 2026-12-23 — M009 native Vulkan inventory probe (CI pending)

- Added Android NDK Vulkan loader/device enumeration through JNI.
- Captures loader API, surface extension availability, instance creation, physical-device count, graphics queue presence, swapchain extension and device identifiers.
- Added Kotlin snapshot parsing and regression tests for missing/partial capability states.
- Probe does not create VkSurfaceKHR or validate presentation; GLES2 remains the only active renderer.
