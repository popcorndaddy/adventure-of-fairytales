# AOF: Buddies and Bosses — creature intelligence audit (Phase 1)

> **Status (16 Dec 2026):** Reference only: the Phase 1 audit of 12 Dec. Its tables describe Buddies 1.27.5 and are out of date; `2026-12-12-creature-mind-design.md` is the current design.

Date: 2026-12-12. Mod: `aof_buddies` 1.27.5, Forge 1.20.1 / 47.4.28, GeckoLib. Source: `buddies-mod/src`.
Brief: the owner's "Master Creature Intelligence ... Framework" prompt (same date).

## 1. What exists today

| Creature | Class | Base | AI today | Persistence | Notes |
|---|---|---|---|---|---|
| Leafy Traveler | `leafy/LeafyTravelerEntity` (364 lines) | `TamableAnimal` + GeoEntity | vanilla `goalSelector`: Float, Sit, `OrganizeChestsGoal`, FollowOwner, Tempt, Stroll, LookAt | mode, backpack, home, crate, charm, item->chest plan (`ItemHomes`) | hide/peek state machine in `aiStep` every 5 ticks; one fixed personality (shy) for every individual |
| Cave Dweller | `cavedweller/CaveDwellerEntity` | `Monster` | Melee, HurtBy, NearestAttackable, scream state machine | timers only | natural spawning switched off in 1.22.6 |
| Butterfly | `butterfly/ButterflyEntity` | `AmbientCreature` | custom flutter | colour | ambient only |
| Knights (errant, sworn, deserter) | `knights/KnightEntity` (656) | `PathfinderMob` | goals: melee, Shoot, FollowOwner, ReturnToPost; target goals by kind | skin, post, owner | hireable via `Bounties` |
| Gate Knight | `gateknight/entity/GateKnightEntity` (724) | Monster + Geo | hand-written attack state machine (shield, dash, shove) | | boss-like |
| Ancient Gatekeeper | `gatekeeper/entity/GatekeeperEntity` (671) | boss | phase/attack state machine | `PortalData` SavedData | popcorndaddy's; must keep |
| Bunny Courier | `entity/BunnyCourierEntity` | | scripted errands (`courier/Errands`, `QuestRelay`) | errand queue | a messenger, not a creature with needs |

Every creature is built directly on vanilla goal selectors or hand-written tick state machines. There is no shared
"mind": no personality, emotion, needs, memory of individuals, relationships or species definition anywhere.

## 2. Leafy in detail

- **Shyness** (`threatened()`, every 5 ticks): a hostile within 3 blocks, a boss within 9, or (wild only) a non-sneaking
  player within 4 → HIDDEN; 2 s calm → PEEKING → FRIENDLY. Same thresholds for every Leafy.
- **Modes** via the Traveler's Staff: FOLLOW, STAY, ORGANIZE. A task never yields to anything but hiding.
- **Sorting** (`OrganizeChestsGoal`, 564 lines) mixes three responsibilities in one class: *cognition* (when to work),
  *planning* (what goes where: survey, labels, themes, place/betterPlace, started chests) and *transactions*
  (`move()`, lids). Moves are already safe: simulate extract, simulate insert, then real extract/insert with the
  remainder put back. Keep that.
