# Next Task

## M009 — Android surface-specific Vulkan capability probe

- Add an Android native-window surface probe using a real Surface lifecycle.
- Validate presentation support per queue family with vkGetPhysicalDeviceSurfaceSupportKHR.
- Enumerate surface formats and present modes; verify swapchain image usage and required formats.
- Add lifecycle tests for surface create/destroy/recreate and instance/device teardown.
- Keep Vulkan diagnostic-only until surface and renderer implementation is real; GLES2 remains active fallback.

## M010 — minimal Vulkan smoke renderer

- Create a separate SurfaceView/Vulkan rendering thread.
- Build instance/device/surface/swapchain and present a minimal clear frame.
- Add explicit selector gating only after runtime surface validation and hardware tests.

## Hardware validation

- Confirm the physical test device before claiming device support.
- Validate EGL context recreation, render-target orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior on hardware.
- No signed release APK exists yet.
