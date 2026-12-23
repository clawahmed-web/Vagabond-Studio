# Scene-to-OpenGL ES Preview Binding

## Implemented

The Compose editor now submits immutable `SceneDocument` snapshots to the `GLSurfaceView` render thread. Updates are queued with `queueEvent`, so the UI thread does not mutate renderer state directly.

The renderer supports these scene node types:
- `FLOWER`: draws the procedural flower geometry.
- `PARTICLE_EMITTER`: draws the animated point-particle preview.

For supported nodes, the preview applies node translation, scale and rotation through a shader transform matrix, and ignores nodes marked invisible. An empty scene uses the original renderer smoke-test composition.

## Explicit limitations

The following node types remain editable in the scene document but are not yet rendered:
- `WATER_SURFACE`
- `ICE_CRYSTAL`
- `IMAGE_GLYPH_FIELD`
- `POINT_CLOUD`

Parent-child transforms are not yet composed. Color, opacity, blend mode, material, texture and particle-emitter parameters are not yet editable or consumed by the preview. The native C++ scene graph and particle simulation are not yet connected to this GLES renderer; the current preview is Kotlin/GLES.

## Threading and lifecycle

- Scene snapshots are passed to the GL thread through `GLSurfaceView.queueEvent`.
- EGL resource creation remains in `onSurfaceCreated`.
- Surface viewport updates remain in `onSurfaceChanged`.
- Scene drawing happens in `onDrawFrame`.
- The Android activity forwards resume/pause to the preview surface.

## Validation status

The renderer binding is source-implemented. CI build/test verification for the latest commit is pending, and physical-device rendering/context-loss testing has not yet been performed.
