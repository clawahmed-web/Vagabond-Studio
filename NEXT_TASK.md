# Next Task

## M009 — runtime Vulkan capability probe

- Implement a native Vulkan loader/device probe with structured capability and failure data.
- Validate API version, required extensions, graphics/present queue families, surface formats/present modes, formats, limits and required features.
- Add selector tests for supported, unsupported and partial-capability cases.
- Keep GLES2 as the active default and fallback; do not select Vulkan based only on package feature flags.
- Run CI and preserve all existing project data and PR review state.

## Hardware validation

- Confirm the physical test device before claiming device support.
- Validate EGL context recreation, render-target orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior on hardware.
- No signed release APK exists yet.
