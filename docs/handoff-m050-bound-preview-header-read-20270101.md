# M050 — bound preview HTTP header reads

Date: 2027-01-01

## Finding
The preview handler applied its five-second socket timeout only inside `do_POST`. Python's HTTP request parser consumes the request line and headers before dispatching to `do_POST`, so a local client that sends an incomplete header block could retain a handler thread without reaching the existing timeout.

## Change
- Apply a five-second timeout to each accepted client socket in the preview HTTP server's `get_request` path, before `BaseHTTPRequestHandler` parses request headers.
- Preserve the existing body-read timeout and all loopback, Host, Origin, session, framing, content-type and size checks.
- Add a raw-socket regression that sends an incomplete HTTP header block and requires the connection to close within the configured timeout budget without a response.

## Verification
- Source commit: `bdc888557c446ff5dad6877380d98c0dd4e92f5e`.
- Test commits: `d4865c40fdff34c0fd8263ef9b0f150f7c944e7b`, fixture correction `51f0e4f7ea4f15831804da814e3b5f0cd3bdb943`, CRLF correction `b74f62442ee036645d2ea0a79affd5fafcfdbd40`.
- Exact-head GitHub Actions run [53154181966](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53154181966) passed on final PR head `557d319305cd2c7cd0e559a8f1807c33ee6aad9c`; the complete Python scene/preview test job passed.
- Loopback Python socket regression only. No browser visual QA, public-network integration, Android package, or physical-device validation is claimed.

## Constraints
- Branch: `work/m050-bound-preview-header-read-20270101`.
- Base: M049 PR #47 head `a5b46ffe3dd7667a7e1a693625de5e590cb6fd84`.
- Keep the PR unmerged pending owner approval.
