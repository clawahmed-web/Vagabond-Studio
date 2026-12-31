# Run 21 — Project and timeline persistence
- Changed project JSON export to save a versioned envelope containing both scene and timeline.
- Open supports the versioned envelope and legacy scene-only JSON.
- Imported timeline is bounded to 500 tracks and 2,000 keys per track; track object references, animated properties, frame ordering/range and finite values are checked before accepting it.
- Added static source-contract regression tests. These are not browser interaction tests.
- Python execution and CI were not run in this turn.
- Resume with exact-head Python tests, then Browser QA for save/open round trips and malformed timeline rejection.
