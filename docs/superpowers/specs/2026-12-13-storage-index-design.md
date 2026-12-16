# Storage Index and Logistics: design

> **Status (16 Dec 2026):** Phase 1 IMPLEMENTED and RELEASED (Storage Ledger, board #188; StorageTest 48 passed 16 Dec). Parts were replaced by the 13 Dec storage simplification; Main to say which parts still hold.

Status: **approach B and the owner's three decisions recorded 13 Dec; Phase 1 in progress.** Source: the owner's "Intelligent Storage Index & Logistics System"
specification (13 Dec 2026), which extends the Creature Intelligence master specification. Nothing below is built yet
except where the audit says so.

## 1. Why
Leafy should understand a player's storage as a network he knows and keeps up to date, not as chests he rediscovers
every few seconds. He should know where things are, where they belong and why, never repeat a corrected mistake,
never move items unsafely, share knowledge (not a mind) with other Leafies, and keep all of it across restarts.

## 2. Audit of what exists (13 Dec)
| Area | What there is | Verdict |
|---|---|---|
| Identity | block position (`long`); double chests merged in `LeafyMemory.sameStorage`; crates through `CrateFaces` (tag-based adapter) | Partial: no replacement detection, no dimension in the id, no type check |
| Registry, persistence | `LeafyMemory` (taught homes), `SortRulesData` (engine rules per owner), `PlacedStorage` (player-placed), `StampStore` (no-touch) | Scattered across four SavedData; no storage records, contents or freshness |
| Contents | `OrganizeChestsGoal.survey` reads every chest; interim `LeafySurveyCache` (5 s summaries, 1 min positions) | Not persistent, no reverse "where is X" index |
| Classification | `LeafyCategories` (old) and `SemanticClassifier` (new) | Two systems: one must go |
| Rules and learning | `SortRules` (scoped item/category rules, corrections), `LeafyMemory`, `CarryTracker`, `LeafyLearning` (own moves now excluded) | Two lesson stores; scopes don't cover containers, regions, networks |
| Destination | `DestinationResolver`: ordered steps (item rule, correction, category rule, learned, label, theme, related, family), returns why | Good base; lacks capacity, accessibility, distance, network, overflow ranking |
| Planning | `betterPlace` + `settled` timers in the goal | Works (no loops on the bench) but lives inside one Leafy's goal |
| Transfers | simulate-then-execute with leftover returned (`move`) | Safe per move; no transaction record, reservation or post-check |
| Coordination | `SocialBoard` claims (chest, 60 s) | No transfer reservations, no task hand-over |
| Unloaded chunks | `getChunkNow` only; never force-loads | Good |
| Debugging | `/creature`, `/leafy debug`, `/creature perf` | No index inspection, no "why" for a destination |

## 3. Approaches
- **A. Grow the interim cache.** Persist `LeafySurveyCache`, add fields as needed. Cheapest, but keeps the logic inside
  Leafy's goal, keeps two classifiers and two lesson stores, and isn't usable by other creatures (fails spec §18).
- **B. A shared storage service, adopted in steps (recommended).** A pure-Java core (`mind/storage`, unit-tested like
  the mind) plus a thin Minecraft adapter layer. Leafy's goal becomes a client of it. The old path stays behind the
  existing `/creature sorter` switch until the bench shows parity, then goes.
- **C. Rewrite Leafy's sorting on a new planner in one go.** Cleanest on paper, but throws away behaviour that's
  bench-proven and approved, all at once.

## 4. Design (approach B)
**Core, pure Java (`mind/storage`):**
- `StorageId`: dimension, canonical position (a double chest uses its first half), block type, and a *generation*
  (a serial issued when storage is first seen or placed). A different block, or one broken and replaced, gets a new
  generation, so old lessons never attach to a new container.
- `StorageRecord`: identity, type, access state (`OK`, `UNLOADED`, `MISSING`, `DENIED`), last seen, last read,
  freshness (fresh, aging, stale, unknown), contents summary (item counts), free capacity, designation (frame label,
  player rule, stamp = never), network, learned associations.
- `StorageRegistry`: the records, bounded (per network and overall, least-useful stale records evicted first), plus a
  reverse index item -> storages for queries.
- `StorageNetwork`: nodes are records; edges for proximity, same room (enclosed space), same player-defined area,
  same category. Networks: an automatic one per base (a Leafy's home, a crate), and player-defined ones.
- `RuleStore`: one place for every lesson and wish, replacing `LeafyMemory` and `SortRules` (migrated). Scopes:
  item, item family, category, container, region, network, owner. Precedence: explicit > correction > strong learned >
  label/theme > classification. A local rule stays local unless the player widens it. Repeated corrections of the same
  item mark the old rule wrong instead of flip-flopping.
- `DestinationResolver` (the current one, extended): adds capacity, access, distance and network, ranks overflow
  (beside the full chest, same network, same family) and returns an `Explanation` ("magic components chest: you
  assigned it, it's loaded, 9 free slots").
- `LogisticsPlanner`: what to move and in what order; moves only for a meaningful improvement (hysteresis), never
  something that is already somewhere acceptable; batches by destination.
- `TransferTx` + `Reservations`: validate source and destination live, reserve, move (simulate then execute),
  re-read both, reconcile the index, release, log failures. Reservations expire; a crashed or interrupted transfer
  leaves nothing reserved for long. The real inventory is always the truth.

**Minecraft layer (`mind/storage/mc`):**
- `StorageAdapter`: identity, item handler, capacity, access, metadata, and change hints. Adapters: vanilla (chest incl.
  double, trapped, barrel, shulker box), Sophisticated Storage, our Sorting Crate, Storage Delight/Farmer's Delight,
  a generic item-handler fallback that claims nothing it can't see. Optional mods load their adapter only if present.
- Change detection: block place/break, container close, Leafy transfers, explicit commands; bounded reconciliation
  (a few records per tick, oldest first, loaded chunks only); validate before every transfer.
- `StorageNetworkData` (SavedData per dimension): records, networks, rules per owner; one-time migration from the four
  existing stores.

**Tools:** `/storage list|show <pos>|find <item>|why <item>|network|tx|reservations|reconcile`; Leafy's Book of Creatures
page gains friendly lines ("Knows 3 storerooms; sorts 24 kinds of thing"), never debug data.

## 5. Phases (each ends bench-tested; old path stays until parity)
**Phase 2 status (13 Dec): done.**
- Transfers checked and logged (`TransferLog`, `/storage tx`); `/storage why <item>` explains a choice.
- One lesson store: every lesson goes to the sorting engine's rules; Leafy's "taught home" checks read them
  (`LeafyPlacer.taughtHome`); `LeafyMemory` is only the seed new owners import, and `/leafy teach` writes both.
- Resolver ranks by distance: among chests of equal standing, the one nearest a full chest of that kind (or where the
  item is now); overflow takes the nearest chest with the same purpose. MindTest 141.
- Storeroom scope pinned by a test (a lesson names a chest, so it can't reach another base).
- Reservations: a Leafy claims the chest he's working (`SocialBoard`, 60 s, released when he leaves), so two Leafies
  never work the same chest; per-item reservations weren't needed with that in place. Revisit if the bench shows
  Leafies queueing on one crate.
- Bench: `storage_index` 7, `leafy_stability` 4, crate with a taught lesson (torches go where taught).

**Phase 1 status (13 Dec): done.** `mind/storage` core (StorageTest 20) and `mind/storage/mc` (`StorageIndexData`,
`StorageCommand`); Leafy's survey reads the index; `storage_index_scenario` 7/7; survives a restart; Leafy regressions
unchanged. Not yet: the adapter interface for modded storage (vanilla, crates and item-handler storage work through
the existing checks), migration of `PlacedStorage` into the records, bounded background reconciliation.

1. **Core and persistence:** identity, records, registry, reverse index, freshness, persistence and migration, adapters,
   change detection. Leafy's survey reads the index. No behaviour change.
2. **Resolver, planner, transactions, reservations:** Leafy switched over behind the switch; parity bench; overflow.
3. **Networks and player rules:** automatic networks, player-defined areas and rules at every scope, retrieval
   ("fetch me iron").
4. **Inspection, book lines, a management screen if approved, scale:** 500-chest performance, adversarial bench
   (stale data, full chests, interrupted transfers, replaced chests, unloaded chunks, two Leafies on one crate,
   restarts).

## 6. The owner's decisions (13 Dec)
1. **Storerooms:** the Traveler's Staff marks an area (two corners); Leafy also groups chests on his own (around his
   home and crates, by enclosed room).
2. **Ledger screen:** yes. Sneak-use the staff to open it: storerooms, what's where, your rules, and why he put
   something where he did. Commands remain for testing.
3. **Rule scope:** a lesson applies to the storeroom it was taught in; the player can widen it to everywhere.

## 7. More of the owner's decisions (13 Dec)
- Retire the old classifier (`LeafyCategories`) and the classic sorting mode once the new one matches it on every test.
- The index remembers up to **3,500 containers per dimension**; past that, gone ones are forgotten first, then the
  longest unseen.
- Working rule from the owner: build what the specification says; ask before any choice it doesn't settle.

## 8. Specification items still owed (found in review, 13 Dec)
**Done since:** §14–15 reservations (`Reservations`: tasks with expiry and hand-over, items set aside at a source, slots
promised at a destination, all saved; `TransferLog` open/close with interrupted transfers logged; `/storage
reservations`); bench `leafy_competing` (two Leafies, one crate: emptied, totals exact, no shared chest, all closed).
§3/§17 storage adapters (`StorageAdapter`, `StorageAdapters`: vanilla chest and trapped chest with the double chest
filed once, barrel, shulker box, Sorting Crate, Sophisticated Storage without its controller, Storage Delight, Farmer's
Delight cabinet, the `aof_buddies:leafy_storage` tag; optional mods matched by name, no dependencies; `isStorage`,
inventories and `canonical` all go through them). §4/§7 discovered versus authorised, by the owner's rules: a Leafy
uses storage placed by a player (either half of a double chest) or labelled with an item frame, in Organize and Follow
mode alike; a Leafy saved before the rule (no `AofStorageRule` tag) claims the non-loot storage around his spot once.
Bench `leafy_whose_storage` 6/6 (world-placed chest left alone, labelled chest and shulker used, the one-time claim
and its marker); regressions stability 4/4, storage_index 7/7 (run alone), competing 5/5, new_chests 7/7.
§8 bounded background reconciliation: once a second per dimension, at most 4 of the stalest records (never fresh, never
gone, never in an unloaded chunk, so those can't starve the rest) are re-checked; a chunk is never loaded for it; a
removed or swapped container is recorded as gone. `/storage stats` counts the re-checks. Bench `storage_reconcile` 4/4
(a command-made change picked up with no Leafy near; a command-removed chest recorded as gone). Storage in an unloaded
chunk is marked accessible again when a Leafy sees it or it is asked about, not by the background pass.
**Still owed:** §11 rule scopes at every level with precedence and "widen"; phase 3 storerooms marked with the staff (they become the third way storage is authorised).

## 9. Simplified, 13 Dec (owner: "keep this simple and organized but working and fluid")
Rooms, box drawing, networks, room purposes, overflow chests, lesson scopes and the room-era ledger were built on
13 Dec and then removed at the owner's request as too confusing; their code, mock-ups and tests are deleted (git
history has them). The old classifier (LeafyCategories), the classic sorting mode and its switch, the old Leafy memory
store (LeafyMemory) and the unused mind/sort/StorageIndex are deleted too. What the player deals with now:
1. **Mark chests**: sneak-use the staff on a chest (thin white outline while holding the staff). Leafy uses marked
   chests, chests a player placed, and chests labelled with an item frame; nothing else. Shared by every player.
2. **Optional purpose per chest**: an item frame, or the ledger (one list: a kind of thing, things of one shape, or
   the held item). Stored in `StorageMarks` (saved as "aof_storerooms", so earlier marks carry over).
3. **Leafy learns from players**: moving any item from one chest to another teaches him (CarryTracker). Lessons are
   shared and stay local by nature: a lesson names a chest, and only counts for a Leafy who can reach it.

How Leafy decides, like a player (owner, 13 Dec; `DestinationResolver`, `Likeness`):
lessons and labels first; a "one shape" chest; the chest for its kind, choosing among them the one holding that exact
item, then the one whose contents most resemble it (planks with planks, not the nearer stone), then the nearest; if
no chest is for its kind, the chest holding what it most resembles (bamboo with the plants); then a related kind or
its family; only then an empty chest (the last resort); otherwise it waits in the crate. A full chest spills into the
nearby chest most like it. From the crate he takes what has a place first; something with no place only if there is
still somewhere for it. When he leaves things in the crate, nearby players get one short message (at most every two
minutes per crate).

Still to build, each previewed for the owner first: a tell-tale on the Sorting Crate while items wait (visible with a
backpack on top), and the one-page ledger (marked chests and what each is for; what Leafy learned, with Forget).
