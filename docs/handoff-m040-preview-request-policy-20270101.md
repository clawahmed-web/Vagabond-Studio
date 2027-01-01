# M040 handoff — bounded preview request policy (2027-01-01)

## Base and scope
- Branch base: `work/m039-local-preview-request-policy-20270101`.
- This handoff is documentation-only; it does not claim a new implementation or test run.
- Product remains a visual no-code authoring studio. Python is the internal declarative evaluator, not the user's authoring surface.

## Required next implementation
1. Inspect the M039 request-policy code and its tests on this branch.
2. Identify one missing deterministic boundary case in the local preview request parser (do not duplicate request size, header count, line length, strict Host, Expect, or existing malformed metadata coverage).
3. Add a regression first, confirm it fails for the intended reason, then implement the narrowest fix.
4. Keep request parsing bounded, loopback-only, and declarative. Never execute project scripts, shaders, or imported Python.
5. Run the relevant Python scene/preview suite on the exact code/test SHA; record the run URL and result before claiming success.

## Explicitly not verified
No browser runner, visual QA, live browser/Python bridge, Blender execution, PNG/GIF/MP4 export, Android build, or device test is claimed by this handoff.

## Resume checkpoint
Start by fetching the M039 source/test files and latest exact-head workflow result. Do not infer the branch HEAD from an earlier PR or another branch. Do not merge any PR without owner approval.
