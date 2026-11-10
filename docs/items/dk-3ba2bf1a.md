---
id: dk-3ba2bf1a
type: task
created: 2026-11-10
status: dropped
since: 2026-11-10
area:
priority: P2
rank: zzzzzw
parent:
fixes: []
blocked_by: []
relates: []
---
# BackpackSettingsTransition: generic request key for the return swap; split interception when a third arrives


Sign-off 2026-11-10 (Opus) on Client 0.15.7, P2:
- `EmbeddedBackpackScreens.java:30-31` reuses `BackpackSettingsTransition` for the settings return with a sentinel `RETURN_KEY` as its "source", while `BackpackSettingsTransition.java:5` says the guard is "bound to the exact panel". Rename the doc and parameter to a generic request key, or add a keyless begin/consume overload.
- `EmbeddedBackpackScreens.java:74-93` now holds the factory, the listener, two transitions and the `opening` router. When a third interception arrives, move `opening` and the transitions into a dedicated interception class. Not needed before then.
