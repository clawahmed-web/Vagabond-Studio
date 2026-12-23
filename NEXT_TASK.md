# Next Task

## M009 — Android surface-specific Vulkan capability probe

The native loader/device inventory is implemented and passed Android CI #288. Continue with a real Android Surface lifecycle, separate from the existing GLES GLSurfaceView.

- Add a dedicated diagnostic SurfaceView or equivalent native-window owner; do not repurpose the GLES EGL surface.
- Pass the live Android Surface to JNI only while it is valid and obtain/release ANativeWindow references safely.
- Enable VK_KHR_surface and VK_KHR_android_surface when creating the diagnostic VkInstance.
- Create/destroy VkSurfaceKHR on the Vulkan diagnostic thread.
- Check vkGetPhysicalDeviceSurfaceSupportKHR for each relevant queue family.
- Enumerate VkSurfaceCapabilitiesKHR, surface formats and present modes.
- Report structured reasons when the surface cannot be presented to.
- Handle surface destroy/recreate, Activity pause/resume and teardown without leaking Vulkan handles.
- Add deterministic tests for parsing and lifecycle state transitions.
- Keep Vulkan diagnostic-only; GLES2 remains the only active renderer and fallback.

## M010 — minimal Vulkan smoke renderer

After surface validation:
- Create a separate Vulkan rendering thread and device/swapchain lifecycle.
- Present a minimal clear frame, then a triangle.
- Add selector gating only after renderer implementation and physical-device tests.

## Hardware validation

- Confirm the physical test device before claiming device support.
- Validate EGL context recreation, render-target orientation, blending, pause/resume, rotation, frame pacing, memory, battery and thermal behavior.
- No signed release APK exists yet.
