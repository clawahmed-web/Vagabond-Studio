# Graphics Engine

## 1. Scope

The engine renders interactive procedural scenes and provides reusable image-processing and animation primitives. It must degrade gracefully when a device lacks a preferred API or feature.

## 2. Backend abstraction

A backend-neutral `IRenderBackend` contract is defined for initialization, surface attachment/resizing, frame begin/submit, pause, release and shutdown. It exposes a capability snapshot. All backend calls are intended to run on a dedicated render thread.

## 3. OpenGL ES 2.0 preview — implemented foundation

The Android app now includes a real `GLSurfaceView` renderer using OpenGL ES 2.0:
- EGL context requests GLES 2.0 and the preview runs on GLSurfaceView's dedicated GL thread.
- Compiles and links app-shipped vertex and fragment shaders at context creation.
- Draws scene nodes from the validated scene snapshot, including first-pass flower, water, ice, glyph and point-cloud geometry.
- Uses direct native-order buffers, alpha blending and bounded vertex counts.
- Handles surface-size changes and recreates shader/buffer resources when EGL creates a new context.
- Reports the GL version and renderer string to the UI.
- The Compose `AndroidView` release callback first queues native particle-simulation cleanup on the GL thread, then pauses the preview, clears the active preview reference and prevents the Activity from retaining a detached `GLSurfaceView` after the composable is removed. The view also queues idempotent cleanup from `onDetachedFromWindow()` as a defensive fallback.
- The Activity clears its preview reference only when the released view is still the currently registered instance, avoiding an older view release clearing a newer preview.
- Keeps the GLES 2 feature optional at manifest level so the package is not filtered solely by that declaration.

The active GLES context is also queried on the GL thread for its reported API version, vendor, renderer, shading-language version, maximum texture size, vertex-attribute count, varying-vector count, fragment-uniform-vector count, combined texture-unit count and extension count. The current preview status surfaces a compact subset of these observed limits. This is a diagnostic inventory only: it does not select Vulkan, classify devices by brand, or claim that adaptive quality telemetry is complete.

The renderer consumes immutable scene snapshots and resolves parent-child world matrices once per frame. It supports first-pass user-authored layer types, per-layer transforms, opacity, tint and blend modes. It still does not implement imported textures, off-screen render targets or export.

## 4. Vulkan path

Vulkan remains planned. Enable it only after querying API version, required features, formats and driver behavior. Keep optional features behind capability flags. Manage descriptor pools, command buffers, synchronization and memory budgets explicitly. Handle surface recreation and device loss without corrupting project data.

## 5. OpenGL ES compatibility path

The initial implementation uses GLES 2.0 for broad device reach. Future render passes may use GLES 3.x features only after capability checks, with a GLES 2.0-safe fallback. Query extensions, precision and framebuffer capabilities; never assume desktop OpenGL features.

## 6. Scene graph

A scene contains ordered layers and nodes. Nodes have stable IDs, transforms, visibility, opacity, blend configuration and typed component data. Parent-child transforms must be deterministic. Avoid unbounded node counts and detect cycles during import.

The native scene graph validator checks node-count limits, duplicate/zero IDs, missing parents, non-finite transforms, invalid scale/opacity and hierarchy cycles. Parent-chain cycle detection is iterative, avoiding recursion depth risks on imported hierarchies. The Kotlin scene document validates serialized/UI-side data, including schema version, dimensions and parent references. The GLES renderer resolves visible world matrices for the complete scene once per frame, memoizing parent-chain results to avoid per-layer map rebuilds. Editing operations are handled by the separate immutable editor-state layer.

## 7. Particle system

