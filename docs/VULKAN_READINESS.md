# Vulkan Readiness and Backend Integration

## Current verified state

**Latest verified CI (2026-12-24):** M010 policy and edge tests passed Android CI #298 on `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840). Artifact ZIP: 16,434,491 bytes; SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2`.

- Production preview is OpenGL ES 2.0 hosted by Android `GLSurfaceView`.
- `RendererBackendSelector` activates GLES2 only; a Vulkan preference falls back to GLES2 with an explicit unavailable status.
- Native diagnostics create a temporary `VkSurfaceKHR`, inspect graphics/presentation queue support and query surface capabilities, formats and present modes.
- No VkDevice, VkSwapchainKHR, Vulkan render thread or Vulkan renderer exists.
- CI validates code/build behavior, not physical GPU presentation.

## M010 policy planner

A pure Kotlin planner chooses format/color-space pair, present mode, image count, extent, usage flags and composite-alpha flag from validated inputs. CI #297 and #298 passed for the planner and its edge-case tests. It does not call Vulkan or own native resources.

## Native surface-capability adapter follow-up — awaiting CI

The latest unverified change extends the JNI Android Surface snapshot from 11 to 19 values:
- Existing presentation diagnostic fields (instance/surface/device/queue/extension/counts).
- `currentExtent.width/height`; Vulkan `UINT32_MAX` variable-extent sentinel is encoded as -1.
- `minImageExtent` and `maxImageExtent`.
- `supportedUsageFlags` and `supportedCompositeAlpha`.

Kotlin parses and validates the snapshot, distinguishes a fixed extent from the variable sentinel, and maps capabilities into the policy model. Formats and present modes are still explicit adapter inputs; native serialization of actual format/color-space pairs and present-mode values remains outstanding. The follow-up is not complete until CI passes.

## Integration boundaries

- `PreviewBackendController` is the UI-facing lifecycle/command contract; GLES2 implements it.
- Surface capability values must all come from the same selected physical device. The native probe still needs to expose selected device identity and queue-family indices alongside detailed format/mode values.
- A Vulkan backend must own all Vulkan handles and native-window lifetime on a dedicated render thread; do not reuse the GLES EGL surface.

## Safe implementation sequence

1. Verify the 19-value JNI snapshot and Kotlin adapter.
2. Serialize live VkSurfaceFormatKHR pairs and VkPresentModeKHR values with bounded counts.
3. Tie all returned capabilities to one selected device and queue-family selection.
4. Implement VkDevice, swapchain creation/recreation and deterministic teardown on a dedicated thread.
5. Present a minimal clear frame, then a triangle.
6. Preserve GLES2 fallback until physical-device validation passes.

## Release gates

Vulkan remains diagnostic/planning-only and cannot be selected until a real renderer and physical-device validation pass. No Vulkan renderer or device support is claimed.
