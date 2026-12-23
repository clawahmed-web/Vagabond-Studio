# Vulkan Readiness and Backend Integration

## Current verified state

- The production preview is OpenGL ES 2.0 hosted by Android `GLSurfaceView`.
- `RendererBackendSelector` activates GLES2 only when the live context is compatible; a Vulkan preference currently falls back to GLES2 with an explicit unavailable status.
- A diagnostic-only native probe inventories the Vulkan loader/API, instance extensions, VkInstance creation, physical devices, graphics queue availability and VK_KHR_swapchain support.
- Android CI #288 passed native CMake/CTest, Kotlin unit tests, Android NDK/Gradle debug APK assembly and artifact upload.
- The probe does not create an Android Vulkan surface or prove that any queue can present to the app.
- Android API level and manifest feature declarations are not proof that a particular device has a usable Vulkan driver or presentation path.
- CI validates compilation and unit tests, not physical GPU behavior.

## Integration boundary

`PreviewBackendController` is the UI-facing command/lifecycle contract. The existing GLES2 view implements it; this is an architectural seam only and does not imply a Vulkan implementation. A future Vulkan backend must own its native window and all Vulkan resources on a dedicated rendering thread, handle surface recreation and teardown, and expose the same scene/quality/lifecycle operations.

## Required surface validation

The next diagnostic milestone must use a real Android `Surface` with its own lifetime, separate from the GLES EGL surface. It must:

- Enable `VK_KHR_surface` and `VK_KHR_android_surface` when creating the Vulkan instance.
- Create/destroy `VkSurfaceKHR` only while the Android native window is valid.
- Check `vkGetPhysicalDeviceSurfaceSupportKHR` for candidate queue families.
- Enumerate `VkSurfaceCapabilitiesKHR`, surface formats and present modes.
- Verify required swapchain image usage and supported format/color-space combinations.
- Handle surface destroy/recreate, pause/resume and teardown without leaking handles.
- Return structured diagnostic reasons; failure must leave GLES2 unaffected.

## Safe implementation sequence

1. Native Vulkan loader/device inventory is implemented and CI-verified.
2. Add Android surface-specific validation with deterministic parsing/lifecycle tests.
3. Create a distinct Android `SurfaceView`/native-window lifecycle for Vulkan; do not repurpose the GLES EGL surface.
4. Prove instance/device/surface/swapchain creation and a minimal clear/triangle frame.
5. Add scene rendering incrementally, retaining GLES2 fallback for every unsupported or failed Vulkan path.
6. Test on physical devices across vendors, API levels, thermal states, rotation, pause/resume and surface recreation.

## Release gates

Vulkan remains diagnostic-only and cannot be selected until surface validation, a real renderer and physical-device validation pass. GLES2 remains the reliable fallback. No Vulkan renderer or device support is claimed by this document or by the backend interface.


## Android Surface diagnostic implementation (in progress)

A separate opt-in `VulkanDiagnosticSurfaceView` now owns an Android Surface independently of the GLES preview. Its JNI probe enables the Android surface extensions, creates a temporary `VkSurfaceKHR`, checks graphics and presentation queue availability, and queries surface capabilities, formats and present modes. All Vulkan handles and the acquired `ANativeWindow` are released before the call returns. The result is diagnostic only; no swapchain or renderer is created.

The Kotlin surface-generation state machine rejects stale probe completions after surface destruction/recreation. CI must still verify the Android NDK compilation and Kotlin tests, and physical-device behavior remains unverified until run on hardware.
