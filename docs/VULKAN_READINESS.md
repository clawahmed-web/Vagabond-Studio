# Vulkan Readiness and Backend Integration

## Current verified state

**Latest status (2026-12-24):** M010 pure Kotlin swapchain policy hardening passed Android CI #297 on `58890bc4724be59e3eeadc5c7bcccc5af8a4959e`. The workflow passed native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload. Artifact ZIP: 16,434,489 bytes; SHA-256 `984b4c93d975b696d6fd6cba5bba669f504d1693b6a8fedbc7a79d3f3baec0b1` (not the extracted APK).

- The production preview is OpenGL ES 2.0 hosted by Android `GLSurfaceView`.
- `RendererBackendSelector` activates GLES2 only when the live context is compatible; a Vulkan preference currently falls back to GLES2 with an explicit unavailable status.
- A diagnostic-only native probe inventories the Vulkan loader/API, instance extensions, VkInstance creation, physical devices, graphics queue availability and VK_KHR_swapchain support.
- The Android Surface diagnostic creates a temporary `VkSurfaceKHR`, checks graphics and present queue availability per queue family, and queries surface capabilities, formats and present modes. It does not create a swapchain or render frames.
- CI validates compilation and unit tests, not physical GPU behavior.

## M010 policy-planning status

A Kotlin-only swapchain policy planner chooses a supported format/color-space pair, present mode, image count, extent, usage flags and composite-alpha flag from a supplied capability snapshot. It handles finite/unbounded image-count maxima, fixed versus app-selected extent, and rejects invalid snapshots and unsupported required usage. CI #297 verifies the planner's fixed-extent and overflow regression cases. It does not call Vulkan, own resources or consume live native capability data.

## Integration boundary

`PreviewBackendController` is the UI-facing command/lifecycle contract. The existing GLES2 view implements it; this is an architectural seam only and does not imply a Vulkan implementation. A future Vulkan backend must own its native window and all Vulkan resources on a dedicated rendering thread, handle surface recreation and teardown, and expose the same scene/quality/lifecycle operations.

## Completed Android Surface validation (CI-verified)

Completed M009 uses a real Android `Surface` with its own lifetime, separate from the GLES preview. The implementation:
- Enables `VK_KHR_surface` and `VK_KHR_android_surface` when creating the Vulkan instance.
- Creates/destroys `VkSurfaceKHR` only while the Android native window is valid.
- Checks `vkGetPhysicalDeviceSurfaceSupportKHR` for candidate queue families.
- Enumerates `VkSurfaceCapabilitiesKHR`, surface formats and present modes.
- Releases Vulkan handles and the acquired `ANativeWindow` reference before returning.
- Handles Surface destroy/recreate and invalidates stale asynchronous results.

## Safe implementation sequence

1. Native Vulkan loader/device inventory and Android Surface diagnostics are implemented and CI-verified.
2. Add a native capability adapter that maps Vulkan's variable-extent sentinel and live capabilities into the tested Kotlin policy model.
3. Add the dedicated Vulkan rendering thread, device/queue selection and swapchain lifecycle; do not repurpose the GLES EGL surface.
4. Prove swapchain creation and present a minimal clear frame, then a triangle.
5. Add deterministic tests for selection, surface loss, swapchain recreation and teardown.
6. Test on physical devices across vendors, API levels, thermal states, rotation, pause/resume and Surface recreation.

## Release gates

Vulkan remains diagnostic/planning-only and cannot be selected until a real renderer and physical-device validation pass. GLES2 remains the reliable fallback. No Vulkan renderer or device support is claimed by this document.
