---
id: dk-deeedd49
type: task
created: 2026-11-05
status: todo
since: 2026-11-05
area:
priority: P2
rank: zzz
parent:
fixes: []
blocked_by: []
relates: []
---
# Client STRUCTURE.md: state the real integration dependency rule

0.10.4 sign-off P1 (filed, non-blocking): STRUCTURE.md says integration/* depends on features, never the reverse, but features import leaf adapters (StorageScreenPolicy->StorageScreens, ActionRail->SophisticatedTabs, ActionRail/InventorySortInput/AutoRefillClient/EquipmentScreen->tweaks/*, MagnetScanner->curios/CuriosStacks). Rewrite the rule (features may call leaf adapters; adapters never call back into feature state) or invert via bootstrap hooks.
