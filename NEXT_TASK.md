# Next Task

## M006 — Verify live runtime quality telemetry

1. Verify the latest feature/gl-capability-diagnostics head with Android CI.
2. Fix any Kotlin compile, lint or unit-test failures without rewriting unrelated history.
3. Verify that GLES capabilities are reported from the active GL thread and frame-time samples are delivered on the main thread.
4. Verify ActivityManager memory sampling and PowerManager thermal-status fallback behavior on Android versions below and above API 29.
5. Record the passing commit, workflow run, debug APK artifact size and SHA-256 only after successful CI.

## M007 — Enforce quality budgets in the renderer

- Connect selected particle limits to actual native simulation and GL draw counts.
- Implement actual render-target resolution scaling (not just changing the displayed label).
- Apply simulation update cadence without introducing unbounded delta-time jumps.
- Implement target frame pacing with lifecycle-aware scheduling and responsiveness checks.
- Add deterministic tests for budget application and renderer configuration.

## Following milestones

M008: implement Vulkan as a real backend and retain tested GLES fallback. M009: image import, glyph rendering, textures and materials. M010: timeline/keyframes and export. M011: optional online catalog and sync. M012: multi-device validation and signed direct APK.


## Current continuation — M007

Implemented in code and awaiting CI: live particle caps (96 / 256 / 768 / 2,000), in-place native capacity changes, renderer draw bounds, and bounded 30 / 45 / 60 Hz simulation stepping. Next: verify CI for the current branch head; then implement GLES2 off-screen render-target scaling with a safe full-resolution fallback, followed by lifecycle-aware display frame pacing. Do not claim render scaling or target FPS enforcement before implementation and tests.


## M008 — validate scaled render targets and implement display frame pacing

- Run CI for the GLES2 framebuffer implementation and resolve any failures.
- Inspect APK artifact and verify no regression in native/JVM tests.
- Add lifecycle-aware target-FPS scheduling (30/45/60) with requestRender rather than a permanently continuous GLSurfaceView loop; avoid catch-up bursts and stop callbacks while paused/detached.
- Add deterministic pacing-policy tests and verify user interaction responsiveness.
- Physical-device validation remains required before claiming performance improvement.
