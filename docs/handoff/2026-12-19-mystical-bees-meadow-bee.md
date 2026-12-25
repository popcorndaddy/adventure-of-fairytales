# Handoff: Mystical Bees phase 2, the Meadow Bee (19 Dec 2026)

**Who:** Duet Claude (thread "Quality pass on Buddies and Mystical Bees"), board #205.
**Branch:** `claude/project-thread-874y6f`.
**State:** code done and reviewed (one fresh review on the whole branch, every Critical and Important finding fixed).
**Ready to build (20 Dec):** all art is approved and committed: the Meadow Bee (Lavender colours), Wild Pollen and
the Meadow Nest. The Meadow Comb uses Productive Bees' own comb textures, tinted in `ClientSetup.itemColors`.
**Not built, not VERIFIED IN-GAME:** this container has no Minecraft toolchain.

## What it adds

- **Meadow Bee** (`mysticalbees:meadow_bee`): its own entity type extending Productive Bees' `ProductiveBee`, tagged
  `minecraft:beehive_inhabitors`, so PB's hives, cages, centrifuge, JEI, genes and breeding pick it up. It is drawn by
  PB's own renderer and model with our texture (owner, 19 Dec: "i want all of our bees and animations to match that of
  productive bees"). Default bee sounds. Starting genes from `data/mysticalbees/mb_species/meadow_bee.json`
  (productivity 0, temper 0, weather tolerance 0).
- **Crop tending from a per-hive crop list** (Meadow Bee only; other bees keep today's tending until phase 3, owner's
  answer "1"). The list is kept in memory, updated by place and break events and a slow rescan.
- **Meadow Comb** (hive produce) → centrifuge: wax, PB honey 100, Wild Pollen 25%.
- **Wild Pollen** (owner 20 Dec, "Add the uses"): on a small flower it drops a copy of that flower; on grass, ferns and
  tall flowers it works like bone meal (not on crops); a second Bloom Bundle recipe in place of Inferium Essence; and
  Farmer's Delight Organic Compost (four Wild Pollen in place of rotten flesh or tree bark).
- **Meadow Nest**: a PB `SolitaryNest` for 3 bees, hanging under oak and birch leaves in plains, sunflower plains,
  meadows and flower forests (worldgen through a Forge biome modifier). Counts for the Bumblezone portal. When all its
  bees are gone, PB's own nest timer brings one new bee after `nestSpawnCooldown` (24000 ticks).
- **Field Guide** entry "Meadow Bee", a reference block, one Jade line, and two side quests in chapter
  `44_storm_and_pollen` ("Find a Meadow Nest", an observation task, and "House Meadow Bees"); ids only added.

## What Main does

1. Build with `tools/build_mod.sh` against Productive Bees 1.20.1 (pack fileID 5566102; confirm the jar name).
   GeckoLib is no longer a dependency of Mystical Bees.
2. Bump `mysticalbees-mod` `mods.toml` to **1.4.0** (left at 1.3.0 so the version check passes until the jar exists),
   put `mysticalbees-1.4.0.jar` in `overrides/mods`, remove 1.3.0. Network version is already 4, so 1.3.0 clients
   can't join a 1.4.0 server.
3. Bench: `/mysticalbees selftest`. New step "Meadow Bee" checks the tag, species file, PB ingredient list, starting
   genes, caging, hive produce, centrifuge recipe, the hive crop list, the nest (empty-nest refill by biome, the bees'
   way home, capacity) and the Bumblezone tag.
4. Ask Colten before any test on his PC.

## In-game list for the PC test

- A Meadow Bee looks right in the world, in a bee cage, in JEI and in a bee jar (normal, angry, carrying nectar).
- Wild Meadow Nests: hang under leaves with the holes facing down; how many per area compared with vanilla bee nests
  (one try in about 12 chunks, an estimate; set by `wild_bees.meadowBeeNestChunks` in mysticalbees-common.toml).
- Wild bees leave the nest in the day and fly back into it; empty the nest with a cage and a new bee turns up later.
- A nest placed by hand: under a block it hangs facing down; on the ground it faces you and bees can get out.
- Meadow Bees in a hive fill it with Meadow Combs and visit the crops around it (Jade shows Thriving).
- A Meadow Bee caged, released, hived and taken out again across a restart keeps its type and genes.
- Wild Pollen on a poppy drops a poppy; on grass it grows grass and flowers; on wheat it does nothing.
- The Field Guide entry, the two quests and the Jade line show and read correctly.

## Owner rulings and open points

- Owner, 20 Dec: "all bees should have a \"rarity\" config". Each wild species gets its own line in the config's
  `wild_bees` section (Meadow Bee: `meadowBeeNestChunks`, default 12). Bred-only bees don't spawn, so they have none.

- The new tending code calls Mystical Agriculture's crop class, so MA stays required for now.
- Climate is in the species file but does nothing yet, so it isn't shown on Jade.

## Files

Plan and rulings: `docs/superpowers/plans/2026-12-19-mystical-bees-meadow-bee.md`. Code: `mysticalbees-mod/src/com/aof/mysticalbees/species/`,
`.../nests/`, `client/MysticalBeeRenderer.java`, `compat/MBJadePlugin.java`, `SelfTest.java`. Art scripts:
`tools/quality/meadow_bee_art.py`, `meadow_bee_colours.py` (colour options, Wild Pollen), `meadow_nest_art.py`. Tests: `tools/bench/javatest/run_species.sh`
(9/9), `run_hivecrops.sh` (9/9).
