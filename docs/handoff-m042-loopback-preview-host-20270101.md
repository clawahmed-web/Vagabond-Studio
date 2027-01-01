# M042 — loopback-only preview host

Branch: `work/m042-loopback-preview-host-20270101`
Base M041: `11a6315c7f2fc9b05b82c2925a15bd6bf0e989b7`

## Change
Added `LocalPreviewServer`, an explicitly IPv4-loopback-bound HTTP host. It binds to 127.0.0.1 on an OS-assigned port, creates a fresh cryptographic session token per instance, and exposes only POST /preview. Requests require an exact Origin, the session token in a dedicated header, one bounded Content-Length, and application/json. Transfer-Encoding and duplicate/malformed length metadata are rejected. The body is read in bounded chunks before strict JSON/protocol validation and declarative frame dispatch. Responses are bounded, no-store JSON; no CORS headers are added and request logging is disabled.

The host has explicit single-start and deterministic close behavior. It does not expose a public interface, execute scripts, or put the session token in a URL.

## Tests
Added loopback integration coverage for valid frame dispatch, wrong Origin/session rejection, oversized request rejection before body read, unknown route, non-declarative payload rejection, loopback-only bind, and lifecycle/shutdown behavior.

## Verification
- Host implementation commit: `6ed8682427cb88c2c3c49dd1ef1e98e1c56d549a`.
- Integration test commit: `c95fde5e588a4eb9cf54be27a5dbce669a8221fb`.
- Exact-head Python scene/preview CI [run 53146362655](https://github.com/clawahmed-web/Vagabond-Studio/actions/runs/53146362655) passed on final docs-updated HEAD `0ca911c33fdbce3324601066a0315c845f979ec9`. The `python-tests` job succeeded, including the new loopback integration tests.
- No browser bridge, browser visual QA, video playback, or public-network access is claimed.

## Resume
Run exact-head Python CI and inspect the integration logs. If green, next add deterministic timeout and partial-body regressions, then connect only a same-origin local browser caller after an explicit UI review. Keep arbitrary code execution disabled and do not add wildcard CORS.
