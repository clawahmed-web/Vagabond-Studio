# M052 — reject excessive preview HTTP header counts

Date: 2027-01-01

## Change
- Added a raw-socket regression sending 101 request headers to the loopback preview host.
- Require HTTP 431 from the standard-library HTTP parser before the request reaches preview route dispatch.
- No production code change; the parser already enforces its header-count limit. M052 records this as a regression contract alongside M050's bounded header-read timeout and M051's request-line limit.

## Verification
- Test commit: `82e50d8bf00393a539ed89106fe500a647dcb867`.
- Raw HTTP fixture correction: `9d1cfacf4204227549182c334a3c40bc1ea292e6`.
- Exact-head Python scene/preview push CI [run 53160041947](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53160041947) passed on `eac4829df1471f4cb5690280152bd8b64734f82d`; the Python scene/preview test job passed.
- Loopback Python socket test only. No browser visual QA, public-network integration, Android package, or physical-device validation is claimed.

## Constraints
- Branch: `work/m052-reject-excessive-preview-headers-20270101`.
- Base: M051 PR #49.
- Keep the PR unmerged pending owner approval.
