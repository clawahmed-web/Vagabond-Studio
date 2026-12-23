# Adaptive Quality System

## 1. Objectives

Maintain a responsive editor while avoiding unnecessary heat, memory pressure and battery drain. Automatic quality is the default; users can override it manually.

## 2. Inputs

- GPU and graphics API capabilities.
- Available memory and app memory pressure.
- Rolling frame time and dropped-frame ratio.
- Thermal status where Android exposes it.
- Render-target dimensions and scene complexity.
- Battery and power-saving signals where available.

Do not infer performance from device marketing names alone.

## 3. Profiles

| Profile | Intended use | Indicative target |
|---|---|---:|
| Low | Older / constrained devices | 30 FPS |
| Balanced | General use | 30–45 FPS |
| High | Capable devices | 60 FPS |
| Ultra | High headroom and short sessions | 60 FPS |

These are targets, not guarantees. The app should prefer stable frame pacing over a higher unstable peak.

## 4. Adaptive controls

Adjust resolution scale, particle budget, simulation frequency, reflection quality, shadow/detail level, blur passes, mesh LOD and background preview activity. Change settings gradually with hysteresis to avoid oscillation.

## 5. Manual override

Manual selection remains in effect until the user returns to Auto or explicitly changes it. Show a concise warning when the selected profile exceeds observed device capacity. Never silently change a manual profile without telling the user; emergency safety throttling may still be required under severe thermal conditions and must be disclosed.

## 6. Thermal and memory response

When thermal pressure rises, reduce expensive effects and pause nonessential background previews. On memory pressure, release recreatable caches and lower working resolution. Never delete project files or user assets as an optimization.

## 7. Diagnostics

Expose selected backend, active profile, current render scale, approximate FPS/frame time and warnings. Avoid presenting estimates as exact hardware measurements.

## 8. Validation

Benchmark representative scenes at multiple resolutions and particle counts. Test sustained sessions, app background/foreground transitions, low-memory devices and thermal throttling. Record device model, OS, GPU, backend and build identifier with each benchmark.
