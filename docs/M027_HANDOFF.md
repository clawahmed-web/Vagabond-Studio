M027 — Timeline sample-track shape guard

Implementation: `tools/timeline_model.py` validates the sample track container and each keyframe before interpolation. Malformed keys, empty keys, duplicate/unordered frames, invalid frame types and non-finite values fail closed.

Regression: `tests/test_timeline_model.py` adds malformed track/key cases.

Branch: `work/m027-sample-track-shape-guard-20270101`
Implementation commits: `5674f39e4e01e7a48c96e7640fd119e21fb11077`; regression commit: `6d52feb48513a3471b7c0d1035a35418eb7715e0`.

Final status/handoff commit: pending final branch inspection. Exact-head CI pending. No local Python run, browser QA, Python bridge, Blender, playback or export claim.

Resume: inspect exact-head Actions, fix failures, then implement playback only after browser interaction checks.

Verification update: first PR run 53074068233 failed because the stricter shape guard rejected valid normalized track metadata. The guard was corrected in source commit `804a661a4d7cb3dcac9245097bb6476d8e941ab0`; exact-commit push run [53074109477](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53074109477) passed. The final branch HEAD also contains status/handoff-only commits after that code SHA. No browser visual QA or live Python bridge is claimed.