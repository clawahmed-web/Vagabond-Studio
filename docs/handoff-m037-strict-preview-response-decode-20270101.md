# M037 — Strict preview response decoder

Branch: work/m037-strict-preview-response-decode-20270101
Base M036: af96656070c330ad8600390cacabf3ad279927b2

Implementation:
- tools/preview_transport.py adds decode_preview_response(payload, max_bytes=...). It requires bytes, enforces the 2 MB global cap and caller budget, decodes strict UTF-8, rejects duplicate JSON keys and non-finite constants, validates exact envelope keys, version 1, integer frame 0..1,000,000 and object-valued scene.
- tests/test_preview_transport.py adds round-trip and malformed payload regressions.

Commits:
- Decoder: 5dea9844c94e5c8b2cf30177555d954fcab813b2
- Tests: 2bf8c146b19ee631250cba0532a744a2987c4cbc
- Status: ac05deb8746c20cf0a2cf25c889897d51ad44cf0

Verification: exact-head Python CI pending. No local Python execution or live browser/host transport is claimed. The module does not open sockets or execute user scripts.

Resume: inspect Python scene/preview workflow on final HEAD, fix any failures, then implement a local transport only with explicit origin/session validation and bounded request/response handling.
