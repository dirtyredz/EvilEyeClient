---
id: dk-e5a3bb3a
type: bug
created: 2026-11-06
status: todo
since: 2026-11-06
area: storage
priority: P2
rank: zzzw
parent:
fixes: []
blocked_by: []
relates: []
---
# Tab icons re-derive the opened backpack or pouch on the client

From the 0.12.0 review. `PouchOpener.findEnder` and `BackpackOpener` mirror the server's selection rule (Tweaks StorageSelectionPolicy / BackpackStorageAdapter.firstBackpack) by reflection, so the tab icon and the item the server opens can disagree if either rule changes. Have Tweaks' description carry the opened source's stack or location and drop the client re-derivation on the embedded path.
