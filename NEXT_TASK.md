# Next Task

## M008 — verify render scaling and frame pacing

- Run CI for the GLES2 framebuffer and Choreographer scheduler implementation; fix compile/test failures.
- Inspect the debug APK artifact and record archive size and digest.
- Verify 30 / 45 / 60 FPS scheduling on 60 Hz and higher-refresh displays.
- Confirm callbacks stop on pause/detach and restart cleanly on resume.
- Validate framebuffer orientation, blend-mode correctness, touch responsiveness, memory and thermal behavior on physical devices.
- Do not claim sustained FPS gains until measured on hardware.

## Following milestones

M009: implement Vulkan as a real backend and retain tested GLES fallback. M010: image import, glyph rendering, textures and materials. M011: timeline/keyframes and export. M012: optional online catalog and sync. M013: multi-device validation, performance/thermal testing and signed direct APK.
