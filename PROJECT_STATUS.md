# Project Status

**Current milestone:** Android editor foundation, local project recovery, six procedural GLES node types, hierarchical transforms, per-layer tint/blending and native particle preview.
**Working branch:** `feature/project-persistence`
**Pull request:** [#3 — Add safe local project save and recovery](https://github.com/clawahmed-web/Vagabond-Studio/pull/3)
**Current source head:** see latest commit on `feature/project-persistence`; multi-project storage API added in the current increment.
**Latest fully verified CI:** [Run #229](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51327494305) passed native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload for the current source head.
**Latest APK artifact:** 16,323,077 bytes; SHA-256 `0b2c7b3cb7e0e9bf9e66806f3da4d004867d4413532c25fd5066d3b225592eb7`. It is a CI debug build, not a release-signed APK.
**Physical-device validation:** Not yet performed.

## Repository and review state

- Repository: `clawahmed-web/Vagabond-Studio`
- Default branch: `main`
- PR #3 targets `setup/android-foundation`, remains open and unmerged. GitHub currently reports mergeability as false; do not merge without explicit user approval.
- No force-push or destructive branch operation has been performed.

## Implemented

- Android application foundation using Kotlin, Jetpack Compose, CMake and the NDK.
- Layer editor supports add, reorder, visibility toggle, remove, undo and redo.
- Versioned scene model validates dimensions, stable/unique IDs, transforms, parent references and hierarchy cycles.
- OpenGL ES 2.0 preview runs on a dedicated GLSurfaceView render thread and draws first-pass geometry for Flower, Particle Emitter, Water Surface, Ice Crystal, Glyph Field and Point Cloud.
- Property inspector edits position, scale, rotation, opacity, RGB tint and blend mode. Normal, Multiply and Additive blend modes are implemented.
- Parent-child transforms compose translation, scale and rotation. Hidden ancestors suppress descendants. The renderer resolves world matrices once per frame; tests cover deep hierarchies, hidden ancestors, missing parents, cycles and foreign nodes with colliding IDs.
- Local app-private project storage has bounded/versioned data, checksum validation, staged atomic replacement and format migrations v1-v5. Corrupt files are rejected rather than silently loaded.
- Multi-project storage API enumerates and validates projects, reports corrupt-file counts, and supports guarded rename, independent duplicate and safe delete operations. Compose library UI remains pending.
- A new guard in the current source work prevents a save from replacing an existing project unless that project's current contents first pass validation.
- Native C++ particle simulation is connected through JNI. A reusable direct FloatBuffer receives bounded x/y/opacity triples without allocating a Java array each frame. A procedural fallback remains if the native library cannot load.
- Effect controls: water amplitude/speed; particle point size/pulse speed; Ice facets 4–16; Point Cloud density 16–128.
- Quality profiles and provisional budgets exist; device telemetry-driven adaptation is not implemented.

## CI and APK evidence

- [CI #229](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51327494305) passed all configured steps on `70297f47040fb0e2099d8879c711365c76233069`.
- Artifact: `vagabond-studio-debug-apk`, 16,323,077 bytes.
- SHA-256: `0b2c7b3cb7e0e9bf9e66806f3da4d004867d4413532c25fd5066d3b225592eb7`.
- Earlier CI #216 passed on an older source head; #229 supersedes it as the latest complete build evidence.

## Known limitations

- Water and Ice are procedural previews, not full physical simulations. Glyph Field uses abstract marks rather than imported font/image glyphs; Point Cloud is a deterministic spiral.
- Particle inspector controls currently affect preview point size/pulse appearance. Native emitter-specific rate, lifetime, speed and direction are not yet exposed or persisted per emitter.
- Native JNI path passed CI, but has not been validated on a physical Android device; context-loss, detach/recreate and device-specific GPU behavior remain untested.
- Vulkan/backend selection and fallback are not implemented.
- Quality selection remains provisional; live telemetry, adaptive smoothing and hysteresis are pending.
- Multi-project storage operations are implemented in the storage layer; project-library UI, user confirmation flows and explicit recovery UI for damaged entries remain pending.
- Timeline/keyframes, grouping, multi-select, safe template import, image import and PNG/GIF/MP4 export remain pending.
- Device compatibility and performance testing across low-, mid- and high-tier Android/HONOR hardware remain pending.

## Next milestones

1. Verify the corrupt-project overwrite guard with Kotlin tests and a fresh CI build.
2. Add per-emitter rate, lifetime, speed and direction settings, including versioned storage migration.
3. Connect the new multi-project catalog API to a user-facing project library with explicit confirmations.
4. Test GL lifecycle/context recreation and native particle behavior on physical Android devices.
5. Implement telemetry-driven quality adaptation and capability-gated graphics backends.
6. Add image/template import, timeline and export workflows.


## Next implementation increment (in progress)

- Storage format v5 now models and persists per-node particle emitter rate, lifetime, speed, direction and spread with v1–v4 migration defaults.
- The new emitter values are data-only at this stage. The inspector and JNI renderer still use their existing fixed native configuration until a follow-up integration change is completed and validated.


## Particle emitter runtime integration (new, awaiting CI)

- The first visible Particle Emitter now supplies its v5 emission rate, lifetime range, speed range, direction and spread to the native simulation.
- JNI create signature now carries direction and spread into ParticleEmitterConfig.
- Inspector exposes bounded controls for rate, lifetime, speed, direction and spread. Scene updates reconfigure the native handle only when the emitter signature changes, not every rendered frame.
- Current renderer intentionally supports one active native simulation: the first visible emitter owns the shared particle snapshot; additional emitter layers are not yet independent simulations.
- Physical-device behavior and this integration remain unverified until CI and device testing complete.


## Latest particle emitter work

- Commit e54614a wires the first visible emitter's saved v5 settings through JNI and into the native ParticleEmitterConfig; the inspector now edits emission rate, lifetime, speed, direction and spread.
- The preview currently runs one native simulation. First visible emitter owns it; other emitter layers do not create separate systems yet.
- CI #231 was superseded while Kotlin tests were running and did not produce an APK. CI #232 is queued for the JNI/UI integration.
- Native regression coverage now verifies zero-spread direction, angular cone limits and configured speed bounds; this test addition is in the next CI run.


## Multi-project storage API increment (awaiting CI)

- Added catalog enumeration with integrity and identity checks. Valid projects are sorted by name; corrupt or unsupported files are counted for a visible warning and left untouched.
- Added rename while preserving stable project IDs.
- Added duplicate with caller-provided independent ID and name.
- Added delete that refuses to remove unreadable/corrupt projects.
- Added regression tests for catalog ordering, corrupt-file preservation, rename, independent duplicate edits and guarded deletion.
- The Android Compose library UI is not yet connected; this increment is storage/domain work only.


## Latest project persistence work

- Project library UI supports create/open/rename/duplicate/delete, with corrupt-file preservation.
- Validated portable `.vgs` archive import/export is wired to Android document pickers.
- Scene edits are debounced for 900 ms and autosaved to app-private storage; manual Save remains available.
- The last active project ID is persisted in app-private preferences and restored at startup; a missing ID falls back to the local draft, while a corrupt project remains protected and is reported.
- Autosave reports storage failures rather than silently claiming success. Damaged existing files remain protected by the store's overwrite guard.
- CI validation for the latest changes is pending; do not claim a current APK until the full workflow succeeds.
