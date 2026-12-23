# Vulkan Readiness and Backend Integration

## Current verified state

- The production preview is OpenGL ES 2.0 hosted by Android `GLSurfaceView`.
- `RendererBackendSelector` activates GLES2 only when the live context is compatible; a Vulkan preference currently falls back to GLES2 with an explicit unavailable status.
- The application now performs a diagnostic-only Vulkan loader/instance/physical-device inventory. It does not create an Android Vulkan surface, swapchain, command buffers, or a Vulkan renderer.
- Android API level and manifest feature declarations are not proof that a particular device has a usable Vulkan driver or presentation path.
- CI validates compilation and unit tests, not physical GPU behavior.

## Integration boundary

M009 introduces `PreviewBackendController` as the UI-facing command/lifecycle contract. The existing GLES2 view implements it; this is an architectural seam only and does not imply a Vulkan implementation. A future Vulkan backend must own its native window and all Vulkan resources on a dedicated rendering thread, handle surface recreation and teardown, and expose the same scene/quality/lifecycle operations.

## Required Vulkan probe

Before selecting Vulkan, probe the runtime loader and enumerate physical devices. Validate at minimum:
- Vulkan API version and required device extensions.
- Graphics and presentation queue families for the actual Android surface.
- Surface formats and present modes.
- Required image formats, usage flags, limits, and features.
- Device/driver identity for diagnostics.

A package feature declaration may be used as an early hint, never as the sole capability test.

## Safe implementation sequence

1. Native Vulkan loader/device inventory is implemented; next add Android surface-specific validation with structured failure reasons.
2. Add tests for capability parsing and selector decisions using synthetic snapshots.
3. Create a distinct Android `SurfaceView`/native-window lifecycle for Vulkan; do not repurpose the GLES EGL surface.
4. Prove instance/device/surface/swapchain creation and a minimal clear/triangle frame.
5. Add scene rendering incrementally, retaining GLES2 fallback for every unsupported or failed Vulkan path.
6. Test on physical devices across vendors, API levels, thermal states, rotation, pause/resume, and surface recreation.

## Release gates

Vulkan remains diagnostic-only and cannot be selected until surface validation, a real renderer, and physical-device validation pass. GLES2 remains the reliable fallback. No Vulkan renderer or device support is claimed by this document or by the backend interface.
