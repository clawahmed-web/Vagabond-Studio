# Next Task

## M010 — native swapchain integration (not yet started)

**Latest passing CI:** [Android CI #297 passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51473196878) on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`. The pure Kotlin policy planner's fixed-extent and overflow guards are verified.

### Immediate engineering sequence

1. Add a native capability adapter that maps live `VkSurfaceCapabilitiesKHR`, `VkSurfaceFormatKHR` and present-mode values into a validated policy snapshot. Explicitly model Vulkan's variable-extent sentinel instead of treating it as a real pixel size.
2. Add deterministic adapter tests for format/color-space pairs, image usage, composite alpha, min/max image counts and extent sentinel handling.
3. Implement dedicated render-thread ownership for VkInstance, VkDevice, queues, VkSurfaceKHR and swapchain resources. Keep Surface lifetime synchronized with native-window ownership.
4. Create/destroy/recreate the swapchain on resize, rotation, pause/resume, Surface loss and device loss.
5. Present a minimal clear-color frame, then a triangle. Do not connect full scene rendering or activate Vulkan as the default renderer yet.
6. Preserve GLES2 as active renderer and fallback until physical-device tests pass.

## M011 — scene rendering on Vulkan

After M010 smoke validation, incrementally add the existing scene graph and particle preview to Vulkan without removing the GLES2 fallback.

## Hardware validation

- Confirm the physical test device before claiming device support.
- Validate context/surface recreation, render-target orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior.
- No signed release APK exists yet.
