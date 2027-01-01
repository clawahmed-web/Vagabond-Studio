# Vagabond Studio

Vagabond Studio is a **visual no-code creative studio** for building scenes, shapes and animations without manually writing code. Users work through a canvas, shape library, property inspector, timeline and keyframes. Python is the internal declarative engine that evaluates validated scene operations and supports preview/export workflows; it is not the user's authoring surface.

## Product direction

- Visual scene creation and editing; code view is optional, never required.
- Shape and effect libraries, properties, layers, templates and timeline/keyframes.
- Deterministic preview and animation playback through the internal Python evaluator.
- Project save/open, recovery and export of still images and animations.
- Declarative, schema-validated templates and commands only.
- Imported scripts, arbitrary shaders and native libraries are never executed.
- Offline-first editing; Android/native rendering is a delivery target, not the only creation path.
- Device-aware performance tiers for lower-powered hardware.

## Current implementation checkpoint

The repository contains an early browser canvas with rectangle, circle, line and text primitives, selection/dragging, a property inspector, bounded scene JSON import/export and SVG export. Timeline authoring controls support bounded x/y/rotation/opacity keyframes and separate timeline JSON export. New Scene and Open JSON clear stale timeline tracks.

These are incremental authoring foundations, not a finished editor. Live Python/browser integration, deterministic playback, undo/redo, layers, built-in templates, unified project persistence/recovery, PNG/GIF/MP4 export and Android delivery remain incomplete.

## Verification

The M023 scene-model/preview Python workflow passed on code/test head `bc54eba04d9277bb37c2ea4f015c64c14864f4c7` (run 53054040959). Later M023 commits update documentation only. This does not claim browser visual QA, live Python integration, playback, Blender execution, APK build, device validation or video export.

See [PROJECT_STATUS.md](PROJECT_STATUS.md), [docs/PRODUCT_SPEC.md](docs/PRODUCT_SPEC.md), [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), and [docs/ROADMAP.md](docs/ROADMAP.md) for detailed scope and evidence.
