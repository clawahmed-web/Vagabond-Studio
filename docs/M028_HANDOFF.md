# M028 — Timeline playback controls handoff

Branch: work/m028-playback-controls-20270101
Base: M027 232a1a91ce8e9330a817de6cf718ceee8556fc13

Changes:
- editor/index.html loads editor/playback.js.
- editor/playback.js adds Play, Pause and Stop controls, advances the existing frame slider, caps playback at the configured slider maximum, and pauses when the document becomes hidden.
- tests/test_timeline_ui_contract.py checks the control contract and cleanup behavior.

Playback currently reuses the browser interpolation path. It is not the canonical Python evaluator and does not constitute a live Python/browser bridge. No browser visual or interaction QA is claimed.

Implementation commits:
- HTML loader: 554abdbb400468fc54cc4cfba7028924aa1ad35f
- Playback controls: 684c4310bf344369307827b813912847f7dc86e2
- Regression: f057cdaf4331e7a8170d25b7c07dbe55ef9709d2
- Status update: 75c1f7fb8b1afd30de86c5910b3127c19cc263f2

Resume: inspect exact-head GitHub Actions on the final branch SHA, fix failures before extending playback, then plan the validated local Python request/response boundary. Do not execute imported scripts or shaders.
