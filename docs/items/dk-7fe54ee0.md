---
id: dk-7fe54ee0
type: task
created: 2026-11-05
status: todo
since: 2026-11-05
area:
priority: P3
rank: zt
parent:
fixes: []
blocked_by: []
relates: []
---
# Client: 0.11.1 sign-off P2s (test placement, wasted occupied() per frame, panel palette leftovers)

Move layoutStyleFollowsTheScreenKind from EquipmentStripTest into StorageTabLayoutTest (the test tree imports storagetabs from equipment/layout). StorageTabs.refresh builds occupied() (ScreenObstacles + ActionRail.areas) every equipment-screen frame and discards it; branch on view and call inStrip/place directly. Remove the EquipmentTabButton PANEL/BORDER aliases and move 0xf0121b1f and 0xffe4eceb into EquipmentPanelStyle.
