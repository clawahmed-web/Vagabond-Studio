# M039 — Loopback preview request metadata policy

Branch: `work/m039-local-preview-request-policy-20270101`
Base M038: `9c5ae70d4f7b0da565409f21d6d96a13392dcfe1`

## Change
Added `tools/preview_request_policy.py` with a transport-independent `validate_local_preview_request_metadata` function. It requires:
- POST only;
- an exact expected HTTP(S) loopback origin (localhost, IPv4 loopback or IPv6 loopback);
- an ASCII session token with at least 32 characters, compared using `hmac.compare_digest`;
- exact metadata keys and an integer content length within the configured/global request budget.

Malformed origins, remote origins, origin mismatch, missing/wrong token, unknown metadata, non-POST methods and invalid budgets fail closed. Error messages do not include token values.

## Verification
- Added `tests/test_preview_request_policy.py` for valid IPv4/IPv6 loopback, origin mismatch, remote/malformed origin, token, method, metadata shape and size limits.
- GitHub Actions PR run [53139878769](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53139878769) passed on code/test SHA `620065d9ca74bbce2d1895e94cf1cf39e4226fdc`.
- This is policy unit coverage only. The module opens no sockets and is not integrated into a server or browser. No browser visual QA or live transport is claimed.

## Resume
Design the actual local host separately: loopback-only bind, exact bound origin, session generation and delivery, request body read cap before allocation, one-request lifecycle or explicit shutdown, no wildcard CORS, no remote bind, and no arbitrary code execution. Integrate this policy before dispatch and add host-level integration tests before claiming a secure bridge.
