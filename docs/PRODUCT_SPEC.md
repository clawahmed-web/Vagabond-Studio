# Product Specification

## 1. Purpose

Vagabond Studio is a visual no-code creative studio for creating, editing and exporting procedural artwork and animated scenes inspired by five visual experiments. The primary authoring workflow is a visible editor; users must not need to write code. Python is the internal declarative generation and automation engine. Android is an important delivery target, but it does not define or restrict the authoring workflow.

## 2. Target platform and distribution

- Primary authoring surface: a visual editor with a platform-neutral declarative project model.
- Initial delivery target: Android APK, with the editor architecture kept independent of Android-only creation APIs.
- Distribution: directly downloadable APK; signed release artifacts and a documented update process are required.
- Network: offline-first. Internet access is optional for downloading packs, templates and updates.
- Device target: broad Android compatibility, including low-memory and older GPU devices where the available graphics API permits it. Universal compatibility is not promised.
- Initial named test device: HONOR 400 Pro is the working assumption from project discussion; confirm exact model, RAM variant and OS build before treating it as a validated device.

## 2A. Authoring contract

- All scene creation, property editing, timeline authoring and project management must be possible through visible controls; code entry is never required.
- Python receives versioned declarative scene/timeline data and may execute only allowlisted internal operations.
- Imported project data, templates, scripts and shader text are data only; never execute imported Python, native libraries or arbitrary shaders.
- Preview and export requests must enforce operation-count, dimensions, frame-count, memory and wall-clock budgets before work begins.
- Code display is optional and read-only unless a separately reviewed feature explicitly introduces an editor.

## 3. User capabilities

Users should be able to:
- Create a project from a blank scene or a built-in template.
- Add, remove, reorder and configure scene elements without writing code.
- Import an image and create supported visual interpretations from it.
- Adjust color, scale, opacity, speed, direction, density, lighting and effect parameters.
- Preview animation and interact with scenes using touch.
- Use a timeline, undo/redo, save and recover projects.
- Import and export validated template packs.
- Export still images and animations in supported formats.
- Switch between automatic quality and manual quality profiles.
- Continue core work without an internet connection.

## 4. Main workspaces

1. Home / project library.
2. Studio canvas and scene editor.
3. Template browser.
4. Asset library and importer.
5. Export queue and history.
6. Settings, graphics diagnostics and quality controls.

## 5. Engine families

- Scene Engine: scene graph, transforms, layers, camera and composition.
- Particle Engine: emitters, forces, lifetime, color and procedural motion.
- Water Engine: surface animation, ripples and reflections.
- Ice Engine: crystalline geometry, facets, frost and light response.
- Flower Engine: procedural petals, stems, leaves and growth animation.
- Image Engine: ASCII, multilingual glyph, pixel-art and point-cloud interpretations.
- Animation Engine: timeline, keyframes, easing and deterministic playback.
- Shader Library: reusable, versioned shader effects.
- Template Engine: safe declarative scene descriptions.
- Export Engine: still and animation rendering.
- Quality Manager: capability detection and adaptive settings.
- Asset Manager: import, validation, caching and lifecycle.

## 6. Starter experience packs

### Vagabond
Image-derived ASCII and multilingual glyph compositions, point-cloud transformations, eye/hand tracking experiments where supported, red-sun composition and particle-based dissolve/reformation. Camera-based tracking is optional, permission-gated and must fail gracefully. Do not ship copyrighted manga panels or character artwork without documented permission.

### Ice Flower
Procedural ice crystals, frozen lake, mountain silhouettes, aurora-like lighting, reflections and particles.

### Koi Pond
Koi movement, water surface, rain, lantern, flower, cat silhouette and fireflies, with touch-driven ripples.

### Flame Lily
A bouquet assembled from sparks, including lilies, roses, buds and leaves, with a controlled dissolve-to-particles and reformation animation.

### Higanbana
A red spider lily assembled from points, multilingual words in the bud, bloom animation and a field composition. Font coverage and text shaping must be tested.

## 7. Quality controls

Automatic mode selects a conservative profile from runtime capability and performance signals. Manual mode exposes Low, Balanced, High and Ultra. The app must explain when a manual selection may cause stutter, heat or memory pressure.

Indicative frame-rate goals, not guarantees:
- Low: target 30 FPS.
- Balanced: target 30–45 FPS.
- High / Ultra: target 60 FPS when the device sustains it.

## 8. Non-goals for initial release

- A general-purpose code editor or arbitrary plugin runtime.
- Executing imported scripts, shaders or native libraries from packs.
- Cloud-only project storage.
- Guaranteed identical output across all GPU vendors.
- Automatic use of copyrighted source artwork.
- Claiming desktop Python projects are directly portable without rewriting.

## 9. Privacy and permissions

Request camera, microphone, photo/media or network permissions only when the user invokes a feature that needs them. Explain the purpose at the point of use. Core editing must not require camera or microphone permission. Imported files remain local unless the user explicitly chooses an online action.
