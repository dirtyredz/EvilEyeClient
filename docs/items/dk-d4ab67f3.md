---
id: dk-d4ab67f3
type: task
created: 2026-11-02
status: done
since: 2026-11-02
area:
priority: P1
rank: y
parent:
fixes: []
blocked_by: []
relates: []
---
# Implement Stable Client 0.8 batch

Implement the authorized Stable Client 0.8.0 batch: one incoming IMC dispatcher with mixed-queue regression coverage; a client-only loader-gated Interstellaris null-camera orientation guard; pause init diagnostics and compact collision-free recovery after crowded init; and an optional FPS HUD with settings and pure policy/format tests. Verify the release fast gate and pack transformation audit, document remaining in-game acceptance, and commit only this worktree branch without publishing.

Verification: final fast gate passes all 288 tests and verifies the 0.8.0 jar. Restoring old settings dispatch/placement behavior produces two expected regression failures; restored production sources pass. The pack client transformation audit passes its unchanged allowlist (1800 targets, four known unhandled groups), including ShipGravity. Full in-game acceptance remains with the owner. A completely occupied GUI cannot guarantee another collision-free 20x20 control; the entry stays inert there and retries when space frees. The companion Tweaks gate is separately blocked on offline dependencies and tracked by dk-f37c1678.
