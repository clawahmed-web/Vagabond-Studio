# Next Task

## M010 — native surface capability bridge

**Latest verified CI:** [Android CI #298 passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840) on `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`. The latest native adapter follow-up is not yet CI-verified.

### Immediate engineering sequence

1. Verify the 19-value JNI surface snapshot and Kotlin parser/adapter.
2. Add native retrieval of every VkSurfaceFormatKHR pair (format + colorSpace) and VkPresentModeKHR value; avoid passing detached counts with unrelated device data.
3. Make native probe output identify the selected physical device and queue-family indices so all capability values are tied to the same device.
4. Add bounded JNI serialization and tests for zero/large counts, Vulkan query errors, variable extent, usage and alpha bitmasks.
5. Only after verified live policy input exists, create a dedicated Vulkan render thread and own VkInstance, VkDevice, queues, VkSurfaceKHR and swapchain there.
6. Handle resize, rotation, pause/resume, Surface loss, device loss and teardown; retain GLES2 fallback.

## M011 — Vulkan smoke presentation

Create the swapchain, present a clear-color frame, then a triangle. Do not enable Vulkan as the default renderer until physical-device tests pass.

## Hardware validation

Confirm the physical test device before claiming support. Validate surface recreation, orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior. No signed release APK exists yet.
