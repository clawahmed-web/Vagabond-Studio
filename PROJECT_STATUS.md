# Project Status

**Current milestone:** Android foundation + first live OpenGL ES preview  
**Working branch:** `setup/android-foundation`  
**Pull request:** [#1 — Set up Android foundation and upstream source audit](https://github.com/clawahmed-web/Vagabond-Studio/pull/1)  
**Latest branch commit:** tracked by the open pull request head; verify the current SHA before each release build.  
**Latest-source APK:** Not yet build-verified; the successful artifact is from an earlier foundation commit  
**Physical-device validation:** Not started

## Repository

- Repository: `clawahmed-web/Vagabond-Studio`
- Default branch: `main`
- Working branch: `setup/android-foundation`
- Changes remain isolated in draft PR #1.

## Completed

- [x] Product, architecture, graphics, quality, template safety, compatibility, test and roadmap specifications.
- [x] Reviewed MIT code-license files, README behavior and direct requirements files in the five upstream repositories.
- [x] Android Gradle project with Kotlin, Jetpack Compose and CMake/NDK.
- [x] Initial Compose home screen and JNI status bridge.
- [x] Compose layer list supports adding, reordering, showing/hiding and removing layers, plus undo/redo.
- [x] Native C++ scene graph with hierarchy and transform validation.
- [x] Kotlin versioned scene document with schema, dimension, transform, parent-reference and cycle validation.
- [x] Bounded deterministic C++ particle simulation with sanitized emitter configuration.
- [x] Backend-neutral renderer lifecycle contract.
- [x] Pure Kotlin quality policy and provisional profile budgets.
- [x] Immutable no-code scene editor state with add/update/remove/reorder, cascade-safe hierarchy removal, stable node IDs and bounded undo/redo.
- [x] Initial Compose layer controls for add, reorder, show/hide, remove, undo and redo.
- [x] Per-layer position, scale, rotation, opacity and RGB color properties with preset colors.
- [x] CPU scene geometry generation for Flower, Water, Ice, Particle Emitter, Glyph Field and Point Cloud layers.
- [x] OpenGL ES preview now consumes the editable scene geometry; hidden layers are omitted and node transforms/colors/opacity affect submitted vertices.
- [x] Project format V2 persists RGB layer colors while retaining backward-compatible V1 file decoding.
- [x] Geometry-builder tests cover each node type, visibility, transforms, color, opacity and invalid-scene rejection.
- [x] Unit tests for quality policy and scene validation.
- [x] Host-native CMake/CTest suite for scene graph validation and deterministic bounded particles.
- [x] Local host CMake/CTest execution: 1 test target passed (7 native test cases).
- [x] Local Kotlin compiler check and smoke tests for scene model, editor history/cascade removal and quality policy passed.
- [x] Real OpenGL ES 2.0 preview using GLSurfaceView, app-shipped shaders, editable scene geometry and 96 animated ambient points.
- [x] Preview status reports GL version/renderer; UI exposes initial Auto/Manual quality selection.
- [x] GitHub Actions workflow configured for Kotlin tests, host-native CTest, Android debug APK assembly and artifact upload.

## Build evidence

- Baseline CI run [#51289641134](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51289641134) passed unit tests, assembled a debug APK and uploaded an artifact for commit `22efc90a9eefb7a286611b905ffaefe3eb2ea529`.
- The baseline artifact is not a build of the latest source.
- Subsequent push-triggered workflow records on bot-authored commits have returned failure with no job records. A new successful CI run for the latest source is therefore not established.
- Do not install or distribute the baseline artifact as if it included the current OpenGL preview.

## Current implementation boundaries

- The OpenGL ES preview now renders the supported primitive geometry for all six layer types. It is still a lightweight procedural preview, not the final high-fidelity scene renderer.
- The C++ particle simulation is not yet connected to the OpenGL draw path.
- Vulkan implementation and runtime backend selection are pending.
- Automatic quality telemetry, smoothing and hysteresis are pending. The visible UI labels the current Auto choice as a startup Balanced fallback rather than claiming live adaptation.
- Local project persistence, recovery, editor-to-renderer binding and the first transform/color/opacity property panel are implemented. Timeline, template importer, full five scene families and export are not implemented.
- No upstream artwork, manga images, music or third-party font assets have been copied.

## Next actions

1. Get a CI run against the latest branch head and fix any compile/runtime issues.
2. Add renderer lifecycle instrumentation and GLES context-loss tests.
3. Connect the bounded C++ particle simulation to the Android preview and replace ambient placeholder particles.
4. Add project gallery, rename/duplicate operations and autosave with explicit recovery prompts.
5. Add effect-specific controls and a timeline with keyframe interpolation.
6. Add safe template import and asset management.
7. Port the five scene families incrementally, starting with Koi Pond and Ice Flower.
8. Add image and animation export.
9. Test on the confirmed HONOR device and other hardware tiers.
