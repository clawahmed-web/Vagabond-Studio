# Next Task

## M004 — Verify runtime GLES capability diagnostics

1. Run Android CI on feature/gl-capability-diagnostics.
2. Fix compile/test failures without rewriting unrelated project history.
3. Verify the new GL capability model is reported only from the active GL render thread.
4. Ensure failed/unsupported queries degrade to a clear diagnostic message and do not crash preview startup.
5. Record the passing commit, CI run, APK artifact size and SHA-256 here and in PROJECT_STATUS.md.

## Following milestone

M005: introduce a capability-driven renderer selection boundary. OpenGL ES remains the only implemented backend. Vulkan must remain reported as planned/unavailable until a real Vulkan renderer is built and tested.
