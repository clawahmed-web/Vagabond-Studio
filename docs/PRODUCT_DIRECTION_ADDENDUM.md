# Product Direction Addendum — Visual No-Code Studio

Date: 2027-01-02
Applies to: Vagabond Studio product direction; this addendum does not replace the existing Android specification.

## Product outcome

The primary user experience is a visual, no-code creative studio. Users create scenes, shapes and animation by manipulating the canvas, shape library, property inspector, templates and timeline. Writing source code is optional and must never be required for ordinary creation.

## Engine boundary

Python is an internal scene-processing and export engine. UI selections are translated into a versioned, declarative scene document and validated operations. The engine may generate or expose Python source for inspection, but imported scripts are never executed.

The engine boundary must remain separable from the UI and rendering backend. Android/Vulkan may be supported as a deployment/rendering target, but must not become the only product workflow or make C++ the sole authoring path.

## Required authoring loop

1. Create/open a project.
2. Add shapes or a template to a scene.
3. Edit selected-object properties visually.
4. Add and edit timeline keyframes.
5. Preview and play the scene.
6. Save/reopen the project.
7. Export supported still or animation formats.

## Safety and resource limits

- Accept only schema-validated declarative scene data.
- Bound scene object counts, dimensions, keyframe counts, image sizes, render duration and memory budgets.
- Reject unknown operations, external script references and arbitrary shader source.
- Keep imported templates data-only.
- Preserve the existing transactional save/recovery requirements.

## Reconciliation required

The current README and Product Specification describe an Android-native application, while the requested product outcome requires a visual-first no-code authoring workflow with an internal Python engine. Before implementation expands, maintainers must reconcile platform packaging with this authoring contract. Do not silently delete the Android architecture; document which UI/runtime targets host the same visual authoring model.

## Acceptance gate

A milestone is not accepted merely because scene/preview unit tests pass. Acceptance must separately identify:
- domain/scene tests,
- UI interaction tests,
- Python engine invocation tests (only if actually run),
- export tests,
- device/browser visual tests.

No claim of a live Python bridge, visual QA, Blender execution or exported video is valid without corresponding evidence.
