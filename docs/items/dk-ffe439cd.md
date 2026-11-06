---
id: dk-ffe439cd
type: task
created: 2026-11-06
status: todo
since: 2026-11-06
area: inventory
priority: P2
rank: zzzt
parent:
fixes: []
blocked_by: []
relates: []
---
# Unify PanelTab and EquipmentTab

From the 0.12.0 review. Two parallel tab enums bridged by a nullable `PanelTab.equipmentTab()`; `EquipmentTab.bounds` assumes ordinal equals visible index. Make PanelTab the single enum with an optional equipment view, or document and test the equipment-tabs-lead invariant.
