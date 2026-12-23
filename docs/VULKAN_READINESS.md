# Vulkan Readiness and Backend Integration

## Current verified state

**Latest status (2026-12-24):** Android Surface-specific diagnostics and their regression tests are implemented and Android CI #294 passed. Latest verified source head: `56c7abb5ab25dd13e7f9e782860bac71e4caabd4`. CI #294 artifact: `vagabond-studio-debug-apk`, 16,431,613 bytes, SHA-256 `35d367dcee3546e4fcc214127458648092a9990a9e2b44624459d1ed7d107610` (GitHub Actions ZIP, not extracted APK).

- The production preview is OpenGL ES 2.0 hosted by Android `GLSurfaceView`.
- `RendererBackendSelector` activates GLES2 only when the live context is compatible; a Vulkan preference currently falls back to GLES2 with an explicit unavailable status.
- A diagnostic-only native probe inventories the Vulkan loader/API, instance extensions, VkInstance creation, physical devices, graphics queue availability and VK_KHR_swapchain support.
- Android CI #288 passed native CMake/CTest, Kotlin unit tests, Android NDK/Gradle debug APK assembly and artifact upload.
- The diagnostic path creates a temporary Android `VkSurfaceKHR`, checks graphics and present queue availability per queue family, and queries surface capabilities, formats and present modes. It does not create a swapchain or render frames.
- Android API level and manifest feature declarations are not proof that a particular device has a usable Vulkan driver or presentation path.
- CI validates compilation and unit tests, not physical GPU behavior.

## M010 policy-planning status

A Kotlin-only swapchain policy planner has been added to choose a supported format, present mode, image count, extent, usage flags and composite-alpha flag from a supplied capability snapshot. It does not call Vulkan or own resources. CI #295 passed native CTest but failed one unit-test assertion because the test incorrectly rejected MAILBOX-only support; that expectation has been corrected and is awaiting CI re-run. The planner is not yet connected to live Vulkan capabilities.

## Integration boundary

`PreviewBackendController` is the UI-facing command/lifecycle contract. The existing GLES2 view implements it; this is an architectural seam only and does not imply a Vulkan implementation. A future Vulkan backend must own its native window and all Vulkan resources on a dedicated rendering thread, handle surface recreation and teardown, and expose the same scene/quality/lifecycle operations.

## Completed Android Surface validation (CI-verified)

Completed M009 uses a real Android `Surface` with its own lifetime, separate from the GLES EGL surface. The implementation:

- Enable `VK_KHR_surface` and `VK_KHR_android_surface` when creating the Vulkan instance.
- Create/destroy `VkSurfaceKHR` only while the Android native window is valid.
- Check `vkGetPhysicalDeviceSurfaceSupportKHR` for candidate queue families.
- Enumerate `VkSurfaceCapabilitiesKHR`, surface formats and present modes.
- Verify required swapchain image usage and supported format/color-space combinations.
- Handle surface destroy/recreate, pause/resume and teardown without leaking handles.
- Return structured diagnostic reasons; failure must leave GLES2 unaffected.

## Safe implementation sequence

1. Native Vulkan loader/device inventory and Android Surface diagnostics are implemented and CI-verified (CI #294).
2. Add the separate Vulkan rendering thread, device/queue selection and swapchain lifecycle; do not repurpose the GLES EGL surface.
3. Prove swapchain creation and present a minimal clear frame, then a triangle.
4. Add deterministic tests for selection, surface loss, swapchain recreation and teardown.
5. Add scene rendering incrementally, retaining GLES2 fallback for every unsupported or failed Vulkan path.
6. Test on physical devices across vendors, API levels, thermal states, rotation, pause/resume and surface recreation.

## Release gates

Vulkan remains diagnostic-only and cannot be selected until surface validation, a real renderer and physical-device validation pass. GLES2 remains the reliable fallback. No Vulkan renderer or device support is claimed by this document or by the backend interface.


## Android Surface diagnostic implementation (CI-verified)

A separate opt-in `VulkanDiagnosticSurfaceView` now owns an Android Surface independently of the GLES preview. Its JNI probe enables the Android surface extensions, creates a temporary `VkSurfaceKHR`, checks graphics and presentation queue availability, and queries surface capabilities, formats and present modes. All Vulkan handles and the acquired `ANativeWindow` are released before the call returns. The result is diagnostic only; no swapchain or renderer is created.

The Kotlin surface-generation state machine rejects stale probe completions after surface destruction/recreation. Native probing is serialized against Surface destruction, and callbacks are ignored when their generation is stale. Android CI #291 passed the initial surface probe; CI #293 passed subsequent device-selection and lifecycle hardening. Physical-device behavior remains unverified until run on hardware.
