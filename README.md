# Vagabond Studio

Vagabond Studio is an offline-first Android visual studio for creating, editing and exporting procedural animated scenes without writing code. It brings five creative families—Vagabond, Ice Flower, Koi Pond, Flame Lily and Higanbana—into one native Android application.

## Current implementation status

The development branch contains a Kotlin/Jetpack Compose editor, a native C++20/NDK/JNI core, an OpenGL ES 2.0 preview, six first-pass procedural scene node types, scene editing controls and local multi-project persistence with autosave and validated .vgs backup/restore.

Runtime GLES diagnostics, Android memory/thermal sampling, adaptive quality selection, bounded native particle budgets, GLES2 render-target scaling and display-aware frame scheduling are implemented. M008 passed Android CI #285 on commit `4e8217761180aa55efca8b891e3799f8393ace1f` ([workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51372646674)). The CI debug artifact archive is 16,397,124 bytes with SHA-256 `a3dffae5a0d7e432a9f2ef91259ad4a6e0ae30a08647d548f8027d4fafa25a7f`. This is archive metadata, not the extracted APK digest. There is no implemented Vulkan renderer, signed release APK or physical-device validation yet. See PROJECT_STATUS.md and TEST_REPORT.md.

## Product decisions

- **Platform:** Android is the primary deployment target.
- **Distribution:** Direct APK only; no app-store dependency.
- **Quality:** Automatic selection with manual Low, Balanced, High and Ultra controls.
- **Connectivity:** Core creation and editing work offline; online features are optional.
- **Audience:** Visual editor and declarative templates; no coding required for normal creative workflows.
- **Device coverage:** Broad Android compatibility, including low-memory devices where APIs permit. HONOR 400 Pro is not confirmed as the final test device.

## Architecture

- Kotlin and Jetpack Compose for UI and editor workflows.
- C++20, Android NDK and CMake for bounded native scene/particle operations.
- OpenGL ES 2.0 preview currently implemented on GLSurfaceView.
- Vulkan is planned, not implemented.
- App-private project files and validated declarative scene documents; no arbitrary imported code execution.

## Safety and preservation

- Offline project editing is not blocked by network access.
- Imported projects are size-, version-, checksum- and schema-validated.
- Corrupt project files are preserved for recovery; imports receive new IDs and cannot overwrite existing projects.
- User projects and assets are never deleted as a performance optimization.
- Upstream code and assets require license/provenance review; third-party artwork is not bundled without permission.

## Documentation

- Project status: PROJECT_STATUS.md
- Development roadmap: DEVELOPMENT_ROADMAP.md
- Changelog: CHANGELOG.md
- Test report: TEST_REPORT.md
- Next task: NEXT_TASK.md
- Product specification: docs/PRODUCT_SPEC.md
- Architecture: docs/ARCHITECTURE.md
- Vulkan readiness and backend integration: docs/VULKAN_READINESS.md
- Graphics engine: docs/GRAPHICS_ENGINE.md
- Adaptive quality: docs/QUALITY_SYSTEM.md
- Project storage: docs/PROJECT_STORAGE.md
- Scene editor: docs/SCENE_EDITOR.md
- Device compatibility: docs/DEVICE_COMPATIBILITY.md
- Source audit: docs/SOURCE_AUDIT.md

## Adaptive preview budgets

The selected quality profile configures bounded preview particle counts in both native simulation and GLES drawing: 96 / 256 / 768 / 2,000 for Low / Balanced / High / Ultra. Simulation stepping follows a bounded 30 / 45 / 60 updates-per-second budget.

## Profile-driven rendering

Low/Balanced render the scene into a scaled GLES2 framebuffer and composite it to the display; framebuffer or shader failures fall back to full resolution. Preview requests use a lifecycle-aware Choreographer scheduler with display-refresh-aware 30 / 45 / 60 FPS targets. These are scheduling targets, not guarantees of sustained physical-device FPS; hardware validation remains required.
