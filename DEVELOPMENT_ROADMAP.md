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
| M008 | GLES2 render-target scaling and profile-driven frame pacing | Implemented in feature branch; CI pending |
| M009 | Vulkan backend and verified GLES fallback | Planned |
| M010 | Image import, glyph rendering, textures and material system | Planned |
| M011 | Timeline, keyframes, deterministic animation and export pipeline | Planned |
| M012 | Online optional catalog/download/sync with offline resilience | Planned |
| M013 | Multi-device validation, performance/thermal testing and signed direct APK | Planned |

## Release gates

- Direct APK distribution remains the only approved distribution path.
- Core editing, project save/recovery and local export must work offline.
- No Vulkan completion claim before actual renderer code, CI coverage and physical-device evidence.
- Auto quality must use observed runtime capability/performance, not marketing-name guesses.
- Manual profile selection remains available; safety throttling must be visible.
- No arbitrary scripts, native libraries or imported shader source from template packs.


## M007 implementation checkpoint (2026-12-23)

Particle caps and simulation cadence passed Android CI #282 on commit `b1ba35b2701e94bc70fcd0711341985803c92e08`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365).

## M008 checkpoint — GLES2 render scaling and display frame pacing

The feature branch applies profile render scale through an off-screen RGBA framebuffer and texture-composite pass. Dimensions preserve aspect ratio and respect the GL texture limit; incomplete targets fall back to full resolution. Choreographer schedules on-demand frames at 30 / 45 / 60 FPS using a display-refresh-aware phase accumulator and stops on pause/detach. JVM sizing and pacing tests are included. CI and physical-device validation remain pending.
