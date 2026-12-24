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
| M009 | Preview backend boundary, Vulkan inventory and Android surface diagnostics | Implemented; CI #294 passed; physical-device validation pending |
| M010 | Minimal Vulkan swapchain smoke renderer | In progress: policy planner passed CI #297; native surface capability snapshot adapter submitted after CI #298, awaiting verification; no native swapchain/renderer yet |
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

Implemented profile-driven off-screen RGBA framebuffer rendering and texture compositing, aspect-ratio-preserving dimensions, GL texture-limit clamping and full-resolution fallback. Choreographer schedules on-demand frames at 30/45/60 FPS and stops on pause/detach. Android CI #285 passed on `4e8217761180aa55efca8b891e3799f8393ace1f`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51372646674). No physical-device validation is implied.

### M009 — Vulkan inventory and Android Surface diagnostics

Added native JNI inventory and a separate Android SurfaceView diagnostic path. The native probe creates a temporary VkSurfaceKHR, checks graphics and presentation support per queue family, and queries surface capabilities, formats and present modes. Android CI #294 passed on `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51448476148). No swapchain or renderer exists.

### M010 — swapchain policy and capability adapter

Android CI #297 passed on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`; CI #298 passed on `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`: [CI #298](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840). CI #298 verified native CMake/CTest, Kotlin tests, debug APK assembly and artifact upload for the planner and expanded edge tests.

A subsequent unverified change extends the native surface diagnostic snapshot with currentExtent, min/max image extents, supported image usage flags and supported composite-alpha flags. Kotlin parsing distinguishes Vulkan's `UINT32_MAX` variable-extent sentinel (encoded as -1) from a fixed pixel extent and maps capabilities into the pure policy model. The change is awaiting CI; format/color-space and present-mode values still need a native data path.

## Next engineering sequence

1. Verify the native surface capability snapshot and Kotlin adapter with CI.
2. Query and serialize native VkSurfaceFormatKHR format/colorSpace pairs and VkPresentModeKHR values.
3. Construct policy input only from a single selected physical device's matched capabilities.
4. Implement dedicated Vulkan render-thread and swapchain lifecycle with safe Surface/device-loss recovery.
5. Present a minimal clear frame, then a triangle, with GLES2 fallback preserved.
6. Validate on actual Android hardware before enabling Vulkan.
