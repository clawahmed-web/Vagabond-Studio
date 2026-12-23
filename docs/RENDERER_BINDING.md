# Scene-to-OpenGL ES Preview Binding

## Implemented

The Compose editor now submits immutable `SceneDocument` snapshots to the `GLSurfaceView` render thread. Updates are queued with `queueEvent`, so the UI thread does not mutate renderer state directly.

The renderer supports these scene node types:
- `FLOWER`: draws the procedural flower geometry.
- `PARTICLE_EMITTER`: draws the animated point-particle preview.

The layer panel now supports selecting a node and adjusting X/Y position, scale, rotation and opacity. Edits are validated by the scene domain model and immediately submitted to the GL thread. For supported nodes, the preview applies translation, scale and rotation through a shader transform matrix, multiplies vertex alpha by the node opacity, and ignores nodes marked invisible. An empty scene uses the original renderer smoke-test composition.

## Explicit limitations

The following node types remain editable in the scene document but are not yet rendered:
- `WATER_SURFACE`
- `ICE_CRYSTAL`
- `IMAGE_GLYPH_FIELD`
- `POINT_CLOUD`

Parent-child transforms are now composed in root-to-child order, including inherited translation, scale and rotation. A hidden node or hidden ancestor suppresses that node in the preview. Color, blend mode, material, texture and particle-emitter parameters are not yet editable or consumed by the preview. The native C++ scene graph and particle simulation are not yet connected to this GLES renderer; the current preview is Kotlin/GLES.

## Threading and lifecycle

- Scene snapshots are passed to the GL thread through `GLSurfaceView.queueEvent`.
- EGL resource creation remains in `onSurfaceCreated`.
- Surface viewport updates remain in `onSurfaceChanged`.
- Scene drawing happens in `onDrawFrame`.
- The Android activity forwards resume/pause to the preview surface.

## Validation status

The renderer binding, basic transform/opacity inspector and hierarchical transform resolver are source-implemented. Unit tests cover parent scale/translation composition, inherited rotation and ancestor visibility. CI verification for this follow-up commit is pending, and physical-device rendering/context-loss testing has not yet been performed.
