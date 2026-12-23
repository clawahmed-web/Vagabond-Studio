# Upstream Source and Asset Audit

Audit performed against the public default branches on 2026-12-23. Repository LICENSE files for all five projects contain the MIT License with copyright notice `Copyright (c) 2026 koinoxlovesentropy`. The code is therefore reusable under MIT terms, subject to retaining the copyright and permission notice in copies or substantial portions. This is a code-license finding, not blanket permission for third-party artwork, fonts, music or other bundled content.

## Repository inventory

| Project | Repository | Code license | Runtime dependencies | Key implementation / portability findings |
|---|---|---|---|---|
| Vagabond | koinoxlovesentropy/vagabond | MIT | pygame-ce >=2.5, numpy >=2.0 | Python/NumPy raster and glyph pipeline; Windows font directory; requires a separately supplied copyrighted manga panel for the exact composition. |
| Ice Flower | koinoxlovesentropy/ice-flower | MIT | moderngl >=5.12, numpy >=2.0, pygame-ce >=2.5 | ModernGL / GLSL, OpenGL 4.3 requirement; procedural crystal, petal mesh, point grains, ray-marched environment and beat-timed loop. |
| Koi Pond | koinoxlovesentropy/koi-pond | MIT | moderngl >=5.12, numpy >=2.0, pygame-ce >=2.5 | ModernGL / GLSL, OpenGL 4.3 requirement; text-character rendering, ray-marched garden, animated koi meshes and ripple-based water distortion. |
| Flame Lily | koinoxlovesentropy/flame-lily | MIT | moderngl >=5.12, numpy >=2.0, pygame-ce >=2.5 | ModernGL / GLSL, OpenGL 4.3 requirement; parametric flower surfaces, procedural placement, collision-aware bouquet construction and large point-grain effects. |
| Higanbana | koinoxlovesentropy/higanbana | MIT | pygame-ce >=2.5, numpy >=2.0 | CPU-generated parametric point cloud, camera animation, LOD tiers and multilingual phrase rendering; source currently references Windows font paths. |

## Findings and reuse decisions

### Vagabond
- README identifies the reference panel as artwork from *Vagabond* by Takehiko Inoue and explicitly says the image is not included because it is not the repository author's property.
- The code expects a user-supplied image at a specific path and uses fixed eye/hand/sword coordinates for that composition.
- The Android version must use original, licensed or user-imported images. Do not bundle the manga panel or recreate protected characters/artwork as a shipped asset without permission.
- Portable algorithmic concepts include glyph-shape matching using six sampling regions, direction glyphs, image masks, wave-driven reveal and a procedural burn-front effect. Reimplement in native code or shaders; do not port Windows font paths.

### Ice Flower
- README describes a crystal impact, frost growth, flower opening, a frozen lake, a field of flowers, northern lights, cabin lighting and a dissolve/reassembly loop.
- The described implementation uses a 17-petal / 11-needle flower, point grains, a plane-based crystal ray trace and a ray-marched height-map environment.
- The README cites about 900,000 grains on the flower and a multi-scale field. Treat these as source-scene characteristics, not Android defaults. The Android implementation needs quality-scaled budgets and LOD.
- OpenGL 4.3 / ModernGL desktop assumptions are not directly portable to Android GLES or Vulkan.

### Koi Pond
- README describes five koi on a seamless loop, rain, lantern, firefly, cat and flower interactions.
- The rendering approach uses color and direction buffers to select text glyphs, a ray-marched garden, animated koi meshes and water-surface distortion.
- The source uses Consolas with fallback behavior. Android must use app-licensed fonts and test glyph metrics on device.

### Flame Lily
- README describes sparks forming lilies, roses, buds and leaves, then a burn/dissolve/reformation loop.
- The source describes parametric petal/stem/ribbon surfaces, precomputed flower placement and collision avoidance, and a pixel-grid presentation.
- Source-scale grain and geometry counts must not be copied as fixed mobile settings. Rebuild with deterministic seeds, bounded geometry and adaptive LOD.

### Higanbana
- README describes a red spider lily assembled from points, multilingual words flowing into a bud, flower opening and a field bloom.
- The source uses parametric curves/surfaces sampled into points, additive blending, a camera path and multiple LOD tiers.
- It includes a multilingual phrase list and Windows font-file references. Text/font coverage, script shaping, bidirectional layout and font licensing require independent validation on Android.

## Dependency and asset follow-up

The five `requirements.txt` files were inspected. Their direct Python dependencies are listed above. This is not yet a complete transitive dependency or software-bill-of-materials audit. Before importing or translating any implementation, record the relevant upstream dependency versions and licenses, then identify Android equivalents.

Repository README previews/covers and source-specific external images are not automatically licensed by the code MIT license. Music, social-media overlays, fonts and any third-party content must be reviewed separately. No upstream image, font, music or code asset has been copied into this Android branch.

## Porting policy

- Reimplement the rendering and interaction behavior using Kotlin/C++, Android NDK, Vulkan and OpenGL ES.
- Treat Python, pygame-ce and ModernGL as source-reference dependencies only; do not package a Python desktop runtime for the app.
- Preserve MIT notices for any code copied or substantially adapted.
- Maintain a per-file provenance record if source code is reused.
- Prefer clean native implementations of algorithms when practical.
- Ship only original, licensed, public-domain or user-imported media.
- Use app-shipped, reviewed shaders; imported packs cannot contain executable shaders or scripts.

## Audit status

- [x] Repository existence and default branch checked.
- [x] LICENSE files checked for all five repositories.
- [x] README files checked for all five repositories.
- [x] Direct requirements.txt files checked.
- [x] Main Python entry points sampled for portability and algorithm inventory.
- [ ] Full source-file inventory and per-file reuse map.
- [ ] Transitive dependency and third-party license review.
- [ ] Font and all media provenance review.
- [ ] Android-native port design and benchmark plan per algorithm family.
