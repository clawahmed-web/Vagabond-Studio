# Next Task

## M010 — minimal Vulkan smoke renderer

**Latest passing baseline:** [Android CI #294 passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51448476148). CI #295 ([workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51466050026)) exposed one incorrect MAILBOX-only test expectation; corrected in the latest branch commit, pending CI.

M009 loader/device inventory and Android Surface-specific diagnostics are implemented. Android CI #294 passed on `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`. Continue with the first actual Vulkan rendering path; diagnostics alone do not make Vulkan an available renderer.

- Keep Vulkan rendering on a dedicated thread with explicit ownership of VkInstance, VkDevice, queues, VkSurfaceKHR and swapchain resources.
- Select only a physical device with graphics and presentation queues, VK_KHR_swapchain, supported formats/modes and required image usage.
- Create a swapchain from the live Android Surface; handle resize, rotation, pause/resume, Surface loss and device loss.
- Present a minimal clear-color frame, then a triangle; do not wire scene rendering until the smoke path is stable.
- Add deterministic tests for device/queue selection, swapchain parameter choice and lifecycle transitions.
- Preserve GLES2 as active renderer and fallback until physical-device tests pass.

## M011 — scene rendering on Vulkan

After M010 smoke validation, incrementally add the existing scene graph and particle preview to Vulkan without removing the GLES2 fallback.

## Hardware validation

- Confirm the physical test device before claiming device support.
- Validate EGL context recreation, render-target orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior.
- No signed release APK exists yet.
