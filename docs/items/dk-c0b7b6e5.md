---
id: dk-c0b7b6e5
type: bug
created: 2026-11-07
status: todo
since: 2026-11-09
area:
priority: P0
rank: t
parent:
fixes: []
blocked_by: []
relates: []
---
# Backpack dock settings button opens Sophisticated's own settings screen instead of an in-panel view

Owner 2026-11-07, in game on Client 0.15.0: clicking the dock's settings button takes them to Sophisticated's normal settings menu (by design in the 0.15.0 plan, which reused menu.openSettings() + BackpackSettingsReturn). Owner wants settings shown within the panel instead. Code: integration/storage/sophisticated/panel/BackpackUpgradeControls.java.

Investigation 2026-11-09 (pinned Core 1.5.28.2458 / Backpacks 3.26.20.2244, javap): BackpackContainer.openSettings sends an action then opens a separate server menu. SettingsScreen requires SettingsContainerMenu with ghost slots and category containers; StorageSettingsTabControlBase requires SettingsScreen. EmbeddedBackpackScreens.create accepts BackpackContainer only. Reusing native settings against the current storage menu would target incompatible slot indices and packet handlers. Left open under the brief's explicit safety fallback; the existing native settings round trip remains. Follow-up: a dedicated panel SettingsScreen host over the real settings menu, plus reliable embedded-transition identification and cursor/return handling.
