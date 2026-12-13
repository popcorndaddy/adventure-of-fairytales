# Storage Index and Logistics: design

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

## 9. Owner's decisions, 13 Dec (storerooms, purposes, families, networks)
- **Setting a purpose:** both ways. In the ledger (pick a storeroom or chest, choose an item, family, category, or
  Overflow), and with an item frame as a quick shortcut.
- **Item family = same shape:** items sharing a vanilla or Forge tag (all ingots, all logs, all seeds), from any mod.
- **Networks:** both. Leafy groups storerooms automatically, and the player can rename, merge or split them in the ledger.
- **Marking replaces corners.** Sneak-use the staff on a chest to mark or unmark it. While the staff is held, every
  marked chest shows a thin white outline, so it is always clear which chests count. Sneak-use on anything else opens
  the ledger. A marked chest is the player's storage (the third way, beside placed-by-a-player and item-frame labels).
- **Storerooms are made from marked chests only,** and must follow the player's real layout: rooms aren't square, and a
  storeroom must never spill into a neighbouring room's chest, even one block away.
- **The ledger must be clean and well organised:** every room clearly named and specified, never overwhelming. Leafy is
  meant to be advanced but convenient, not complicated or confusing.
- **Storerooms are drawn by hand, not guessed** (replaces automatic grouping): click two corners to make a box, and
  join several boxes into one room for any shape (an L-shaped room, a room plus its stairwell). A thin outline shows
  the shape; a misclicked box can be removed. Rooms are numbered ("Storeroom 1") until renamed.
- **A marked chest outside every drawn room** is still used; the ledger lists it under "Not in a room", and room
  lessons don't reach it.
- **Shared, not owned:** marks, rooms, purposes, networks and the ledger belong to everyone in the world. Any player
  can view and change them; nothing is "my chests" or "my storage room". (Open: how this fits the spec's "a local
  preference must not become a universal preference for all players", and today's per-owner lessons.)
- **Rooms are drawn with the staff:** plain use on a block = a box corner; sneak-use on a chest = mark or unmark;
  sneak-use anywhere else = the ledger. Lessons are shared by all players and stay in the room they were taught in.

## 10. Built, 13 Dec (marking, rooms, room-scoped shared lessons)
- `mind/storage/Storerooms` (pure, 17 tests): rooms of joined boxes; a box joins the room it touches or overlaps,
  otherwise starts "Storeroom N" (numbers are never reused); a box overlapping another room, or touching two, is refused;
  a side over 64 is refused; rename, merge, remove a box, remove a room; marks; saved.
- `StoreroomData` (per dimension, "aof_storerooms"); `SortRulesData` now keyed by scope ("room:<id>", "loose",
  "world") instead of by player; old per-player lessons all become shared loose lessons; whenever rooms change, lessons
  move to the room their chest is in. `SortRules.layered`: the room's own lessons beat widened ones (3 tests).
- A Leafy's lessons are those of the room his home spot is in, then widened ones.
- Staff: sneak-use on storage marks or unmarks it; use on two blocks adds a box. While held, the server sends the marked
  chests (48 blocks) and rooms (64 blocks) once a second; the client draws a thin white outline around marked chests
  (a double chest as one), a faint blue outline of room boxes, and a gold box on a waiting first corner. **Not yet seen
  in game: needs the owner's look and approval before it is installed.**
- A marked chest is storage every Leafy may use. Items already put in a crate's "unsure" row before marking stay there
  for a player, as before.
- Commands: `/storage mark <pos>`, `/storage room <from> <to>`, `/storage rooms`, `/storage rooms clear`,
  `/storage lessons <pos>`.
- Bench `storerooms` 9/9; regressions whose_storage 6/6, stability 4/4, competing 5/5, reconcile 4/4, crate with a
  taught lesson (torches to the taught chest).
- **Still to build:** the ledger (rooms list, rename, merge, split, remove a box, choose the room new boxes go into,
  purposes, overflow, widen a lesson, networks), item-frame purposes for rooms, family rules (same tag), networks
  (automatic + editable), Phase 4 (book lines, 500-container performance, adversarial tests).

## 11. The Storage Ledger, built 13 Dec (mock-ups approved: dev/storage_ledger)
- Opens with sneak-use of the staff on anything that isn't storage, or in the air. Brown book in the Book of Creatures'
  style (`textures/gui/storage_ledger.png`, made by `tools/storage_ledger/export_texture.py`). Left page: storerooms
  (4 a page), "Not in a room", networks (click to rename). Right page: the room (For, Overflow, Network; Rename, Purpose,
  Overflow, Merge, Draw boxes here) and tabs Chests (click a chest to choose it, again to rename it; Purpose, Unmark),
  Lessons (Everywhere, Forget; widened lessons listed with ", everywhere"), Shape (map from above, Remove per box).
  Purpose page: a kind of thing (families first, "more..." pages through the categories), things of one shape (tags,
  "more..."), one item (chests only: the item in the player's other hand; the mock's "drop it here" box can't take
  an item on a screen that isn't a container, so it shows the held item and "Use held item").
- Data: `Storerooms` purposes (category / shape tag / item), room overflow chest, chest names ("Chest N", kept),
  networks (a new room joins the network of a room within 32 blocks; rename, move, remove in the ledger).
- Sorting: a chest purpose acts as a label; a room purpose labels the room's chests that have none of their own;
  "#tag" chests take things of that shape first; things with no home go to the room's overflow chest before the
  crate's unsure row; the collect step never empties other chests into overflow. One-item purpose = a firm rule.
- Networks don't share lessons (my first build did; that let lessons leak into nearby rooms, against the owner's rule;
  removed). What networks should do beyond grouping is the owner's call (asked).
- Server side: `LedgerActions` (all changes, checked), `LedgerServer` (snapshot + actions; the player must hold the
  staff), `LedgerNet`; `/storage ledger|purpose|roompurpose|overflow` drive the same code on the bench.
- Tests: MindTest 152, StorageTest 74, CarryTest 4; bench ledger_purposes 7/7 and the regressions. The screen itself
  can't be opened on the bench (no client): first seen in game by the owner.
