# Native Porting Matrix

This document maps desktop source behavior to Android-native implementation work. It is a design map, not a claim that these features have been ported.

| Source family | Behavior to preserve | Android implementation direction | Mobile constraints / validation |
|---|---|---|---|
| Vagabond | Glyph shape matching, directional glyphs, reveal wave, red sun, burning transition | Native image sampling + glyph atlas; GPU compositing and particle burn front | User-owned/licensed input only; Unicode/font fallback; avoid full-resolution CPU loops |
| Ice Flower | Crystal impact, frost, faceted petals, lake waves, aurora, dissolve/reform | Procedural meshes and shader variants; bounded point buffers; beat-based timeline | LOD for grain count; simplified refraction/reflection on GLES |
| Koi Pond | Glyph-text scene, koi paths, rain, lantern, firefly, ripples | Scene graph + instanced fish meshes + water shader + optional glyph post-process | Stable frame pacing; font fallback; water render target budget |
| Flame Lily | Sparks weave a bouquet, parametric flowers, collision-aware placement, burn/reform | Precompute bounded flower layout; procedural mesh generation; instanced particles | Avoid million-particle fixed defaults; background precompute cancellable |
| Higanbana | Parametric spider lily, point-cloud sampling, text sphere, bloom field, camera orbit | LOD-aware point renderer, deterministic sampling, native text shaping | Multilingual scripts, RTL, font licensing and per-device point budget |

## Shared engine primitives

1. Deterministic timeline and easing library.
2. Scene graph with stable node IDs and versioned serialization.
3. GPU capability and resource-budget model.
4. Particle emitter with deterministic seeds and bounded allocation.
5. Procedural mesh buffers and LOD selection.
6. Glyph atlas and Unicode text shaping strategy.
7. Render-to-texture and post-processing pipeline.
8. Export renderer using fixed time steps.

## Porting sequence

Implement and benchmark each primitive independently before composing full scenes. Keep each family behind feature-level tests and quality caps. Compare output behavior, not exact desktop pixel identity, unless a test fixture is original/licensed and deterministic.
