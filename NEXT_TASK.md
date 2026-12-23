# Next Task

## M008 hardening — refresh-rate and target changes

- Reset the frame-pacing phase whenever the observed display refresh rate or requested FPS target changes.
- Add regression tests for 60-to-90 Hz transitions, quality-profile target changes and scheduler reset.
- Run Android CI on the exact feature-branch head; record the result and artifact metadata.
- Keep the hardware-validation caveat explicit; do not infer sustained FPS from unit tests.

## M009 — Vulkan readiness audit

- Inspect minSdk/targetSdk, NDK/Vulkan headers and loader availability, supported Android API levels and extension strategy.
- Define a backend-neutral surface lifecycle and capability model without destabilizing the existing GLES2 renderer.
- Identify shader-language conversion and resource-lifetime requirements.
- Add capability detection and a clean Vulkan-unavailable fallback before attempting a full renderer.
- Keep Vulkan opt-in until tested on actual supported devices; GLES2 remains the reliable fallback.

## Later milestones

M010: image import, glyph rendering, textures and materials. M011: timeline/keyframes and export. M012: optional online catalog and sync. M013: multi-device validation, performance/thermal testing and signed direct APK.
