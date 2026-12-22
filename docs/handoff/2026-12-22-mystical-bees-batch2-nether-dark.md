# Handoff: Mystical Bees phase 3 batch 2, the Nether and dark bees (22 Dec 2026)

Board #210. Branch `claude/project-thread-874y6f`, commits e266c9bd (art), cd20f7bb (code and data), 9aee177a (review
fixes). Owner approved every part on 22 Dec: products, uses and jobs ("Looks right"), Ember Bees from lava only, Grave
Bees never uneasy, every look (bees, items and effects, flowers with glow, nests). Proposal and answers:
`docs/superpowers/specs/2026-12-22-mystical-bees-batch2-nether-dark.md`. Not compiled or run here (no Minecraft
toolchain in the cloud); it builds together with #206 from the same branch.

## What it adds

- **Four bees** on Productive Bees' model and egg: Cinder (hot), Ember (hot), Grave (comfortable anywhere, undead
  look: half skull, ribs, spine), Echo (mild). Cinder, Ember and Grave don't burn; Grave Bees aren't withered by the
  wither roses they work.
- **Combs and items:** Cinder Comb (charcoal, magma cream, Ember Pollen), Ember Comb (blaze powder, Ember Essence,
  Ember Honey), Grave Comb (bones, soul sand, Soul Wax in place of wax), Echo Comb (sculk, Bottle o' Enchanting, rare
  Echo Shard, Echo Pollen). Small animated effects on Ember Pollen, Ember Essence, Ember Comb, Echo Pollen, Soul Wax.
- **Ember Honey:** food, Fire Resistance 30 s, thaws freezing, gives the bottle back.
- **Flowers:** Emberbell (wild in nether wastes and basalt deltas; light 5, flicker; in the Overworld takes root beside
  fire or lava) and Echo Bloom (wild in the deep dark; light 4, pulse). Potted versions, orange and cyan dye.
- **Nests:** Cinder (Nether floors, light 5), Grave (soul soil, light 3), Echo (deep dark floors, also Deeper and
  Darker's Otherside biomes if present, light 4). Rarity lines `cinderBeeNestChunks` 10, `graveBeeNestChunks` 10,
  `echoBeeNestChunks` 6 in `[wild_bees]`. The Ember Bee has no nest.
- **Jobs:** Cinder `melt_snow` (snow layers and ice near the hive; where it's cold enough to snow, crops there grow a
  stage now and then), Ember `hearth` (lit furnaces, smokers, blast furnaces within 4 blocks of an Ember hive get an
  extra tick every 4th tick), Grave `ripen_wart`, Echo `quiet_sculk` (vibrations within 8 blocks of an Echo hive are
  cancelled, so sensors, shriekers and wardens hear nothing). Hearth and quiet work from `species/jobs/HiveMarks.java`.
- **Ember Bees:** a Cinder Bee coming out of a player's hive (not a wild nest) with lava within 4 blocks counts a trip;
  about 1 in 20 turns it, the tenth always does. It keeps genes and name (`MysticalBee.lavaTrip`, `becomeEmber`).
- **Other mods:** Ars Nouveau Fire Essence (Ember Pollen) and Manipulation Essence (Echo Pollen); Iron's Spells fire
  focus (Ember Pollen, Ember Essence), blood focus (Soul Wax), eldritch focus (Echo Pollen); Soul Wax is `forge:wax`
  and makes 4 soul torches with a stick.
- **Field Guide** (four bee pages, list now 37 bees, climate page), Jade lines ("Comfortable anywhere" for Grave),
  four quests ("Find a Cinder/Grave Nest", "Find an Echo Nest", "Born of Lava"; earlier quest ids unchanged), selftest
  steps "Batch 2 bees" and "Batch 2 flowers, nests and Ember Bees".

## Rare look-alikes (owner, 22 Dec: "i like them all", previews approved: "Build them")

Built like Thor, Jack Frost and the May Queen: very rare when a bee of the species is first made, named, one more
productivity and endurance, never passed to young. Odds in `[wild_bees]`: `prometheusOdds`, `phoenixOdds`,
`headlessHorsemanOdds`, `headlessHorsemanOctoberOdds` (100, used in October), `littleWardenOdds` (all 1000).

- **Prometheus** (Cinder Bee): a lit torch held upright, a gold circlet; the flame flickers and gives off small flames.
- **Phoenix** (Ember Bee): flame-feather mantle, plume tail and crest that glow and flicker; small flames off the tail.
  A Prometheus that lava turns into an Ember Bee becomes the Phoenix (`EasterEggs.afterEmber`).
- **Headless Horseman** (Grave Bee): a carved pumpkin lit from inside in place of the head, a ragged dark cloak.
- **Little Warden** (Echo Bee): warden tendrils that glow steadily, a heart on its back that beats twice then rests,
  and now and then a sculk soul.

Art: `tools/quality/batch2_egg_art.py` (writes the textures and, through `easter_egg_art.write_java`, `EggParts`).
Glow timing: `species/EggGlow.java`, rule test `tools/bench/javatest/run_eggglow.sh`. Drawn by `EggLayer` (glow frames
with `RenderType.eyes`, like Thor's sparks). Selftest: "Batch 2's look-alikes" checks inside the easter egg step.

## No dead ends (briefing rule 27)

Every new item leads somewhere: pollens into Ars Nouveau essences and Iron's Spells foci, Ember Essence into Iron's
Spells (and the Ember set in phase 5), Ember Honey is food, Soul Wax is wax and torches, flowers into dye.

## What Main does

Build from the branch head with #206, run the selftest (all batch 2 steps), and check in game when Colten agrees.

## Check in game

- The four bees render with their colours; the Grave Bee shows its skull, ribs and spine.
- Nests appear in nether wastes, basalt deltas, soul sand valleys and the deep dark at roughly their rarity.
- Emberbell and Echo Bloom patches appear only in their biomes, glow faintly and flicker or pulse.
- A Cinder Bee hive with lava nearby turns a bee into an Ember Bee within ten trips.
- A furnace beside an Ember hive cooks faster; a sculk sensor beside an Echo hive stays quiet.
- The four look-alikes (summon a bee and run `EasterEggs.apply` through the selftest, or set the odds to 1): accessories
  sit on the body and move with it, glow parts are bright at night and flicker, particles come from the torch, tail
  and heart.

## Known and left

- The quiet zone cancels all vibration game events near an Echo hive, so wardens there hear nothing too (as the Field
  Guide says).
- Crop and wart growth from the jobs doesn't fire Forge's crop-grow events, on purpose: Serene Seasons would cancel the
  Cinder Bee's winter help.
- A Cinder Bee loaded with its chunk right beside its hive can count an extra trip; harmless.
- Relationships between species (Grave unsettling living bees, Echo and busy neighbours, Ember against Frost) are
  batch 3.
