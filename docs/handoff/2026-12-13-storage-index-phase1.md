# Handoff, 13 December: Storage Index phase 1, Creature Mind gaps closed

Branch `creature-mind-integration` (not on the owner's PC: he has 1.28.1 from the night before).

## Done
- **Creature Mind gaps** the owner caught: experience (`Mind.skill`, speeds Leafy's chest work), favourite activities
  (`Mind.enjoyed/favouriteActivity/habitBonus`, a pull in the arbiter), hierarchy (`follow_leader`, rank shared through
  perception: `Percept.ranked`), pack, scavenger, mount and magical modules. MindTest 139.
- **Storage Index design** (`docs/superpowers/specs/2026-12-13-storage-index-design.md`) from the owner's specification,
  with his decisions: the staff marks storerooms, a ledger screen, lessons local to a storeroom.
- **Phase 1**: identity with generations (a replaced container is new storage), records with access and freshness,
  reverse "where is X" index, bounded registry, persistence (`aof_storage_index`), double chests as one container,
  unloaded storage kept but unverified (checked at query time, never loaded), `/storage stats|at|find`. Leafy's survey
  reads it (contents reused while fresh, re-read when stale or changed).
- Tests: StorageTest 20, `storage_index_scenario` 7, persistence across a restart, `leafy_stability`, `leafy_new_chests`.

## Next (phase 2, per the design)
Rules into one `RuleStore` with storeroom scope (migrate `LeafyMemory` + `SortRules`), resolver with capacity, access,
distance and explanations, planner with hysteresis, transactions and reservations, then storerooms marked with the
staff, then the ledger screen. Book of Creatures: filters by habitat and temperament (gap 6) still open.
Then back to Storage and Industry Phase 1 tasks 4-8.

## Later on 13 Dec
Done and pushed on `creature-mind-integration`: storage adapters (shulkers like chests), whose storage a Leafy may use
(placed by a player, item-frame label, or marked; one-time claim for old Leafies), background reconciliation, and
storerooms (staff marks chests and draws rooms from joined boxes; lessons shared by all players and kept in their room).
Design doc §9–10 has the owner's decisions and what's built. Not installed on the owner's PC: the outlines need his
look in game first. Next: the ledger screen (preview mock-ups for approval before any game code), then family rules,
networks, item-frame room purposes, Phase 4.

## Storage Ledger (1.30.0)
Built and installed for the owner's in-game test: screen, data, purposes in sorting, overflow, networks (grouping
only). See design doc §11. Open question to the owner: what networks should do beyond grouping. Next after his test:
fixes from it, then the 500-container performance test and stress tests, then retiring the old sorter.

## Simplified (after 1.30.0)
The owner found rooms/networks/overflow too confusing: all removed, along with the old sorter (see design doc §9).
Sorting now thinks like a player (resemblance). Next: mock-ups of the crate tell-tale and the one-page ledger for
approval, then build, test, install.
