---
id: dk-c0b7b6e5
type: bug
created: 2026-11-07
status: done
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

Owner requested backpack settings inside the Evil Eye inventory panel instead of Sophisticated's standalone screen.

Implemented in Client 0.15.4: PanelBackpackSettingsScreen subclasses the native settings screen over the actual server-opened BackpackSettingsContainerMenu. Native categories stack vertically in a scrolling panel dock beside independently scrolling ghost slots, with templates below. Ghost-slot packets, category controls, item-display preview and return payload remain Sophisticated's. Tweaks' existing BackpackSettingsReturn keeps the backpack and cursor on return.

EmbeddedBackpackScreens replaces only an explicitly requested settings transition bound to the exact source panel, connection and contents UUID with a 40-tick deadline; mismatches, intervening screens and logout clear it. Ordinary native settings remain unchanged. Pure geometry and transition tests plus host-only mixin registration guards cover the change. Verified: ./gradlew --offline test build verifyReleaseJar passed in 52s for 0.15.4; git diff --check passed. build-host GameTests and owner visual acceptance are delegated by the implementation brief.