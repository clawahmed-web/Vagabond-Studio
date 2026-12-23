# Graphics Engine

## 1. Scope

The engine renders interactive procedural scenes and provides reusable image-processing and animation primitives. It must degrade gracefully when a device lacks a preferred API or feature.

## 2. Backend abstraction

A backend-neutral `IRenderBackend` contract is defined for initialization, surface attachment/resizing, frame begin/submit, pause, release and shutdown. It exposes a capability snapshot. All backend calls are intended to run on a dedicated render thread.

## 3. OpenGL ES 2.0 preview — implemented foundation

The Android app now includes a real `GLSurfaceView` renderer using OpenGL ES 2.0:
- EGL context requests GLES 2.0 and the preview runs on GLSurfaceView's dedicated GL thread.
- Compiles and links app-shipped vertex and fragment shaders at context creation.
- Draws geometry generated from the six editable scene layer types (Flower, Water, Ice, Particle Emitter, Glyph Field and Point Cloud); the six-petal flower and 96 animated points remain the empty-scene starter preview.
- Uses direct native-order buffers, alpha blending and per-buffer vertex caps (50,001 vertices) to bound preview allocations.
- Receives scene updates through `queueEvent`, so mutable renderer state is updated on the GL thread.
- Applies layer visibility, position, scale, rotation, RGB color and opacity to generated preview vertices.
- Handles surface-size changes and recreates shader/buffer resources when EGL creates a new context.
- Reports the GL version and renderer string to the UI.
- Keeps the GLES 2 feature optional at manifest level so the package is not filtered solely by that declaration.

This is a preview renderer, not yet the full scene renderer. It consumes editable Kotlin scene nodes but does not yet evaluate hierarchical world transforms, textures, off-screen render targets, the C++ particle simulation or export.

## 4. Vulkan path

Vulkan remains planned. Enable it only after querying API version, required features, formats and driver behavior. Keep optional features behind capability flags. Manage descriptor pools, command buffers, synchronization and memory budgets explicitly. Handle surface recreation and device loss without corrupting project data.

## 5. OpenGL ES compatibility path

The initial implementation uses GLES 2.0 for broad device reach. Future render passes may use GLES 3.x features only after capability checks, with a GLES 2.0-safe fallback. Query extensions, precision and framebuffer capabilities; never assume desktop OpenGL features.

## 6. Scene graph

A scene contains ordered layers and nodes. Nodes have stable IDs, transforms, visibility, opacity, blend configuration and typed component data. Parent-child transforms must be deterministic. Avoid unbounded node counts and detect cycles during import.

The native scene graph validator checks node-count limits, duplicate/zero IDs, missing parents, non-finite transforms, invalid scale/opacity and hierarchy cycles. Parent-chain cycle detection is iterative, avoiding recursion depth risks on imported hierarchies. The Kotlin scene document validates serialized/UI-side data, including schema version, dimensions and parent references, using an iterative O(n) tri-state cycle walk. World-matrix evaluation for parent-child transforms remains future work.

## 7. Particle system

A bounded deterministic CPU particle simulation is included as an engine primitive. It uses a seeded xorshift generator, configurable origin/emission/lifetime/speed/spread/acceleration, delta-time clamping and a hard allocation ceiling. It exposes particle state to a future renderer but is not yet connected to the OpenGL preview or GPU buffers.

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
