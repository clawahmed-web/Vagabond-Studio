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

- The layer list is in-memory only and is lost when the process is terminated.
- The live OpenGL ES preview currently renders its own renderer smoke-test scene; it does not consume the editable layer list yet.
- There is no property inspector for position, scale, rotation, opacity, color or effect-specific parameters.
- There is no timeline, keyframe editor, grouping UI or multi-select.
- Undo/redo snapshots are bounded by count, not yet by measured memory cost.

## Next editor milestones

1. Connect scene nodes to renderable scene components.
2. Add a property inspector with validated numeric ranges and color controls.
3. Add durable project storage and recovery before adding complex editor workflows.
4. Add selection, grouping and layer drag/reorder.
5. Add timeline/keyframes after the static editor model is stable.
