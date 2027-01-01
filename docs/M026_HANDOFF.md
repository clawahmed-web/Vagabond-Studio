# M026 handoff — timeline sample-frame validation

Branch: `work/m026-sample-frame-guard-20270101`.

Change: `tools/timeline_model.py` validates the requested sample frame through the shared finite-number guard before any keyframe comparison or interpolation. This rejects booleans, strings, NaN and infinities instead of allowing ambiguous comparisons or late arithmetic failures.

Regression: `tests/test_timeline_model.py::test_sample_track_rejects_invalid_frame_values` covers all four invalid classes.

Exact latest documentation HEAD is recorded by the commit chain on this branch. Await GitHub Actions on this exact branch SHA. Do not claim browser QA, playback, Python bridge or export. Next: verify CI, then browser interaction/visual checks before adding playback.
