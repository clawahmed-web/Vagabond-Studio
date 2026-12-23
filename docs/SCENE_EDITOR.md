# Scene Editor Foundation

## Current behavior

The first Compose editor screen exposes a layer list without requiring code:
- Add Flower, Water, Ice, Particle Emitter, Glyph Field and Point Cloud nodes.
- Reorder a selected layer up or down.
- Toggle the layer's visibility flag.
- Remove a layer; removing a parent removes all descendants to prevent dangling parent references.
- Undo and redo edits using immutable scene snapshots.

The domain layer is independent of Compose and validates every candidate document before accepting an edit. Node IDs are stable and cannot be changed by the update operation. History is bounded to 50 snapshots.

## Current limitations

- The layer list is held in memory while editing. The current single local draft can now be explicitly saved and recovered on next launch; unsaved edits are still lost if the process terminates.
- The live OpenGL ES preview now consumes scene snapshots from the editor on its dedicated GL thread. Flower, Particle Emitter, Water Surface, Ice Crystal, Glyph Field and Point Cloud nodes now have first-pass GLES preview geometry. The procedural Water/Ice/Glyph/Point Cloud shapes are visual placeholders, not final effect simulation or imported glyph assets; see [RENDERER_BINDING.md](RENDERER_BINDING.md).
- The property inspector adjusts X/Y position, scale, rotation, opacity and independent red/green/blue tint channels. Tint values are validated, participate in undo/redo, persist in storage format v3, and render through the GLES shader. Older format-v1 and v2 projects remain readable; v1 receives white tint defaults and both legacy formats default to Normal blending. Each layer can select Normal, Multiply or Additive blending.
- The first persistence milestone stores one fixed local draft only; there is no multi-project library, autosave, rename, duplicate or delete workflow.
- There is no timeline, keyframe editor, grouping UI or multi-select.
- Undo/redo snapshots are bounded by count, not yet by measured memory cost.

## Next editor milestones

1. Refine procedural geometry and add effect-specific parameters for Water, Ice, Glyph Field and Point Cloud nodes.
2. Expand the inspector with blend mode, material and effect-specific controls, with validated domain updates.
3. Expand the first local-draft storage implementation into a multi-project library with autosave and crash-recovery tests.
4. Add selection, grouping and layer drag/reorder.
5. Add timeline/keyframes after the static editor model is stable.


## Local draft persistence

An explicit Save Project action writes the current validated scene to app-private storage. Startup attempts to restore the same local draft. The versioned storage envelope includes a checksum, bounded payload, strict scene validation and atomic replacement. If a stored draft is corrupt or unsupported, the app reports the error and disables saving over it. See [PROJECT_STORAGE.md](PROJECT_STORAGE.md).
