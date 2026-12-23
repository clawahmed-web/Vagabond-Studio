# Project Status

**Current milestone:** Android editor foundation with local multi-project persistence, backup/restore, autosave, last-project recovery, six procedural GLES node types, hierarchical transforms and a JNI particle preview.
**Working branch:** `feature/project-persistence`
**Pull request:** [#3 — Add safe local project save and recovery](https://github.com/clawahmed-web/Vagabond-Studio/pull/3)
**Current source head before this documentation update:** `50be98a2d2a7e56fa197344935596fdd2c99e927`
**Current-head CI:** [Run #241](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51340412382) — native C++ tests and Kotlin unit tests passed; Android debug APK assembly was still running at last check. No artifact is confirmed yet.
**Latest fully verified APK:** [CI #230](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51329475044), commit `f84c8f275cd0e804d4a1769c39bb8a092e0debd5`; 16,323,126 bytes; SHA-256 `845bcb44a029f4eb2e6762f4dac32f31acf87a11271ca77ecb3d94396e37f2be`. This is an older debug build, not a release-signed APK.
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

- [CI #230](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51329475044): native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload passed.
- [CI #241](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51340412382): native tests and Kotlin unit tests passed; APK assembly was still in progress at last inspection. Check the exact run before claiming a new APK.
- CI runs #231–#240 were superseded/cancelled or failed during iterative integration; they did not produce a verified APK for their respective latest commits.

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
