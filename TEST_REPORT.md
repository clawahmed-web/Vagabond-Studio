# Test Report

## Latest verified baseline

- Commit: 7c3894346856677c76dc738990bd1ecf256ebed8
- Workflow: [Android CI #249](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51356864976)
- Result: Passed.
- Native CMake build and CTest: passed.
- Kotlin unit tests: passed.
- Android debug APK assembly: passed.
- APK artifact upload: passed.
- Artifact archive size: 16,372,751 bytes.
- Artifact SHA-256: d0a0be12dc7aac7d4ae19a4bd59342fbfe4149cb07519f33b0f2b72633f5fb67.

## Current milestone under test

M004 adds runtime GLES capability probing and JVM tests. No passing CI run for the M004 branch has been recorded yet. Do not treat the baseline APK as containing M004.

## Not covered by CI baseline

- Actual GPU rendering correctness on physical Android devices.
- EGL context loss/recreation across vendor drivers.
- Sustained FPS, memory, battery and thermal behavior.
- Vulkan initialization or rendering.
- Installation and runtime behavior on each configured ABI.
- Release APK signing and update installation.

## Device status

No physical-device validation is recorded. HONOR 400 Pro remains an unconfirmed test-device assumption.
