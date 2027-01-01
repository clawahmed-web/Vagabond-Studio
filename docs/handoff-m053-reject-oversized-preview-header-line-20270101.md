# M053 — reject oversized preview HTTP header lines

Date: 2027-01-01

## Change
- Added a raw-socket regression sending a single HTTP header line larger than Python's standard-library parser limit.
- Require HTTP 431 before the request reaches preview route dispatch.
- No production code change; the parser already enforces the line-size bound. M053 records this boundary alongside M050's header-read timeout, M051's request-line limit and M052's header-count limit.

## Verification
- Test commit: `bbef82612d8f8465d7704238a855c38479a79687`.
- Python scene/preview push CI [run 53160942760](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53160942760) passed on test commit `bbef82612d8f8465d7704238a855c38479a79687`; all 63 Python scene/preview tests passed.
- Loopback Python socket test only; no browser visual QA, public-network integration, Android package, or physical-device validation claimed.

## Constraints
- Branch: `work/m053-reject-oversized-preview-header-line-20270101`.
- Base: M052 PR #50.
- Keep the PR unmerged pending owner approval.
