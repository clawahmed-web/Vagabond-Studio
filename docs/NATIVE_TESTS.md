# Native Engine Test Suite

## Purpose

Run the reusable C++ scene and particle core on the GitHub-hosted Linux runner independently of the Android NDK build. This catches native logic errors before packaging the Android app.

## Build

```bash
cmake -S engine/native -B build/native-tests \
  -DVAGABOND_BUILD_NATIVE_TESTS=ON \
  -DCMAKE_BUILD_TYPE=Debug
cmake --build build/native-tests --parallel 2
ctest --test-dir build/native-tests --output-on-failure
```

## Coverage

- Accept a valid parent-child scene hierarchy.
- Reject cyclic parent chains using iterative traversal.
- Reject missing parents, non-finite transforms, invalid scale and opacity.
- Enforce per-emitter particle capacity.
- Verify same-seed particle simulations produce identical positions and velocities.
- Ignore negative, NaN and infinite delta-time values.
- Enforce the global particle hard limit and sanitize non-finite emitter settings.

## Boundaries

These tests validate CPU-side data and simulation logic. They do not validate Android EGL, GPU driver behavior, frame pacing, shader output, Vulkan, or physical-device compatibility. Those require Android builds and device-level tests.
