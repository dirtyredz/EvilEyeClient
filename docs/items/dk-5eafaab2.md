---
id: dk-5eafaab2
type: feature
created: 2026-11-01
status: wip
since: 2026-11-01
area: screens
priority: P2
rank: n
parent:
fixes: []
blocked_by: []
relates: []
---
# Equipment screen redesign over Curios


Owner request 2026-11-01. Replace how Curios slots are shown, keeping Curios as the slot/data layer so every curio mod and existing equipped items keep working.

Owner dislikes: Curios' toggle buttons, the panel opening on the side (key G), and not being able to see cosmetic slots at the same time as equipped slots.

Direction (to be confirmed by the plan): curio slots inside the normal inventory screen beside armour and the player model; equipped and cosmetic slots visible together; per-slot visibility as a small icon instead of a button column; slots grouped by body area, showing only groups a mod uses. Must coexist with the Evil Eye Client inventory sidebar and EMI/JEI exclusion areas.

Process: collect image examples of comparable equipment screens first, then Astra plans (owner approves), then developer-large builds.

Acceptance: owner can open one screen and see armour, curio slots and their cosmetic slots at once; all curio items equip/unequip/render as before; no item moves on upgrade.

Implementation (2026-11-02, owner-approved plan-v2): Evil Eye Client 0.4.0 (feat/equipment-panel, on 0.3.6), Evil Eye Tweaks 0.7.0 (on 0.6.1), Evil Eye World Migration 0.1.0-dev.11 (on dev.10); pack branch migration/equipment-panel from 20f99a2 drops Cosmetic Armor Reworked. Approach (b): CAR absorbed; G and the inventory Curios button open one owned panel with both curio layers and both armour columns live; E keeps the vanilla inventory.

Evidence: per-repo test build verifyReleaseJar and runGameTestServer green (Tweaks 93/93, Client 14/14, Migration 27/27); opt-in Curios contract GameTests 7/7 (before the rebase). Copied-world dry-run of the converted Trial world (dev.9 jar): both real CAR sidecars (both empty, Size 11) read cleanly, sources=2, unsupported=0. The full copied-world conversion proof was skipped by orchestrator decision 2026-11-02; the import path (offline atomic write and reread, receipts, conflicts, orphans, owner deferral, CAR-loaded refusal, component-rich stacks) is covered by GameTests on real files. The same dry-run found pre-existing legacy data (chunks=2, entity chunks=818) in that world.

Not yet: owner in-game acceptance in the Trial.
