# M041 handoff — session token length boundary regressions

Date: 2027-01-01
Branch: work/m041-token-boundary-regressions-20270101
Base: 726eea285cb6f1bfce19db32acc879b59add8875
Test commit: d7f1cff5c76ec6d946d7092ee957cc9ea14efc58

## Change
Added presented-token boundary cases to `tests/test_preview_request_policy.py`: 32 and 256 URL-safe characters are accepted when configured identically; 31 and 257 are rejected. No production policy behavior changed.

## Verification
Exact-head Python scene/preview CI is required. This test remains a pure policy test; it does not create sockets, run an HTTP server, connect a browser, or execute imported code. No visual QA, Blender run, APK, or animation export is claimed.

## Resume
Check the workflow result for the final branch HEAD, record its SHA, then continue toward a real bounded local preview host only after explicit lifecycle and port-binding design. Keep Python as the internal declarative engine and the no-code UI as the authoring path.