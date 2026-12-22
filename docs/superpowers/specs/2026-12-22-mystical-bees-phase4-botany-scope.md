# Mystical Bees phase 4, Botany: scope proposal (22 Dec 2026)

> **Status (22 Dec 2026):** APPROVED 22 Dec and built on `claude/project-thread-874y6f` (art approved; Rimebloom, Mossbloom and Duskshade flowers redrawn, option A picked for each). Essence uses: owner said "Add the resources" (22 Dec), built.

Owner, 22 Dec: "Start phase 4 first" (test phase 3 on his PC later; he is away from home).

Bible section 28, phase 4: "new flowers, wild nests in world generation, the hybrid crops updated, decorations started".
Phase 3 already built the four new flowers (Frost Bloom, Emberbell, Echo Bloom, Moonpetal) and every wild nest with its
rarity line, so phase 4 is mostly the hybrids and the first decorations. Sets at launch (decision 4): Storm, Ember,
Frost, Verdant; the owner also wants a Necromancy set (phase 5).

Mystical Agriculture 1.20 crop ids checked in its source: fire, nether, water, ice, nature, wood, soulium, zombie and
the rest exist (whether each is enabled in the pack is checked on the PC later).

## A. New hybrids, one per set path (14 Dec plan already approved Cinderbloom, Tidebloom and Stonebloom "with their paths")

Each is a real Mystical Agriculture crop found by crossing two Thriving crops in the field (no infusion), with seeds,
essence, a flower crafted from its essence, and a hybrid pollen that drops at a Thriving harvest and hangs on a Garden
Post as its charm (5 times the crossing chance), exactly like Stormbloom today.

| Hybrid | Parents | Its path | Its flower is home to |
| --- | --- | --- | --- |
| Cinderbloom | Fire + Nether | Ember set | Cinder and Ember Bees |
| Rimebloom (was Tidebloom; the Tide path no longer exists) | Water + Ice | Frost set | Rime and Frost Bees |
| Mossbloom | Nature + Wood | Verdant set | Bloom and Meadow Bees |
| Duskshade (optional) | Soulium + Zombie | Necromancy set (phase 5) | Grave Bees |

Stonebloom (Bastion path) is dropped: no Bastion set exists now.

## B. Old hybrids' roles

Honeybloom (early game, keeps its infusion), Stormbloom (Storm set), Wardlace (defensive parts every set shares) and
Crownflower (late capstone; keeps its infusion until the Grand Apiary in phase 7) stay as they are. No change proposed.

## C. Flower behaviours from the bible

- Frost Bloom gives off a faint cold mist.
- Echo Bloom sways when a sculk sensor near it fires.
- Moonpetal also calms uneasy hives within 3 blocks (today it only ends the Grave feud).

## D. First decorations (bible section 18), one family drawn together

- Beeswax blocks: smooth wax, carved wax, honeycomb tiles (with stairs and slabs).
- Lighting: Glow Wax candles (light without fire), Soul Wax candles, Moonpetal lantern.
- Bee jar: a jar holding a small animated bee of any species you've caught, as a trophy of your collection.
- Later phases: garden pieces (trellis, arch, planters, greenhouse panels).

## Answers

Owner, 22 Dec: "Three set hybrids", "Duskshade hybrid too", "Flower behaviours", "Wax blocks and candles". The bee jar
is not wanted now. Art is previewed before anything is built.

## Built (22 Dec)

- Hybrids: Cinderbloom (Fire + Nether, tier 3), Rimebloom (Water + Ice, tier 2), Mossbloom (Nature + Wood, tier 3),
  Duskshade (Soulium + Zombie, tier 5); each tier is one above its higher parent. Pollens: Smoulder, Hoarfrost, Moss,
  Dusk. Flowers: Cinderbloom in flowers/ember, Rimebloom in flowers/frost, Duskshade in flowers/grave; all in
  small_flowers (Bloom and Meadow Bees). Art: tools/quality/batch4_flowers.py and batch4_botany_art.py; data:
  tools/mb_botany.py.
- Flower behaviours: Frost Bloom snowflake mist (client only); Echo Bloom `sway` 0-4 stepped every 4 ticks when a sculk
  sensor within 8 fires (VanillaGameEvent SCULK_SENSOR_TENDRILS_CLICKING); a Moonpetal within 3 lifts a hive one comfort
  step, like a Moon hive at night (both together still one step).
- Decorations: Smooth Beeswax (4 wax), Beeswax Tiles (4 smooth make 4), Carved Beeswax (2 slabs), stairs and slabs for
  smooth and tiles, stonecutter recipes; Glow Wax Candle (comes lit, bare hand toggles, glows underwater), Soul Wax
  Candle (soul-blue flame, a Grave Bee flower), Moonpetal Lantern (light 12).
- Essence uses (owner, 22 Dec: "Add the resources"): Blaze Powder and Magma Cream; Packed and Blue Ice; Moss Blocks
  and Mossy Cobblestone; Soul Soil and Bones; each essence in one Iron's focus tag (fire, ice, nature, blood).
