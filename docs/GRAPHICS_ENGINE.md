# Graphics Engine

## 1. Scope

The engine renders interactive procedural scenes and provides reusable image-processing and animation primitives. It must degrade gracefully when a device lacks a preferred API or feature.

## 2. Backend abstraction

A backend-neutral `IRenderBackend` contract is now defined for initialization, surface attachment/resizing, frame begin/submit, pause, release and shutdown. It also exposes a capability snapshot. Concrete Vulkan and OpenGL ES implementations are not yet present.

All backend calls must run on a dedicated render thread. Android surface lifecycle changes must be serialized with renderer teardown and recreation.

## 3. Vulkan path

Use Vulkan only when the device advertises a usable implementation and the required feature set is available. Keep optional features behind capability flags. Manage descriptor pools, command buffers, synchronization and memory budgets explicitly. Handle surface recreation and device loss without corrupting project data.

## 4. OpenGL ES path

Provide a fallback renderer using the highest suitable OpenGL ES version supported by the device. Query extensions and shader precision. Avoid assuming desktop OpenGL features. Maintain simpler shader variants for lower-end hardware.

## 5. Scene graph

A scene contains ordered layers and nodes. Nodes have stable IDs, transforms, visibility, opacity, blend configuration and typed component data. Parent-child transforms must be deterministic. Avoid unbounded node counts and detect cycles during import.

The first native scene graph data model now includes stable numeric IDs, parent references, transforms, opacity and visibility. Its validator checks node-count limits, duplicate/zero IDs, missing parents, non-finite transforms, invalid scale/opacity and hierarchy cycles. A corresponding Kotlin scene document validates the serialized/UI-side model. These are data-validation foundations; rendering, transforms-to-world matrices and editing operations remain future work.

## 6. Particle system

A bounded deterministic CPU particle simulation is now included as an engine primitive. It uses a seeded xorshift generator, configurable origin/emission/lifetime/speed/spread/acceleration, delta-time clamping and a hard allocation ceiling. It exposes particle state to a future renderer but does not draw particles or upload GPU buffers yet.

The particle system is intentionally conservative: scene-specific budgets must be selected by the quality manager. Do not copy desktop source particle counts as mobile defaults.

## 7. Water and ice

Water effects should use simplified shader paths on weaker GPUs. Reflection and refraction quality must be adjustable and may be replaced by stylized approximations. Ice uses procedural facets, normals and controlled highlights; avoid expensive geometry growth.

## 8. Flower systems

Represent petals, stems, buds and leaves as procedural components with bounded geometry. Growth and bloom are timeline-driven. Provide LOD variants and cached meshes where appropriate.

## 9. Image processing

Support validated image import, downscaling, color sampling and conversion to ASCII/glyph grids, pixel-art palettes and point clouds. Glyph rendering requires font fallback and Unicode shaping. Keep source images unchanged unless the user explicitly exports a transformed copy.

## 10. Animation

Use a monotonic timeline model with keyframes, interpolation and easing. Playback and export should use a fixed or explicitly selected time step for repeatability. Pause and resume must preserve timeline state.

## 11. Shader governance

Only app-shipped, reviewed shader assets are compiled. Validate shader version compatibility during build. Imported packs may select a known shader identifier and parameters, but may not supply arbitrary shader source.

## 12. Performance budgets

Every effect declares approximate CPU, GPU, memory and render-target costs. The quality manager can reduce particle count, resolution scale, reflection complexity, blur passes and update frequency. Enforce hard caps to avoid runaway allocations.
