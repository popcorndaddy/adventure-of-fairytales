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
