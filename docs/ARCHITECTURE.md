# Architecture

## 1. Architectural goals

- Native Android application with a clear boundary between UI, project data and rendering.
- Offline-first storage and resilient lifecycle handling.
- Graphics backend abstraction to support Vulkan and OpenGL ES.
- Testable domain logic and deterministic scene serialization.
- No arbitrary code execution from imported templates or packs.

## 2. Proposed repository layout

```text
android/
  app/
  core/
    common/
    model/
    database/
    preferences/
    storage/
    network/
  feature/
    home/
    studio/
    templates/
    assets/
    projects/
    export/
    settings/
  data/
    repository/
    local/
    remote/
  design-system/
engine/
  native/
    core/
    renderer/
    vulkan/
    opengl/
    particles/
    image-processing/
    animation/
    scene-graph/
    export/
  shaders/
  bridge/
packs/
  vagabond/
  ice-flower/
  koi-pond/
  flame-lily/
  higanbana/
tools/
  asset-validator/
  template-validator/
  benchmark/
tests/
  unit/
  integration/
  graphics/
  performance/
  compatibility/
  export/
docs/
```

## 3. Android layer

Kotlin + Jetpack Compose owns navigation, editor controls, accessibility, project workflows and settings. ViewModels expose immutable UI state using StateFlow. Coroutines isolate IO and long-running operations. Android lifecycle events are forwarded to the rendering surface so the engine can release and restore GPU resources safely.

## 4. Domain and data layers

Domain models describe projects, scenes, layers, assets, templates, keyframes and export jobs independently of UI frameworks. Repositories coordinate Room metadata, app-private files and optional remote catalog data. DataStore stores user preferences. Large binary assets should not be placed in SQLite.

Project writes must be transactional where possible. Use versioned serialization and migrations. Autosave should write recoverable checkpoints rather than replacing the only valid project copy.

## 5. Native engine boundary

A narrow JNI bridge passes validated, versioned data and explicit commands between Kotlin and C++. Avoid exposing raw pointers or long-lived Java object references to engine code. Native errors are translated into structured error codes and surfaced to the UI.

## 6. Rendering backends

Define a backend-neutral renderer interface for resource creation, command submission, synchronization, readback and teardown. Vulkan is preferred when supported and stable. OpenGL ES is a fallback, not an assumption that every device supports the same feature set. Select the backend after querying actual device capabilities.

## 7. Threading model

- Main thread: UI only; no blocking decode, compilation or export.
- IO dispatcher: file and database operations.
- Worker dispatcher: image processing and CPU simulation.
- Render thread: graphics context and frame submission.
- Export worker: bounded background rendering, respecting Android background execution limits.

All queues must be bounded. Cancellation and lifecycle shutdown must release resources.

## 8. Asset and template trust boundary

Treat imported files as untrusted. Validate file size, dimensions, format, metadata and resource budgets. Templates are declarative and schema-validated. Do not load executable scripts, dynamic libraries, arbitrary shader source or remote code from packs. Shaders shipped with the app are reviewed and versioned.

## 9. Networking

Remote access is limited to explicit catalog, download and update workflows over HTTPS. Local project editing must remain available when offline or when a server is unavailable. Verify downloaded content integrity and use signed manifests for official packs.

## 10. Observability

Use structured logs with privacy-conscious redaction. Record backend selection, capability tier, frame-time aggregates, memory-pressure events and recoverable export failures. Do not log imported image contents, personal file paths or sensitive user content.


## Preview backend boundary

The UI-facing preview contract is `PreviewBackendController`. The current implementation is `StudioGlSurfaceView` using OpenGL ES 2.0. The contract separates scene/quality/lifecycle commands from the concrete Android surface; it is not a Vulkan implementation. A future Vulkan backend requires its own native-window surface lifecycle and render thread. See [Vulkan readiness](VULKAN_READINESS.md).
