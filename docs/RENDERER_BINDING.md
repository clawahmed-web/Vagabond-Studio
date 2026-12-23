# Scene-to-OpenGL ES Preview Binding

## Implemented

The Compose editor now submits immutable `SceneDocument` snapshots to the `GLSurfaceView` render thread. Updates are queued with `queueEvent`, so the UI thread does not mutate renderer state directly.

The renderer supports these scene node types:
- `FLOWER`: draws the procedural flower geometry.
- `PARTICLE_EMITTER`: draws the animated point-particle preview.
- `WATER_SURFACE`: draws a segmented, undulating filled water band.
- `ICE_CRYSTAL`: draws an eight-facet crystalline shard.
- `IMAGE_GLYPH_FIELD`: draws a grid of abstract glyph marks using triangle geometry (image glyph textures are not implemented).
- `POINT_CLOUD`: draws a deterministic spiral distribution of GPU points.

The layer panel now supports selecting a node and adjusting X/Y position, scale, rotation, opacity, RGB tint and blend mode. Tint is validated in the scene model, persisted with the project and multiplied into vertex RGB in the GLES shader. The renderer passes tint channels as scalar uniforms, avoiding temporary per-node color-array allocations in the frame loop. Edits are validated by the scene domain model and immediately submitted to the GL thread. For supported nodes, the preview applies translation, scale and rotation through a shader transform matrix, multiplies vertex alpha by the node opacity, and ignores nodes marked invisible. An empty scene uses the original renderer smoke-test composition.

## Explicit limitations

Parent-child transforms are now composed in root-to-child order, including inherited translation, scale and rotation. A hidden node or hidden ancestor suppresses that node in the preview. RGB tint and three per-layer blend modes are supported: Normal alpha compositing, Multiply and Additive. The modes use OpenGL ES 2.0 blend factors and retain scene layer order. Material, texture and particle-emitter parameters are not yet editable or consumed by the preview. The current glyph field is procedural geometry, not an imported image or font renderer. The water and ice shapes are first-pass primitives, not physically simulated effects. The native C++ scene graph and particle simulation are not yet connected to this GLES renderer; the current preview is Kotlin/GLES.

## Geometry validation

Procedural mesh generation is isolated in the pure Kotlin `SceneGeometry` module, separate from Android and GLES APIs. JVM tests assert exact vertex counts, finite vertex components, normalized color channels, deterministic point-cloud output and preview-bound point positions. These tests validate geometry data contracts; they do not replace GPU/device rendering tests.

## Validation status

The CI must validate the extracted geometry module, RGB tint rendering path, blend-mode rendering selection and storage format v3 migration tests. Physical-device rendering/context-loss testing has not yet been performed.

## Threading and lifecycle

- Scene snapshots are passed to the GL thread through `GLSurfaceView.queueEvent`.
- EGL resource creation remains in `onSurfaceCreated`.
- Surface viewport updates remain in `onSurfaceChanged`.
- Scene drawing happens in `onDrawFrame`.
- The Android activity forwards resume/pause to the preview surface.

## Validation status

The renderer now has source implementations for all six scene node types, including the four new procedural geometries. Hierarchical transform unit tests cover parent scale/translation composition, inherited rotation and ancestor visibility. CI verification for the geometry follow-up is pending, and physical-device rendering/context-loss testing has not yet been performed.
