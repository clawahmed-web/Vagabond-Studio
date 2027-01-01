# M046 — reject duplicate preview authentication headers

Branch: `work/m046-reject-duplicate-preview-auth-headers-20270101`
Base M045: `096e99bac37b44687fa4760ec85b8ff566637dee`

## Change
Added raw loopback HTTP regressions for duplicate Origin headers and duplicate X-Preview-Session headers. Both requests otherwise use the expected route, content type, body and valid values, but must be rejected with HTTP 400 because authentication metadata must be unambiguous.

## Verification
- Initial test commit: `511837b955a56cfc98c902a00ea8a2358955df2b`.
- Corrected raw HTTP CRLF fixture: `289427a728f73b36ff43d96e3f60dbbc513ea6c3`.
- Exact-head Python CI pending; no pass claimed.
- No production server behavior changed; no browser or public-network integration claimed.

## Resume
Run the full scene/preview suite and confirm both duplicate-header cases return HTTP 400.
