# M045 — reject ambiguous HTTP request framing

Branch: `work/m045-reject-ambiguous-preview-framing-20270101`
Base M044: `6b0bdd9a56acc9090fc68d12f3ea1ca41f58ae57`

## Change
Added raw loopback HTTP regressions for two ambiguous request-framing cases:
- Duplicate Content-Length headers must be rejected with HTTP 411.
- Any Transfer-Encoding header, including a request that also supplies Content-Length, must be rejected with HTTP 400.

Both cases use the existing fixed route, exact origin and session headers. No production server behavior was changed.

## Verification
- Initial test commit: `1873e2f68915aa7e114505f20b2e6dee3a24eac4`.
- Corrected raw HTTP CRLF fixture: `1aa298d1403bab1a1ef08fb29a657088c96e7ad9`.
- Exact-head Python CI pending; no pass claimed yet.
- No browser/public-network integration or arbitrary code execution claimed.

## Resume
Run the full scene/preview test suite and verify both malformed framing cases fail closed.
