# M049 — reject HTTP Expect headers before preview body handling

Date: 2027-01-01

## Change
- Override the HTTP/1.1 `100-continue` handshake to return HTTP 417 and close the request without inviting a body upload.
- Reject any Expect header that reaches the POST handler, including unsupported expectation values.
- Keep the fixed endpoint, loopback Host, Origin/session, content framing, content-type, and body-size checks unchanged.

## Tests
- Raw socket test for `Expect: 100-continue`: requires 417 and explicitly forbids a 100 interim response.
- Raw socket test for an unsupported expectation token: requires 417.

## Scope
- Local loopback preview server only.
- Exact-head GitHub Actions run [53152738753](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53152738753) passed on `1b50e855995ff8d27fd2ee6fee5af487233b09cd`; all 59 Python scene/preview tests passed.
- No browser/public-network integration, Android package, or physical-device validation is claimed.
