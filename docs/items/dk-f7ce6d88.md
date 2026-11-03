---
id: dk-f7ce6d88
type: bug
created: 2026-11-03
status: done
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

Final verification on 2026-11-03: Client 0.9.0 fast gate passes with 302 tests. SHA-256 8d64e5155f703fe5170b9fb9541a92ddb1504f1bdc3dac37bae59d4a8fd4fe35. Existing audit-candidate.cjs with CLIENT_AUDIT_JOB=transfer-final-20261103 passed after the host became free: 242 configs, 1800 verified targets, no failedTargets, newMissingTargets or newUnhandled. The four raw unhandled-config counts are existing harness allowlisted bootstrap cases; wrapper exit 0. No instance deployment or game client launch. Full current report: ~/projects/artifacts/evil-eye-pack/jobs/2026-11-02-stable-feedback/transfer-handoff.md. Owner in-game visual acceptance remains separate.
