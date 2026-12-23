# Test Plan

## 1. Test layers

- Unit: domain models, serialization, validators, quality policy and math.
- Native host: CMake/CTest checks for scene graph validation, hierarchy cycles, invalid values, particle bounds, deterministic seeds and invalid delta-time handling.
- Integration: repositories, database migrations, file storage and JNI boundary.
- Graphics: backend initialization, shader variants, surface lifecycle and readback. Add physical-device checks for GLSurfaceView context creation, shader compile/link, pause/resume and context recreation.
- UI: navigation, editor controls, accessibility and state restoration.
- Performance: frame pacing, memory, export duration and thermal behavior.
- Compatibility: physical devices across memory tiers, GPU vendors and API levels.
- Security: malformed archives, path traversal, oversized images, untrusted template fields and network integrity.

## 2. Core scenarios

1. Install, launch and complete first-run flow.
2. Launch the OpenGL ES flower/particle preview, background/foreground the app, rotate/resize the surface and verify context recreation.
3. Create a blank project and each of the five starter scenes.
4. Add, edit, reorder and remove scene elements.
4. Undo and redo changes.
5. Save, force-stop, relaunch and recover the project.
6. Import valid and invalid images.
7. Import valid, malformed, oversized and incompatible templates.
8. Switch Auto and Manual quality without losing scene state.
9. Export still image and supported animation formats.
10. Disable network and verify local workflows continue.
11. Background and foreground the app during preview and export.
12. Exercise low-memory and thermal-pressure behavior.

## 3. Performance sessions

Run short benchmarks and sustained 30–60 minute sessions. Track frame-time percentiles, dropped frames, memory high-water mark, thermal state, battery impact and export stability. Test simple and worst-case bounded scenes.

## 4. Failure and recovery

Inject storage-full conditions, interrupted writes, app process death, corrupt project metadata, renderer context loss, failed downloads and export cancellation. Confirm that recovery paths preserve the last valid project.

## 5. Release evidence

Every release candidate should record commit SHA, build variant, APK hash, toolchain versions, device matrix, test outcomes and known issues. Do not describe a test as passed without recorded evidence.
