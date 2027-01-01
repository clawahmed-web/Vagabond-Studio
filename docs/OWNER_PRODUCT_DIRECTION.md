# Owner product direction amendment — visual Python creative studio

**Authority:** This document records the owner's explicit product correction and supersedes conflicting platform assumptions in earlier Android-only planning. It does not authorize deleting existing research or prototypes.

## Product definition

Vagabond Studio is a visual, no-code creative application for making 2D/3D-inspired shapes, illustrations, motion graphics and animations. A user must be able to create and animate without writing code manually. Python is a ready-to-use internal generation and automation engine; it is not a prerequisite for the user to know Python.

The product is not an Android/Vulkan-only application. Do not make C++ the only creation path. Preserve native rendering as an optional performance backend where useful, while the primary creation workflow is a visual editor backed by a safe Python scene-generation layer.

## User workflow

1. Create a project from blank canvas or a starter template.
2. Add shapes and objects from searchable categorized libraries.
3. Select objects on the canvas or in a scene/layers tree.
4. Edit transform, dimensions, fill, stroke, opacity, order, material-like style and animation properties through controls.
5. Add keyframes on a timeline, choose easing, preview, play, pause and scrub.
6. Save, reopen, duplicate and recover projects.
7. Export still images and supported animation/video formats.
8. Optionally inspect generated Python; code is an advanced view, never required for creation.

## Architecture direction

- Visual UI: canvas/viewport, object/layer tree, searchable shape library, contextual properties inspector, timeline/keyframe editor, preview controls, template browser, project library and export queue.
- Project model: versioned declarative scene graph containing objects, transforms, styles, assets, animation tracks and keyframes.
- Python engine: deterministic generator that translates validated scene commands into Python operations and render/export tasks. Keep generated Python inspectable and reproducible.
- Renderer: start with the simplest reliable 2D backend and add optional 3D/native acceleration behind an interface. Do not block product progress on Vulkan or Android NDK.
- Persistence: atomic project saves, versioned migrations, autosave checkpoints and recovery; never overwrite the only good copy.
- Extensibility: built-in templates and validated packs using declarative data, not executable imports.

## Safety and resource limits

Never execute arbitrary imported Python, user-provided scripts, shell commands or arbitrary shaders as part of project opening or preview. Accept only a versioned declarative command schema with strict allowlists, finite numeric values, bounded object counts, image dimensions, frame counts, memory estimates and render time. Reject unknown operations and malformed assets before processing. Generated code is output for inspection and is not automatically run from imported project files.

## Delivery priorities

1. Establish a cross-platform desktop-capable visual editor and a minimal 2D scene model.
2. Implement shape insertion, selection, transforms and property editing.
3. Add deterministic Python generation and a safe preview runner.
4. Add timeline, keyframes, easing and playback.
5. Add templates, project save/open/recovery and still-image export.
6. Add animation/video export and optional advanced 3D/native rendering.
7. Evaluate Android as an additional target only after the visual workflow is real and tested.

## Acceptance gates

- A new user can create a composition and animation without typing code.
- UI changes produce deterministic scene data and corresponding generated Python.
- Imported projects never execute arbitrary code.
- Preview, save/reopen, timeline playback and export have automated tests.
- Claims about Python execution, Blender, video encoding, builds or visual QA require direct run evidence.

## Repository correction required

Earlier README/specification documents describe an Android-native Vulkan/OpenGL ES studio and state no desktop Python/Pygame/ModernGL assumption. Keep that material as historical technical research where useful, but update the product spec, architecture, roadmap and status to this owner-approved direction before treating Android-native rendering as the primary product architecture.