A bounded deterministic CPU particle simulation is included as an engine primitive. It uses a seeded xorshift generator, configurable origin/emission/lifetime/speed/spread/acceleration, delta-time clamping and a hard allocation ceiling. A JNI bridge exposes create/update/destroy handles and writes bounded position/opacity triples directly into a reusable Kotlin direct FloatBuffer (no per-frame Java array allocation). The GLSurfaceView advances the simulation on its GL thread with delta time clamped to 50 ms, then packs the snapshot into its preallocated GLES vertex buffer. Particle capacity is bounded by the preview's configured count; a procedural Kotlin fallback is retained when the native library is unavailable. The JNI bridge passed the repository's native and Android CI pipeline; physical-device lifecycle, rendering and performance validation are still pending.

## 8. Water and ice

Water effects should use simplified shader paths on weaker GPUs. Reflection and refraction quality must be adjustable and may be replaced by stylized approximations. Ice uses procedural facets, normals and controlled highlights; avoid expensive geometry growth.

## 9. Flower systems

Represent petals, stems, buds and leaves as procedural components with bounded geometry. Growth and bloom are timeline-driven. Provide LOD variants and cached meshes where appropriate. The current six-petal preview is a renderer smoke-test scene, not the final Flame Lily or Higanbana artwork.

## 10. Image processing

Support validated image import, downscaling, color sampling and conversion to ASCII/glyph grids, pixel-art palettes and point clouds. Glyph rendering requires font fallback and Unicode shaping. Keep source images unchanged unless the user explicitly exports a transformed copy.

## 11. Animation

Use a monotonic timeline model with keyframes, interpolation and easing. Playback and export should use a fixed or explicitly selected time step for repeatability. Pause and resume must preserve timeline state.

## 12. Shader governance

Only app-shipped, reviewed shader assets are compiled. Validate shader version compatibility during build. Imported packs may select a known shader identifier and parameters, but may not supply arbitrary shader source.

## 13. Performance budgets

Every effect declares approximate CPU, GPU, memory and render-target costs. The quality manager can reduce particle count, resolution scale, reflection complexity, blur passes and update frequency. Enforce hard caps to avoid runaway allocations.


## Particle emitter settings and JNI

The scene format v5 stores rate, lifetime range, speed range, direction and angular spread. The preview passes those values through the JNI create call into the native `ParticleEmitterConfig`. The first visible emitter is the single simulation owner in this milestone; independent concurrent emitters are not implemented. Reconfiguration occurs on scene updates only when the selected emitter's configuration changes, not in the per-frame draw loop.


## Native emitter configuration regression coverage

Native tests assert that a zero-spread emitter follows its configured direction, a finite spread keeps particle velocities inside the configured angular cone, and particle speed remains within the configured minimum/maximum. The Android preview uses one active native emitter per scene for this milestone.


## Particle simulation regression coverage

The native test suite also exercises full-capacity behavior (including the absence of an accumulated emission backlog), fractional emission remainder reset on `clear()`, and removal of expired particles before replacement emission. These tests protect the bounded simulation lifecycle independently of Android rendering.


## JNI handle and buffer safety

Particle handles are positive opaque IDs. Allocation wraps safely at the signed JNI handle limit and skips IDs that are still live, so a counter rollover cannot silently replace another emitter. A failed native allocation returns handle zero; C++ exceptions are contained at the JNI boundary. Update rejects non-positive/stale handles and non-direct or undersized buffers before writing, while destroy treats invalid handles as a no-op. The registry remains mutex-protected because lifecycle calls and renderer updates cross the JNI boundary.


## Renderer selection and fallback boundary

The preview now evaluates a small backend-selection policy against the actual current EGL context before compiling the preview program. The only selectable backend is the implemented GLES 2.0 path. Missing or incompatible contexts produce an explicit no-backend diagnostic instead of a false success state. A Vulkan preference is deliberately mapped to GLES 2.0 with a visible fallback reason because no Vulkan renderer exists yet. This is a policy boundary and regression-tested fallback contract, not multi-backend rendering or Vulkan support.


## Backend status

The active renderer remains GLES2 on GLSurfaceView, including the M008 off-screen render-target path. `PreviewBackendController` now defines the UI-facing command and lifecycle boundary, but no Vulkan surface, loader/device probe, swapchain, or Vulkan rendering path exists yet.
