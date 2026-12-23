# Project Status

**Current milestone:** M006 — Android runtime telemetry and adaptive quality integration  
**Working branch:** feature/gl-capability-diagnostics  
**Previous integration branch:** feature/project-persistence  
**Latest verified baseline:** 7c3894346856677c76dc738990bd1ecf256ebed8  
**Baseline CI:** [Run #249](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976) — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload all passed. Artifact archive: 16,372,751 bytes; SHA-256 d0a0be12dc7aac7d4ae19a4bd59342fbfe4149cb07519f33b0f2b72633f5fb67.  
**Current branch validation:** Pending; latest telemetry, renderer selection and diagnostics changes are not yet CI-verified.  
**Physical-device validation:** Not performed.  
**Release APK:** Not built or signed.

## Repository and review state

- Default branch is main; the development work is isolated from main.
- PR #3 remains open and unmerged; it targets setup/android-foundation.
- PR #4 remains open and targets feature/project-persistence.
- Android ABIs configured: arm64-v8a, armeabi-v7a, x86_64. This is build configuration; device execution on each ABI is not yet validated.
- No destructive branch operation or merge was performed.

## Implemented in verified baseline

- Kotlin/Jetpack Compose Android application, CMake/NDK native library and JNI bridge.
- Real OpenGL ES 2.0 GLSurfaceView preview with app-shipped shaders and six first-pass procedural node types.
- Scene editor with layer operations, transforms, opacity, tint, blend modes, hierarchy transforms, undo and redo.
- Native bounded CPU particle simulation connected to the preview through JNI; one active emitter at a time.
- Versioned local project persistence, checksums, atomic staged writes, corruption preservation, migrations, multi-project library, autosave and last-project recovery.
- Portable .vgs import/export with validation and new IDs on import.
- Pure Kotlin quality policy and provisional Low/Balanced/High/Ultra budgets.

## M004/M005 implementation added; CI pending

- Runtime GLES capability model and render-thread probe for API version, vendor, renderer, shading language, texture limit, shader limits, texture units and extension count.
- Capability-driven selection of the only implemented renderer, GLES 2.0.
- Explicit Vulkan preference falls back to GLES 2.0 with an honest unavailable message; this is not a Vulkan implementation.
- Missing/incompatible GLES context is reported as no active backend rather than false success.
- JVM tests cover version parsing, capability reporting, selection and fallback.

## M006 implementation added; CI pending

- Android runtime memory sampling through ActivityManager.
- Thermal status sampling through PowerManager on Android 10+; older/unsupported devices report UNKNOWN rather than falsely reporting no thermal pressure.
- Graphics tier classification based on observed GLES limits and Android app memory class, not device marketing name.
- Rolling bounded 60-frame GL frame-time window, published to the UI every two seconds.
- Automatic profile selection now consumes observed graphics tier, available memory, average GL frame time and thermal pressure.
- Manual Low/Balanced/High/Ultra choice remains available and is immediately applied subject to safety caps.
- Automatic changes use hysteresis: two consecutive downshift recommendations and three consecutive upshift recommendations; severe thermal or critically low memory bypasses the delay.
- UI reports measured frame time/FPS, available memory and thermal state.
- JVM tests cover tier classification, bounded frame-time sampling, invalid samples and quality hysteresis.

## M007 — particle and simulation budgets verified

M007 passed Android CI #282 on commit `b1ba35b2701e94bc70fcd0711341985803c92e08`. The selected profile now enforces particle limits in native simulation and GLES drawing, and simulation cadence is bounded at 30 / 45 / 60 updates per second.

## Not implemented / not validated

- Vulkan renderer.
- Display frame pacing and scaled-rendering visual/performance validation on physical devices (current feature-branch implementation awaits CI and hardware validation).
- Battery-aware policy and sustained thermal adaptation validation.
- Independent concurrent particle emitters.
- Full water/ice simulations, real glyph/font rendering, image import and image-to-scene processing.
- Timeline/keyframes and PNG/GIF/MP4 export.
- Online catalog/download/sync workflows; core local workflows remain designed offline-first.
- Physical-device testing, sustained performance/thermal tests, per-ABI execution testing and release signing.

## Next actions

1. Verify M008/M009 CI on the latest feature head and resolve failures.
2. Inspect the debug APK artifact and record archive size and digest.
3. Validate framebuffer output, target frame rates, touch responsiveness, memory and thermal behavior on confirmed physical devices.
4. Measure sustained performance before tuning profile defaults.
5. Implement Vulkan as a separate backend with a verified GLES fallback.
6. Continue image import, glyph rendering, textures, timeline and export milestones.

## M007 implementation and CI verification

- Verified commit `b1ba35b2701e94bc70fcd0711341985803c92e08`; Android CI #282 passed native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload.
- Enforced profile particle limits: Low 96, Balanced 256, High 768, Ultra 2,000.
- Native capacity changes in place; lowering the cap trims excess live particles.
- Renderer buffers and native/fallback draw counts are bounded by the active profile.
- Simulation stepping is bounded at 30 / 45 / 60 updates per second.
- Physical-device performance validation remains outstanding.

## M008 — render scaling and frame pacing (implementation checkpoint)

- Low/Balanced profiles render to an RGBA texture-backed GLES2 framebuffer at their configured scale, then composite to the surface using a dedicated shader.
- Dimensions preserve aspect ratio and clamp to the GL maximum texture size.
- Framebuffer/shader/allocation failures fall back to full-resolution rendering.
- GL resources are released on the GL thread; the composite pass is isolated from scene blend modes.
- GLSurfaceView uses on-demand rendering. A lifecycle-aware Choreographer scheduler applies 30 / 45 / 60 FPS targets using a display-refresh-aware phase accumulator without catch-up bursts.
- JVM tests cover render-target sizing and frame-pacing policy. Latest code is awaiting CI.
- Physical-device visual, responsiveness, FPS, memory and thermal validation is outstanding.
