# Vagabond Studio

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

An initial Android Gradle/Compose application, JNI bridge, native scene/particle core and OpenGL ES preview now exist on the development branch. A first explicit local-draft save/recovery implementation and initial editor-to-GLES scene binding are under CI validation on `feature/project-persistence`. A baseline debug APK was built by CI before the latest preview/editor additions; it is not evidence for the current source. See [PROJECT_STATUS.md](PROJECT_STATUS.md) for exact validation boundaries.

## Documentation

- [Product specification](docs/PRODUCT_SPEC.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Graphics engine](docs/GRAPHICS_ENGINE.md)
- [Device compatibility](docs/DEVICE_COMPATIBILITY.md)
- [OpenGL ES preview implementation](docs/GRAPHICS_ENGINE.md#3-opengl-es-20-preview--implemented-foundation)
- [Scene editor foundation](docs/SCENE_EDITOR.md)
- [Local project storage](docs/PROJECT_STORAGE.md)
- [Scene-to-renderer binding](docs/RENDERER_BINDING.md)
- [Adaptive quality](docs/QUALITY_SYSTEM.md)
- [Initial performance budgets](docs/PERFORMANCE_BUDGETS.md)
- [Template format and safety](docs/TEMPLATE_FORMAT.md)
- [Device compatibility](docs/DEVICE_COMPATIBILITY.md)
- [Test plan](docs/TEST_PLAN.md)
- [Native engine tests](docs/NATIVE_TESTS.md)
- [Acceptance criteria](docs/ACCEPTANCE_CRITERIA.md)
- [Roadmap](docs/ROADMAP.md)
