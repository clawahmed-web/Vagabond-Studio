# M041 — Cryptographic preview session token factory

Branch: `work/m041-cryptographic-session-token-factory-20270101`
Base M040: `726eea285cb6f1bfce19db32acc879b59add8875`

## Change
Added `generate_preview_session_token()`, implemented with Python's `secrets.token_urlsafe(32)`. The factory uses the operating system cryptographic random source and emits a URL-safe token accepted by the M040 policy.

## Tests
- Two generated tokens are distinct in the test run.
- Generated values are within the policy length bound and contain only the allowed URL-safe ASCII alphabet.
- Each generated token is accepted by `validate_local_preview_request_metadata` as its configured expected token.
- Implementation commit: `8a9ff8e8cadab68436bd2125806883df0f3b8dc8`.
- Test commit: `002e4c7864a5dd369f9b86517fd8f4163b55dbe2`.
- Exact-head Python CI pending.

## Boundary
This is a token factory and policy test only. It does not implement a server, socket binding, HTTP request lifecycle, browser bridge, CORS policy or live preview integration.

## Resume
After exact-head CI passes, design the host lifecycle separately: bind explicitly to a loopback interface, derive the expected origin from the actual bound address/port, keep the session token in process memory, cap request bytes while reading, and provide deterministic shutdown. Do not expose the token in logs or URLs.
