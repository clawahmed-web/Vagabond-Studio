# Project Status

**Current milestone:** M010 — pure Kotlin swapchain policy planner and regression tests pass Android CI #297. Native Vulkan swapchain/rendering is not implemented.
**Working branch:** `feature/gl-capability-diagnostics`
**Current branch head:** `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`
**Latest verified commit:** `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`
**Latest CI:** [Android CI #297 — passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51473196878)
**Debug artifact:** `vagabond-studio-debug-apk`, archive 16,434,489 bytes, SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1` (ZIP archive, not extracted APK).
**Physical-device validation:** Not performed.
**Release APK:** Not signed; CI artifact is a debug build.

## Repository and review state

- `main` remains unchanged; no merge to main was performed.
- PR #3 remains open and unmerged.
- PR #4 remains open and unmerged, targeting `feature/project-persistence`; no merge or destructive branch operation was performed.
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
- M009 native Vulkan inventory plus Android Surface diagnostic: temporary VkSurfaceKHR creation, graphics/present queue checks, surface capabilities, formats and present modes; diagnostic-only, no swapchain or renderer.
- M010 pure Kotlin policy planner: format/color-space pair selection, MAILBOX/FIFO policy, image-count bounds, fixed or clamped extent, required usage validation and composite-alpha selection.

## Latest M010 verification evidence

Android CI #297 passed on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`. Native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload all passed. Artifact ZIP: 16,434,489 bytes; SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1`. This is a debug archive, not a signed release APK.

## Historical M010 CI failure (corrected)

Android CI #295 passed native CMake/CTest and Kotlin compilation but failed one incorrect MAILBOX-only expectation. The test was corrected; CI #296 passed, followed by CI #297 passing the fixed-extent and image-count overflow hardening.

## Remaining limitations

- Vulkan remains diagnostic/planning-only: no VkDevice, VkSwapchainKHR, Vulkan rendering thread, swapchain presentation or Vulkan renderer exists.
- GLES2 remains the only active renderer; Vulkan is not selectable.
- No physical-device validation of visual correctness, frame pacing, sustained FPS, input latency, battery, memory or thermal behavior.
- No per-ABI device execution evidence or signed release APK.
- Only one visible particle emitter is simulated at a time.
- Full water/ice simulations, real font/glyph rendering, image import and image-to-scene processing remain incomplete.
- Timeline/keyframes, PNG/GIF/MP4 export and optional online catalog/sync remain future milestones.
- Core editing and project persistence are designed to work offline.

## Next actions

1. Expand deterministic policy coverage for Vulkan surface format/color-space pairs, image-count edge cases and unsupported present modes.
2. Define a native capability adapter that faithfully maps VkSurfaceCapabilitiesKHR sentinel/currentExtent values and supported usage/alpha flags into the policy model.
3. Only after that adapter is tested, begin dedicated Vulkan render-thread and swapchain lifecycle implementation.
4. Preserve GLES2 fallback and keep Vulkan non-selectable until physical-device validation passes.
