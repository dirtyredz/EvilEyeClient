---
id: dk-c0b7b6e5
type: bug
created: 2026-11-07
status: todo
since: 2026-11-07
area:
priority: P2
rank: zzzzw
parent:
fixes: []
blocked_by: []
relates: []
---
# Backpack dock settings button opens Sophisticated's own settings screen instead of an in-panel view

Owner 2026-11-07, in game on Client 0.15.0: clicking the dock's settings button takes them to Sophisticated's normal settings menu (by design in the 0.15.0 plan, which reused menu.openSettings() + BackpackSettingsReturn). Owner wants settings shown within the panel instead. Code: integration/storage/sophisticated/panel/BackpackUpgradeControls.java.
