---
id: dk-f7ce6d88
type: bug
created: 2026-11-03
status: wip
since: 2026-11-03
area:
priority: P1
rank: zn
parent:
fixes: []
blocked_by: []
relates: []
---
# Map transfer clicks to matching and shift clicks to all

Plain click selects MATCHING; Shift-click selects ALL in both directions. Add tooltip and bridge tests, keep 0.9.0, run fast gate and final candidate audit. Record hashes and results in transfer-handoff.md.

Implementation verified: click regression red-to-green; all 302 unit tests and final test/build/verifyReleaseJar pass at BelowNormal using cached dependencies. Client remains 0.9.0. Final jar SHA-256 8d64e5155f703fe5170b9fb9541a92ddb1504f1bdc3dac37bae59d4a8fd4fe35. Existing audit-candidate.cjs staged that exact candidate; transformation audit is waiting on another Minecraft JVM. Keep open until audit outcome is recorded.
