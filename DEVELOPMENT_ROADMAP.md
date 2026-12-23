# Development Roadmap

Milestones are evidence-gated. A feature is not marked complete until implementation and relevant tests exist.

| Milestone | Scope | Status |
|---|---|---|
| M001 | Android/Compose/NDK foundation, scene graph, GLES preview, CI | Implemented; CI baseline passed |
| M002 | Scene editor, hierarchy transforms, six procedural preview node types | First-pass preview; physical-device validation pending |
| M003 | Versioned project storage, recovery, multi-project library, autosave, .vgs backup/restore | Implemented; CI baseline passed |
| M004 | Runtime GLES capability inventory and diagnostics | Implemented; CI #278 passed |
| M005 | Capability-driven backend boundary and GLES fallback contract | Implemented; CI #278 passed; Vulkan remains unimplemented |
| M006 | Android runtime telemetry and adaptive quality controller with hysteresis | Implemented; CI #278 passed |
| M007 | Enforced particle and simulation budgets | Implemented; CI #282 passed |
| M008 | GLES2 render-target scaling and display-aware frame pacing | Implemented; CI #285 passed; hardware validation pending |
| M009 | Preview backend boundary and Vulkan loader/device inventory | Inventory implemented; CI #288 passed; Android surface probe next |
| M010 | Minimal Vulkan smoke renderer | Planned; gated on M009 surface validation |
| M011 | Image import, glyph rendering, textures and material system | Planned |
| M012 | Timeline, keyframes, deterministic animation and export pipeline | Planned |
| M013 | Optional online catalog/download/sync with offline resilience | Planned |
| M014 | Multi-device validation, performance/thermal testing and signed direct APK | Planned |

## Release gates

- Direct APK distribution remains the approved distribution path.
- Core editing, project save/recovery and local export must work offline.
- No Vulkan completion claim before actual renderer code, CI coverage and physical-device evidence.
- Auto quality must use observed runtime capability/performance, not marketing-name guesses.
- Manual profile selection remains available; safety throttling must be visible.
- No arbitrary scripts, native libraries or imported shader source from template packs.
- Never remove or overwrite user projects/assets as a performance optimization.

## Verified implementation checkpoints

### M007 — particle and simulation budgets

Passed Android CI #282 on `b1ba35b2701e94bc70fcd0711341985803c92e08`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365). Low/Balanced/High/Ultra particle caps are enforced in native simulation and GLES drawing; simulation cadence is bounded at 30/45/60 updates per second.

### M008 — GLES2 render scaling and frame pacing

Implemented profile-driven off-screen RGBA framebuffer rendering and texture compositing, aspect-ratio-preserving dimensions, GL texture-limit clamping and full-resolution fallback. Choreographer schedules on-demand frames at 30/45/60 FPS and stops on pause/detach. Android CI #285 passed on `4e8217761180aa55efca8b891e3799f8393ace1f`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51372646674). The CI artifact is a debug APK archive; no physical-device validation is implied.

### M009 — Vulkan loader/device inventory

Added native JNI inventory for loader/API version, required instance-extension presence, VkInstance creation, physical-device enumeration, graphics queue availability and VK_KHR_swapchain support. Kotlin snapshot parsing and negative-state tests are included. Android CI #288 passed on `120626147fdf5b8ab66cbe4925e0cab98a6a18e8`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51396877563).

This is not Android presentation validation. VkSurfaceKHR creation, per-queue presentation support, surface formats, present modes and swapchain behavior remain unimplemented. GLES2 remains the only selectable renderer.

## Next engineering sequence

1. Build the Android-surface-specific Vulkan diagnostic path on a separate Surface/native-window lifecycle.
2. Add deterministic surface lifecycle and capability-state tests.
3. Implement a minimal Vulkan clear/triangle renderer behind an explicit gate, preserving GLES2 fallback.
4. Validate on actual Android hardware before enabling Vulkan.
5. Continue image import, glyph rendering, textures/materials, timeline and export.
