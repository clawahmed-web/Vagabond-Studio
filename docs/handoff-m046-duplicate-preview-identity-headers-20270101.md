# M046 handoff — duplicate preview identity headers

- Scope: `tests/test_preview_server.py` only.
- Change: raw loopback requests with duplicate Origin or duplicate X-Preview-Session fields must fail with HTTP 400.
- Implementation behavior was not changed; existing server code already requires exactly one of each field.
- Test commit: `36febcbdb16766aa0c021d141afd40407b08c58b`.
- CI: pending exact final head; do not report pass until Actions confirms it.
- No browser visual QA, live Python/browser UI bridge, animation export, Blender, APK or Android validation is claimed.
- Next: inspect exact-head CI; fix any failure before starting the browser bridge.
