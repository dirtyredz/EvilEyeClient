---
id: dk-cb8bcc0e
type: task
created: 2026-11-10
status: todo
since: 2026-11-10
area:
priority: P2
rank: zzzzzy
parent:
fixes: []
blocked_by: []
relates: []
---
# Derive Backpack dock X from the storage scrollbar edge


Push review 2026-11-10 (abstraction-lens, Sol) on Client 0.15.9, P2:

`inventory/equipment/layout/backpack/BackpackControlsLayout.java:24` hard-codes the dock at `X = 289`. The 4 px scrollbar gap is only reconstructed in `BackpackVerticalDockTest.java:166`.

Why: a change to the storage geometry has to update two separate calculations.

Direction: derive the dock X from `EquipmentStorageLayout`'s content or scrollbar edge, and keep only `SCROLLBAR_GAP` as policy.
