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

## Important limitation — budgets are not yet enforced

The UI now labels particle count and render scale as profile targets, not active guarantees. The preview's current particle capacity is still fixed by the scene geometry/native simulation implementation; dynamic particle caps, render-target resolution scaling and simulation cadence are not yet connected to the selected profile. Do not describe those controls as implemented until M007 supplies and tests the real renderer-side changes.

## Not implemented / not validated

- Vulkan renderer.
- Runtime enforcement of particle budgets, render resolution scaling and simulation cadence.
- Frame pacing against a selected target FPS.
- Battery-aware policy and sustained thermal adaptation validation.
- Independent concurrent particle emitters.
- Full water/ice simulations, real glyph/font rendering, image import and image-to-scene processing.
- Timeline/keyframes and PNG/GIF/MP4 export.
- Online catalog/download/sync workflows; core local workflows remain designed offline-first.
- Physical-device testing, sustained performance/thermal tests, per-ABI execution testing and release signing.

## Next actions

1. Verify the latest branch head with CI; fix compile/test failures before adding more code.
2. Complete M004/M005 CI validation and test EGL context recreation on hardware when available.
3. Finish M006 validation, including thermal API behavior on Android 10+ and fallback behavior on older versions.
4. Implement M007: enforce renderer-side particle caps, actual render-target scaling and simulation update cadence.
5. Add frame pacing only after measuring actual frame intervals and validating responsiveness.
6. Implement Vulkan in a separate milestone with a verified GLES fallback.
7. Run device tests on confirmed hardware; HONOR 400 Pro remains unconfirmed as the final test device.


## M007 implementation update — awaiting CI

- Latest verified CI before M007: commit e396706ecf082f8e089c4f85335bf02da55a5220, Android CI #278 passed native CMake/CTest, Kotlin tests, debug APK assembly and artifact upload.
- Current M007 branch head: c35170215e76010eb8c1b39ff07b4191cd227d78.
- Particle limits are now wired from the selected Compose quality profile to the GL renderer and native simulation: Low 96, Balanced 256, High 768, Ultra 2,000.
- Native capacity can be changed in place; reducing the cap trims excess live particles without recreating the emitter.
- The GL renderer allocates bounded 2,000-particle buffers and clamps native and fallback draw counts to the active profile.
- Simulation updates are accumulated at the profile's 30 / 45 / 60 updates-per-second rate with a bounded accumulator and capped delta.
- New Kotlin budget assertions and native live-capacity regression test are included. M007 is not verified until CI passes for its exact head.
- Render-target scaling and display frame pacing remain unimplemented. No physical-device test has been performed.


## M008 — GLES2 render-target scaling (implementation checkpoint)

- The active quality profile's renderScale now reaches the renderer on the GL thread.
- Low/Balanced profiles allocate an RGBA texture-backed GLES2 framebuffer, render the scene at scaled dimensions, then composite it to the surface with a dedicated blit shader.
- Requested dimensions preserve aspect ratio and clamp to the observed GL maximum texture size.
- Framebuffer incompleteness, object-allocation failure, unavailable blit shader, and full-scale profiles use the full-resolution path.
- Automated sizing tests cover scale math, max-texture clamping, invalid inputs and full scale. CI for this checkpoint is pending.
- Display frame pacing is not implemented; GLSurfaceView remains continuous.
