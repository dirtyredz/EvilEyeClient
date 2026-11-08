---
id: dk-81d0b6fc
type: task
created: 2026-11-08
status: todo
since: 2026-11-08
area: structure
priority: P3
rank: zy
parent:
fixes: []
blocked_by: []
relates: []
---
# Extract one helper for panel input invalidation


Panel input invalidation (resetting gesture input and the vanilla quick-craft state when slots are relocated) is repeated in `PanelStorageScreen.relocate`, `EquipmentScreen` and `PanelBackpackScreen`. Factor it into one helper (likely beside `EquipmentView` or in `navigation/`); behaviour must stay identical. Found in the 0.15.1 push review.
