# M051 — reject oversized preview HTTP request lines

Date: 2027-01-01

## Change
- Added a raw-socket regression sending an HTTP request line beyond Python's HTTP server request-line limit.
- Require HTTP 414 before the request reaches preview route handling.
- No production code change: the standard-library HTTP parser already enforces this bound; M051 locks the behavior into the preview host's regression suite.

## Verification
- Test commit: `f76039fb7f8e5ae148b098caa84dd3355ddb8ef1`.
- CRLF fixture correction: `1ec344566968f662cdb96ab14b4f30e925dee4da`.
- Exact-head Python scene/preview push CI [run 53155080712](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53155080712) passed on docs-updated branch HEAD `a3c1a2204eaab47e5d5b2858206471771c2976f0` (including code/test commit `1ec344566968f662cdb96ab14b4f30e925dee4da`); the complete Python scene/preview test job passed.
- Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation.

## Constraints
- Branch: `work/m051-reject-oversized-request-line-20270101`.
- Base: M050 PR #48.
- Keep the PR unmerged pending owner approval.
