# M035 handoff — bounded preview response encoding

- Added `tools/preview_transport.py` with deterministic UTF-8 JSON encoding for dispatcher response envelopes.
- Enforces exact envelope keys, protocol version 1, integer frame bounds, finite JSON values, and a configurable response byte budget capped at 2,000,000 bytes.
- Does not open sockets, execute scripts, or access files. It is a serialization boundary only.
- Added `tests/test_preview_transport.py` for determinism, extra-field rejection, NaN rejection, oversized payload rejection, and global cap enforcement.
- Tests have not yet been executed in this run. Run `python -m unittest tests.test_preview_transport -v` and the existing scene/preview suite on the exact PR head.
- Browser transport, origin/session validation, visual QA, and export remain unimplemented.
