---
id: dk-9fbb83a5
type: task
created: 2026-11-05
status: todo
since: 2026-11-05
area:
priority: P3
rank: w
parent:
fixes: []
blocked_by: []
relates: []
---
# Client: hoist one shared Rect and screen-button size/gap

0.11.0 abstraction review: EquipmentLayout.Rect, ActionRailLayout.Rect and SettingsLayout.Rect are near-copies (StorageTabLayout reuses EquipmentLayout.Rect, creating an inventory/storagetabs -> equipment/layout dependency). SIZE=18/GAP=2 repeat across ActionRailLayout, StorageTabLayout and SidebarLayout. Hoist one Rect (overlaps/contains) into a shared geometry home next to hud/ScreenCorner, plus one ScreenButton.SIZE/GAP.
