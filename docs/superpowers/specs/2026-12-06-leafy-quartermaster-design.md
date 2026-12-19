# Leafy Traveler as quartermaster: inbox, real categories, learning, speed

> **Status (16 Dec 2026):** Partly SUPERSEDED: storage was simplified on 13 Dec (Leafy sorts by resemblance, one-page ledger, board #188; see `2026-12-13-storage-index-design.md`). Main to say which parts still hold before anything is cut.

Date: 2026-12-06. Status: draft for approval.

## Why

The user wants to come home from a long adventure, dump everything in one place, and have their Leafy Traveler put it
all away correctly. Today he only sorts what's in his own backpack (plus existing chests with the Sorting Charm), his
categories are broad and partly wrong, items with no obvious home land in "the emptiest unsorted chest", and a messy
room takes many minutes. It is slow and inaccurate.

## Goals

- **An inbox.** A new block, the Sorting Crate, that players dump into and Leafy empties and puts away.
  - **Pour from a held backpack:** right-click the crate holding a Sophisticated Backpack and its contents pour in.
  - **Drain a placed backpack:** a backpack placed as a block on top of the crate is emptied into it.
  - **Normal access:** it opens like a chest for manual dumping and shift-clicking.
- **Real categories**, chosen the way a person would, with a fallback chain so nothing ever lands somewhere random:

  | Category | Holds | Falls back to |
  |---|---|---|
  | Blocks | Building blocks, stone, wood, dirt, glass | — |
  | Workstations | Enchanting tables, furnaces, anvils, crafting stations, modded machines | Blocks |
  | Lighting and decoration | Torches, lanterns, candles, signs, paintings, banners, flower pots | Blocks |
  | Redstone and transport | Redstone parts, rails, minecarts | Blocks |
  | Ores and minerals | Ores, raw metals, ingots, nuggets, dusts, amethyst, gunpowder, redstone dust, coal, quartz, glowstone | — |
  | Gems | Diamonds, emeralds, modded gems | Ores and minerals |
  | Books and spells | Every book, spell book, scroll and tome | — |
  | Weapons | — | Gear |
  | Armor | — | Gear |
  | Tools | — | Gear |
  | Trinkets | Curios-style items | Gear |
  | Potions | — | Food |
  | Food | — | — |
  | Farming | Seeds, saplings, flowers, crops | Food |
  | Mob drops and misc | String, rotten flesh, kelp, bones and odd items | — |

- **He learns from two deliberate moves only:**
  1. **An unsure item placed:** the player takes an item from the crate's unsure section and puts it in a chest.
  2. **A correction:** the player moves an item that Leafy put away into a different chest.

  Learned homes are per item, per world, shared by every Leafy, and override his category guess.
- **He asks rather than guesses.** An item with no confident home goes to the crate's unsure section, not into a
  random chest.
- **Faster without faster animations:**
  - He plans one trip through several chests.
  - He moves several stacks per chest visit.
  - He skips re-scans while he still has a plan.
  - He takes as much from the crate as his backpack holds before setting out.

## Non-goals

- Changing animation speed.
- Sorting chests outside his area.
- Touching loot chests (unchanged).

## Anti-goals (failure even if it technically works)

- **Treating the player's existing mess as intent.** Items already in chests never teach him anything; contents only
  hint at what a chest is for.
- Any item ending up in a chest that has nothing to do with it.
- Items lost, duplicated or voided, including when a backpack, crate or chest is broken mid-trip.
- Ping-ponging: moving the same stack back and forth between chests.
- A noticeable server cost when no one is using him.

## Constraints

- Lives in AOF: Buddies and Bosses (`aof_buddies`); Forge 1.20.1; built with `tools/build_mod.sh`.
- Sophisticated Backpacks integration stays behind the existing `LeafyBackpacks` class, so the mod still runs without
  that mod installed (the crate then simply has no backpack features).
- Every behaviour is proven on the test bench (`tools/bench`) before release.
- Learning needs a real player's clicks, which the bench can't fake; that part is tested by unit tests on the
  learning rules plus one in-game check by the user, and said so plainly.
- Each release is pushed to `main` and `unpack-pack` with a README note.

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked)** | Learn only from the two deliberate moves, tracked by comparing a chest's contents when a player opens and closes it | Precise, never mistakes old mess for intent; needs Leafy to remember what he placed, kept short-lived |
| B | Learn from anything a player puts into any chest | Simplest, but learns from mess and from shift-click dumps: exactly what the user ruled out |
| C | A menu where the player assigns items (the earlier ledger idea) | Clear, but extra screens to manage; the user preferred he learn from their moves |

## How it's built (decided)

1. **Sorting Crate block.**
   - 54 slots: 45 inbox slots and 9 "unsure" slots.
   - Leafy only takes from the inbox slots and only puts into the unsure slots.
   - Right-clicking it with a held backpack pours that backpack's contents in.
   - Each tick, a backpack block sitting on top is drained into it, stopping when the crate is full.
   - Craftable from planks, a chest and leaves.
   - In Organize mode he treats the nearest crate within his area as his inbox.
2. **Categories** come from one function with tag-first rules (Forge and vanilla tags), then whole-word name rules,
   then item class. Each category has a fallback parent. A chest's purpose is its item-frame label, else the category
   of at least half its stacks.
3. **Placement order for an item:**
   1. its learned home, if that chest still exists and has room;
   2. a chest for its category;
   3. a chest for its fallback category;
   4. a chest that already holds that exact item;
   5. otherwise, the crate's unsure slots.
4. **Learning.**
   - Leafy logs each put-away: item, chest, time. The log is kept for 30 minutes and capped at 2,000 entries.
   - When a player closes a chest, the mod compares its contents with how it looked when the player opened it.
   - An item that arrived counts as taught when either:
     - it left the crate's unsure slots during that same session (the player carried it from the crate), or
     - Leafy's log says he put that item in a different chest, and that chest now holds less of it.
   - Learned homes are saved in world data and can be cleared with `/leafy forget <item>` or `/leafy forget all`.
5. **Trips.** At each plan, he pulls up to his backpack's free space from the crate. He then visits the chests in
   nearest-next order and puts away everything bound for each one in a single visit, one stack per 6 ticks as now.
   With the Sorting Charm and an empty crate, he tidies mixed chests the same way.

## Phases (each tested on the bench and shown to the user before the next)

1. Categories and fallbacks, plus the "unsure" rule. Bench: a messy room sorted correctly.
2. The Sorting Crate: dumping, a held backpack poured in, a placed backpack drained, and the unsure slots.
3. Trip planning and speed. Bench: time to clear the messy room, before and after.
4. Learning from the two deliberate moves. Unit tests, then one in-game check by the user.
5. Release.

## Left to the builder

- Crate textures and model, drawn from scratch, previewed first.
- The exact tag lists per category, refined by bench runs against the pack's real items.
