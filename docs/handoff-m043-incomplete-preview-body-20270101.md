# M043 — reject incomplete preview request bodies

Branch: `work/m043-reject-incomplete-preview-body-20270101`
Base M042: `9dd73443ae02cdfcf8c9aa7c20eba9d74ef1b4f6`

## Change
Added a loopback integration regression that advertises a larger Content-Length, sends only a short body, then half-closes the client write side. The server must return HTTP 400 rather than dispatching partial JSON or hanging.

## Verification
- Test commit: `571081470191bbe0b66b7f5da77725f6d3b21846`.
- First run [53146731180](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146731180) exposed a test-harness defect: the raw HTTP fixture emitted literal backslash sequences instead of CRLF. The server correctly rejected the malformed request; the test fixture was corrected in commit `5cb29a5d1bfba1b1910a5a35d2c62b34ad48594e`.
- Retry [53146770584](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146770584) passed on `5cb29a5d1bfba1b1910a5a35d2c62b34ad48594e`; all 53 tests passed, including the incomplete-body rejection regression.
- Final docs-updated HEAD `9b055a0fd83927768671b42eb1c3a397b857c307` passed run [53146820617](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146820617); 53 tests passed.
- No browser bridge, visual QA, public-network access, or arbitrary code execution is claimed.

## Resume
Inspect the exact-head CI result and confirm the incomplete-body case terminates promptly. Then add a bounded request-timeout regression if needed before browser integration.
