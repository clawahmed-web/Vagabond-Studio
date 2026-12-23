# Roadmap

The roadmap is gated by evidence. Scope may be adjusted after source audits and device benchmarks.

## Stage 0 — Source and rights audit
- Inspect all five source repositories, dependency manifests and histories.
- Record each repository's license and any asset-specific terms.
- Separate reusable algorithms, ideas, code and third-party assets.
- Build a provenance matrix and identify components requiring clean-room reimplementation.
- Do not copy assets or source code until reuse rights are clear.

## Stage 1 — Android foundation
- Create Gradle project, Kotlin/Compose app and module structure.
- Add app lifecycle, logging, error handling and navigation.
- Add Room, DataStore and project file storage.
- Produce first debug APK and install it on an emulator.

## Stage 2 — Native graphics foundation
- Add NDK/CMake and JNI boundary.
- Implement renderer interface, capability query and lifecycle handling.
- Add Vulkan path and OpenGL ES fallback incrementally.
- Establish deterministic scene graph and a minimal renderable scene.

## Stage 3 — Quality manager
- Implement capability-based profiles and runtime telemetry.
- Add Auto, Low, Balanced, High and Ultra controls.
- Benchmark sustained performance and thermal behavior.

## Stage 4 — Image and point-based scenes
- Implement image import and safe downscaling.
- Add ASCII/glyph, pixel-art and point-cloud transforms.
- Build Vagabond-inspired and Higanbana-inspired scenes using original or properly licensed assets.

## Stage 5 — Procedural nature scenes
- Implement particles, ice, flower geometry, lighting and animation.
- Build Ice Flower and Flame Lily-inspired scenes.
- Add Koi Pond water, fish movement, rain, ripples and touch interaction.

## Stage 6 — Visual editor
- Add layer/node management, property inspector, timeline, undo/redo and autosave.
- Validate accessibility and small-screen workflows.

## Stage 7 — Templates and packs
- Implement schema validation, import/export, preview and signed official manifests.
- Add user-created templates and optional online catalog.

## Stage 8 — Import and export
- Add robust image/font import.
- Implement PNG, GIF and MP4 exports in staged milestones.
- Validate output on real devices and handle storage/codec limitations.

## Stage 9 — Release readiness
- Complete device matrix, security review, sustained performance tests and recovery tests.
- Sign APK, publish hashes and document manual update process.

## Delivery rule

Each stage must produce a commit, test evidence and an updated project status. Do not mark planned work as implemented. Do not claim an APK exists until the build artifact has actually been generated.