- **Classification** (`LeafyCategories`, 15 categories in families): tags, then item class, then name words. Problems the
  brief names, confirmed in code:
  - **Spellbooks and enchanted books are one category** (`books`).
  - **Diamonds/emeralds share `gems` with every modded gem** (any item with "ruby", "sapphire"...).
  - **Placeable food** (Farmer's Delight pies, cakes) is a `BlockItem`, not edible → falls through to `blocks`.
  - Unlabelled, non-full placeables with light → `lighting`; loose collision-free blocks → `misc`; it is word-based for
    the rest, so odd modded names land in `misc`.
  - Torches are actually caught (TorchBlock); the "torch to misc" report most likely came from wall-only or modded
    torches whose block isn't a `TorchBlock` and whose word is e.g. `sconce`-less. Needs tag-first rules.
- **Learning** (`LeafyLearning` + pure `CarryTracker` + `LeafyMemory`): learns only from two deliberate carries (out of
  the crate's unsure row, or moving what Leafy put away within 30 min). Good design, keep it. Gaps against the brief:
  - Memory is **per dimension, shared by every Leafy and every player**: no owner scoping, no individual memory.
  - Only **per-item** lessons; no category-level preference, no explicit player rules, no provenance or confidence.
  - A learned home that is full falls back to the generic category guess (no "same category neighbour" overflow rule).
- **Storage recognition**: re-surveys every block entity in up to 32 blocks (5×5 chunks, 21 tall) on each `canUse`,
  every 4 ticks while working and every 40–60 idle, per Leafy. `claimedByAnother` does a 64-block entity query per
  candidate chest. With several Leafys this is the main performance risk.
- **Persistence**: entity NBT + two SavedData (`LeafyMemory`, `PlacedStorage`). Stamps (`stamp/StampStore`) keep him out.

## 3. Other systems the framework touches

- **Registration**: `BuddiesMod` DeferredRegisters (entities, items, sounds, structures, tabs); attributes and spawns
  in mod-bus listeners; Forge-bus singletons for courier, boss threat, classes.
- **Networking**: `ClassNetwork` and `StampNet` SimpleChannels (protocol "2"). No creature data is synced except
  `SynchedEntityData` fields.
- **Animation**: GeckoLib controllers chosen from simple state (hidden/peeking/working/moving); a few triggerable
  anims (wave, open_chest). No link between internal state and expression beyond that.
- **Adventure Book**: still a stock Patchouli book (`patchouli:adventure_book`, generated by `tools/fairy_book.py`).
  A custom book screen was designed (2026-12-06) but not built. No creature encyclopedia exists.
- **Boss detection**: `world/BossThreat.isBoss` — reusable as a perception classifier.
- **Tests**: `tools/bench/javatest` runs pure-Java tests (CarryTracker, industry anim core). The bench server scenarios
  (`tools/bench/*.py`) need the toolchain and a server.

## 4. Build environment (blocker)

The Gradle-less build (`tools/build_mod.sh`) needs the toolchain at `/home/claude/gk_tc`, whose only copy is on the
owner's PC. Forge, Mojang and mod-download hosts are refused by this cloud workspace (checked again 2026-12-12 13:30 UTC).
So here only **plain Java** can be compiled and tested. Anything that imports Minecraft or Forge classes can be
written but not compiled until a session with the toolchain runs.

## 5. Architectural conflicts and risks

1. Vanilla `GoalSelector` already arbitrates by priority and flags. The new brain must sit **on top of** it (one
   driver goal plus "capability" goals it enables), not replace it, or every existing creature breaks at once.
2. `OrganizeChestsGoal` must be split: cognition decides *whether* to sort; a deterministic planner decides *where*;
   the transaction code stays as is.
3. Learned homes must move from "per world, item only" to "per owner, item or category, with provenance". Old
   `LeafyMemory` data must migrate, not vanish (owner unknown → kept as world-level rules under the old precedence).
4. Bosses (Gatekeeper, Gate Knight) have finely tuned attack timing; they should only *opt into* perception/memory
   modules later, never have their attack logic re-driven.
5. Leafy's behaviour today is liked and released; every change is built beside the old path and switchable.
6. Performance: shared, cached storage index per level with invalidation on block place/break/container close,
   replacing per-Leafy surveys.

## 6. Reusable pieces

`CarryTracker` (pure learning rules), `OrganizeChestsGoal.move()` (safe transactions), `isLoot`, stamps,
`PlacedStorage`, `BossThreat.isBoss`, `LeafyCategories.fit` families, the bench test runner, GeckoLib setup.
