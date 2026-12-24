# Project Status

**Current milestone:** M010 — swapchain policy planner and its corrected MAILBOX-only tests pass CI #296; additional extent/overflow hardening is being added. No Vulkan swapchain or renderer exists.
**Working branch:** `feature/gl-capability-diagnostics`
**Current branch head:** `507141ffabd2ed69c982f35c372caa0f30d787ea`
**Latest verified commit:** `507141ffabd2ed69c982f35c372caa0f30d787ea`
**Latest CI:** [Android CI #296 — passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51467106260)
**Debug artifact:** `vagabond-studio-debug-apk`, archive 16,431,613 bytes, SHA-256 `35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610` (ZIP archive, not extracted APK).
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
- M009 native Vulkan inventory plus Android Surface diagnostic: temporary VkSurfaceKHR creation, graphics/present queue checks, surface capabilities, formats and present modes; diagnostic-only, no swapchain or renderer.

## Historical M010 CI failure (corrected in CI #296)

Android CI #295 ([workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51466050026)) passed native CMake/CTest and Kotlin compilation, but failed one Kotlin assertion: the test incorrectly rejected MAILBOX-only present-mode support. The test has been corrected to accept MAILBOX and still reject missing required image usage. APK assembly/upload were skipped. This historical run is not counted as a pass; the corrected commit subsequently passed CI #296.

## Latest M010 verification evidence

Android CI #296 passed on commit `507141ffabd2ed69c982f35c372caa0f30d787ea`. Native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload all passed. Artifact ZIP: 16,434,058 bytes; SHA-256 `c65fea2d803180388870291d9f8e8ca411029de57f1f16d2e0e4fec97513c145`. This is a debug archive, not a signed release APK.

## M009 verified evidence

Android CI #294 passed on commit `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`:
- Native CMake build and CTest.
- Kotlin unit tests, including missing graphics/swapchain capability, unsupported-surface and detach invalidation regressions.
- Android NDK/Gradle debug APK assembly and artifact upload.

Artifact archive size is 16,431,613 bytes; SHA-256 is `35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610`. This is the GitHub Actions ZIP archive, not the extracted APK; it is a debug build, not a signed release APK.

Previous Android CI #293 passed on commit `8b0cb2796a1be69a904af1a2677dfc20d929690e`:
- Native CMake build and CTest.
- Kotlin unit tests, including stale surface-generation and lifecycle hardening.
- Android NDK/Gradle debug APK assembly.
- Debug APK artifact upload.

Artifact archive size is 16,431,615 bytes; SHA-256 is `7593e1dd2281070fa2afb730399ab6d685aefb5349fee5ac4d9413372f92def5`. This is the GitHub Actions ZIP archive, not the extracted APK; it is a debug build, not a signed release APK.

Earlier inventory-only CI #288 passed on commit `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`:
- Native CMake build and CTest.
- Kotlin unit tests.
- Android NDK/Gradle debug APK assembly.
- Debug APK artifact upload.

Artifact archive size is 16,416,140 bytes; SHA-256 is `408da6ed1d0b57dbeab298bc59d55db217cb35fd533f6b3078e9a5fae1717d70`. These values describe the GitHub Actions ZIP archive, not the extracted APK. It is not a signed release APK.

## Remaining limitations

- Vulkan remains diagnostic-only: Android VkSurfaceKHR and presentation capabilities are probed, but no swapchain or Vulkan renderer exists.
- GLES2 remains the only active renderer; Vulkan is not selectable.
- No physical-device validation of visual correctness, frame pacing, sustained FPS, input latency, battery, memory or thermal behavior.
- No per-ABI device execution evidence or signed release APK.
- Only one visible particle emitter is simulated at a time.
- Full water/ice simulations, real font/glyph rendering, image import and image-to-scene processing remain incomplete.
- Timeline/keyframes, PNG/GIF/MP4 export and optional online catalog/sync remain future milestones.
- Core editing and project persistence are designed to work offline.

## Next actions

1. Build M010's dedicated Vulkan render thread and swapchain lifecycle, preserving the separate SurfaceView/native-window ownership.
2. Add swapchain create/destroy/recreate and device-loss/Surface-loss tests.
3. Present a minimal clear frame, then a triangle; do not select Vulkan as active renderer yet.
4. Preserve GLES2 fallback for every unsupported or failed Vulkan path.
5. Validate on actual Android devices before claiming hardware compatibility.
