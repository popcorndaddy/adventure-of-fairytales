# Handoff: Mystical Bees phase 6, Exploration and dimensions (23 Dec 2026)

Board #214. Branch `claude/project-thread-874y6f`, commits after 95de8503 to the head. Scope with every owner answer:
`docs/superpowers/specs/2026-12-23-mystical-bees-phase6-exploration-scope.md`. Not compiled or run here (no Minecraft
toolchain in the cloud): `syncheck` clean on every changed file, `run_checks.py` 0 problems, rule tests pass (`run_jobs`
33, `run_garden` 17, `run_ancient` 5 (new), `run_eggglow`, `run_species` 14). Self-review only (no fresh reviewer).
Build it together with #206, #210, #211, #212 and #213 from the branch head.

## What it adds

- **Ancient Bee** (the 13th species; terracotta look, owner's pick): never wild, never bred from other bees. Ancient Amber
  replaces a brushing find about 1 time in 12 in vanilla desert temples, desert wells and trail ruins, and Better
  Archeology's land digs (`ancient/AmberLoot`, table ids in `ancient/AncientRules`). Amber on the Infusion Altar (or Hive
  Altar) with 2 honeycomb, 2 bone meal and 2 Torchflower seeds gives a Productive Bees bee cage holding the bee (result
  NBT `{entity:"mysticalbees:ancient_bee",name:"Ancient Bee"}`). Job `relics`: stays in its hive twice as long unless a
  working Moon hive is within 8 blocks (its pair). Ancient Comb: clay; Ancient Nectar 10%; a pottery sherd 15%;
  Torchflower seeds 10%; Pitcher Pod 8%; 1% each for the Wayfinder, Raiser, Shaper and Host trims and a Sniffer Egg; with
  Better Archeology, artifact shards 10% and an unidentified artifact 2%.
- **Mummy** (owner: its secret look): the Ancient Bee's look-alike, about 1 in 25 (`mummyOdds`), a little stronger,
  never inherited. A bee released from the revival cage loads a minimal tag, so it rolls its genes and look then.
- **Heirloom Seeds** (owner's milder version): one Ancient Nectar with any Mystical Agriculture seed on the altar (144
  recipes, each `forge:item_exists`) gives the seed with `MysticalBeesHeirloom:1b`. Planted from one (EntityPlaceEvent),
  the crop starts Thriving for twice the base time, and every Thriving it gets lasts twice as long; bees still have to
  visit it. Breaking it gives one seed back as Heirloom (`ancient/HeirloomLoot`); a right-click harvest keeps it Heirloom.
- **Full moon:** Moon hives work twice as fast on full moon nights; their work spreads a Moonpetal onto nearby grass
  1 time in 10.
- **Thunder Nest** (approved 13 Dec, art 23 Dec): a wild nest of packed storm cloud on top of the Aether's aerclouds,
  only in the Aether's skyroot biomes (`thunderBeeNestChunks`, 8). It opens the Bumblezone portal like every wild nest.
- **Field Notes** (owner: "keep the field notes open"): pages in chests of YUNG's, When Dungeons Arise and Dungeons and
  Taverns (about 1 in 7, `ancient/NotesLoot`), and a rare wandering trader trade (3 emeralds). Using one awards the next
  unread `mysticalbees:notes/<id>` advancement, which unlocks that page of the Field Guide's Beekeeper's Notes entry.
  Nothing else in the book is locked. Nine notes; the last one hints at the Mummy.
- **Bumblezone:** nothing new was needed (our flowers are in `minecraft:small_flowers`; our nests already teleport).
- **Field Guide** (Ancient Bee, Heirloom Seeds, Thunder Nest, full moon, Beekeeper's Notes, numbers), **quests** (5 new
  at the end, every earlier id kept, 53 in the chapter), **self-test** step "Phase 6".

## Rulings to report to the owner

- Better Archeology's fossils are not in the Ancient Comb (many ids, and they are strong blocks); its artifact shards and
  unidentified artifacts are.
- Field Notes are not in trail ruins (their brushing tables already give amber).
- Ancient Amber and Field Notes chances are fixed in code, not config (owner, 20 Dec: only rarity lines in the config);
  the Thunder Nest and the Mummy have config lines like the other nests and look-alikes.

## Known limits

- A Heirloom crop destroyed by an explosion or water keeps no Heirloom seed (its drops are worked out before the block
  goes); its mark is cleared by the garden's regular clean-up.

## Check in game (ask the owner first)

- Brush a desert well until amber turns up; wake it on the altar; the cage releases an Ancient Bee (and a Mummy now and then).
- A Moon hive near the Ancient Bee's hive speeds it up; full moon speeds Moon hives.
- Plant an Heirloom Seed: Jade shows Thriving at once; break it and get an Heirloom Seed back.
- Thunder Nests on Aether clouds; Field Notes in a YUNG's dungeon chest and the trader.
- Run `/mysticalbees selftest`: new step "Phase 6".
