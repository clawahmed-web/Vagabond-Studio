# M033 — bounded declarative preview protocol (2027-01-01)

Implementation commits:
- Protocol validator: `f5bd44a38706ada5395541e58da36d307756a4ae`
- Regression tests: `422e61ebbedaf7700ffebbb7903d2a9d6f32c1f3`

Added `tools/preview_protocol.py`. It accepts only a versioned request containing scene, timeline and integer frame; validates the scene and timeline using the existing Python validators; rejects unknown fields, booleans, negative/oversized frames and frames beyond the timeline duration. It does not execute scripts, import user modules, evaluate expressions or start a server.

Added `tests/test_preview_protocol.py` covering normalization and rejection cases.

Verification boundary: no local Python execution is claimed. Exact-head push CI lookup immediately after the test commit returned no runs yet. Recheck GitHub Actions for the exact branch HEAD before relying on this change. This is a request-validation boundary only, not a live browser-to-Python bridge or visual QA.

Resume: inspect exact-head Python scene-model and scene/preview workflows. Fix any failure first; then implement a bounded transport adapter that calls this validator and the deterministic evaluator without arbitrary code execution.
