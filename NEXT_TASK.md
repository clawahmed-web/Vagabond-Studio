# Next Task

## M004 — Verify runtime GLES capability diagnostics

1. Run Android CI on feature/gl-capability-diagnostics.
2. Fix compile/test failures without rewriting unrelated project history.
3. Verify the new GL capability model is reported only from the active GL render thread.
4. Ensure failed/unsupported queries degrade to a clear diagnostic message and do not crash preview startup.
5. Record the passing commit, CI run, APK artifact size and SHA-256 here and in PROJECT_STATUS.md.

## Following milestone

Finish M005 by verifying the capability-driven renderer selection and fallback contract on CI, then add a device-level EGL context-loss/recreation test plan. OpenGL ES remains the only implemented backend. Vulkan must remain reported as planned/unavailable until a real Vulkan renderer is built and tested.

After M005, implement M006: collect Android memory, thermal and sustained frame-time telemetry and feed it into the existing quality policy. Do not mark adaptive quality complete until the selected quality budgets actually control render workload.
