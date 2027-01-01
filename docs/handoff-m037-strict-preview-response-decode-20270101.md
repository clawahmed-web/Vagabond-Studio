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

Verification: GitHub Actions run 53137347921 passed on exact source/test HEAD `f610894583263b274b96e866109af56673428ef4`; all five configured modules ran, 42 tests passed. PR merge-ref run 53137352814 also passed. This is Python CI only; no browser visual QA or live browser/host transport is claimed. The module does not open sockets or execute user scripts.

Resume: inspect Python scene/preview workflow on final HEAD, fix any failures, then implement a local transport only with explicit origin/session validation and bounded request/response handling.


Verification update: isolated Python harness populated with exact branch source/test contents passed 9/9 transport tests. This was not a full checkout or GitHub Actions run. Final source commit: 6fbd78ee833d15a52a4e56ab0b88e684a158ec56. Final test commit: 2dda6f2f3e67041b6b5b37e450aee57b916c431f. Status update: 661d503451dc31606d37ba3c24cc934eb5928c0a.


CI reconciliation: status update commit e3600c4e491255b7fee2be764145527924bd704c.
