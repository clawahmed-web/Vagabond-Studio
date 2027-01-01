# M048 — strict loopback Host header validation

Date: 2027-01-01

## Change
- Require exactly one HTTP Host header on the loopback preview endpoint.
- Require its authority to match the server's exact IPv4 loopback address and ephemeral port.
- Reject missing, duplicated, and mismatched Host headers with HTTP 400 before reading the request body.
- Preserve the existing Origin, session-token, Content-Length, Content-Type, and Transfer-Encoding checks.

## Tests
- Raw socket regression for missing Host.
- Raw socket regression for duplicate Host.
- Raw socket regression for a mismatched Host authority.
- Existing successful requests continue to send the expected loopback Host header through the standard HTTP client.

## Scope and limitations
- Tests exercise the local loopback HTTP server only.
- No public-network exposure, browser integration, Android packaging, or physical-device validation is claimed.
- CI evidence is pending until the M048 branch's pull-request workflow completes.
