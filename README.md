# Vagabond Studio

> **Owner-approved product direction:** this is a visual no-code creative studio with Python as its internal generation engine, not an Android/Vulkan-only product. See [OWNER_PRODUCT_DIRECTION.md](docs/OWNER_PRODUCT_DIRECTION.md). Earlier Android/native documents are historical research until reconciled with this direction.

Vagabond Studio is an offline-first Android creative studio for building animated, particle-driven and image-derived visual scenes. It consolidates five visual experiment families—Vagabond, Ice Flower, Koi Pond, Flame Lily and Higanbana—behind one native Android application and a reusable graphics engine.

## Project status

**Stage:** Foundation / product and architecture specification  
**Android application:** Not yet implemented  
**APK:** Not yet built or tested  
**Source-port status:** Not started; source licenses and assets must be audited first

See [PROJECT_STATUS.md](PROJECT_STATUS.md) and [docs/ROADMAP.md](docs/ROADMAP.md).

## Product principles

- Offline creation, editing, saving and local export are core capabilities.
- Online services are optional and must not block local workflows.
- Prefer native Android components and a native graphics engine; do not assume desktop Python/Pygame/ModernGL code can run unchanged on Android.
- Use Vulkan when supported and a tested OpenGL ES fallback where appropriate.
- Adapt quality to device capability and thermal state, while allowing manual overrides.
- Importable templates are declarative data, never arbitrary executable code.
- Preserve user projects; never silently discard or overwrite user content.
- Reuse code and assets only after reviewing each source repository's license and provenance.

## Source inspiration

The intended source projects are the public repositories `koinoxlovesentropy/vagabond`, `ice-flower`, `koi-pond`, `flame-lily` and `higanbana`. They are separate projects and are not presumed to grant compatible reuse rights. A source and asset audit is a release gate.

## Proposed technology

- Kotlin and Jetpack Compose for Android UI.
- C++ with Android NDK and CMake for performance-critical engine components.
- Vulkan with OpenGL ES fallback.
- GLSL shaders, with SPIR-V compilation for Vulkan pipelines.
- Room/SQLite for project metadata; app-private files for project assets.
- DataStore for preferences; Kotlin coroutines and Flow for asynchronous work.
- HTTPS for optional template and pack downloads.

## Build status

Build instructions will be added with the first compilable Android Gradle project. Until then, this repository contains specifications, not a buildable APK.

## Documentation

- [Product specification](docs/PRODUCT_SPEC.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Graphics engine](docs/GRAPHICS_ENGINE.md)
- [Adaptive quality](docs/QUALITY_SYSTEM.md)
- [Template format and safety](docs/TEMPLATE_FORMAT.md)
- [Device compatibility](docs/DEVICE_COMPATIBILITY.md)
- [Test plan](docs/TEST_PLAN.md)
- [Acceptance criteria](docs/ACCEPTANCE_CRITERIA.md)
- [Roadmap](docs/ROADMAP.md)
