# Project Status

**Current milestone:** M009 — Vulkan loader/device inventory verified; Android surface-specific presentation probe is next.
**Working branch:** `feature/gl-capability-diagnostics`
**Latest verified commit:** `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`
**Latest CI:** [Android CI #288 — passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51396877563)
**Debug artifact:** `vagabond-studio-debug-apk`, archive 16,416,140 bytes, SHA-256 `408da6ed1d0b57dbeab298bc59d55db217cb35fd533f6b3078e9a5fae1717d70`.
**Physical-device validation:** Not performed.
**Release APK:** Not signed; CI artifact is a debug build.

## Repository and review state

- `main` remains unchanged at `f16929c1777ee4b3b67e9b6d75ac4fde69ffaa37`.
- PR #3 remains open and unmerged.
- PR #4 remains open and unmerged; no merge or destructive branch operation was performed.
- Configured ABIs: arm64-v8a, armeabi-v7a and x86_64; runtime execution on each ABI is not validated.
- HONOR 400 Pro is not confirmed as the physical test device.

## Implemented capabilities

- Kotlin / Jetpack Compose Android app; C++20 / Android NDK / CMake native library and JNI.
- OpenGL ES 2.0 preview with six first-pass procedural scene node types.
- Scene editor: layer operations, transforms, opacity, tint, blend modes, hierarchy transforms, undo and redo.
- Versioned local project storage, checksums, staged atomic writes, corruption preservation, migrations, multi-project library, autosave and last-project recovery.
- Validated `.vgs` import/export; imported projects receive new IDs.
- Runtime GLES capability probe and explicit GLES2-only renderer selection/fallback.
- Android memory and thermal telemetry, bounded frame-time sampling, adaptive quality with hysteresis and manual Low/Balanced/High/Ultra controls.
- Enforced particle limits: Low 96, Balanced 256, High 768, Ultra 2,000; simulation cadence bounded at 30/45/60 updates per second.
- Low/Balanced off-screen GLES2 render scaling with framebuffer/shader/allocation fallback to full resolution.
- Lifecycle-aware Choreographer scheduling for 30/45/60 FPS targets, with phase reset on refresh-rate and target-FPS changes.
- UI-facing `PreviewBackendController` contract implemented by the GLES2 view.
- M009 native Vulkan inventory probe: loader/API version, instance extensions, VkInstance creation, physical-device inventory, graphics queue presence and swapchain extension support.

## M009 verified evidence

Android CI #288 passed on commit `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`:
- Native CMake build and CTest.
- Kotlin unit tests.
- Android NDK/Gradle debug APK assembly.
- Debug APK artifact upload.

Artifact archive size is 16,416,140 bytes; SHA-256 is `408da6ed1d0b57dbeab298bc59d55db217cb35fd533f6b3078e9a5fae1717d70`. These values describe the GitHub Actions ZIP archive, not the extracted APK. It is not a signed release APK.

## Remaining limitations

- Vulkan is diagnostic-only: no VkSurfaceKHR, Android presentation support query, surface formats/present modes, swapchain or Vulkan renderer.
- GLES2 remains the only active renderer; Vulkan is not selectable.
- No physical-device validation of visual correctness, frame pacing, sustained FPS, input latency, battery, memory or thermal behavior.
- No per-ABI device execution evidence or signed release APK.
- Only one visible particle emitter is simulated at a time.
- Full water/ice simulations, real font/glyph rendering, image import and image-to-scene processing remain incomplete.
- Timeline/keyframes, PNG/GIF/MP4 export and optional online catalog/sync remain future milestones.
- Core editing and project persistence are designed to work offline.

## Next actions

1. Implement a separate Android SurfaceView/native-window lifecycle for Vulkan diagnostics.
2. Probe presentation support per queue family and enumerate surface capabilities, formats and present modes.
3. Add surface create/destroy/recreate and teardown coverage; keep Vulkan diagnostic-only.
4. Only then build a minimal Vulkan clear/triangle renderer behind explicit capability gating, preserving GLES2 fallback.
5. Validate on actual Android devices before claiming hardware compatibility.
