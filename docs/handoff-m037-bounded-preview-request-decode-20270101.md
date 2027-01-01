# M037 — bounded preview request decoding

- Branch: `work/m037-bounded-preview-request-decode-20270101`
- Base: M036 `af96656070c330ad8600390cacabf3ad279927b2`
- Added a strict UTF-8 JSON decoder for byte payloads with a 2 MB ceiling, duplicate-key rejection at every object depth, non-finite constant rejection, and object-root enforcement.
- The decoder is pure/in-process: it opens no sockets, accesses no files, and executes no imported scripts.
- Added regression tests for UTF-8, duplicate keys, root shape, invalid bytes, non-finite values, and byte-budget boundaries.
- Exact-head CI must include `tests.test_preview_request_codec` before acceptance.
- No browser transport or visual QA is claimed.
- Resume: inspect the exact M037 Actions result and repair failures before connecting this codec to a local transport.
