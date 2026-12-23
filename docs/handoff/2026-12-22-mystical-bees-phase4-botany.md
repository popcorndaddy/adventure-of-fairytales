# Handoff: Mystical Bees phase 4, Botany (22 Dec 2026)

Board #212. Branch `claude/project-thread-874y6f`, commits a0896e77 (build) and the review fixes after it. Scope with
every owner answer: `docs/superpowers/specs/2026-12-22-mystical-bees-phase4-botany-scope.md`. Not compiled or run here
(no Minecraft toolchain in the cloud). Build it together with #206, #210 and #211 from the branch head. A fresh review
(most capable model) checked the new APIs against Forge 1.20.1 from memory and found nothing that won't compile; its two
Important findings (candle and lantern models without a cutout render type; the self-test building outside its
checked air box) are fixed.

## What it adds

- **Four set hybrids** (MA crops in `compat/MBCropPlugin`, crossed in the field only, `garden/Hybrids.TABLE`):
  Cinderbloom (Fire + Nether, tier 3), Rimebloom (Water + Ice, tier 2), Mossbloom (Nature + Wood, tier 3), Duskshade
  (Soulium + Zombie, tier 5). Each has seeds, essence (MA blank textures tinted), a 32px flower crafted from its essence
  and a dandelion, and a pollen dropped at a Thriving harvest that works as a Garden Post charm (Smoulder, Hoarfrost,
  Moss, Dusk). `Charms.HYBRID_POLLENS` is now the one list of hybrid pollens (Charms, Hybrids.pollenFor, JEI).
  Flowers: Cinderbloom in `flowers/ember`, Rimebloom in `flowers/frost`, Duskshade in `flowers/grave`, all in
  `small_flowers`. Uses `CropTextures.ESSENCE_FLAME_BLANK` and `FLOWER_FACE_BLANK` for the first time (both in MA's
  `CropTextures`).
- **Flower behaviours:** Frost Bloom snowflake mist (client `animateTick`). Echo Bloom (`flowers/EchoBloomBlock`, new
  `sway` 0-4 property, lean model `echo_bloom_lean`) sways left, right, left, right when a sculk sensor within 8 fires
  (Forge `VanillaGameEvent`, `SCULK_SENSOR_TENDRILS_CLICKING`). A Moonpetal within 3 of a hive lifts it one comfort
  step, like a Moon hive at night (`Relations.comfort`, test `run_relations.sh` 20/20; Jade says so).
- **Decorations** (`decor/`): Smooth Beeswax (4 Productive Bees wax), Beeswax Tiles, Carved Beeswax, stairs and slabs
  for Smooth and Tiles, stonecutter recipes; Glow Wax Candle (comes lit, a bare hand toggles it, stays lit underwater),
  Soul Wax Candle (soul-blue flame, a Grave Bee flower), Moonpetal Lantern (light 12). Candles are in the
  `minecraft:candles` block tag only (the item tag would let vanilla cakes take them and crash).
- **Field Guide:** Set Hybrids, the four pollens, flower crafts, the new behaviours, new category Beeswax and Lights.
  **Quests** (earlier ids unchanged, 37 in the chapter): four hybrid seeds, Beeswax, Light Without Fire.
  **Selftest:** "Phase 4" step (each hybrid crosses and drops its pollen, Echo Bloom sways near a sensor and not 13
  away, Glow Wax candle stays lit underwater, Soul Wax candle lights and is a Grave flower). Its air box is now 17 deep.

## Essence uses (owner, 22 Dec: "Add the resources")

Until the sets arrive in phase 5, each essence also crafts into resources (`recipes/essence/`, shaped): Cinderbloom
6 Blaze Powder, 4 Magma Cream (with a slime ball); Rimebloom 8 Packed Ice, 2 Blue Ice (round packed ice); Mossbloom 8
Moss Blocks, 8 Mossy Cobblestone (round 8 cobblestone); Duskshade 8 Soul Soil, 6 Bones. Each essence joins one Iron's
Spells focus tag: fire, ice, nature, blood. The Field Guide's Set Hybrids entry shows them.

## Check in game

- The four hybrid crops cross, look right (Duskshade uses MA's mob-crop face), and their flowers plant.
- A sculk sensor going off near Echo Blooms: they sway and settle with a chime.
- Frost Bloom mist; a Moonpetal beside an uneasy hive makes it content (Jade).
- Beeswax blocks, stairs and slabs; candles with clear edges (cutout); the Glow Wax candle underwater; the Soul Wax
  candle's flame size (it uses soul fire's flame, larger than a candle's); the lantern standing and hanging.
