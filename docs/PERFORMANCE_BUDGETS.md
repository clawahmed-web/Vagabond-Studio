# Initial Performance Budgets

These values are conservative starting heuristics for the first mobile engine implementation. They are not measured device benchmarks, FPS guarantees or permanent product limits. Revisit them after testing real scenes on representative physical devices.

| Profile | Particle ceiling | Render scale | FPS target | Simulation update target |
|---|---:|---:|---:|---:|
| Low | 2,000 | 0.65× | 30 | 30 Hz |
| Balanced | 8,000 | 0.80× | 45 | 45 Hz |
| High | 20,000 | 1.00× | 60 | 60 Hz |
| Ultra | 40,000 | 1.00× | 60 | 60 Hz |

## Rules

- The native particle system has a hard safety ceiling of 100,000 particles per emitter instance. The quality profile should impose a lower scene budget.
- Multiple emitters share a scene-level budget; they must not each claim the full profile ceiling.
- Use a resolution scale below 1.0 on constrained devices before dropping UI responsiveness.
- Keep simulation updates separate from render frequency. Interpolate visual state when simulation runs at a lower rate.
- Prefer stable frame pacing and thermal headroom over hitting a peak FPS number.
- Reduce reflection, blur, shadow and post-processing cost before sacrificing project integrity.
- Do not allocate full-resolution intermediate render targets without checking the device memory budget.
- Clamp imported templates to the active profile and reject scenes that exceed hard resource limits.

## Scene preview memory ceiling

The current GLES preview geometry builder limits each direct vertex buffer to 50,001 vertices. Each vertex stores six 32-bit floats (position + RGBA), so each buffer is bounded to approximately 1.15 MiB of float payload (plus direct-buffer overhead). Triangle and point buffers are capped independently. This is a preview safety ceiling; the final engine must account for all geometry, textures, staging buffers and render targets in a unified scene memory budget.

The Kotlin scene hierarchy validator uses an iterative tri-state walk so a maximum-depth 10,000-node chain does not trigger recursion or repeated O(n²) traversal.

## Required benchmark evidence

For every profile, benchmark all five starter scene families at multiple scene complexities. Record median and 95th-percentile frame time, dropped frames, app memory high-water mark, thermal status and export behavior. Repeat under sustained 30–60 minute load. Only replace these provisional values with measured values after preserving device/build/driver details.
