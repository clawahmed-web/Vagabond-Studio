# M044 — bounded stalled-body timeout regression

Branch: `work/m044-preview-request-timeout-regression-20270101`
Base M043: `78132d4a54e86d1f929d05ac6ae43770d65d21ae`

## Change
Added a loopback integration test that sends valid route/origin/session/content-type headers, advertises a ten-byte request body, sends only two bytes, and deliberately keeps the client write side open. The server's five-second socket read timeout must produce HTTP 400 before the test's seven-second upper bound. This complements M043, which covers a client that half-closes after sending an incomplete body.

## Verification
- Initial test commit: `f68760d2468685ed821ebb4d19d97fee1983e3e3`.
- Corrected raw HTTP CRLF fixture: `a59619507daaacb26a9c6ea0d2b57a4a6c4377a4`.
- Exact-head Python CI is pending. No test pass is claimed until GitHub Actions completes.
- No browser integration, public-network exposure, visual QA, or arbitrary code execution is claimed.

## Resume
Run the full Python scene/preview suite and confirm the stalled-body test returns HTTP 400 within the bounded timeout.
