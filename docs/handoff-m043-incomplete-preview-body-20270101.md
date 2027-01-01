# M043 — reject incomplete preview request bodies

Branch: `work/m043-reject-incomplete-preview-body-20270101`
Base M042: `9dd73443ae02cdfcf8c9aa7c20eba9d74ef1b4f6`

## Change
Added a loopback integration regression that advertises a larger Content-Length, sends only a short body, then half-closes the client write side. The server must return HTTP 400 rather than dispatching partial JSON or hanging.

## Verification
- Test commit: `571081470191bbe0b66b7f5da77725f6d3b21846`.
- Exact-head Python scene/preview CI pending.
- No browser bridge, visual QA, public-network access, or arbitrary code execution is claimed.

## Resume
Inspect the exact-head CI result and confirm the incomplete-body case terminates promptly. Then add a bounded request-timeout regression if needed before browser integration.
