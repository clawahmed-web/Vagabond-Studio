# Architecture

## 1. Architectural goals

- The primary product is a visual no-code creative studio. A user creates scenes by choosing tools, shapes, properties, templates and keyframes; writing code is never required.
- Keep the authoring model platform-neutral and deterministic.
- Python is the internal declarative scene, validation, frame-evaluation and export engine. It is not a user-facing coding requirement.
- Browser/desktop editor and Android delivery surfaces consume the same versioned project model.
- Android/native rendering is a delivery and performance layer, not the only creation path.
- Offline project creation and recovery are first-class.
- Imported templates and assets are untrusted; never execute imported scripts, dynamic libraries or arbitrary shaders.

## 2. Product layers

### Visual authoring layer
The editor provides:
- Canvas and scene selection.
- Shape/asset library.
- Property inspector.
- Timeline, tracks and keyframes.
- Preview and playback controls.
- Template browser.
- Project open/save/recovery and export queue.

The editor emits validated declarative commands and versioned scene/timeline JSON. Users may optionally inspect generated Python, but the normal workflow must not require code editing.

### Python engine layer
Python owns the canonical implementation of:
- Scene and timeline schema validation.
- Resource and operation budgets.
- Deterministic keyframe evaluation.
- Scene snapshot generation.
- SVG and other bounded export backends.
- Project migration and offline tooling.

The browser must not silently fork the canonical animation semantics. A local bridge, worker or explicit export/import protocol must pass declarative data to the Python engine and return structured results. No imported project content is executed as Python.

### Delivery adapters
- Browser/desktop: visual editor and local Python integration.
- Android: Kotlin/Jetpack Compose UI, project storage and a reviewed native rendering adapter where required.
- Native renderer: optional optimized backend consuming validated scene snapshots; it is not the exclusive authoring engine.

## 3. Repository layout

```text
editor/
  browser/
  shared/
engine/
  python/
    scene/
    timeline/
    preview/
    export/
  native/
    core/
    renderer/
    vulkan/
    opengl/
android/
  app/
  core/
  feature/
  storage/
  export/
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
  browser/
  graphics/
  performance/
  compatibility/
  export/
docs/
```

The existing repository paths may evolve incrementally; do not move or rename working files solely to match this proposed layout.

## 4. Declarative project model

A project contains versioned scene data and a separate timeline:
- Scene: bounded object list, stable IDs, supported shape types, finite transforms, safe colors and bounded text.
- Timeline: version, FPS, duration and bounded tracks.
- Track: object ID, allowlisted property and strictly increasing frame/value keys.
- Assets: explicit metadata, size and provenance; no executable payloads.

Validate all data at every trust boundary. Reject unknown fields, duplicate IDs, non-finite numbers, out-of-range values, excessive counts, oversized files and unsupported asset types. Keep scene JSON and timeline JSON independently consumable by the Python engine.

## 5. Python engine boundary

Use explicit function/CLI or local IPC contracts with:
- Versioned request and response schemas.
- Finite operation and execution-time budgets.
- Bounded input/output sizes.
- Structured error codes.
- Cancellation and cleanup.
- No shell interpolation of user-controlled values.
- No eval, exec, dynamic imports or arbitrary script execution from projects.

The UI should display a clear error and preserve the last valid project when validation or rendering fails.

## 6. Android delivery architecture

Kotlin + Jetpack Compose owns Android navigation, editor controls, accessibility, project workflows and settings. ViewModels expose immutable UI state using StateFlow. Coroutines isolate IO and long-running work. Android lifecycle events are forwarded to a rendering surface so GPU resources can be released and restored safely.

Room stores project metadata; large binary assets remain in app-private files. DataStore stores preferences. Project writes use versioned serialization and recoverable checkpoints rather than replacing the only valid copy.

## 7. Native renderer boundary

A narrow JNI bridge passes validated, versioned scene snapshots and explicit render commands. Avoid exposing raw pointers or long-lived Java object references. Native errors become structured error codes.

Define a backend-neutral renderer interface for resource creation, command submission, synchronization, readback and teardown. Vulkan may be preferred when supported and stable; OpenGL ES is a tested fallback. Select a backend from observed device capabilities, not assumptions.

## 8. Threading and resource model

- UI thread: interaction and presentation only.
- IO worker: project and asset files.
- Python worker/local bridge: validation, frame evaluation and export.
- Render thread: graphics context and frame submission.
- Export worker: bounded background rendering.

All queues, scene sizes, image dimensions, frame counts, memory use and export duration must have explicit budgets. Cancellation and lifecycle shutdown must release resources.

## 9. Asset and template trust boundary

Treat imported files as untrusted. Validate file size, dimensions, format, metadata and resource budgets. Templates are declarative and schema-validated. Do not load executable scripts, dynamic libraries, arbitrary shader source or remote code from packs. Shaders shipped with the app are reviewed and versioned.

## 10. Networking

Remote access is limited to explicit catalog, download and update workflows. Core editing, preview, save and recovery must work offline. Downloads require provenance, size limits, hashes and user-visible consent.

## 11. Testing strategy

- Python unit tests for scene, timeline, frame evaluation and renderers.
- Browser contract and interaction tests for editor controls.
- Cross-layer contract tests using the same scene/timeline fixtures.
- Android unit/instrumentation tests for storage, lifecycle and UI.
- Native renderer tests on supported device/API combinations.
- Export validation for dimensions, frame counts, file sizes and cleanup.

A static HTML test does not prove browser visual QA. Python CI does not prove Android builds or physical-device behavior. Report each evidence class separately.

## 12. Acceptance gates

Do not claim a feature accepted until its relevant evidence exists:
1. Source implementation.
2. Unit/contract tests on exact SHA.
3. Browser or Android UI verification where applicable.
4. Python engine integration.
5. Export and recovery validation.
6. Device/performance validation for the target delivery platform.


## 13. Browser-to-Python bridge integration gate (M061 audit)
The current loopback preview host is a POST-only HTTP server. It binds to an ephemeral `127.0.0.1` port, requires an exact Origin and an in-memory session token, and intentionally emits no CORS headers. The current editor smoke serves `editor/index.html` separately on its own local port. A browser page on that separate origin cannot read the preview host response under the same-origin policy.

Do not work around this by enabling broad CORS, putting the token in a URL, persisting it in browser storage, or weakening Origin checks. The integration must first establish a trusted same-origin bootstrap:
- Serve the editor and the fixed preview endpoint from one loopback origin, or use another reviewed local IPC design with an explicit browser integration contract.
- Deliver a fresh session token only to the trusted editor instance through a non-URL, non-persistent bootstrap channel.
- Keep the server IPv4-loopback-only, validate exact Origin/session before reading the body, and retain request/response byte, time and scene-operation budgets.
- Keep preview requests declarative: version, validated scene, validated timeline and frame only. Never execute imported project code.
- Add a real browser-to-Python integration test that starts the host, obtains the trusted bootstrap, requests a frame, and asserts the returned Python-evaluated snapshot. A mocked fetch or Python-only socket test is not sufficient.
- Until that test passes on the exact commit, the editor must continue to report that the Python bridge is not connected; browser playback must not be described as Python-backed.
