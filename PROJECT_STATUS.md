# Project Status

**Current milestone:** M010 — pure Kotlin swapchain planner is CI-verified; native Vulkan surface-capability adapter follow-up is awaiting CI.
**Working branch:** `feature/gl-capability-diagnostics`
**Current branch head:** `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`
**Latest fully verified commit:** `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`
**Latest CI:** [Android CI #298 — passed](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/51517394840)
**Debug artifact:** `vagabond-studio-debug-apk`, archive 16,434,491 bytes, SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2` (ZIP archive, not extracted APK).
**Physical-device validation:** Not performed.
**Release APK:** Not signed; CI artifact is a debug build.

## Repository and review state

- `main` remains unchanged; no merge to main was performed.
- PR #3 remains open and unmerged.
- PR #4 remains open and unmerged, targeting `feature/project-persistence`.
- Configured ABIs: arm64-v8a, armeabi-v7a and x86_64; runtime execution on each ABI is not validated.
- HONOR 400 Pro is not confirmed as the physical test device.

## Implemented capabilities

- Kotlin / Jetpack Compose Android app; C++20 / Android NDK / CMake native library and JNI.
- OpenGL ES 2.0 preview with six first-pass procedural scene node types.
- Scene editor: layer operations, transforms, opacity, tint, blend modes, hierarchy transforms, undo and redo.
- Versioned local project storage, checksums, staged atomic writes, corruption preservation, migrations, multi-project library, autosave and last-project recovery.
- Validated `.vgs` import/export; imported projects receive new IDs.
- Runtime GLES capability probe and explicit GLES2-only renderer selection/fallback.
- Android memory and thermal telemetry, bounded frame-time sampling, adaptive quality with hysteresis and manual Low/Balanced/High/Ultra controls.
- Enforced particle limits: Low 96, Balanced 256, High 768, Ultra 2,000; simulation cadence bounded at 30/45/60 updates per second.
- Low/Balanced off-screen GLES2 render scaling with framebuffer/shader/allocation fallback to full resolution.
- Lifecycle-aware Choreographer scheduling for 30/45/60 FPS targets.
- UI-facing `PreviewBackendController` contract implemented by the GLES2 view.
- M009 native Vulkan inventory and Android Surface diagnostic, including temporary VkSurfaceKHR creation and queue/surface capability queries.
- M010 pure Kotlin swapchain policy planner with format/color-space selection, MAILBOX/FIFO policy, image-count bounds, fixed or clamped extent, usage validation and composite-alpha selection.
- Follow-up capability adapter code adds a 19-value JNI snapshot for live current/min/max surface extents, supported usage flags and composite-alpha flags, with Kotlin parsing and adapter tests. This follow-up is not yet CI-verified.

## Latest verified CI evidence

Android CI #298 passed on `33ccb1dd94d3a73cea9a4b05b2b49498cf9b8c46`: native CMake/CTest, Kotlin unit tests, Android debug APK assembly and artifact upload. Artifact ZIP: 16,434,491 bytes; SHA-256 `275f0edd684bfcdfce9034acace15e0e9312a405dcea761e3d7fd46dc54d8fd2`. It verifies the previous planner and expanded regression suite, not the unverified 19-value adapter follow-up.

## Remaining limitations

- Vulkan remains diagnostic/planning-only: no VkDevice, VkSwapchainKHR, Vulkan rendering thread, swapchain presentation or Vulkan renderer exists.
- Surface format and present-mode details are still not returned as native per-entry data; the adapter currently receives those as explicit inputs.
- GLES2 remains the only active renderer; Vulkan is not selectable.
- No physical-device validation of visual correctness, sustained FPS, input latency, battery, memory or thermal behavior.
- No per-ABI device execution evidence or signed release APK.
- Only one visible particle emitter is simulated at a time.
- Full water/ice simulations, real font/glyph rendering, image import and image-to-scene processing remain incomplete.
- Timeline/keyframes, PNG/GIF/MP4 export and optional online catalog/sync remain future milestones.
- Core editing and project persistence are designed to work offline.

## Next actions

1. Verify the 19-value JNI capability snapshot and Kotlin adapter with CI.
2. Add native surface-format and present-mode value arrays, preserving format/color-space pairs.
3. Feed only fully matched live native data into the policy planner.
4. Then implement the dedicated Vulkan render-thread and swapchain lifecycle; retain GLES2 fallback.
