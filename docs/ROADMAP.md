# Roadmap

The roadmap is gated by evidence. The product is a visual-first, no-code creative studio. Python is the internal declarative scene, validation, frame-evaluation and export engine; it is not a user-facing coding requirement. Browser/desktop and Android are delivery surfaces for the same versioned project model.

## Stage 0 — Product contract and source/rights audit
- Keep the visual authoring loop authoritative: create/open, add shapes/templates, edit properties, author keyframes, preview/play, save/reopen and export.
- Audit the five source repositories, dependency manifests and histories.
- Record repository licenses and asset-specific terms; separate reusable ideas, algorithms, code and third-party assets.
- Build a provenance matrix and identify components requiring clean-room reimplementation.
- Do not copy assets or source code until reuse rights are clear.

## Stage 1 — Platform-neutral scene and timeline contract
- Define versioned scene, timeline, asset and operation schemas shared by all UI targets.
- Validate IDs, object types, finite transforms, property allowlists, keyframe ordering, file sizes and resource budgets.
- Add deterministic Python scene validation, frame evaluation and structured error responses.
- Keep imports data-only: no eval/exec, arbitrary scripts, dynamic libraries, remote code or user-supplied shader execution.
- Add shared fixtures so browser and Python contract tests exercise the same documents.

## Stage 2 — Browser visual authoring foundation
- Complete canvas selection, shape palette, drag/edit, type-aware property inspector and timeline/keyframe workflows.
- Add deterministic preview/playback using the canonical engine contract; do not fork animation semantics in browser-only code.
- Add undo/redo, layers and accessible keyboard/touch interactions.
- Keep browser interaction tests and Python unit/contract tests as separate evidence gates.
- Do not claim a live Python bridge until an invocation/IPC integration test proves it.

## Stage 3 — Project persistence and templates
- Implement unified project save/open, version migration, autosave, recovery and last-valid-project preservation.
- Add schema-validated declarative templates and asset metadata/provenance.
- Test malformed, oversized and unsupported imports plus interrupted saves and recovery.
- Keep core editing and recovery offline-first.

## Stage 4 — Preview and export
- Implement bounded SVG and PNG still export, then GIF and MP4 in separately testable milestones.
- Validate dimensions, frame counts, file sizes, cancellation, cleanup and deterministic output.
- Add an export queue/history only after the underlying exporters pass.
- Do not claim Blender execution or a packaged export unless those exact jobs/artifacts exist.

## Stage 5 — Android delivery foundation
- Create/maintain the Gradle project, Kotlin/Compose app and module structure.
- Add app lifecycle, navigation, logging and error handling.
- Add Room, DataStore and recoverable project file storage.
- Produce a debug APK and install it on an emulator only when the build environment is available; report artifact and device evidence separately.

## Stage 6 — Native graphics and quality manager
- Add NDK/CMake and a narrow JNI boundary only where profiling demonstrates a need.
- Define a backend-neutral renderer interface, capability query and lifecycle handling.
- Add Vulkan path and OpenGL ES fallback incrementally.
- Implement Auto, Low, Balanced, High and Ultra profiles from observed capability and performance signals.
- Benchmark sustained performance, thermal behavior and memory pressure on named devices.

## Stage 7 — Creative engines and starter packs
- Implement image import and safe downscaling.
- Add ASCII/glyph, pixel-art and point-cloud transforms.
- Implement particles, ice, flower geometry, lighting, water and procedural animation.
- Build Vagabond, Higanbana, Ice Flower, Flame Lily and Koi Pond experiences using original or properly licensed assets.
- Gate camera-based tracking behind explicit permission and graceful fallback.

## Stage 8 — Release readiness
- Complete browser, Android, export, security, recovery and sustained-performance test matrices.
- Sign APK, publish hashes and document manual update process.
- Record supported device/API combinations; do not promise universal compatibility.

## Delivery rule
Each stage must produce a commit, test evidence and an updated project status. Do not mark planned work as implemented. Keep browser interaction, Python engine, export and Android/device evidence distinct. Do not claim an APK exists until the build artifact has actually been generated.
