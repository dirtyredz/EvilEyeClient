---
id: dk-fcfd7824
type: feature
created: 2026-11-02
status: done
since: 2026-11-03
area: screens
priority: P1
rank: z
parent:
fixes: []
blocked_by: []
relates: []
---
# Deliver Client 0.9 pause access FPS settings and equipment tabs

Owner brief 2026-11-02 (expanded restart): deliver 0.9.0 on this worktree. A 20x20 generated eye-logo pause button belongs directly below Create, at (194,164) for the recorded 640x360 layout, then the next free row in that column. Reserve under-reported previews and retain DEBUG diagnostics. FPS and all owned choices must map to supported settings entries. Equipment, Cosmetics, Attributes & Effects tabs use growing grids before pages, preserving menu identities, visibility IMC and EMI bounds. Redesign settings from the supplied Sodium reference: discovered provider/section sidebar, global search, readable labels and controls, descriptions, draft Apply/Undo/Done and existing server scope checks. Complete blur before content. Benchmark comparable equipment screens and YACL controls; add pure layout, catalog, formatting and render-order coverage. Verify pause/FPS red-to-green, fast gate and isolated pack client transformation audit. No Minecraft launch, deployment, push or merge. Record cause, changes, verification, benchmark choices, jar hash and in-game acceptance in client09-handoff.md.

Final verification on 2026-11-03: Client 0.9.0 fast gate passes with 302 tests. SHA-256 8d64e5155f703fe5170b9fb9541a92ddb1504f1bdc3dac37bae59d4a8fd4fe35. Existing audit-candidate.cjs with CLIENT_AUDIT_JOB=transfer-final-20261103 passed after the host became free: 242 configs, 1800 verified targets, no failedTargets, newMissingTargets or newUnhandled. The four raw unhandled-config counts are existing harness allowlisted bootstrap cases; wrapper exit 0. No instance deployment or game client launch. Full current report: ~/projects/artifacts/evil-eye-pack/jobs/2026-11-02-stable-feedback/transfer-handoff.md. Owner in-game visual acceptance remains separate.
