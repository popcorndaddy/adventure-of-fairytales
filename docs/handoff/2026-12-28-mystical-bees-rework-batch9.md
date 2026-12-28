# Mystical Bees rework, batch 9: the worlds

Status: READY FOR MAIN (28 Dec). Colten approved the preview ("Looks good.", 28 Dec 22:05 UTC). Board row 231. Branch `claude/project-thread-2p92gc`. Not built
here: parse check, `tools/ci/run_checks.py` and the bench tests below only.

Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md` section L and E's amber. Preview page: https://claude.ai/artifact/AWvVNqPVTtRDqb49F55djH Mod ids read from each mod's
own 1.20.1 source (Bumblezone 7.20.3 `1.20-Arch`, Productive Bees `dev-1.20.0`, Biomes O' Plenty and Oh The Biomes We've
Gone `1.20.1`, Alex's Caves, The Aether, Deeper and Darker).

## Built
- **Bumblezone** (`worlds/`): a brood block's baby vanilla bee is now and then a wild bee (`WorldRules`): 1 in 20 a common one
  (Productive Bees' solitary bees, Meadow, Bloom, Glow, Gale), 1 in 200 a rare one (Rime, Frost, Thunder, Cinder, Ember,
  Grave, Echo, Moon), 1 in 2,000 a very rare one (Grove, Wraith). Never bred-only or Dragon Bees. Only new babies beside a
  brood block in the Bumblezone. Bumblezone's own Productive Bees option already swaps 3% of brood bees for configurable
  bees and already places Productive Bees' comb veins, so the plan's note that it had no Productive Bees hook was wrong.
- Our configurable bees' combs (Honey, Honeybloom, Mystical Flower) join those veins in the hive walls, the same way.
- The Bee Queen trades our wild combs for Ancient Amber, Field Notes, Bloom Pollen or honeycomb. Her trades take an item id
  and count only, so a caged bee can't be one of her rewards.
- **Productive Bees nests:** every nest but one is placed by biome tag, and Biomes O' Plenty and Oh The Biomes We've Gone fill
  those tags, so they already turn up there; nether nests use `is_nether`, which holds BOP's nether biomes. The coarse dirt
  nest names vanilla biomes, so it now also spawns in 4 BOP and 4 BWG biomes of the same kind. The pack has no End biome mod.
- **Six filler bees** (Productive Bees configurable bees, produce only): Skyroot (feed a Gale Bee Ambrosium: Ambrosium
  Shards), Candy (Meadow Bee + Caramel: sugar, caramel), Radon (Echo Bee + Sulfur Dust: sulfur dust), Galena (Meadow Bee +
  Raw Scarlet Neodymium: galena, both neodymiums), Gloom (Echo Bee + Sculk Bone: Sculk Bones, sculk; Deeper and Darker has
  no soul dust), Chorus (Moon Bee + chorus fruit: chorus fruit, popped chorus fruit). `filler_bees.py`.
- **Ancient Amber:** brushing now knocks it loose beside the find, never instead (a brushed block shows one find, so the
  amber pops out of the block's top as brushing starts); mining Alex's Caves' amber block gives it 6% of the time.
- **Batch 2's side hybrids** (row 223), with Main's item names: Goldengrain (2 Nature Essence, 2 Rice: Straw, Canvas, Rich
  Soil, Rice), Witchbloom (2 Nature Essence, 2 Mandrake Root: Hexerei's four herbs and Selenite Shards), Skybloom (2 Air
  Essence, 2 Blue Berries: Zanite Gemstones, Golden Amber). Tertium crops; each recipe needs its mod.

## For Main
- New SelfTest step "Batch 9: the worlds, filler bees and the side hybrids".
- In game, please check: a brood block hatching (try `/mysticalbees selftest` first), a vein of our combs in the walls, the
  Bee Queen's new trade, a Chorus Bee from a Moon Bee fed chorus fruit, the three hybrid seeds on the Infusion Altar.
- Merged Main's `main-session/mb-item-names` (docs only).

## Tests run
- `run_worlds.sh` 6/6 (new), `run_ancient.sh` 8/8. Parse check clean; `run_checks.py` 0 problems.
