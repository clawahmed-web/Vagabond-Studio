# Acceptance Criteria

A release candidate is not accepted until the following criteria have evidence.

## Product
- [ ] User can create a project without writing code.
- [ ] User can add, edit, reorder and remove supported elements.
- [ ] Undo/redo and autosave/recovery work.
- [ ] All five starter scene families are represented by functioning scenes.
- [ ] Imported templates are validated before activation.
- [ ] Offline editing, saving and local export work.

## Graphics and performance
- [ ] Vulkan is selected only on devices where the required capabilities are present.
- [ ] OpenGL ES fallback works on the declared fallback test devices.
- [ ] Auto and Manual quality controls work without losing scene state.
- [ ] Frame pacing and memory are measured against the documented device matrix.
- [ ] Sustained thermal tests complete without unrecoverable failure.

## Data safety
- [ ] Interrupted writes do not destroy the last valid project.
- [ ] Invalid packs are rejected safely.
- [ ] No imported pack can execute arbitrary code.
- [ ] User projects are never silently deleted to free space.

## Export
- [ ] PNG export is valid and visually matches the preview within documented tolerances.
- [ ] GIF export is valid where implemented.
- [ ] MP4 export is valid where implemented and device/codec support is confirmed.
- [ ] Export cancellation and storage errors are handled.

## Distribution
- [ ] Release APK is signed and its hash is published.
- [ ] Clean install and upgrade paths are tested.
- [ ] Physical-device installation is verified.
- [ ] Build provenance and known limitations are documented.

A checkbox is not complete merely because a feature is planned or described. Attach test evidence to each completed criterion.
