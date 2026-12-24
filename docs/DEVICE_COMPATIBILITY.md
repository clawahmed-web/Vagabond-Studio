# Device Compatibility

## 1. Compatibility policy

Target the widest practical range of Android devices without promising universal support. The app must query runtime capabilities and select a supported rendering path. Unsupported effects should degrade gracefully with an explanation.

## 2. Graphics APIs

- Vulkan: enable only after querying API version, required features, formats and driver behavior.
- OpenGL ES: the first preview currently requests GLES 2.0; future renderer paths must query version, extensions, precision and framebuffer capabilities.
- The preview reports the active GL version/renderer string, but this is not yet a complete GPU capability inventory.
- Do not assume a particular API from chipset brand alone.
- Keep a basic renderer path for devices with limited capabilities.

## 3. Memory tiers

Test at least:
- 3–4 GB RAM entry-level devices.
- 6 GB mid-range devices.
- 8–12 GB and higher devices.

These are test cohorts, not hard installation gates. Runtime memory availability matters more than installed RAM alone.

## 4. Device test matrix

Include multiple GPU vendors and Android versions, low-resolution and high-density screens, 32/64-bit environments where relevant, and devices with different thermal behavior. Include Huawei/HONOR devices and verify operation without relying on Google Play Services.

## 5. Named target

HONOR 400 Pro is the current working test-device assumption. Before declaring it supported, record exact model identifier, RAM/storage variant, Android/MagicOS version, GPU/API capabilities and test build hash. A successful emulator test does not substitute for physical-device testing.

## 6. Graceful degradation

If a feature is unavailable, offer a lower-cost visual approximation or disable only that feature. Explain the reason. Preserve the project so it can be reopened on a more capable device.

## 7. Release compatibility record

For every tested device, record:
- Model and OS build.
- RAM variant and free memory at test time.
- GPU, driver and graphics API.
- Selected backend and quality profile.
- Installation, launch, editor, import, save, export and thermal results.
- Known limitations and reproducible failures.


## Vulkan status

Vulkan is not implemented and must not be inferred from Android API level or device branding. The app continues to use GLES2 when a compatible live context exists. Future Vulkan selection requires runtime loader/device/queue/surface/format validation and physical-device tests; otherwise the renderer must fall back to GLES2.
