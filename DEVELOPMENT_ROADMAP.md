# Development Roadmap

Milestones are evidence-gated. A feature is not marked complete until implementation and relevant tests exist.

| Milestone | Scope | Status |
|---|---|---|
| M001 | Android/Compose/NDK foundation, scene graph, GLES preview, CI | Implemented; CI baseline passed |
| M002 | Scene editor, hierarchy transforms, six procedural preview node types | Implemented as first-pass preview; physical-device validation pending |
| M003 | Versioned project storage, recovery, multi-project library, autosave, .vgs backup/restore | Implemented; CI baseline passed |
| M004 | Runtime GLES capability inventory and diagnostics | In progress; CI pending |
| M005 | Capability-driven backend boundary and GLES fallback contract | Partially implemented; CI pending |
| M006 | Android runtime telemetry and adaptive quality controller with hysteresis | Implemented in code; CI pending |
| M007 | Apply quality budgets to render scale, particle budgets and frame pacing | Next; not implemented |
| M008 | Vulkan backend and verified GLES fallback | Planned |
| M009 | Image import, glyph rendering, textures and material system | Planned |
| M010 | Timeline, keyframes, deterministic animation and export pipeline | Planned |
| M011 | Online optional catalog/download/sync with offline resilience | Planned |
| M012 | Multi-device validation, performance/thermal testing and signed direct APK | Planned |

## Release gates

- Direct APK distribution remains the only approved distribution path.
- Core editing, project save/recovery and local export must work offline.
- No Vulkan completion claim before actual renderer code, CI coverage and physical-device evidence.
- Auto quality must use observed runtime capability/performance, not marketing-name guesses.
- Manual profile selection remains available; safety throttling must be visible.
- No arbitrary scripts, native libraries or imported shader source from template packs.


## M007 implementation checkpoint (2026-12-23)

Particle caps and simulation cadence are implemented in the development branch and await CI verification. Render-target scaling and display frame pacing remain incomplete. Latest verified pre-M007 CI: [Android CI #278](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51366381542).


## M008 checkpoint — GLES2 render-target scaling

Implemented in the feature branch: quality-profile render scale is applied through an off-screen RGBA framebuffer and a texture-composite pass. Dimension sizing respects aspect ratio and maximum texture size; incomplete targets fall back to full resolution. New JVM tests cover the sizing policy. Awaiting CI verification. Display frame pacing remains a separate unfinished milestone.
