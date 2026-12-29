# Vagabond Studio

> **Owner-approved product direction:** a visual no-code creative studio. Users create scenes and animation by choosing shapes, editing properties and keyframes, previewing and exporting. Python is the internal generation/automation engine; users do not need to write code. Android is a later delivery target, not the only creation surface. See [OWNER_PRODUCT_DIRECTION.md](docs/OWNER_PRODUCT_DIRECTION.md).

Vagabond Studio is an offline-first visual creative editor for building animated, particle-driven and image-derived scenes. The primary workflow is a visible canvas, declarative scene model, shape library, property inspector, timeline/keyframes and preview/playback. Python translates validated UI choices into safe internal operations. Native Android and graphics backends are optional delivery/rendering components, not the sole authoring workflow.

## Current repository status

The repository contains both historical Android/native research and the newer Python declarative scene/timeline/preview foundation. These must remain clearly separated. Do not describe the app as a completed Android product or claim a visual editor, APK, export or device test unless the relevant evidence exists.

## Product principles

- No-code visual authoring is the primary user workflow.
- Python is an internal engine; code display is optional and never required for creation.
- Scene templates and imports are declarative data, never arbitrary executable code.
- Offline creation, editing, saving and local export are core capabilities.
- Preserve user projects; never silently discard or overwrite user content.
- Apply strict operation, geometry, text, output-size and execution-time budgets.
- Reuse code and assets only after reviewing each source repository's license and provenance.
- Android/native rendering is an output/runtime target and must not replace the visual authoring workflow.

## Historical source inspiration

The intended source projects are the public repositories `koinoxlovesentropy/vagabond`, `ice-flower`, `koi-pond`, `flame-lily` and `higanbana`. They are separate projects and are not presumed to grant compatible reuse rights. A source and asset audit is a release gate.

## Proposed implementation layers

- Visual editor UI: canvas, shape library, property inspector, timeline, playback and project browser.
- Python declarative engine: scene validation, keyframe evaluation, preview rendering and export orchestration.
- Safe project format: versioned JSON plus bounded local assets.
- Optional native rendering backends for platform-specific performance; never the only creation path.
- Local persistence with atomic save/recovery and explicit export destinations.

## Current implementation evidence

- Scene model and timeline/keyframe model have source and test coverage in the open PR chain.
- Frame evaluation and bounded SVG preview source are present on the M012/M013 work branches.
- SVG paint values are restricted to named/hex colors; text is escaped and viewport/output budgets are enforced.
- Exact-head Python CI passed for the M013 candidate documented in its handoff. The later security-hardening commits require a fresh exact-head run.
- Interactive canvas, playback UI, project persistence integration, video export, Blender integration and Android release remain incomplete.

## Documentation

- [Product specification](docs/PRODUCT_SPEC.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Graphics engine](docs/GRAPHICS_ENGINE.md)
- [Adaptive quality](docs/QUALITY_SYSTEM.md)
- [Template format and safety](docs/TEMPLATE_FORMAT.md)
- [Device compatibility](docs/DEVICE_COMPATIBILITY.md)
- [Test plan](docs/TEST_PLAN.md)
- [Acceptance criteria](docs/ACCEPTANCE_CRITERIA.md)
- [Roadmap](docs/ROADMAP.md)
