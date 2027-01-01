# M047 — reject malformed preview HTTP metadata

Branch: `work/m047-reject-malformed-preview-http-metadata-20270101`
Base M046: `f3a43f69d284531200089d5eeb10ad75583f9463`

## Change
Added raw loopback HTTP regressions for three malformed request cases:
- Missing Content-Length returns HTTP 411.
- Signed/non-decimal Content-Length returns HTTP 411.
- Duplicate Content-Type headers return HTTP 415.

The production handler is unchanged. Requests use valid loopback Origin/session metadata so each case isolates the HTTP framing/content-type guard.

## Verification
- Test commit: `38240ba41291cd8240cb41390d6f801a8cc1f6d8`.
- Exact-head Python CI pending; no pass claimed.
- No browser/public-network integration or arbitrary code execution claimed.

## Resume
Run the full scene/preview test suite and confirm all three malformed-metadata cases are rejected with their expected statuses.
