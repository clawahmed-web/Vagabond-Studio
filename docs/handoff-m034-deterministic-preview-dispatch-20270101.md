# M034 — deterministic preview dispatch (2027-01-01)

Implementation: `tools/preview_dispatch.py` (commit `23d14dd83a7134a9f12119528f9f96c2661adfe7`).
Regression tests: `tests/test_preview_dispatch.py` (commit `72a2d107ae7ca96a8acd671f45e6ec413161656a`).

The transport-neutral dispatcher validates the versioned request through the existing preview protocol, then calls the deterministic frame evaluator and returns a small versioned snapshot envelope. It has no server, filesystem, dynamic import, script execution, eval, or arbitrary shader path. Tests cover interpolation, unknown script-field rejection and request immutability.

Verification: do not claim local Python execution. Inspect GitHub Actions on the final branch SHA, especially the Python scene-model/preview workflow, before acceptance. This is an in-process dispatch boundary, not a browser-to-Python network bridge or visual QA.

Resume: fix any exact-head CI failure; then integrate the dispatcher behind an explicit local host bridge and add origin/session/size controls before browser communication.
