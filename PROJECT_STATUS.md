# Project Status

**Current milestone:** Android editor foundation, local-draft persistence, six-node GLES preview and hierarchical transforms  
**Working branch:** `feature/project-persistence`  
**Pull request:** [#3 — Add safe local project save and recovery](https://github.com/clawahmed-web/Vagabond-Studio/pull/3)  
**Latest verified CI commit:** `91016807b83ee6553a22410c6f0ee164970d95fd` (successful Android CI run #131)  
**Latest follow-up changes:** hierarchical transforms and first-pass Water/Ice/Glyph/Point Cloud geometry are committed after that CI run and are awaiting their own CI result  
**APK:** A debug APK artifact was uploaded by CI run #131 for commit `9101680`; it does not include the newer hierarchical-transform commits  
**Physical-device validation:** Not started

## Repository and review state

- Repository: `clawahmed-web/Vagabond-Studio`
- Default branch: `main`
- PR #3 targets `setup/android-foundation` and remains open; it has not been merged.
- No branch has been force-pushed and no user work has been overwritten.

## Implemented

- Android application foundation using Kotlin, Jetpack Compose, CMake and the NDK.
- Compose layer editor supports add, reorder, visibility toggle, remove, undo and redo.
- Versioned scene model validates dimensions, stable IDs, transforms, parent references and hierarchy cycles.
- Native C++ scene graph and bounded deterministic particle simulation are present, with native tests.
- OpenGL ES 2.0 preview runs in a dedicated `GLSurfaceView` render thread.
- Preview has first-pass geometry for all six node types: Flower, Particle Emitter, Water Surface, Ice Crystal, Glyph Field and Point Cloud.
- Basic property inspector edits X/Y position, scale, rotation and opacity.
- Parent-child transforms are now composed root-to-child, including inherited translation, scale and rotation. Hidden ancestors suppress descendants in the preview.
- Local project storage supports one explicitly saved draft, startup recovery, bounded/versioned data, checksum validation and staged atomic replacement. Corrupt data is preserved rather than silently overwritten.
- Quality profile selection and provisional budgets exist; live telemetry-driven automatic adaptation is not implemented.

## CI and APK evidence

Latest completed CI run for commit `91016807b83ee6553a22410c6f0ee164970d95fd`:

- [Android CI run #131](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51295312192): **Success**.
- Native CMake/CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- APK artifact upload: passed.
- Artifact: `vagabond-studio-debug-apk`, 15,848,814 bytes, SHA-256 `597b5ef34f2c881e3cd77a23685159babfab1e31688e32ddb5a0d5a3ced11731`.
- The artifact belongs to commit `9101680`. It must not be represented as containing later hierarchical-transform work until a new CI run succeeds.

A follow-up implementation was committed after run #131:
- `811051e`: add hierarchical transform resolver.
- `074e4e1`: connect parent-child composition to the GLES renderer.
- `9f08657`: add transform tests for inherited scale/translation, rotation and hidden ancestors.
- `220278a`: document hierarchical transform behavior.
- `023e2b7`: add procedural Water, Ice, Glyph Field and Point Cloud geometry.

The hierarchical-transform follow-up was committed before the first-pass geometry. Both the transform and geometry follow-ups await CI verification on the latest head. Do not merge PR #3 until the latest head has a successful CI run and review is complete.

## Remaining implementation boundaries

- Water and Ice are first-pass primitive geometry; Glyph Field is abstract procedural marks, not imported text/image glyphs; Point Cloud is a deterministic spiral. These are not final simulations.
- Color, blend mode, materials, textures and effect-specific controls are not implemented.
- The C++ particle simulation is not connected to the GLES draw path.
- Vulkan and runtime backend selection/fallback are not implemented.
- Quality selection is currently provisional; device telemetry, adaptive smoothing and hysteresis remain pending.
- Storage is a single local draft, not a multi-project library; autosave, rename, duplicate, delete and robust multi-project recovery remain pending.
- Timeline, keyframes, grouping, multi-select, safe template import and image/animation export remain pending.
- No physical-device testing has been performed. The exact test handset is not confirmed.

## Next milestones

1. Verify CI for the hierarchical-transform follow-up and resolve any failures.
2. Refine the four first-pass geometries and add effect-specific parameters.
3. Expand the inspector with color/material/effect parameters and validated controls.
4. Connect the native C++ particle engine to the live preview.
5. Expand single-draft storage into a multi-project library with safe autosave and recovery.
6. Implement real telemetry-driven quality adaptation and GLES/Vulkan backend selection.
7. Add asset/template import, timeline and PNG/GIF/MP4 export.
8. Run interruption, recovery, context-loss, performance and compatibility tests on real Android hardware.
