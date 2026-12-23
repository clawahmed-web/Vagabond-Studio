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

## 4. Initial policy implementation

The Android domain layer contains a pure `QualityManager` policy:
- Automatic baseline uses the detected graphics tier.
- Manual selection is respected when headroom is healthy.
- Severe thermal pressure or critically low available memory caps the profile to Low.
- Moderate thermal pressure caps profiles above Balanced.
- Light thermal pressure caps Ultra to High.
- Slow frame times step quality down.
- Fast frame times can step quality up only with ample memory and no thermal pressure.

This policy is now connected to an Android runtime telemetry provider. Available system memory is sampled through ActivityManager; thermal pressure is sampled through PowerManager on Android 10+ and reported as UNKNOWN when unavailable. GLES limits and app memory class provide a conservative graphics tier. The GL thread maintains a bounded 60-frame rolling frame-time window and publishes averages to the UI every two seconds. Automatic profile changes use two confirmations for downshifts and three for upgrades; severe thermal or critically low memory pressure bypasses the delay. These changes are implemented in code but still require CI and physical-device verification.

## 5. Adaptive controls

Renderer-side enforcement remains the next milestone. The current profile values are targets only: dynamic particle caps, actual render-target scaling and simulation cadence are not yet applied. Future controls may also adjust reflection quality, shadow/detail level, blur passes, mesh LOD and background preview activity. Changes must be gradual with hysteresis to avoid oscillation.

## 6. Manual override

Manual selection remains in effect until the user returns to Auto or explicitly changes it. Show a concise warning when the selected profile exceeds observed device capacity. Severe thermal or memory safety caps may temporarily reduce effective quality and must be disclosed.

## 7. Thermal and memory response

When thermal pressure rises, reduce expensive effects and pause nonessential background previews. On memory pressure, release recreatable caches and lower working resolution. Never delete project files or user assets as an optimization.

## 8. Diagnostics

Expose selected backend, active profile, rolling frame time/FPS, available system memory and thermal state. Render-scale values must be labelled as targets until enforced. Thermal state must be labelled UNKNOWN on platforms where it cannot be observed. Avoid presenting estimates as exact hardware measurements.

## 9. Validation

Benchmark representative scenes at multiple resolutions and particle counts. Test sustained sessions, app background/foreground transitions, low-memory devices and thermal throttling. Record device model, OS, GPU, backend and build identifier with each benchmark.
