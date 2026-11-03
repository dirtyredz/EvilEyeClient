---
id: dk-fcfd7824
type: feature
created: 2026-11-02
status: wip
since: 2026-11-02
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

Implementation is committed through e4ee4b6. Final fast gate passed: 299 tests and verified 0.9.0 release jar, SHA-256 b0128d5716f65b7eccbed6c7ec139ac07d51c9e104dbb568687de374efe18a22. The isolated client audit was staged but NOT RUN: Minecraft PID 18076 remained active through at least 45 minutes from initial observation (2026-11-03T05:53:21Z to 06:38:43Z). Only the waiting audit wrapper was stopped; no game was launched or stopped. Keep this item open until the audit can run on a free host. Owner in-game visual acceptance remains required. Full handoff: ~/projects/artifacts/evil-eye-pack/jobs/2026-11-02-stable-feedback/client09-handoff.md.
