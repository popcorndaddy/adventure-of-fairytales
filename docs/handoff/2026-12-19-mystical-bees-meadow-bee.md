# Handoff: Mystical Bees phase 2, the Meadow Bee (19 Dec 2026)

**Who:** Duet Claude (thread "Quality pass on Buddies and Mystical Bees"), board #205.
**Branch:** `claude/project-thread-874y6f`.
**State:** code done and reviewed (one fresh review on the whole branch, every Critical and Important finding fixed).
**Not ready to build yet:** the Meadow Bee (Lavender colours, 20 Dec), Wild Pollen and Meadow Comb are approved and
committed; the Meadow Comb uses Productive Bees' own comb textures, tinted in `ClientSetup.itemColors`. The Meadow
Nest textures wait on Colten's approval; until they are committed the nest shows a missing texture. Duet updates this
line when he approves.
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
- **Wild Pollen**: a second Bloom Bundle recipe in place of Inferium Essence.
- **Meadow Nest**: a PB `SolitaryNest` for 3 bees, hanging under oak and birch leaves in plains, sunflower plains,
  meadows and flower forests (worldgen through a Forge biome modifier). Counts for the Bumblezone portal. When all its
  bees are gone, PB's own nest timer brings one new bee after `nestSpawnCooldown` (24000 ticks).
- **Field Guide** entry "Meadow Bee", a reference block, one Jade line, and two side quests in chapter
  `44_storm_and_pollen` ("Find a Meadow Nest", an observation task, and "House Meadow Bees"); ids only added.

## What Main does

1. Wait for the art commit (see State above).
2. Build with `tools/build_mod.sh` against Productive Bees 1.20.1 (pack fileID 5566102; confirm the jar name).
   GeckoLib is no longer a dependency of Mystical Bees.
3. Bump `mysticalbees-mod` `mods.toml` to **1.4.0** (left at 1.3.0 so the version check passes until the jar exists),
   put `mysticalbees-1.4.0.jar` in `overrides/mods`, remove 1.3.0. Network version is already 4, so 1.3.0 clients
   can't join a 1.4.0 server.
4. Bench: `/mysticalbees selftest`. New step "Meadow Bee" checks the tag, species file, PB ingredient list, starting
   genes, caging, hive produce, centrifuge recipe, the hive crop list, the nest (empty-nest refill by biome, the bees'
   way home, capacity) and the Bumblezone tag.
5. Ask Colten before any test on his PC.

## In-game list for the PC test

- A Meadow Bee looks right in the world, in a bee cage, in JEI and in a bee jar (normal, angry, carrying nectar).
- Wild Meadow Nests: hang under leaves with the holes facing down; how many per area compared with vanilla bee nests
  (rarity is one try in 12 chunks, an estimate).
- Wild bees leave the nest in the day and fly back into it; empty the nest with a cage and a new bee turns up later.
- A nest placed by hand: under a block it hangs facing down; on the ground it faces you and bees can get out.
- Meadow Bees in a hive fill it with Meadow Combs and visit the crops around it (Jade shows Thriving).
- A Meadow Bee caged, released, hived and taken out again across a restart keeps its type and genes.
- The Field Guide entry, the two quests and the Jade line show and read correctly.

## Open points for Colten

- Nest rarity sits in the placed-feature JSON (the bible asked for a config setting). Ask whether he still wants it in
  the config.
- The new tending code calls Mystical Agriculture's crop class, so MA stays required for now.
- Climate is in the species file but does nothing yet, so it isn't shown on Jade.

## Files

Plan and rulings: `docs/superpowers/plans/2026-12-19-mystical-bees-meadow-bee.md`. Code: `mysticalbees-mod/src/com/aof/mysticalbees/species/`,
`.../nests/`, `client/MysticalBeeRenderer.java`, `compat/MBJadePlugin.java`, `SelfTest.java`. Art scripts:
`tools/quality/meadow_bee_art.py`, `meadow_bee_colours.py` (colour options, Wild Pollen), `meadow_nest_art.py`. Tests: `tools/bench/javatest/run_species.sh`
(9/9), `run_hivecrops.sh` (9/9).
