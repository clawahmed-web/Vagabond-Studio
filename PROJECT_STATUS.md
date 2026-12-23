# Project Status

**Current milestone:** M004 — runtime OpenGL ES capability diagnostics  
**Working branch:** feature/gl-capability-diagnostics  
**Previous integration branch:** feature/project-persistence  
**Latest verified baseline:** 7c3894346856677c76dc738990bd1ecf256ebed8  
**Baseline CI:** [Run #249](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976) — native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload all passed. Artifact archive: 16,372,751 bytes; SHA-256 d0a0be12dc7aac7d4ae19a4bd59342fbfe4149cb07519f33b0f2b72633f5fb67.  
**Current branch validation:** Pending; the new capability-probe commits have not yet completed CI.  
**Physical-device validation:** Not performed.  
**Release APK:** Not built or signed.

## Repository and review state

- Default branch is main; it is behind the development branch and its README/status are stale.
- PR #3 remains open and unmerged; it targets setup/android-foundation, not main. Do not merge or retarget it without explicit approval.
- This milestone branches from the tested development head to preserve PR #3 and its history.
- Android ABIs configured: arm64-v8a, armeabi-v7a, x86_64. This is build configuration; device execution on each ABI is not yet validated.

## Implemented in verified baseline

- Kotlin/Jetpack Compose Android application, CMake/NDK native library and JNI bridge.
- Real OpenGL ES 2.0 GLSurfaceView preview with app-shipped shaders and six first-pass procedural node types.
- Scene editor with layer operations, transforms, opacity, tint, blend modes, hierarchy transforms, undo and redo.
- Native bounded CPU particle simulation connected to the preview through JNI; one active emitter at a time.
- Versioned local project persistence, checksums, atomic staged writes, corruption preservation, migrations, multi-project library, autosave and last-project recovery.
- Portable .vgs import/export with validation and new IDs on import.
- Pure Kotlin quality policy and provisional Low/Balanced/High/Ultra budgets.

## M004 work in progress

- Added a runtime OpenGL ES capability model and render-thread probe for reported version, vendor, renderer, shading language, texture limit, vertex attributes, varying vectors, fragment uniform vectors, texture units and extension count.
- Added JVM tests for GL version parsing, capability flags and diagnostic formatting.
- Added an explicit renderer-selection contract. The implemented GLES 2.0 backend is selected only when the live context reports compatibility; Vulkan requests explicitly fall back to GLES 2.0 rather than claiming Vulkan support.
- Added selector tests for automatic selection, explicit Vulkan fallback and incompatible/missing contexts.
- Wired capability selection and live diagnostics into preview initialization. The selector is a tested fallback boundary, not a Vulkan implementation.
- CI verification is pending for the latest branch head.

## Not implemented / not validated

- Vulkan renderer and runtime backend selection.
- Full renderer abstraction wired to multiple real backends.
- Runtime Android memory/thermal/frame-time telemetry and hysteresis-driven quality controller.
- Quality budgets applied to actual render resolution, particle caps and simulation cadence.
- Independent concurrent particle emitters; multiple emitters currently share one native simulation.
- Full water/ice simulations, real glyph/font rendering, image import and image-to-scene processing.
- Timeline/keyframes and PNG/GIF/MP4 export.
- Online catalog/download/sync workflows; core local workflows are designed to remain offline-first.
- Physical-device testing, sustained performance/thermal tests and release signing.

## Next actions

1. Verify M004 with CI and fix any compile/test failures.
2. Add a capability-driven renderer selection boundary; keep GLES as the only claimed working backend until Vulkan is implemented and tested.
3. Implement runtime telemetry collection and connect it to the existing quality policy.
4. Apply quality budgets to actual render work, including frame pacing and resolution scaling.
5. Implement Vulkan in a separate, testable milestone with a verified GLES fallback.
6. Run device tests on confirmed hardware; HONOR 400 Pro remains unconfirmed as the final test device.
