---
id: dk-ef7e77f0
type: feature
created: 2026-11-02
status: done
since: 2026-11-02
area: inventory
priority: P2
rank: w
parent: dk-3f827657
fixes: []
blocked_by: []
relates: []
---
# Ship negotiated move-all controls and hand refill preferences

Ship Client 0.5.0 move-all controls and refill preferences through separate versioned IMC callbacks. Two collision-safe directional widgets reserve EMI/JEI space, require the server descriptor, and refuse carried/quick-craft input. Refill observes GUI, connection and player lifecycle without writing stacks. Sorted order and Dank bulk integration remain inactive; IPN remains for sorting. Verified: 238 JUnit tests, 14 dedicated-server GameTests, build and release-jar guards, offline with downloadAssets excluded.
