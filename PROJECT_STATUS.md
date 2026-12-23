# Project Status

**Current milestone:** Android editor foundation with local multi-project persistence, backup/restore, autosave, last-project recovery, six procedural GLES node types, hierarchical transforms and a JNI particle preview.
**Working branch:** `feature/project-persistence`
**Pull request:** [#3 — Add safe local project save and recovery](https://github.com/clawahmed-web/Vagabond-Studio/pull/3)
**Latest verified source before the current regression-test update:** `c7a6c8e754a60ff109d7f5ede0fe33011a476c0f`.
**Latest fully verified APK baseline:** [CI #243](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51344440380), commit `c7a6c8e754a60ff109d7f5ede0fe33011a476c0f`; 16,371,291 bytes; SHA-256 `2fbff9efb416931a258cff746df5eac11eeda1a64369fbacf0909d62c8b70980`. Native CMake/CTest, Kotlin unit tests, debug APK assembly and artifact upload all passed. This is a debug build, not a release-signed APK.
**Physical-device validation:** Not yet performed.

## Repository and review state

- Repository: `clawahmed-web/Vagabond-Studio`; default branch: `main`.
- PR #3 targets `setup/android-foundation`, remains open and unmerged. GitHub reported mergeability as false at the last check. Do not merge without explicit user approval.
- No force-push or destructive branch operation has been performed.

## Implemented

- Kotlin, Jetpack Compose, CMake and Android NDK application foundation.
- Layer editing: add, reorder, visibility, delete, undo and redo.
- Scene validation for dimensions, IDs, transforms, parent references and hierarchy cycles.
- OpenGL ES 2.0 preview with first-pass geometry for Flower, Particle Emitter, Water Surface, Ice Crystal, Glyph Field and Point Cloud.
- Inspector controls for position, scale, rotation, opacity, RGB tint, blend mode, water/particle effects, ice facets and point-cloud density.
- Normal, Multiply and Additive blend modes; parent-child transform composition; hidden ancestors suppress descendants; world matrices resolve once per frame.
- Bounded versioned local project storage, CRC32 integrity validation, atomic staged writes, corrupt-file preservation and v1-v5 migrations.
- Project library UI: create, open, rename, duplicate and confirmed delete; corrupt files are reported and preserved.
- Portable `.vgs` backup export/import through Android document pickers. Imports validate size, version, checksum and scene data, receive a new ID and cannot overwrite existing projects.
- Debounced 900 ms autosave and startup restoration of the last active project ID. Missing IDs fall back to the local draft; corrupt project data is not silently overwritten.
- Native C++ particle simulation via JNI. One active emitter configures rate, lifetime, speed, direction and spread; the renderer reuses a direct FloatBuffer for particle snapshots.

## Validation evidence

- [CI #243](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51344440380): native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload all passed for commit `c7a6c8e`.
- The current regression-test update adds native coverage for capacity saturation, fractional emission reset and particle expiry/replacement. Its CI result is pending until the new commit finishes.

## Known limitations

- Only one native particle simulation is active at a time; multiple independent simultaneous emitters remain future work.
- Water and Ice are procedural previews, not full physical simulations. Glyph Field uses abstract marks rather than imported font/image glyphs; Point Cloud is a deterministic spiral.
- Vulkan/backend selection and fallback are not implemented.
- Quality profiles exist, but live telemetry-driven adaptation, smoothing and hysteresis are pending.
- Timeline/keyframes, grouping, multi-select, template/image import and PNG/GIF/MP4 export remain pending.
- GL context-loss, detach/recreate behavior, process-death recovery and performance have not been validated on physical Android/HONOR devices.

## Next milestones

1. Confirm CI #241 APK assembly and artifact upload; investigate any failure before proceeding.
2. Add automated lifecycle/recovery coverage where feasible, then validate on physical Android devices.
3. Expand the renderer to independent multi-emitter support and improve resource/lifecycle management.
4. Implement telemetry-driven quality adaptation and capability-gated graphics backends.
5. Add importable assets/templates, timeline workflows and image/video export.
