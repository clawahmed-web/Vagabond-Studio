# Test Report

## Latest verified CI — M009 backend boundary

- Commit: `0226c6df045f7e62313c4ec99e9d4ea00dfb2ba1`.
- Workflow: [Android CI #287](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51389033919).
- Result: **Passed**.
- Native CMake build: passed.
- Native CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- Debug APK artifact upload: passed.
- Artifact name: `vagabond-studio-debug-apk`.
- Artifact archive size: 16,397,213 bytes.
- Artifact archive digest: `sha256:9fe0a91a3b13df6bbb2fe765bb3b401fde21fe9bd2b302f726453090531e92e`.
- The size and digest refer to the GitHub Actions ZIP artifact, not the extracted APK.
- Artifact is a debug build, not a signed release APK.

## M008 coverage

- Render-target sizing tests cover requested scale, aspect ratio, GL maximum texture size, invalid dimensions/scale and full-scale behavior.
- Frame-pacing tests cover 30 FPS on 60 Hz, 45 FPS on 60 Hz, 60 FPS on 60 Hz, higher-refresh scheduling, duplicate timestamps and reset.
- CI validates compilation and unit behavior; it does not validate real display timing or GPU presentation on physical devices.

## Earlier milestone evidence

- Android CI #282 passed M007 on `b1ba35b2701e94bc70fcd0711341985803c92e08`: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51369298365).
- Android CI #278 passed M004/M005/M006: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51366381542).
- Android CI #249 passed the earlier Android/native baseline: [workflow](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976).

## Not covered / not claimed

- Physical-device visual correctness, framebuffer orientation and blend-mode behavior.
- Sustained FPS, input latency, touch responsiveness, battery use, memory pressure or thermal throttling.
- Dynamic display-mode changes on vendor-specific Android devices.
- EGL context loss/recreation on physical GPU drivers.
- Vulkan initialization or rendering.
- Runtime installation/execution across all configured ABIs.
- Release signing, update installation or distribution readiness.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.


## M008 frame-pacing regression tests

- Refresh-rate changes reset the vsync phase.
- Target-FPS changes reset the vsync phase.
- Explicit reset clears remembered refresh-rate and target configuration.
- All three tests passed in CI #286.

## M009 backend contract

The preview-controller interface and MainActivity integration are being submitted for CI validation. This interface does not add Vulkan code or alter the GLES2 rendering implementation.


## M009 native Vulkan inventory probe (pending CI)

- Native JNI probe inventories loader API version, VK_KHR_surface / VK_KHR_android_surface instance extensions, VkInstance creation, physical-device count, graphics queue families and VK_KHR_swapchain device extension.
- Kotlin parsing rejects incomplete snapshots and identifies candidates for further Android-surface testing.
- Tests cover missing loader, failed instance, missing graphics queue, missing swapchain extension, missing Android surface extension and malformed input.
- The probe deliberately does not claim presentation support: VkSurfaceKHR, surface formats, present modes and vkGetPhysicalDeviceSurfaceSupportKHR require a real Android native window and remain unimplemented.
- Vulkan is not selectable; GLES2 remains the only renderer.
