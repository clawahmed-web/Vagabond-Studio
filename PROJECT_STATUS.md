# Project Status

**Current milestone:** M009 — preview backend boundary and Vulkan capability preparation
**Working branch:** `feature/gl-capability-diagnostics`
**Latest verified commit:** `0226c6df045f7e62313c4ec99e9d4ea00dfb2ba1`
**Latest CI:** [Android CI #287 — passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51389033919)
**Debug artifact:** `vagabond-studio-debug-apk`, archive 16,397,213 bytes, SHA-256 `9fe0a91a3b13df6bbb2fe765bb3b401fde21fe9bd2b302f726453090531e92e`.
**Physical-device validation:** Not performed.
**Release APK:** Not signed; current artifact is a CI debug build.

## Repository and review state

- `main` remains unchanged at `f16929c1777ee4b3b67e9b6d75ac4fde69ffaa37`.
- PR #3 remains open and unmerged; its Android foundation work is preserved.
- PR #4 remains open and unmerged; it contains the capability/quality/rendering work.
- No merge or destructive branch operation was performed.
- Configured ABIs: arm64-v8a, armeabi-v7a and x86_64. Runtime execution on each ABI is not yet validated.
- HONOR 400 Pro is not confirmed as the physical test device.

## Implemented capabilities

- Kotlin / Jetpack Compose Android application, C++20 / Android NDK / CMake native library and JNI bridge.
- OpenGL ES 2.0 preview with six first-pass procedural scene node types.
- Scene editor: layer operations, transforms, opacity, tint, blend modes, hierarchy transforms, undo and redo.
- Versioned local project storage, checksums, staged atomic writes, corruption preservation, migrations, multi-project library, autosave and last-project recovery.
- Validated `.vgs` import/export; imported projects receive new IDs.
- Runtime GLES capability probe: API, vendor, renderer, GLSL, texture/shader limits, texture units and extensions.
- Explicit Vulkan preference reports that Vulkan is unavailable and falls back to the implemented GLES backend. No Vulkan renderer is claimed.
- Android available-memory and thermal telemetry, bounded GL frame-time sampling, automatic quality selection with hysteresis and manual Low/Balanced/High/Ultra controls.
- Profile-enforced particle limits: Low 96, Balanced 256, High 768, Ultra 2,000; simulation cadence is bounded at 30/45/60 updates per second.
- Low/Balanced off-screen GLES2 render scaling through an RGBA framebuffer and composite pass; unsupported/incomplete targets fall back to full resolution.
- Lifecycle-aware Choreographer scheduling for 30/45/60 FPS targets using display-refresh-aware phase accumulation.

## M008 verification

CI #285 passed all stages on commit `4e8217761180aa55efca8b891e3799f8393ace1f`:
- Native CMake build and CTest.
- Kotlin unit tests.
- Android debug APK assembly.
- Debug APK artifact upload.

Artifact metadata is the GitHub Actions archive digest, not a digest of the extracted APK file. The artifact is a debug build and is not a signed release package.

## Remaining limitations

- Vulkan renderer is not implemented.
- Physical-device validation of render-target orientation, blending, touch responsiveness, frame pacing, sustained FPS, memory, battery and thermal behavior is outstanding.
- No per-ABI device execution evidence or signed release APK.
- Only one visible particle emitter is currently simulated at a time.
- Full water/ice simulations, real font/glyph rendering, image import and image-to-scene processing remain incomplete.
- Timeline/keyframes, PNG/GIF/MP4 export and optional online catalog/sync remain future milestones.
- Core editing and project persistence are designed to work offline.

## Next actions

1. Harden frame-pacing phase reset when display refresh rate or target FPS changes; add regression tests and run CI.
2. Inspect and document M008 artifact evidence; retain the hardware-validation caveat.
3. Audit Android Vulkan prerequisites, minimum SDK, device support, shader/resource architecture and backend lifecycle before implementation.
4. Implement Vulkan as a separate backend only after a tested selection/fallback contract; keep GLES2 operational.
5. Continue image import, glyph rendering, textures/materials, timeline and export after graphics-backend foundations.


## M008 hardening and M009 preparation

- Frame-pacing phase reset on display refresh-rate and target-FPS changes is committed as `3d804c2e6dbff0f6d412911197ac52948134a6aa`; CI #286 passed all native, Kotlin, APK assembly and artifact-upload stages.
- Added `PreviewBackendController` as a UI-facing contract implemented by the existing GLES2 view. MainActivity now depends on the contract for preview lifecycle and scene/quality commands.
- Added `docs/VULKAN_READINESS.md`; Vulkan remains unimplemented and GLES2 remains the active renderer.


## M009 — native Vulkan inventory probe (CI pending)

- Added a JNI probe for loader API version, VK_KHR_surface / VK_KHR_android_surface instance extensions, VkInstance creation, physical-device enumeration, graphics queue availability and VK_KHR_swapchain support.
- Added Kotlin parsing and preview diagnostics; this inventory does not create VkSurfaceKHR or verify presentation.
- GLES2 remains the only active renderer. The new head awaits CI before verification.
