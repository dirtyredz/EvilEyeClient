---
id: dk-b9db37f8
type: feature
created: 2026-11-02
status: done
since: 2026-11-02
area: placement
priority: P2
rank: y
parent:
fixes: []
blocked_by: []
relates: []
---
# Absorb Pro Placer placement and creative breaking

Implemented independently in Client 0.7.0 (46ddc77): reach-around, continuous placement and creative breaking; four described settings, legacy toggle adoption and cleanup. No server protocol. Exact-ID exclusions and block-item-only assistance are documented differences.

Verification: offline test/build/release-jar/GameTest gate passed, 273 JUnit tests and 17 GameTests. Full pack client audit passed: 240 configs, 1798 targets, existing exact reviewed exceptions only. Owner in-game aiming/input and multiplayer acceptance remain manual. Full report: ~/projects/artifacts/minecraft-mods/jobs/2026-11-02-pro-placer/handoff.md.
