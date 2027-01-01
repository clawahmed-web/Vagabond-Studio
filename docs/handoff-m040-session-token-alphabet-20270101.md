# M040 — Restrict local preview session token alphabet

Branch: `work/m040-session-token-alphabet-20270101`
Base M039: `bac725505471c664255939592a46bdac778b69fb`

## Change
The pure request metadata policy now accepts only URL-safe session tokens of 32–256 characters using ASCII letters, digits, hyphen and underscore. The same rule is applied to the configured expected token and the request token before constant-time comparison. This avoids ambiguous whitespace/control/punctuation in a future HTTP metadata integration.

## Tests
- Added accepted URL-safe alphabet coverage and rejected whitespace, punctuation, non-ASCII and out-of-range lengths.
- Policy commit: `088a70f8ed40cc21d2b4418b3fc4b34f8c4eed78`.
- Test commit: `ba767e76a6d36994b696e8f02c97e9b42ebf8c63`.
- Exact-head Python CI is pending. No local full-suite run is claimed.

## Boundary
This remains a pure policy module. No sockets, HTTP server, browser bridge, dynamic execution or live preview transport were added. No browser visual QA is claimed.

## Resume
Check exact-head Python CI. Keep the future host design separate: loopback-only binding, per-launch cryptographic token generation, body-size enforcement before allocation, explicit shutdown, and no wildcard CORS or arbitrary code execution.
