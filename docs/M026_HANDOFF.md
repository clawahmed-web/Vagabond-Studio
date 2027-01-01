# M026 handoff — timeline sample-frame validation

Branch: `work/m026-sample-frame-guard-20270101`.

Implementation commit: `dec29162ad37f9253426ddaa6de0fab96d13e0c1`.
Regression-test commit: `ca07e1554ae193b6d5d439bc80f98a6f081030e4`.
Status update commit: `b2df503f6869596ae68239eb52a985453ad2b117`.

`sample_track` validates its requested frame through the shared finite-number guard before keyframe comparisons or interpolation. Booleans, strings, NaN and infinities are rejected. Regression coverage is in `tests/test_timeline_model.py`.

PR #22 is draft and stacked on M025. Exact-head Actions run is pending at the time of this handoff. No browser visual QA, playback, live Python bridge or export is claimed. Next: verify exact-head CI; then perform browser interaction/visual checks before adding playback.